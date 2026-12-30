package com.runcompanion.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object RC {
    val Bg = Color(0xFF262A30)
    val Card = Color(0xFF343A42)
    val Field = Color(0xFF22262B)
    val FieldBorder = Color(0xFF454C55)
    val Accent = Color(0xFF5FB0A5)
    val OnAccent = Color(0xFF15302C)
    val Text = Color(0xFFF2F4F5)
    val Muted = Color(0xFFAEB5BC)
    val Warn = Color(0xFFE8B45A)

    private const val NUMS = "tnum"
    val Title = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Text)
    val Section = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = Text)
    val Label = TextStyle(fontSize = 15.sp, color = Muted)
    val Body = TextStyle(fontSize = 16.sp, color = Text)
    val Big = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.SemiBold, color = Text, fontFeatureSettings = NUMS)
    val Medium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Medium, color = Text, fontFeatureSettings = NUMS)
    val Huge = TextStyle(fontSize = 64.sp, fontWeight = FontWeight.Bold, color = OnAccent, fontFeatureSettings = NUMS)
}

@Composable
fun RunCompanionTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = RC.Accent, background = RC.Bg, surface = RC.Card,
            onBackground = RC.Text, onSurface = RC.Text,
        ),
        content = content,
    )
}
