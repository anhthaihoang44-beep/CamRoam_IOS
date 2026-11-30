package com.camroam.roamcam.core.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object AppColors {
    // Backgrounds
    val Background = Color(0xFF080D1A)
    val Surface = Color(0xFF10192B)
    val SurfaceCard = Color(0xFF162238)
    val SurfaceLight = Color(0xFF1E2E4A)

    // Accents
    val Cyan = Color(0xFF00E5FF)
    val Emerald = Color(0xFF00F5D4)
    val NeonBlue = Color(0xFF2979FF)

    // Status & Badges
    val LiveRed = Color(0xFFFF1744)
    val LiveRedGlow = Color(0x66FF1744)
    val HotOrange = Color(0xFFFF6D00)
    val PurpleGlow = Color(0xFF7C4DFF)

    // Text
    val TextPrimary = Color(0xFFF0F6FC)
    val TextSecondary = Color(0xFF8B949E)
    val TextMuted = Color(0xFF586069)

    // Borders & Dividers
    val BorderSubtle = Color(0x1FFFFFFF)
    val BorderGlow = Color(0x4D00E5FF)

    // Gradients
    val HeroGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF0D1B2A), Color(0xFF1B263B))
    )

    val CyanGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF00E5FF), Color(0xFF00B0FF))
    )

    val HotBadgeGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFFFF3D00), Color(0xFFFF9100))
    )
}
