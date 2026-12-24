package com.moontournament.app.ui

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Exact clean, classy v1.0.1 dark liquid glass palette (subtle ambient depth, crisp hairlines)
@Composable
fun AmoledBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF03040A))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF00E5FF).copy(alpha = 0.14f), Color.Transparent),
                    radius = 900f
                )
            )
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF7C3AED).copy(alpha = 0.08f),
                        Color(0xFFFFD166).copy(alpha = 0.05f)
                    )
                )
            ),
        content = content
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = Color.White.copy(alpha = 0.11f),
    cornerRadius: Dp = 18.dp,
    padding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = 0.045f))
            .border(1.dp, borderColor, shape)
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
    val brush = if (gold) {
        Brush.linearGradient(listOf(Color(0xFFFFEAA7), Color(0xFFFFBE3C)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFF6366F1)))
    }
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(shape)
            .background(if (enabled) brush else Brush.linearGradient(listOf(Color(0xFF1F2937), Color(0xFF1F2937))))
            .border(1.dp, Color.White.copy(alpha = if (enabled) 0.28f else 0.08f), shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (gold && enabled) Color(0xFF160F02) else Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
    }
}

@Composable
fun StatusPill(status: String) {
    val (bg, fg) = when (status.lowercase()) {
        "live" -> MoonColors.Rose.copy(0.20f) to Color(0xFFFFC2D4)
        "approved", "joined" -> MoonColors.Emerald.copy(0.18f) to Color(0xFF9FFFD8)
        "pending" -> MoonColors.Gold.copy(0.16f) to Color(0xFFFFEAA7)
        "rejected" -> MoonColors.Rose.copy(0.18f) to Color(0xFFFFC2D4)
        "upcoming" -> MoonColors.Cyan.copy(0.15f) to Color(0xFF9FF3FF)
        else -> Color.White.copy(0.08f) to Color(0xFFE2E8F0)
    }
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.42f), shape)
            .padding(horizontal = 8.dp, vertical = 3.dp)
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
            .background(Color.White.copy(0.04f))
            .border(1.dp, Color.White.copy(0.11f), outer)
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items.forEach { (code, label) ->
            val active = code == lang
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (active) Color.White.copy(0.16f) else Color.Transparent)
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
            focusedBorderColor = MoonColors.Cyan.copy(0.65f),
            unfocusedBorderColor = Color.White.copy(0.11f),
            focusedContainerColor = Color.Black.copy(0.45f),
            unfocusedContainerColor = Color.Black.copy(0.38f),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        )
    )
}
