package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ==================================================
// 1. LIGHT THEME — OCEAN BLUE PALETTE
// ==================================================
val OceanBluePrimary = Color(0xFF147BFF)
val OceanBlueDark = Color(0xFF0866D8)
val OceanBlueLight = Color(0xFFE8F3FF)
val OceanBlueAccent = Color(0xFF1687FF)
val OceanBackground = Color(0xFFFFFFFF)
val OceanBackgroundSecondary = Color(0xFFF7FAFD)
val OceanCard = Color(0xFFFFFFFF)
val OceanTextPrimary = Color(0xFF101828)
val OceanTextSecondary = Color(0xFF667085)
val OceanBorder = Color(0xFFE4EAF1)
val OceanSuccess = Color(0xFF22A447)
val OceanWarning = Color(0xFFFFB020)
val OceanIconBlue = Color(0xFF1687FF)

val OceanBlueGradient = Brush.linearGradient(
    colors = listOf(OceanBluePrimary, OceanBlueDark)
)

// ==================================================
// 2. DARK THEME — MIDNIGHT DARK PALETTE
// ==================================================
val MidnightBackground = Color(0xFF0B1220)
val MidnightBackgroundSecondary = Color(0xFF111B2E)
val MidnightCard = Color(0xFF172235)
val MidnightCardElevated = Color(0xFF1C2A40)
val MidnightTextPrimary = Color(0xFFF8FAFC)
val MidnightTextSecondary = Color(0xFF94A3B8)
val MidnightBorder = Color(0xFF2A3A52)
val MidnightOrangePrimary = Color(0xFFFF9D1C)
val MidnightOrangeDark = Color(0xFFF57C00)
val MidnightBlueAccent = Color(0xFF4EA1FF)
val MidnightSuccess = Color(0xFF4CAF50)
val MidnightWarning = Color(0xFFFFB020)

val MidnightOrangeGradient = Brush.linearGradient(
    colors = listOf(MidnightOrangePrimary, MidnightOrangeDark)
)

// ==================================================
// 3. COMPATIBILITY ALIASES & SEMANTIC TOKENS
// ==================================================
val IndigoPrimary = OceanBluePrimary
val IndigoLight = OceanBlueAccent
val IndigoDark = OceanBlueDark
val IndigoGradientStart = OceanBluePrimary
val IndigoGradientEnd = OceanBlueDark

val AmberAccent = MidnightOrangePrimary
val AmberGlow = Color(0xFFFFB020)
val AmberGradientStart = MidnightOrangePrimary
val AmberGradientEnd = MidnightOrangeDark

val BentoBlueContainer = OceanBlueLight
val BentoBlueDark = OceanBlueDark
val BentoBluePrimary = OceanBluePrimary

val BentoGreenContainer = Color(0xFFE6F7ED)
val BentoGreenDark = Color(0xFF166534)
val BentoGreenPrimary = OceanSuccess

val BentoOrangeContainer = Color(0xFFFFF3E0)
val BentoOrangeDark = MidnightOrangeDark
val BentoOrangePrimary = MidnightOrangePrimary

val BentoAmberContainer = OceanBlueLight
val BentoAmberDark = OceanBlueDark
val BentoAmberPrimary = OceanBluePrimary

val BentoPurpleContainer = Color(0xFFF3E8FF)
val BentoPurpleDark = Color(0xFF581C87)
val BentoPurpleAccent = OceanBlueAccent

val BentoTealContainer = Color(0xFFE0F2FE)
val BentoTealDark = Color(0xFF0369A1)
val BentoTealPrimary = OceanBlueAccent

val BentoRoseContainer = Color(0xFFFFE4E6)
val BentoRoseDark = Color(0xFF9F1239)
val BentoRedContainer = BentoRoseContainer
val BentoRedDark = BentoRoseDark
val BentoSlateContainer = OceanBackgroundSecondary
val BentoSlateDark = OceanTextSecondary

val BentoBackgroundLight = OceanBackground
val BentoSurfaceWhite = OceanCard
val BentoBorderOutline = OceanBorder
val BentoTextDark = OceanTextPrimary

val SlateDarkBackground = MidnightBackground
val SlateDarkSurface = MidnightCard
val SlateDarkCard = MidnightCardElevated

val SlateLightBackground = OceanBackground
val SlateLightSurface = OceanCard
val SlateLightCard = OceanBackgroundSecondary

val SignalGreen = OceanSuccess
val SignalRed = Color(0xFFEF4444)
val SignalBlue = OceanBlueAccent



