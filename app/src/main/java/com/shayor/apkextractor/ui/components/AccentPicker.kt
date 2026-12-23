package com.shayor.apkextractor.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.ColorUtils
import com.shayor.apkextractor.ui.theme.AccentPairs
import com.shayor.apkextractor.ui.theme.FrostShapes
import com.shayor.apkextractor.ui.theme.FrostType
import com.shayor.apkextractor.ui.theme.LocalFrost
import com.shayor.apkextractor.ui.theme.frost
import com.shayor.apkextractor.ui.theme.frostPalette


/**
 * One row: the ready-made pairs, then a "custom" swatch that opens the picker for one colour or two.
 * [first] and [second] are the stored ARGB values: none for the default pair, only [first] for one colour.
 */
@Composable
fun AccentPicker(first: Int?, second: Int?, onSelect: (first: Int?, second: Int?) -> Unit, modifier: Modifier = Modifier) {
    var showCustom by rememberSaveable { mutableStateOf(false) }
    // The first pair is the default, stored as "nothing chosen".
    val pair = if (first == null) 0 else AccentPairs.indexOfFirst { it.first.toArgb() == first && it.second.toArgb() == second }

    // Always one line: the swatches shrink a little on narrow screens.
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        val size = Modifier.weight(1f, fill = false).widthIn(max = 44.dp).aspectRatio(1f)
        AccentPairs.forEachIndexed { i, preset ->
            Swatch(
                fill = PairBrushes[i],
                active = i == pair,
                label = preset.name,
                onClick = { if (i == 0) onSelect(null, null) else onSelect(preset.first.toArgb(), preset.second.toArgb()) },
                modifier = size,
            )
        }
        val custom = if (pair < 0) first else null
        Swatch(
            fill = if (custom != null) remember(custom, second) { splitBrush(Color(custom), Color(second ?: custom)) } else RainbowBrush,
            active = custom != null,
            label = "Custom color",
            onClick = { showCustom = true },
            modifier = size,
            icon = if (custom != null) null else LineIcons.Plus,
            pale = custom != null && maxOf(Color(custom).luminance(), Color(second ?: custom).luminance()) > 0.45f,
        )
    }

    if (showCustom) {
        CustomColorDialog(
            first = first?.let { Color(it) } ?: AccentPairs[0].first,
            second = if (first == null) AccentPairs[0].second else second?.let { Color(it) },
            onDismiss = { showCustom = false },
            onApply = { a, b ->
                val default = AccentPairs[0]
                if (a == default.first && b == default.second) onSelect(null, null) else onSelect(a.toArgb(), b?.toArgb())
                showCustom = false
            },
        )
    }
}

/** Keeps hex digits only, six at most, so a code pasted with its # works too. */
private val HexOnly = InputTransformation {
    val typed = asCharSequence().toString()
    val clean = typed.filter { it in '0'..'9' || it.lowercaseChar() in 'a'..'f' }.take(6)
    if (clean != typed) replace(0, length, clean)
}

/** Shown in upper case; the text itself stays as typed, as rewriting it would confuse the keyboard. */
private val ShowUppercase = OutputTransformation {
    for (i in 0 until length) {
        val c = asCharSequence()[i]
        if (c.isLowerCase()) replace(i, i + 1, c.uppercase())
    }
}

/** Two colours side by side with a clean diagonal edge. */
private fun splitBrush(first: Color, second: Color): Brush =
    if (first == second) SolidColor(first) else Brush.linearGradient(0.5f to first, 0.5f to second)

private val PairBrushes = AccentPairs.map { splitBrush(it.first, it.second) }

private val RainbowBrush = Brush.sweepGradient(
    listOf(
        Color(0xFFE57373), Color(0xFFFFB74D), Color(0xFFFFF176), Color(0xFF81C784),
        Color(0xFF4FC3F7), Color(0xFF9575CD), Color(0xFFF06292), Color(0xFFE57373),
    ),
)

