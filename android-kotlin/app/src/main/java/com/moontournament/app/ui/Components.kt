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

@Composable
fun AmoledBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MoonColors.Black)
            .background(
                Brush.radialGradient(
                    colors = listOf(MoonColors.Cyan.copy(alpha = 0.16f), Color.Transparent),
                    radius = 750f
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MoonColors.Violet.copy(alpha = 0.10f),
                            MoonColors.Gold.copy(alpha = 0.06f)
                        )
                    )
                ),
            content = content
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = MoonColors.GlassBorder,
    cornerRadius: Dp = 18.dp,
    padding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadius))
            .background(MoonColors.GlassCard)
            .border(1.dp, borderColor, RoundedCornerShape(cornerRadius))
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
    val brush = if (gold) {
        Brush.linearGradient(listOf(Color(0xFFFFEAA7), Color(0xFFF59E0B)))
    } else {
        Brush.linearGradient(listOf(MoonColors.Cyan, MoonColors.Indigo))
    }
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (enabled) brush else Brush.linearGradient(listOf(Color.DarkGray, Color.DarkGray)))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (gold) Color(0xFF160F02) else Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
fun StatusPill(status: String) {
    val (bg, fg) = when (status.lowercase()) {
        "live" -> MoonColors.Rose.copy(0.22f) to Color(0xFFFFC2D4)
        "approved", "joined" -> MoonColors.Emerald.copy(0.2f) to Color(0xFF9FFFD8)
        "pending" -> MoonColors.Gold.copy(0.2f) to Color(0xFFFFEAA7)
        "rejected" -> MoonColors.Rose.copy(0.2f) to Color(0xFFFFC2D4)
        "upcoming" -> MoonColors.Cyan.copy(0.2f) to Color(0xFF9FF3FF)
        else -> Color.White.copy(0.12f) to Color.LightGray
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.4f), RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(status.uppercase(), color = fg, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun LangSwitcher(lang: String, onSelect: (String) -> Unit) {
    val items = listOf("en" to "EN", "hi" to "हिं", "bn" to "বাং")
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(0.06f))
            .border(1.dp, MoonColors.GlassBorder, RoundedCornerShape(10.dp))
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items.forEach { (code, label) ->
            val active = code == lang
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (active) Color.White.copy(0.18f) else Color.Transparent)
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
            unfocusedBorderColor = MoonColors.GlassBorder,
            focusedContainerColor = MoonColors.GlassInput,
            unfocusedContainerColor = MoonColors.GlassInput,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        )
    )
}

