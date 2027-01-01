package com.headshotpro.gaming.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// HEADSHOT PRO Esports Color System
val ObsidianBlack = Color(0xFF07070A)
val CharcoalSurface = Color(0xFF121218)
val SmokedCard = Color(0xFF191922)
val CardBorder = Color(0xFF2A2A36)
val ProCard = Color(0xFF22141A)
val UltimateCard = Color(0xFF241E10)
val ProBadgeText = Color(0xFFFF8A90)
val CrimsonAccent = Color(0xFFE50914)
val CrimsonGlow = Color(0xFFFF2A36)
val VipGold = Color(0xFFD4AF37)
val VipGoldBright = Color(0xFFFFD700)
val TextPrimary = Color(0xFFF5F5F7)
val TextMuted = Color(0xFF9E9EB0)
val SuccessGreen = Color(0xFF22C55E)

private val HeadshotColorScheme = darkColorScheme(
    primary = CrimsonAccent,
    onPrimary = Color.White,
    secondary = VipGold,
    onSecondary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = SmokedCard,
    onSurfaceVariant = TextMuted,
    outline = CardBorder
)

@Composable
fun HeadshotProTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HeadshotColorScheme,
        content = content
    )
}
