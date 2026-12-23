package com.shayor.apkextractor.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * [FrostType] for Material's own slots, so its components and the sheets set the same type.
 */

private fun TextStyle.at(size: Double, line: Double, tracking: Double = 0.0) =
    copy(fontSize = size.sp, lineHeight = line.sp, letterSpacing = tracking.sp)

private val Base = FrostType.Body

val Typography = Typography(
    displayLarge = Base.at(46.0, 52.0, -1.2),
    displayMedium = Base.at(40.0, 46.0, -1.0),
    displaySmall = Base.at(34.0, 40.0, -0.8),
    headlineLarge = Base.at(30.0, 36.0, -0.5),
    headlineMedium = Base.at(24.0, 30.0, -0.2),
    headlineSmall = Base.at(21.0, 27.0, -0.1),
    titleLarge = Base.at(19.0, 24.0),
    titleMedium = FrostType.Title,
    titleSmall = Base.at(14.5, 19.0),
    bodyLarge = FrostType.Body,
    bodyMedium = Base.at(14.0, 19.5),
    bodySmall = Base.at(12.5, 17.0),
    labelLarge = Base.at(14.5, 19.0),
    labelMedium = FrostType.Meta,
    labelSmall = Base.at(11.0, 14.0),
)

val Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp),
)
