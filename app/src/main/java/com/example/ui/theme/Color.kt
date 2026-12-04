package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Light Palette - Warm Ivory Paper & Deep Persian Indigo
val WarmIvory = Color(0xFFFAF7F2)
val SoftParchment = Color(0xFFF2ECE1)
val CardSurfaceWhite = Color(0xFFFFFFFF)
val DeepIndigo = Color(0xFF1D3E5D)
val DeepIndigoLight = Color(0xFFD7E5F5)
val SaffronGold = Color(0xFFD98A2B)
val SaffronGoldLight = Color(0xFFFCECD4)
val EmeraldSage = Color(0xFF1F8A70)
val EmeraldSageLight = Color(0xFFD4EFE7)
val TerracottaRed = Color(0xFFC94A4A)
val TerracottaRedLight = Color(0xFFFBE2E2)
val InkCharcoal = Color(0xFF1B2430)
val MutedSlate = Color(0xFF5D6A79)
val SoftOutline = Color(0xFFE2DAD0)

// Dark Palette - Midnight Study Desk
val MidnightInk = Color(0xFF101822)
val MidnightCard = Color(0xFF192432)
val MidnightElevated = Color(0xFF223142)
val SkyIndigo = Color(0xFF9AC5F4)
val SkyIndigoContainer = Color(0xFF224264)
val WarmAmberDark = Color(0xFFF2B45E)
val WarmAmberContainer = Color(0xFF533914)
val MintSageDark = Color(0xFF72D4BA)
val MintSageContainer = Color(0xFF13483A)
val SoftCoralDark = Color(0xFFF28B8B)
val SoftCoralContainer = Color(0xFF5A2222)
val CloudText = Color(0xFFEDF1F5)
val MutedCloud = Color(0xFF9FB0C2)
val DarkOutline = Color(0xFF314256)

// Distinct colors for New cards (0) and Compartments 1..5
fun compartmentAccentColor(compartment: Int): Color = when (compartment) {
    0 -> Color(0xFF6B4EFF) // کارت جدید (هنوز پاسخ داده نشده)
    1 -> Color(0xFFC94A4A) // خانه ۱ - مرور روزانه
    2 -> Color(0xFFD98A2B) // خانه ۲ - هر ۲ روز
    3 -> Color(0xFF287D9C) // خانه ۳ - هر ۴ روز
    4 -> Color(0xFF1D3E5D) // خانه ۴ - هر ۸ روز
    else -> Color(0xFF1F8A70) // خانه ۵ - تسلط کامل (هر ۱۶ روز)
}
