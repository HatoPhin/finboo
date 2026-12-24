package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val FinbooLightBackground = Color(0xFFF2F4F3)
val FinbooLightSurface = Color(0xFFFFFFFF)
val FinbooLightSurfaceVariant = Color(0xFFF7F8F7)
val FinbooLightBorder = Color(0xFFE6E9E6)
val FinbooLightPrimary = Color(0xFF16803C)
val FinbooLightPrimaryContainer = Color(0xFFEAFAF0)
val FinbooLightOnPrimary = Color(0xFFFFFFFF)
val FinbooLightOnPrimaryContainer = Color(0xFF0F5C2C)
val FinbooLightOnBackground = Color(0xFF121814)
val FinbooLightOnSurfaceVariant = Color(0xFF5F6B63)

val FinbooDarkBackground = Color(0xFF0A0F0C)
val FinbooDarkSurface = Color(0xFF141A16)
val FinbooDarkSurfaceVariant = Color(0xFF191F1B)
val FinbooDarkBorder = Color(0xFF252C27)
val FinbooDarkPrimary = Color(0xFF34D366)
val FinbooDarkPrimaryContainer = Color(0xFF122318)
val FinbooDarkOnPrimary = Color(0xFF00391A)
val FinbooDarkOnPrimaryContainer = Color(0xFF7EE8A3)
val FinbooDarkOnBackground = Color(0xFFEEF2EF)
val FinbooDarkOnSurfaceVariant = Color(0xFF96A29B)

val FinbooIconBackdrop = Color(0xFFFEF9F1)

val FigtreeFontFamily = FontFamily(
    Font(R.font.figtree, FontWeight.Normal),
    Font(R.font.figtree, FontWeight.Medium),
    Font(R.font.figtree, FontWeight.SemiBold),
    Font(R.font.figtree, FontWeight.Bold)
)

val FinbooTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.64).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.2).sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FigtreeFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    )
)

private val FinbooLightColorScheme = lightColorScheme(
    primary = FinbooLightPrimary,
    onPrimary = FinbooLightOnPrimary,
    primaryContainer = FinbooLightPrimaryContainer,
    onPrimaryContainer = FinbooLightOnPrimaryContainer,
    background = FinbooLightBackground,
    onBackground = FinbooLightOnBackground,
    surface = FinbooLightSurface,
    onSurface = FinbooLightOnBackground,
    surfaceVariant = FinbooLightSurfaceVariant,
    onSurfaceVariant = FinbooLightOnSurfaceVariant,
    outline = FinbooLightBorder,
    outlineVariant = FinbooLightBorder
)

private val FinbooDarkColorScheme = darkColorScheme(
    primary = FinbooDarkPrimary,
    onPrimary = FinbooDarkOnPrimary,
    primaryContainer = FinbooDarkPrimaryContainer,
    onPrimaryContainer = FinbooDarkOnPrimaryContainer,
    background = FinbooDarkBackground,
    onBackground = FinbooDarkOnBackground,
    surface = FinbooDarkSurface,
    onSurface = FinbooDarkOnBackground,
    surfaceVariant = FinbooDarkSurfaceVariant,
    onSurfaceVariant = FinbooDarkOnSurfaceVariant,
    outline = FinbooDarkBorder,
    outlineVariant = FinbooDarkBorder
)

@Composable
fun FinbooTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) FinbooDarkColorScheme else FinbooLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FinbooTypography,
        content = content
    )
}
