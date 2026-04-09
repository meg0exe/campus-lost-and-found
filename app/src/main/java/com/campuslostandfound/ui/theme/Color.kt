package com.campuslostandfound.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush


// Brand palette — deep blue primary
val Blue700 = Color(0xFF1565C0)
val Blue500 = Color(0xFF2196F3)
val Blue100 = Color(0xFFBBDEFB)

val Red500  = Color(0xFFE53E3E)
val Red100  = Color(0xFFFED7D7)

val Green500 = Color(0xFF38A169)
val Green100 = Color(0xFFC6F6D5)

val Grey700 = Color(0xFF4A5568)
val Grey400 = Color(0xFFA0AEC0)
val Grey100 = Color(0xFFF7FAFC)
val Grey50  = Color(0xFFF8FAFC)

val White   = Color(0xFFFFFFFF)
val Black   = Color(0xFF1A202C)

// Gradients

val GuardedGradient = Brush.linearGradient(colors = listOf(Color(0xFFFF6B6B), Color(0xFFFF8E8E))) // Placeholder if needed

val LostGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFFF6B6B), Color(0xFFFF8E8E))
)

val FoundGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF4ECDC4), Color(0xFF6EE7DF))
)

val PrimaryGradient = Brush.linearGradient(
    colors = listOf(Blue700, Blue500)
)

