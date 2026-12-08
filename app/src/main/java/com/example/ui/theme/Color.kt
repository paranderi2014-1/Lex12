package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// NAVY EXECUTIVE — Corporate Law Firm Paraguay
// Paleta obligatoria: Azul Marino (#0B1F3A), Azul Premium (#4D8EFF), Blanco (#FFFFFF) + grises neutros

val NavyExecutivePrimary = Color(0xFF0B1F3A)      // Azul Marino institucional obligatorio
val NavyExecutiveDarkSurface = Color(0xFF0F2747)  // Superficie elevada en modo oscuro
val NavyExecutiveDeepBg = Color(0xFF07162A)       // Fondo oscuro profundo derivado de #0B1F3A
val NavyExecutiveContainer = Color(0xFF153258)    // Contenedor azul marino estructurado

val PremiumBlueAccent = Color(0xFF4D8EFF)         // Azul Premium obligatorio
val PremiumBlueMuted = Color(0xFF2E6CE0)          // Azul Premium para estados presionados/texto en claro
val PremiumBlueTint = Color(0xFFEAF2FF)           // Tinte suave azul premium para modo claro

val PureWhite = Color(0xFFFFFFFF)                 // Blanco puro obligatorio

// Grises neutros corporativos (sin desplazar identidad #0B1F3A / #4D8EFF / #FFFFFF)
val NeutralGray50 = Color(0xFFF8FAFC)
val NeutralGray100 = Color(0xFFF1F5F9)
val NeutralGray200 = Color(0xFFE2E8F0)
val NeutralGray300 = Color(0xFFCBD5E1)
val NeutralGray400 = Color(0xFF94A3B8)
val NeutralGray500 = Color(0xFF64748B)
val NeutralGray600 = Color(0xFF475569)
val NeutralGray700 = Color(0xFF334155)
val NeutralGray800 = Color(0xFF1E293B)

// Indicadores de estado sobrios
val ExecutiveSuccess = Color(0xFF15803D)
val ExecutiveSuccessDark = Color(0xFF34D399)
val ExecutiveWarning = Color(0xFFB45309)
val ExecutiveWarningDark = Color(0xFFFBBF24)
val ExecutiveError = Color(0xFFB91C1C)
val ExecutiveErrorDark = Color(0xFFF87171)

// Alias de compatibilidad mapeados estrictamente a NAVY EXECUTIVE
val NavyDeepBackground = NavyExecutiveDeepBg
val NavyDarkSurface = NavyExecutiveDarkSurface
val NavySurfaceContainer = NavyExecutiveContainer
val NavyPrimary = NavyExecutivePrimary
val NavyCard = NavyExecutiveDarkSurface

val ChromeSilverBright = PureWhite
val ChromeSilverSatin = NeutralGray300
val ChromeSilverMuted = NeutralGray400
val ChromeBorder = NeutralGray600
val ChromeBorderBright = NeutralGray500
val ChromeSurfaceGlow = NavyExecutiveContainer

val ChromeBlueAccent = PremiumBlueAccent
val ChromeSuccess = ExecutiveSuccessDark
val ChromeWarning = ExecutiveWarningDark
val ChromeError = ExecutiveErrorDark
