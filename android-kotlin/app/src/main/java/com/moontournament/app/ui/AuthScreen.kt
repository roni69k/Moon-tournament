package com.moontournament.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moontournament.app.R
import com.moontournament.app.data.I18n

@Composable
fun AuthScreen(vm: MoonViewModel, state: UiState) {
    var mode by remember { mutableStateOf("login") } // login, signup, admin
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var ffUid by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AmoledBackground {
        Box(modifier = Modifier.fillMaxSize().padding(18.dp)) {
            Box(modifier = Modifier.align(Alignment.TopEnd).padding(top = 12.dp)) {
                LangSwitcher(state.lang) { vm.setLang(it) }
            }

            GlassCard(
                modifier = Modifier.align(Alignment.Center).widthIn(max = 360.dp),
                borderColor = Color.White.copy(0.18f),
                cornerRadius = 24.dp,
                padding = 20.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(R.drawable.moon_logo),
                        contentDescription = "Moon Tournament",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(104.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.5.dp, MoonColors.Cyan.copy(0.45f), RoundedCornerShape(22.dp))
                    )
                }

                Spacer(Modifier.height(16.dp))

                // 3 clean tabs: Login / Sign Up / Admin Login
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(0.45f))
                        .border(1.dp, MoonColors.GlassBorder, RoundedCornerShape(12.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    listOf(
                        "login" to I18n.t(state.lang, "login"),
                        "signup" to I18n.t(state.lang, "signup"),
                        "admin" to I18n.t(state.lang, "adminLogin")
                    ).forEach { (key, label) ->
                        val active = mode == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    if (active && key == "admin") MoonColors.Gold.copy(0.24f)
                                    else if (active) Color.White.copy(0.16f)
                                    else Color.Transparent
                                )
                                .clickable { mode = key }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                color = if (active && key == "admin") MoonColors.Gold else if (active) Color.White else MoonColors.TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                if (mode == "signup") {
                    MoonTextField(name, { name = it }, "Full Name")
                    Spacer(Modifier.height(8.dp))
                }
                MoonTextField(username, { username = it }, if (mode == "admin") "Admin Username" else "Phone / Username")
                if (mode == "signup") {
                    Spacer(Modifier.height(8.dp))
                    MoonTextField(ffUid, { ffUid = it }, "Free Fire UID")
                }
                Spacer(Modifier.height(8.dp))
                MoonTextField(password, { password = it }, "Password", isPassword = true)

                Spacer(Modifier.height(14.dp))
                GlowButton(
                    text = when (mode) {
                        "signup" -> I18n.t(state.lang, "signup")
                        "admin" -> I18n.t(state.lang, "adminLogin")
                        else -> I18n.t(state.lang, "login")
                    },
                    gold = mode == "admin",
                    enabled = !state.isLoading && username.isNotBlank() && password.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        when (mode) {
                            "signup" -> vm.register(name, username, ffUid, password)
                            "admin" -> vm.login(username, password, requireAdmin = true)
                            else -> vm.login(username, password, requireAdmin = false)
                        }
                    }
                )
            }
        }
    }
}