@Composable
private fun Swatch(
    fill: Brush,
    active: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    /** Part of [fill] is too light for a white tick: a soft shade goes behind it. */
    pale: Boolean = false,
) {
    val ring = MaterialTheme.colorScheme.onSurface
    Box(
        modifier
            .clip(CircleShape)
            .then(if (active) Modifier.border(2.dp, ring, CircleShape) else Modifier)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                contentDescription = label
                selected = active
            }
            .padding(if (active) 5.dp else 0.dp)
            .clip(CircleShape)
            .background(fill),
        contentAlignment = Alignment.Center,
    ) {
        when {
            active -> Icon(
                LineIcons.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.then(if (pale) Modifier.background(Color.Black.copy(alpha = 0.45f), CircleShape).padding(3.dp) else Modifier).size(18.dp),
            )
            icon != null -> Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Custom colour: hue + intensity sliders, live preview, exact hex underneath
// -------------------------------------------------------------------------------------------------

/**
 * The sliders only produce colours in a readable band (no near-white / near-black / neon), because
 * the accent fills buttons and pills that carry text. A typed hex code is taken exactly as entered.
 */
private fun accentFrom(hue: Float, intensity: Float): Color =
    Color.hsl(hue, saturation = 0.22f + 0.66f * intensity, lightness = 0.60f - 0.12f * intensity)

private fun hueIntensityOf(color: Color): Pair<Float, Float> {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color.toArgb(), hsl)
    return hsl[0] to ((hsl[1] - 0.22f) / 0.66f).coerceIn(0f, 1f)
}

private fun hexOf(color: Color) = "%06X".format(color.toArgb() and 0xFFFFFF)

/** One colour being edited: the sliders and the hex field are two views of it. */
@Stable
private class ColorDraft(start: Color) {
    var color by mutableStateOf(start)
        private set
    var hue by mutableFloatStateOf(hueIntensityOf(start).first)
        private set
    var intensity by mutableFloatStateOf(hueIntensityOf(start).second)
        private set
    val field = TextFieldState(hexOf(start))

    /** While a slider moves, the code is shown as plain text: a text field is too heavy to rewrite every frame. */
    var sliding by mutableStateOf(false)
        private set

    val typedValid get() = sliding || field.text.length == 6

    fun slide(hue: Float = this.hue, intensity: Float = this.intensity) {
        sliding = true
        this.hue = hue
        this.intensity = intensity
        color = accentFrom(hue, intensity)
    }

    fun endSlide() {
        if (!sliding) return
        field.setTextAndPlaceCursorAtEnd(hexOf(color))
        sliding = false
    }

    /** Takes over what is in the field once it is a full code: the sliders move to it. */
    fun readField() {
        if (sliding || !typedValid) return
        val typed = Color(0xFF000000 or field.text.toString().toLong(16))
        if (typed == color) return
        color = typed
        val (h, i) = hueIntensityOf(typed)
        hue = h
        intensity = i
    }

    /** Back to the last whole code, when the other colour is picked with this one half typed. */
    fun settle() {
        endSlide()
        if (!typedValid) field.setTextAndPlaceCursorAtEnd(hexOf(color))
    }

    companion object {
        val Saver = androidx.compose.runtime.saveable.Saver<ColorDraft, Int>({ it.color.toArgb() }, { ColorDraft(Color(it)) })
    }
}

/**
 * Picks one colour or two. Nothing in here changes the dialog's size, and a dragged slider only
 * updates what shows its colour: this function itself doesn't read the drafts.
 */
@Composable
private fun CustomColorDialog(first: Color, second: Color?, onDismiss: () -> Unit, onApply: (Color, Color?) -> Unit) {
    val one = rememberSaveable(saver = ColorDraft.Saver) { ColorDraft(first) }
    // With no second colour yet, offer one from across the colour wheel.
    val other = rememberSaveable(saver = ColorDraft.Saver) { ColorDraft(second ?: accentFrom((one.hue + 160f) % 360f, 0.6f)) }
    var two by rememberSaveable { mutableStateOf(second != null) }
    var onSecond by rememberSaveable { mutableStateOf(false) }
    val draft = if (two && onSecond) other else one

    fun edit(second: Boolean) {
        draft.settle()
        onSecond = second
    }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            Modifier
                .fillMaxWidth()
                .clip(FrostShapes.Panel)
                .frostBackdrop(frost, RoomLight.Sheet)
                .frostPanel(frost, FrostShapes.Panel, 0.6f),
        ) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(22.dp)) {
                Text("Custom color", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(14.dp))
                FrostSegmented(
                    options = OneOrTwo,
                    selected = two,
                    label = { if (it) "Two colors" else "One color" },
                    onSelect = {
                        edit(second = false)
                        two = it
                    },
                )
                Spacer(Modifier.height(12.dp))
                ColorPreview(one, if (two) other else null)
                Spacer(Modifier.height(12.dp))
                ColorHalves(one, other, two, onSecond && two, onPick = ::edit)

                Spacer(Modifier.height(16.dp))
                ColorSliders(draft)
                Spacer(Modifier.height(16.dp))
                HexField(draft)
                Spacer(Modifier.height(8.dp))
                ColorHint(draft, two, onSecond && two)

                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SecondaryButton("Cancel", onClick = onDismiss, modifier = Modifier.weight(1f), height = 44.dp)
                    PrimaryButton(
                        "Apply",
                        onClick = {
                            draft.endSlide()
                            draft.readField()
                            if (draft.typedValid) onApply(one.color, if (two) other.color else null)
                        },
                        modifier = Modifier.weight(1f),
                        height = 44.dp,
                    )
                }
            }
        }
    }
}

