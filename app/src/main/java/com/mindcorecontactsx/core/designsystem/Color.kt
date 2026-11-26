package com.mindcorecontactsx.core.designsystem

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Premium Obsidian & Cyber Emerald Design System Palette
val EmeraldObsidian = Color(0xFF090D16)
val CyberSlate = Color(0xFF131B2E)
val CyberSlateVariant = Color(0xFF1E293B)

val NeonMint = Color(0xFF10B981) // Refined Vibrant Emerald Teal (High legibility)
val NeonMintContainer = Color(0xFF064E3B)
val OnNeonMintContainer = Color(0xFFD1FAE5)

val ElectricCyan = Color(0xFF06B6D4)
val ElectricCyanContainer = Color(0xFF164E63)
val OnElectricCyanContainer = Color(0xFFCFFAFE)

val GoldAccent = Color(0xFFF59E0B)
val CloudWhite = Color(0xFFF8FAFC)

// Dark Theme Palette
val DarkBackground = EmeraldObsidian
val DarkSurface = CyberSlate
val DarkSurfaceVariant = CyberSlateVariant
val DarkPrimary = NeonMint
val DarkPrimaryContainer = NeonMintContainer
val DarkOnPrimaryContainer = OnNeonMintContainer

val DarkSecondary = ElectricCyan
val DarkSecondaryContainer = ElectricCyanContainer
val DarkOnSecondaryContainer = OnElectricCyanContainer

val DarkTertiary = GoldAccent
val DarkTertiaryContainer = Color(0xFF451A03)
val DarkOnTertiaryContainer = Color(0xFFFEF3C7)

val DarkOnBackground = CloudWhite
val DarkOnSurface = CloudWhite
val DarkOnSurfaceVariant = Color(0xFF94A3B8)

// Light Theme Palette (Clean Slate & Deep Emerald)
val LightBackground = Color(0xFFF8FAFC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1F5F9)
val LightPrimary = Color(0xFF059669)
val LightPrimaryContainer = Color(0xFFECFDF5)
val LightOnPrimaryContainer = Color(0xFF065F46)

val LightSecondary = Color(0xFF0284C7)
val LightSecondaryContainer = Color(0xFFF0F9FF)
val LightOnSecondaryContainer = Color(0xFF075985)

val LightOnBackground = Color(0xFF0F172A)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)

val ErrorRed = Color(0xFFEF4444)
val SuccessGreen = NeonMint

// Elegant Cyber Emerald Brushes
val CyberMintGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF10B981), Color(0xFF06B6D4))
)

val CyberCyanGradient = CyberMintGradient

val EmeraldGlowGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF059669), Color(0xFF10B981))
)

val SafeguardGreenGradient = EmeraldGlowGradient

val GlassBorderMint = Brush.linearGradient(
    colors = listOf(Color(0x6610B981), Color(0x2206B6D4))
)

val GlassBorderBrush = GlassBorderMint

val RadarGlowBrush = Brush.radialGradient(
    colors = listOf(Color(0x4410B981), Color(0x1110B981), Color.Transparent)
)

