package com.shayor.apkextractor.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidatePlacement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import com.shayor.apkextractor.ui.theme.LocalIosPalette
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// -------------------------------------------------------------------------------------------------
// Press feedback
// -------------------------------------------------------------------------------------------------

/** Calls [onChange] each time [this] goes from not pressed to pressed, or back. */
private suspend fun InteractionSource.collectPressed(onChange: (Boolean) -> Unit) {
    var count = 0
    interactions.collect { interaction ->
        val before = count > 0
        when (interaction) {
            is PressInteraction.Press -> count++
            is PressInteraction.Release, is PressInteraction.Cancel -> count = (count - 1).coerceAtLeast(0)
            else -> return@collect
        }
        if (before != count > 0) onChange(count > 0)
    }
}

/**
 * iOS-style press feedback for rows and plain buttons: a soft grey wash that appears the moment the
 * finger lands and fades out slowly after it lifts. Provided as the app's default indication.
 */
object IosHighlight : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = HighlightNode(interactionSource)
    override fun equals(other: Any?) = other === this
    override fun hashCode() = 7
}

private class HighlightNode(private val source: InteractionSource) :
    Modifier.Node(), DrawModifierNode, CompositionLocalConsumerModifierNode {
    private val amount = Animatable(0f)

    override fun onAttach() {
        coroutineScope.launch {
            source.collectPressed { pressed ->
                launch { if (pressed) amount.animateTo(1f, tween(70)) else amount.animateTo(0f, tween(320)) }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val a = amount.value
        if (a > 0f) drawRect(currentValueOf(LocalIosPalette).label.copy(alpha = 0.09f * a))
    }
}

/**
 * Sinks slightly while pressed (to [pressed] of its size, fading to [dim]) and springs back on
 * release, like iOS buttons and cards.
 *
 * A single modifier node with one animation, read only in its layer: a press never recomposes, lays
 * out or redraws anything. Every list row has a few of these, so what each costs to create while
 * scrolling matters too. The composable equivalents (collectIsPressedAsState + animateFloatAsState)
 * start four coroutines per button; this starts one.
 */
fun Modifier.pressScale(source: InteractionSource, pressed: Float = 0.96f, dim: Float = 1f): Modifier =
    this then PressElement(source, pressed, dim)

private data class PressElement(val source: InteractionSource, val pressed: Float, val dim: Float) :
    ModifierNodeElement<PressNode>() {
    override fun create() = PressNode(source, pressed, dim)
    override fun update(node: PressNode) = node.update(source, pressed, dim)
    override fun InspectorInfo.inspectableProperties() {
        name = "pressScale"
    }
}

private class PressNode(private var source: InteractionSource, private var pressed: Float, private var dim: Float) :
    Modifier.Node(), LayoutModifierNode {
    override val shouldAutoInvalidate = false

    private var amount = Animatable(0f)
    private var job: Job? = null
    private val layer: GraphicsLayerScope.() -> Unit = {
        val a = amount.value
        val scale = 1f - (1f - pressed) * a
        scaleX = scale
        scaleY = scale
        alpha = (1f - (1f - dim) * a).coerceIn(0f, 1f)
    }

    override fun onAttach() = observe()

    override fun onDetach() {
        job = null // cancelled with the node's scope
        amount = Animatable(0f)
    }

    fun update(source: InteractionSource, pressed: Float, dim: Float) {
        val moved = source != this.source
        val restyled = pressed != this.pressed || dim != this.dim
        this.source = source
        this.pressed = pressed
        this.dim = dim
        if (moved) observe()
        if (restyled) invalidatePlacement()
    }

    private fun observe() {
        job?.cancel()
        job = coroutineScope.launch {
            if (amount.value != 0f) amount.snapTo(0f)
            source.collectPressed { down ->
                launch {
                    if (down) amount.animateTo(1f, spring(dampingRatio = 1f, stiffness = 1400f))
                    else amount.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 500f))
                }
            }
        }
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) { placeable.placeWithLayer(0, 0, layerBlock = layer) }
    }
}