private val OneOrTwo = listOf(false, true)

/**
 * The colours side by side; tap a half to edit it. With one colour it fills the whole bar. The edge
 * and the marker glide in the draw phase only.
 */
@Composable
private fun ColorHalves(one: ColorDraft, other: ColorDraft, two: Boolean, onSecond: Boolean, onPick: (second: Boolean) -> Unit) {
    val edge = animateFloatAsState(if (two) 0.5f else 1f, spring(stiffness = 500f), label = "edge")
    val marker = animateFloatAsState(if (!two) 0.5f else if (onSecond) 0.75f else 0.25f, spring(stiffness = 500f), label = "marker")
    Box(Modifier.fillMaxWidth().height(44.dp).clip(CircleShape)) {
        Canvas(Modifier.matchParentSize()) {
            val x = size.width * edge.value
            drawRect(one.color)
            if (x < size.width) drawRect(other.color, topLeft = Offset(x, 0f), size = Size(size.width - x, size.height))
            thumb(Offset(size.width * marker.value, size.height / 2), 11.dp.toPx(), if (marker.value > edge.value) other.color else one.color)
        }
        if (two) {
            Row(Modifier.matchParentSize()) {
                Half("First color", !onSecond, Modifier.weight(1f)) { onPick(false) }
                Half("Second color", onSecond, Modifier.weight(1f)) { onPick(true) }
            }
        }
    }
}

@Composable
private fun Half(label: String, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .fillMaxHeight()
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                contentDescription = label
                selected = active
            },
    )
}

@Composable
private fun ColorSliders(draft: ColorDraft) {
    Column {
        SliderLabel("Hue")
        GradientSlider(
            value = draft.hue / 360f,
            brush = HueBrush,
            thumb = draft.color,
            label = "Hue",
            onChange = { draft.slide(hue = it * 360f) },
            onEnd = draft::endSlide,
        )
        Spacer(Modifier.height(14.dp))
        SliderLabel("Intensity")
        val hue = draft.hue
        GradientSlider(
            value = draft.intensity,
            brush = remember(hue) { Brush.horizontalGradient(listOf(accentFrom(hue, 0f), accentFrom(hue, 1f))) },
            thumb = draft.color,
            label = "Intensity",
            onChange = { draft.slide(intensity = it) },
            onEnd = draft::endSlide,
        )
    }
}

private val HueBrush = Brush.horizontalGradient(List(13) { accentFrom(it * 30f, 1f) })

