package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val AramKarLightColors = lightColorScheme(
    primary = PineGreen,
    onPrimary = WarmWhite,
    primaryContainer = SoftSage,
    onPrimaryContainer = ForestDeep,
    secondary = EmeraldAccent,
    onSecondary = WarmWhite,
    secondaryContainer = SoftSageStrong,
    onSecondaryContainer = ForestDeep,
    tertiary = EmeraldAccent,
    onTertiary = WarmWhite,
    background = WarmCream,
    onBackground = InkPrimary,
    surface = WarmWhite,
    onSurface = InkPrimary,
    surfaceVariant = WarmCreamDeep,
    onSurfaceVariant = InkSecondary,
    outline = PineGreenLight,
    outlineVariant = WarmBorder,
    error = CoralText,
    onError = WarmWhite,
    errorContainer = CoralBg,
    onErrorContainer = CoralText
)

val AramKarShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AramKarTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = AramKarLightColors,
            typography = Typography,
            shapes = AramKarShapes,
            content = content
        )
    }
}
