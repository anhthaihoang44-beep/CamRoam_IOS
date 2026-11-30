package com.camroam.roamcam.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val RoamDarkColorScheme = darkColorScheme(
    primary = AppColors.Cyan,
    onPrimary = androidx.compose.ui.graphics.Color.Black,
    secondary = AppColors.Emerald,
    onSecondary = androidx.compose.ui.graphics.Color.Black,
    background = AppColors.Background,
    onBackground = AppColors.TextPrimary,
    surface = AppColors.Surface,
    onSurface = AppColors.TextPrimary,
    surfaceVariant = AppColors.SurfaceCard,
    onSurfaceVariant = AppColors.TextSecondary,
    error = AppColors.LiveRed
)

private val RoamTypography = Typography(
    headlineMedium = TextStyle(
        color = AppColors.TextPrimary,
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp
    ),
    titleLarge = TextStyle(
        color = AppColors.TextPrimary,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    ),
    titleMedium = TextStyle(
        color = AppColors.TextPrimary,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        color = AppColors.TextPrimary,
        fontSize = 15.sp
    ),
    bodyMedium = TextStyle(
        color = AppColors.TextSecondary,
        fontSize = 13.sp
    )
)

@Composable
fun RoamCamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RoamDarkColorScheme,
        typography = RoamTypography,
        content = content
    )
}
