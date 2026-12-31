package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PyQuestColorScheme = darkColorScheme(
    primary = PyAmber,
    onPrimary = PyOnAccentDark,
    primaryContainer = PyCardMain,
    onPrimaryContainer = PyTextMain,
    secondary = PyLime,
    onSecondary = PyOnAccentDark,
    secondaryContainer = PyCardSoft,
    onSecondaryContainer = PyTextMain,
    tertiary = PyLavender,
    onTertiary = PyOnAccentDark,
    error = PyCoral,
    onError = PyOnAccentDark,
    background = PyBgMain,
    onBackground = PyTextMain,
    surface = PyBgSecondary,
    onSurface = PyTextMain,
    surfaceVariant = PyCardMain,
    onSurfaceVariant = PyTextMuted,
    outline = PyDivider,
)

val PyQuestShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun PyQuestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PyQuestColorScheme,
        typography = PyQuestTypography,
        shapes = PyQuestShapes,
        content = content,
    )
}
