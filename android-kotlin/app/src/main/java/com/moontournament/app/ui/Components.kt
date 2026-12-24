package com.moontournament.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AmoledBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Pure GPU radial glow orbs on AMOLED #000000 — ultra vivid & 60/120fps native!
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(MoonColors.Cyan.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.10f),
                    radius = size.width * 0.85f
                ),
                center = Offset(size.width * 0.12f, size.height * 0.10f),
                radius = size.width * 0.85f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF7C3AED).copy(alpha = 0.32f), Color.Transparent),
                    center = Offset(size.width * 0.90f, size.height * 0.24f),
                    radius = size.width * 0.90f
                ),
                center = Offset(size.width * 0.90f, size.height * 0.24f),
                radius = size.width * 0.90f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(MoonColors.Gold.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.76f, size.height * 0.82f),
                    radius = size.width * 0.80f
                ),
                center = Offset(size.width * 0.76f, size.height * 0.82f),
                radius = size.width * 0.80f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(MoonColors.Emerald.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.16f, size.height * 0.86f),
                    radius = size.width * 0.75f
                ),
                center = Offset(size.width * 0.16f, size.height * 0.86f),
                radius = size.width * 0.75f
            )
        }
        Box(modifier = Modifier.fillMaxSize(), content = content)
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = MoonColors.Cyan.copy(alpha = 0.38f),
    cornerRadius: Dp = 18.dp,
    padding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.34f),
            borderColor,
            MoonColors.Violet.copy(alpha = 0.26f)
        )
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = borderColor,
                spotColor = borderColor
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.10f),
                        Color(0xFF060A16).copy(alpha = 0.62f)
                    )
                )
            )
            .border(1.dp, rimBrush, shape)
            .padding(padding),
        content = content
    )
}

@Composable
fun GlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    gold: Boolean = false,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(12.dp)
    val glowColor = if (gold) MoonColors.Gold else MoonColors.Cyan
    val brush = if (gold) {
        Brush.linearGradient(listOf(Color(0xFFFFF1B8), Color(0xFFFFC107), Color(0xFFF59E0B)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF00F0FF), Color(0xFF38BDF8), Color(0xFF7C3AED)))
    }
    Box(
        modifier = modifier
            .height(44.dp)
            .shadow(
                elevation = if (enabled) 16.dp else 0.dp,
                shape = shape,
                ambientColor = glowColor,
                spotColor = glowColor
            )
            .clip(shape)
            .background(if (enabled) brush else Brush.linearGradient(listOf(Color(0xFF1F2937), Color(0xFF1F2937))))
            .border(
                1.dp,
                if (enabled) Color.White.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.08f),
                shape
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (gold && enabled) Color(0xFF1A1002) else Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
fun StatusPill(status: String) {
    val (bg, fg) = when (status.lowercase()) {
        "live" -> MoonColors.Rose.copy(0.28f) to Color(0xFFFFC2D4)
        "approved", "joined" -> MoonColors.Emerald.copy(0.24f) to Color(0xFF9FFFD8)
        "pending" -> MoonColors.Gold.copy(0.24f) to Color(0xFFFFEAA7)
        "rejected" -> MoonColors.Rose.copy(0.24f) to Color(0xFFFFC2D4)
        "upcoming" -> MoonColors.Cyan.copy(0.24f) to Color(0xFF9FF3FF)
        else -> Color.White.copy(0.14f) to Color(0xFFE2E8F0)
    }
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .shadow(6.dp, shape, ambientColor = fg, spotColor = fg)
            .clip(shape)
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.65f), shape)
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(status.uppercase(), color = fg, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun LangSwitcher(lang: String, onSelect: (String) -> Unit) {
    val items = listOf("en" to "EN", "hi" to "हिं", "bn" to "বাং")
    val outer = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .clip(outer)
            .background(Color.White.copy(0.08f))
            .border(1.dp, MoonColors.Cyan.copy(0.32f), outer)
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items.forEach { (code, label) ->
            val active = code == lang
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (active) MoonColors.Cyan.copy(0.30f) else Color.Transparent)
                    .clickable { onSelect(code) }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    label,
                    color = if (active) Color.White else MoonColors.TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun MoonTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        singleLine = true,
        visualTransformation = if (isPassword) {
            androidx.compose.ui.text.input.PasswordVisualTransformation()
        } else {
            androidx.compose.ui.text.input.VisualTransformation.None
        },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MoonColors.Cyan,
            unfocusedBorderColor = Color.White.copy(0.18f),
            focusedContainerColor = Color.Black.copy(0.55f),
            unfocusedContainerColor = Color.Black.copy(0.45f),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        )
    )
}
