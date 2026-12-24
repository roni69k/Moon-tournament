package com.moontournament.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moontournament.app.data.I18n
import com.moontournament.app.ui.*

class MainActivity : ComponentActivity() {
    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        setContent {
            MoonTheme {
                MoonTournamentRoot()
            }
        }
    }
}

@Composable
private fun MoonTournamentRoot(vm: MoonViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearMessage()
        }
    }

    Scaffold(
        containerColor = MoonColors.Black,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { pad ->
        Box(modifier = Modifier.fillMaxSize().padding(pad)) {
            if (state.currentUser == null) {
                AuthScreen(vm, state)
            } else {
                AmoledBackground {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Top Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(0.6f))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Image(
                                    painter = painterResource(R.drawable.moon_logo),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp))
                                )
                                Text("MOON TOURNAMENT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LangSwitcher(state.lang) { vm.setLang(it) }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(MoonColors.Gold.copy(0.16f))
                                        .border(1.dp, MoonColors.Gold.copy(0.45f), RoundedCornerShape(999.dp))
                                        .clickable { vm.setTab("wallet") }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("₹${(state.currentUser?.totalBalance ?: 0.0).toInt()}", color = MoonColors.Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }

                        // Content with smooth directional slide + fade transition
                        val tabOrder = listOf("home", "matches", "wallet", "profile", "admin")
                        Box(modifier = Modifier.weight(1f)) {
                            AnimatedContent(
                                targetState = state.activeTab,
                                transitionSpec = {
                                    val fromIdx = tabOrder.indexOf(initialState).coerceAtLeast(0)
                                    val toIdx = tabOrder.indexOf(targetState).coerceAtLeast(0)
                                    val dir = if (toIdx >= fromIdx) 1 else -1
                                    val enter = slideInHorizontally(
                                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                                        initialOffsetX = { w -> dir * (w / 5) }
                                    ) + fadeIn(tween(180))
                                    val exit = slideOutHorizontally(
                                        animationSpec = tween(180, easing = FastOutSlowInEasing),
                                        targetOffsetX = { w -> -dir * (w / 6) }
                                    ) + fadeOut(tween(130))
                                    enter togetherWith exit
                                },
                                label = "tabTransition"
                            ) { currentTab ->
                                when (currentTab) {
                                    "home" -> HomeScreen(vm, state)
                                    "matches" -> MyMatchesScreen(vm, state)
                                    "wallet" -> WalletScreen(vm, state)
                                    "profile" -> ProfileScreen(vm, state)
                                    "admin" -> if (state.currentUser?.role == "admin") AdminScreen(vm, state) else HomeScreen(vm, state)
                                    else -> HomeScreen(vm, state)
                                }
                            }
                        }

                        // Floating Bottom Glass Dock
                        val tabs = buildList {
                            add(Triple("home", I18n.t(state.lang, "home"), Icons.Rounded.Home))
                            add(Triple("matches", I18n.t(state.lang, "matches"), Icons.Rounded.Star))
                            add(Triple("wallet", I18n.t(state.lang, "wallet"), Icons.Rounded.AccountBalanceWallet))
                            add(Triple("profile", I18n.t(state.lang, "profile"), Icons.Rounded.Person))
                            if (state.currentUser?.role == "admin") {
                                add(Triple("admin", I18n.t(state.lang, "admin"), Icons.Rounded.Shield))
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFF0A0F1E).copy(0.92f))
                                .border(1.dp, Color.White.copy(0.14f), RoundedCornerShape(20.dp))
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            tabs.forEach { (key, label, icon) ->
                                val active = state.activeTab == key
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (active) Color.White.copy(0.12f) else Color.Transparent)
                                        .clickable { vm.setTab(key) }
                                        .padding(vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        icon,
                                        contentDescription = label,
                                        tint = if (active && key == "admin") MoonColors.Gold else if (active) MoonColors.Cyan else MoonColors.TextMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        label,
                                        color = if (active) Color.White else MoonColors.TextMuted,
                                        fontSize = 9.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

