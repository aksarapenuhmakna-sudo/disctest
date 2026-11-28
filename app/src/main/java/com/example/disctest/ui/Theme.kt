package com.example.disctest.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Palet warna "cool": navy gelap, cyan, indigo, violet, emerald. */
object Palette {
    val BgTop = Color(0xFF0B1026)
    val BgBottom = Color(0xFF1A1F4D)
    val Cyan = Color(0xFF22D3EE)
    val Indigo = Color(0xFF818CF8)
    val Violet = Color(0xFFA78BFA)
    val Emerald = Color(0xFF34D399)
    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF9AA8C7)
    val Glass = Color(0x14FFFFFF)
    val GlassBorder = Color(0x26FFFFFF)
    val OnAccent = Color(0xFF06122B)

    val Background: Brush = Brush.verticalGradient(listOf(BgTop, BgBottom))

    fun dim(letter: Char): Color = when (letter) {
        'D' -> Indigo
        'I' -> Cyan
        'S' -> Emerald
        else -> Violet
    }
}

@Composable
fun DiscTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Palette.Cyan,
            onPrimary = Palette.OnAccent,
            secondary = Palette.Indigo,
            background = Palette.BgTop,
            surface = Palette.BgBottom,
            onBackground = Palette.TextPrimary,
            onSurface = Palette.TextPrimary,
        ),
        content = content,
    )
}

/** Kartu semi-transparan bergaya "glass". */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Palette.Glass)
            .border(BorderStroke(1.dp, Palette.GlassBorder), shape)
            .padding(18.dp),
        content = content,
    )
}

@Composable
fun GradientButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val brush: Brush =
        if (enabled) Brush.horizontalGradient(listOf(Palette.Cyan, Palette.Indigo))
        else SolidColor(Color(0x22FFFFFF))
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 16.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (enabled) Palette.OnAccent else Color(0x66FFFFFF),
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
        )
    }
}

@Composable
fun OutlineButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .border(BorderStroke(1.5.dp, Palette.Cyan.copy(alpha = 0.7f)), shape)
            .clickable(onClick = onClick)
            .padding(vertical = 15.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, color = Palette.Cyan, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Palette.TextPrimary,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        modifier = modifier.padding(top = 8.dp, bottom = 10.dp),
    )
}