/** The exact value: always in step with the sliders; typing a code moves them. */
@Composable
private fun HexField(draft: ColorDraft) {
    val colors = MaterialTheme.colorScheme
    LaunchedEffect(draft) { snapshotFlow { draft.field.text.toString() }.collect { draft.readField() } }
    Row(
        Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(CircleShape)
            .background(frost.chip)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("HEX", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Text("#", style = MaterialTheme.typography.titleSmall, color = colors.onSurfaceVariant)
        Spacer(Modifier.width(2.dp))
        Box(Modifier.weight(1f)) {
            if (draft.sliding) {
                Text(hexOf(draft.color), style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
            }
            HexInput(draft)
        }
    }
}

@Composable
private fun HexInput(draft: ColorDraft) {
    val colors = MaterialTheme.colorScheme
    BasicTextField(
        state = draft.field,
        inputTransformation = HexOnly,
        outputTransformation = ShowUppercase,
        lineLimits = TextFieldLineLimits.SingleLine,
        textStyle = MaterialTheme.typography.titleSmall.copy(color = colors.onSurface),
        cursorBrush = SolidColor(colors.primary),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Done,
            autoCorrectEnabled = false,
        ),
        modifier = Modifier.fillMaxWidth().graphicsLayer { alpha = if (draft.sliding) 0f else 1f },
    )
}

/** What the colour is for, or what is wrong with it. Always two lines high, so nothing below moves. */
@Composable
private fun ColorHint(draft: ColorDraft, two: Boolean, onSecond: Boolean) {
    val hint by remember(draft, two, onSecond) {
        derivedStateOf {
            val light = draft.color.luminance()
            when {
                !draft.typedValid -> "Enter a 6-digit hex code."
                light > 0.7f || light < 0.02f -> "Very light or dark colors are softened so text stays readable."
                !two -> "Used across the whole app."
                onSecond -> "Second color: size labels, switches and icons."
                else -> "First color: the main glow and small text."
            }
        }
    }
    Text(
        hint,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        minLines = 2,
        maxLines = 2,
        modifier = Modifier.padding(start = 6.dp),
    )
}

/** What the colours will look like: the real controls, in the palette they make. */
@Composable
private fun ColorPreview(one: ColorDraft, other: ColorDraft?) {
    val dark = frost.dark
    val first = one.color
    val second = other?.color
    CompositionLocalProvider(LocalFrost provides remember(first, second, dark) { frostPalette(dark, pureBlack = false, first, second) }) {
        PreviewControls()
    }
}

@Composable
private fun PreviewControls() {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(FrostShapes.Row)
            .frostBackdrop(frost, RoomLight.Apps)
            .frostPanel(frost, FrostShapes.Row)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InkButton("Extract", onClick = {}, Modifier.clearAndSetSemantics {}, icon = Line.Save, height = 42.dp)
        AccentChip("24 MB")
        FrostText("Split", style = FrostType.Label, color = frost.link)
    }
}

@Composable
private fun SliderLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
    )
}

/**
 * A pill-shaped gradient track with a round thumb filled with the current colour. Drawn in a single
 * Canvas (no child layouts), and only while the dialog is open.
 */
@Composable
private fun GradientSlider(value: Float, brush: Brush, thumb: Color, label: String, onChange: (Float) -> Unit, onEnd: () -> Unit) {
    val currentOnChange by rememberUpdatedState(onChange)
    val currentOnEnd by rememberUpdatedState(onEnd)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(28.dp)
            .semantics { contentDescription = label }
            .pointerInput(Unit) {
                val inset = size.height / 2f
                fun emit(x: Float) = currentOnChange(((x - inset) / (size.width - 2 * inset)).coerceIn(0f, 1f))
                awaitEachGesture {
                    val down = awaitFirstDown()
                    emit(down.position.x)
                    down.consume()
                    try {
                        drag(down.id) { change ->
                            emit(change.position.x)
                            change.consume()
                        }
                    } finally {
                        currentOnEnd() // also when the drag is cancelled
                    }
                }
            },
    ) {
        val r = size.height / 2f
        drawRoundRect(brush, cornerRadius = CornerRadius(r, r))
        val cx = r + value.coerceIn(0f, 1f) * (size.width - 2 * r)
        thumb(Offset(cx, r), r, thumb)
    }
}

/** A white ring filled with [color]. */
private fun DrawScope.thumb(center: Offset, radius: Float, color: Color) {
    drawCircle(Color.Black.copy(alpha = 0.18f), radius = radius + 1.dp.toPx(), center = center + Offset(0f, 1.dp.toPx()))
    drawCircle(Color.White, radius = radius, center = center)
    drawCircle(color, radius = radius - 3.5.dp.toPx(), center = center)
}
