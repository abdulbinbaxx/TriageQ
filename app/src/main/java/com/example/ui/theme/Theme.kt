package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    secondary = SecondaryGreen,
    tertiary = WarningAmber,
    error = AlertCoral,
    background = BaseBackground,
    surface = BaseBackground,
    onPrimary = NeumorphShadowLight,
    onSecondary = NeumorphShadowLight,
    onBackground = TextDarkSlate,
    onSurface = TextDarkSlate
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
