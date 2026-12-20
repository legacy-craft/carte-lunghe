package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val OsteriaColorScheme = darkColorScheme(
    primary = BrassGold,
    onPrimary = SepiaInk,
    primaryContainer = WalnutWarm,
    onPrimaryContainer = IvoryStock,
    secondary = BolognaCrimson,
    onSecondary = IvoryStock,
    secondaryContainer = WineVelvet,
    onSecondaryContainer = IvoryStock,
    tertiary = OliveBaton,
    onTertiary = IvoryStock,
    background = WalnutDark,
    onBackground = IvoryStock,
    surface = WalnutDeep,
    onSurface = IvoryStock,
    surfaceVariant = WalnutMid,
    onSurfaceVariant = IvoryAged,
    outline = BrassDark,
    outlineVariant = SlateLabelBorder,
    error = StatusErrRed,
    onError = IvoryStock
)

@Composable
fun CarteLungheTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OsteriaColorScheme,
        typography = OsteriaTypography,
        content = content
    )
}
