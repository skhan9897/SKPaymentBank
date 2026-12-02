package com.bank.skpaymentbank.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val TricolorColorScheme = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = White,
    secondary = EmeraldGreen,
    onSecondary = White,
    tertiary = AshokaNavy,
    onTertiary = White,
    background = BackgroundLight,
    onBackground = TextDark,
    surface = White,
    onSurface = TextDark
)

@Composable
fun SKPaymentBankTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TricolorColorScheme,
        content = content
    )
}
