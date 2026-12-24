package com.moontournament.app.ui

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moontournament.app.R
import com.moontournament.app.data.I18n
import com.moontournament.app.data.Tournament
import java.util.Locale

private fun mapBannerRes(map: String): Int = when (map.lowercase(Locale.US)) {
    "purgatory" -> R.drawable.banner_purgatory
    "kalahari" -> R.drawable.banner_kalahari
    "alpine" -> R.drawable.banner_alpine
    "nexterra" -> R.drawable.banner_nexterra
    else -> R.drawable.banner_bermuda
}

private fun mapAccentColor(map: String): Color = when (map.lowercase(Locale.US)) {
    "purgatory" -> Color(0xFFA78BFA)
    "kalahari" -> Color(0xFFFFC845)
    "alpine" -> Color(0xFF38BDF8)
    "nexterra" -> Color(0xFF00F5A0)
    else -> Color(0xFF00E5FF)
}

@Composable
fun HomeScreen(vm: MoonViewModel, state: UiState) {
    var modeFilter by remember { mutableStateOf("All") }
    var statusFilter by remember { mutableStateOf("All") }
    var showDepositQuick by remember { mutableStateOf(false) }
    var detailsTourney by remember { mutableStateOf<Tournament?>(null) }

    val user = state.currentUser ?: return
    val all = state.db.tournaments
    val liveCount = all.count { it.status == "live" }
    val upcomingCount = all.count { it.status == "upcoming" }
    val totalPrize = all.sumOf { it.prizePool.toInt() }

    val list = all.filter { t ->
        val mOk = modeFilter == "All" || t.mode.equals(modeFilter, ignoreCase = true)
        val sOk = statusFilter == "All" || t.status.equals(statusFilter, ignoreCase = true)
        mOk && sOk
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Compact Announcement Pill with Cyan Dot (exact v1.0.1 style)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(0.04f))
                    .border(1.dp, Color.White.copy(0.11f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(MoonColors.Cyan)
                )
                Text(
                    state.db.settings.announcement,
                    color = Color(0xFFCBD5E1),
                    fontSize = 11.5.sp,
                    maxLines = 2
                )
            }
        }

        // 2. Hero Glass Banner (matches browser v1.0.1 pixel-for-pixel!)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF16203E).copy(alpha = 0.78f),
                                Color(0xFF0C101E).copy(alpha = 0.74f)
                            )
                        )
                    )
                    .border(1.dp, Color.White.copy(0.15f), RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(MoonColors.Gold.copy(0.14f))
                        .border(1.dp, MoonColors.Gold.copy(0.36f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        "FREE FIRE ESPORTS",
                        color = Color(0xFFFDE68A),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    "Compete Under the Moon. Win Big Daily.",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 25.sp
                )
                Spacer(Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    GlowButton(
                        text = "Add Money",
                        gold = true,
                        modifier = Modifier.width(118.dp).height(38.dp),
                        onClick = { showDepositQuick = true }
                    )
                    Box(
                        modifier = Modifier
                            .width(112.dp)
                            .height(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Color.White.copy(0.06f))
                            .border(1.dp, Color.White.copy(0.18f), RoundedCornerShape(11.dp))
                            .clickable { vm.setTab("matches") },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("My Matches", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    HeroStatBox("$liveCount", "Live", Modifier.weight(1f))
                    HeroStatBox("$upcomingCount", "Upcoming", Modifier.weight(1f))
                    HeroStatBox("₹${totalPrize}", "Prize Pool", Modifier.weight(1f))
                }
            }
        }

        // 3. Mode + Status Filters (matches browser!)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All", "Solo", "Duo", "Squad").forEach { m ->
                        FilterChipPill(m, modeFilter == m) { modeFilter = m }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All", "Live", "Upcoming", "Completed").forEach { s ->
                        FilterChipPill(s, statusFilter == s) { statusFilter = s }
                    }
                }
            }
        }

        // 4. Tournament Cards with Colored Map Header Banners
        if (list.isEmpty()) {
            item {
                GlassCard { Text("No tournaments match your filter.", color = MoonColors.TextMuted, fontSize = 12.sp) }
            }
        } else {
            items(list, key = { it.id }) { t ->
                TournamentCard(
                    t = t,
                    userId = user.id,
                    lang = state.lang,
                    showRoom = false,
                    onJoin = { vm.joinTournament(t.id) },
                    onDetails = { detailsTourney = t }
                )
            }
        }
    }

    if (showDepositQuick) {
        DepositDialog(state, onDismiss = { showDepositQuick = false }) { method, amt, ref ->
            vm.requestDeposit(method, amt, ref)
            showDepositQuick = false
        }
    }

    detailsTourney?.let { t ->
        AlertDialog(
            onDismissRequest = { detailsTourney = null },
            containerColor = MoonColors.GlassStrong,
            title = { Text(t.title, color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(t.status)
                        StatusPill(t.map)
                        StatusPill(t.mode)
                    }
                    Text("Prize Pool: ₹${t.prizePool.toInt()}  •  Per Kill: ₹${t.perKill.toInt()}", color = MoonColors.Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Entry: ${if (t.entryFee <= 0) "FREE" else "₹${t.entryFee.toInt()}"}  •  Slots: ${t.joinedUsers.size}/${t.maxSlots}", color = Color.White, fontSize = 12.sp)
                    Text("Schedule: ${t.startTime.take(16).replace("T", " ")}", color = MoonColors.TextMuted, fontSize = 11.5.sp)
                    Text(t.rules.ifBlank { "Standard fair-play Free Fire custom room rules apply." }, color = MoonColors.TextSoft, fontSize = 11.5.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { detailsTourney = null }) { Text("Close", color = MoonColors.Cyan) }
            }
        )
    }
}

@Composable
private fun HeroStatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(0.45f))
            .border(1.dp, Color.White.copy(0.09f), RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(label, color = MoonColors.TextMuted, fontSize = 10.sp)
    }
}

@Composable
private fun FilterChipPill(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (active) Color.White.copy(0.16f) else Color.White.copy(0.04f))
            .border(1.dp, if (active) Color.White.copy(0.28f) else Color.White.copy(0.10f), RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 6.dp)
    ) {
        Text(label, color = if (active) Color.White else MoonColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun MyMatchesScreen(vm: MoonViewModel, state: UiState) {
    val user = state.currentUser ?: return
    val joined = state.db.tournaments.filter { it.joinedUsers.contains(user.id) }
    var detailsTourney by remember { mutableStateOf<Tournament?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (joined.isEmpty()) {
            item {
                GlassCard {
                    Text("No joined matches yet.", color = MoonColors.TextMuted, fontSize = 13.sp)
                }
            }
        } else {
            items(joined, key = { it.id }) { t ->
                TournamentCard(
                    t = t,
                    userId = user.id,
                    lang = state.lang,
                    showRoom = true,
                    onJoin = {},
                    onDetails = { detailsTourney = t }
                )
            }
        }
    }

    detailsTourney?.let { t ->
        AlertDialog(
            onDismissRequest = { detailsTourney = null },
            containerColor = MoonColors.GlassStrong,
            title = { Text(t.title, color = Color.White, fontWeight = FontWeight.Bold) },
            text = { Text(t.rules.ifBlank { "Standard fair-play Free Fire rules apply." }, color = MoonColors.TextSoft, fontSize = 12.sp) },
            confirmButton = { TextButton(onClick = { detailsTourney = null }) { Text("Close", color = MoonColors.Cyan) } }
        )
    }
}

@Composable
private fun TournamentCard(
    t: Tournament,
    userId: String,
    lang: String,
    showRoom: Boolean,
    onJoin: () -> Unit,
    onDetails: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val isJoined = t.joinedUsers.contains(userId)
    val isFull = t.joinedUsers.size >= t.maxSlots
    val left = (t.maxSlots - t.joinedUsers.size).coerceAtLeast(0)
    val progress = (t.joinedUsers.size.toFloat() / t.maxSlots.coerceAtLeast(1)).coerceIn(0f, 1f)

    val accent = mapAccentColor(t.map)
    val shape = RoundedCornerShape(20.dp)
    val rimBrush = Brush.linearGradient(
        listOf(Color.White.copy(0.28f), accent.copy(0.45f), Color.White.copy(0.10f))
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(14.dp, shape, ambientColor = accent.copy(0.42f), spotColor = accent.copy(0.42f))
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color.White.copy(0.07f), Color(0xFF080C18).copy(0.68f))
                )
            )
            .border(1.dp, rimBrush, shape)
    ) {
        // Full-bleed HD Esports Map Banner with crisp glass overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
        ) {
            Image(
                painter = painterResource(mapBannerRes(t.map)),
                contentDescription = t.map,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Soft dark gradient scrim so text pops clearly
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color(0xFF050814).copy(alpha = 0.45f),
                                Color(0xFF050814).copy(alpha = 0.90f)
                            )
                        )
                    )
            )
            // Top Row: Badges + Entry Fee Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    StatusPill(t.status)
                    StatusPill(t.mode)
                    if (isJoined) StatusPill("joined")
                }
                Box(
                    modifier = Modifier
                        .shadow(8.dp, RoundedCornerShape(999.dp), ambientColor = MoonColors.Gold, spotColor = MoonColors.Gold)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.Black.copy(0.55f))
                        .border(1.dp, MoonColors.Gold.copy(0.65f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        if (t.entryFee <= 0.0) I18n.t(lang, "free") else "₹${t.entryFee.toInt()}",
                        color = Color(0xFFFFEAA7),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    )
                }
            }
            // Bottom Row: Title + Map/Time
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 13.dp, vertical = 10.dp)
            ) {
                Text(t.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("${t.map} • ${t.startTime.take(16).replace("T", " ")}", color = Color.White.copy(0.76f), fontSize = 11.sp)
            }
        }

        // Hairline glowing accent divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(Color.Transparent, accent.copy(0.65f), Color.Transparent)))
        )

        // Card Body
        Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color.Black.copy(0.42f))
                    .border(1.dp, Color.White.copy(0.08f), RoundedCornerShape(11.dp))
                    .padding(vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatMini("PRIZE POOL", "₹${t.prizePool.toInt()}", Color(0xFFFDE68A))
                StatMini("PER KILL", "₹${t.perKill.toInt()}", Color.White)
                StatMini("ENTRY", if (t.entryFee <= 0.0) "FREE" else "₹${t.entryFee.toInt()}", Color.White)
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(0.10f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.coerceAtLeast(0.02f))
                            .clip(RoundedCornerShape(999.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFF818CF8))))
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${t.joinedUsers.size}/${t.maxSlots} Slots", color = MoonColors.TextMuted, fontSize = 10.sp)
                    Text("$left left", color = MoonColors.TextMuted, fontSize = 10.sp)
                }
            }

            if (showRoom && isJoined) {
                GlassCard(borderColor = MoonColors.Emerald.copy(0.38f), padding = 10.dp) {
                    if (t.roomId.isNotBlank()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${I18n.t(lang, "roomId")}: ${t.roomId}", color = MoonColors.Emerald, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("COPY", color = MoonColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable {
                                clipboard.setText(AnnotatedString(t.roomId))
                            })
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${I18n.t(lang, "password")}: ${t.roomPass}", color = MoonColors.Emerald, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("COPY", color = MoonColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable {
                                clipboard.setText(AnnotatedString(t.roomPass))
                            })
                        }
                    } else {
                        Text("Room ID & Password coming soon.", color = MoonColors.TextMuted, fontSize = 11.sp)
                    }
                }
            }

            // 2-Button Footer: Join Now + Details (exact browser v1.0.1!)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                GlowButton(
                    text = when {
                        isJoined -> "✓ ${I18n.t(lang, "joined")}"
                        t.status == "completed" -> "Completed"
                        isFull -> I18n.t(lang, "full")
                        else -> I18n.t(lang, "joinNow")
                    },
                    enabled = !isJoined && !isFull && t.status != "completed",
                    modifier = Modifier.weight(1f).height(38.dp),
                    onClick = onJoin
                )
                Box(
                    modifier = Modifier
                        .height(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(0.06f))
                        .border(1.dp, Color.White.copy(0.16f), RoundedCornerShape(10.dp))
                        .clickable(onClick = onDetails)
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Details", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun StatMini(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label.uppercase(), color = MoonColors.TextMuted, fontSize = 9.sp)
        Text(value, color = valueColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun WalletScreen(vm: MoonViewModel, state: UiState) {
    val user = state.currentUser ?: return
    val txs = state.db.transactions.filter { it.userId == user.id }
    var showDeposit by remember { mutableStateOf(false) }
    var showWithdraw by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(borderColor = MoonColors.Cyan.copy(0.4f)) {
                Text(I18n.t(state.lang, "totalBalance"), color = MoonColors.TextSoft, fontSize = 12.sp)
                Text(
                    "₹${String.format(Locale.US, "%.2f", user.totalBalance)}",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlowButton("+ ${I18n.t(state.lang, "deposit")}", { showDeposit = true }, Modifier.weight(1f))
                    GlowButton(I18n.t(state.lang, "withdraw"), { showWithdraw = true }, Modifier.weight(1f), gold = true)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCard(Modifier.weight(1f)) {
                    Text(I18n.t(state.lang, "depositBalance"), color = MoonColors.TextMuted, fontSize = 11.sp)
                    Text("₹${String.format(Locale.US, "%.2f", user.depositBalance)}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                GlassCard(Modifier.weight(1f), borderColor = MoonColors.Emerald.copy(0.38f)) {
                    Text(I18n.t(state.lang, "winningBalance"), color = MoonColors.TextMuted, fontSize = 11.sp)
                    Text("₹${String.format(Locale.US, "%.2f", user.winningBalance)}", color = MoonColors.Emerald, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
        }
        item {
            Text(I18n.t(state.lang, "txHistory"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        items(txs, key = { it.id }) { tx ->
            val plus = tx.type == "deposit" || tx.type == "prize"
            GlassCard(padding = 12.dp) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${tx.type.replaceFirstChar { it.uppercase() }} (${tx.method.uppercase()})", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(tx.note.ifBlank { tx.ref }, color = MoonColors.TextMuted, fontSize = 11.sp)
                        if (tx.redeemCode.isNotBlank()) {
                            Text("Code: ${tx.redeemCode}", color = MoonColors.Emerald, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "${if (plus) "+" else "-"}₹${String.format(Locale.US, "%.2f", tx.amount)}",
                            color = if (plus) MoonColors.Emerald else MoonColors.Rose,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        if (tx.fee > 0.0) {
                            Text("Fee: ₹${String.format(Locale.US, "%.2f", tx.fee)}", color = MoonColors.TextMuted, fontSize = 10.sp)
                        }
                        Spacer(Modifier.height(3.dp))
                        StatusPill(tx.status)
                    }
                }
            }
        }
    }

    if (showDeposit) {
        DepositDialog(state, onDismiss = { showDeposit = false }) { method, amt, ref ->
            vm.requestDeposit(method, amt, ref)
            showDeposit = false
        }
    }
    if (showWithdraw) {
        WithdrawDialog(state, onDismiss = { showWithdraw = false }) { method, amt, details ->
            vm.requestWithdraw(method, amt, details)
            showWithdraw = false
        }
    }
}

@Composable
fun UpiQrPreview(base64: String, modifier: Modifier = Modifier) {
    val bmp = remember(base64) {
        if (base64.isBlank()) null
        else try {
            val clean = base64.substringAfter("base64,", base64)
            val bytes = Base64.decode(clean, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) { null }
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "UPI QR",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(180.dp)
            )
        } else {
            Image(
                painter = painterResource(R.drawable.upi_qr_default),
                contentDescription = "UPI QR",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(180.dp)
            )
        }
    }
}

@Composable
private fun DepositDialog(state: UiState, onDismiss: () -> Unit, onSubmit: (String, Double, String) -> Unit) {
    val clipboard = LocalClipboardManager.current
    var method by remember { mutableStateOf("upi") }
    var amount by remember { mutableStateOf("") }
    var ref by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MoonColors.GlassStrong,
        title = { Text("Deposit Funds", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("upi" to "UPI", "usdt" to "USDT TRC20").forEach { (k, label) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (method == k) MoonColors.Cyan.copy(0.24f) else Color.White.copy(0.06f))
                                .clickable { method = k }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) { Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    }
                }
                if (method == "upi") {
                    UpiQrPreview(state.db.settings.upiQrBase64)
                }
                val payTarget = if (method == "upi") state.db.settings.upiId else state.db.settings.usdtAddress
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color.Black.copy(0.45f)).padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(payTarget, color = MoonColors.Cyan, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("COPY", color = MoonColors.Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable {
                        clipboard.setText(AnnotatedString(payTarget))
                    })
                }
                MoonTextField(amount, { amount = it }, "Amount (₹ INR)")
                MoonTextField(ref, { ref = it }, if (method == "upi") "UTR / Ref Number" else "TRC20 TX Hash")
            }
        },
        confirmButton = {
            GlowButton("Submit", {
                val a = amount.toDoubleOrNull() ?: 0.0
                if (a > 0 && ref.isNotBlank()) onSubmit(method, a, ref)
            }, Modifier.width(120.dp))
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = MoonColors.TextMuted) } }
    )
}

@Composable
private fun WithdrawDialog(state: UiState, onDismiss: () -> Unit, onSubmit: (String, Double, Map<String, String>) -> Unit) {
    var method by remember { mutableStateOf("upi") }
    var amount by remember { mutableStateOf("") }
    var f1 by remember { mutableStateOf("") }
    var f2 by remember { mutableStateOf("") }
    var f3 by remember { mutableStateOf("") }
    var f4 by remember { mutableStateOf("") }

    val amt = amount.toDoubleOrNull() ?: 0.0
    val fee = if (method == "usdt") amt * state.db.settings.usdtFeePercent / 100.0 else 0.0
    val net = (amt - fee).coerceAtLeast(0.0)
    val estUsdt = net / state.db.settings.usdtRateInr

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MoonColors.GlassStrong,
        title = { Text("Withdraw Funds", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Winning: ₹${String.format(Locale.US, "%.2f", state.currentUser?.winningBalance ?: 0.0)}", color = MoonColors.Emerald, fontSize = 12.sp)
                // 4 options: UPI, Google Play Redeem Code, Bank Transfer, USDT TRC20 (2% fee)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("upi" to "1. UPI", "redeem" to "2. Redeem").forEach { (k, label) ->
                        Box(
                            Modifier.weight(1f).clip(RoundedCornerShape(9.dp))
                                .background(if (method == k) MoonColors.Gold.copy(0.24f) else Color.White.copy(0.06f))
                                .clickable { method = k }.padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) { Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("bank" to "3. Bank", "usdt" to "4. USDT (2%)").forEach { (k, label) ->
                        Box(
                            Modifier.weight(1f).clip(RoundedCornerShape(9.dp))
                                .background(if (method == k) MoonColors.Gold.copy(0.24f) else Color.White.copy(0.06f))
                                .clickable { method = k }.padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) { Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    }
                }
                MoonTextField(amount, { amount = it }, "Amount (₹ INR)")
                when (method) {
                    "upi" -> {
                        MoonTextField(f1, { f1 = it }, "UPI ID")
                        MoonTextField(f2, { f2 = it }, "Account Holder Name")
                    }
                    "redeem" -> MoonTextField(f1, { f1 = it }, "Email / WhatsApp for Redeem Code")
                    "bank" -> {
                        MoonTextField(f1, { f1 = it }, "Account Holder Name")
                        MoonTextField(f2, { f2 = it }, "Bank Name")
                        MoonTextField(f3, { f3 = it }, "Account Number")
                        MoonTextField(f4, { f4 = it }, "IFSC Code")
                    }
                    "usdt" -> {
                        MoonTextField(f1, { f1 = it }, "USDT TRC20 Address (T...)")
                        GlassCard(borderColor = MoonColors.Gold.copy(0.4f), padding = 8.dp) {
                            Text("Gross: ₹${String.format(Locale.US, "%.2f", amt)}", color = Color.White, fontSize = 11.sp)
                            Text("2% Charge: -₹${String.format(Locale.US, "%.2f", fee)}", color = MoonColors.Rose, fontSize = 11.sp)
                            Text("Net: ₹${String.format(Locale.US, "%.2f", net)} (~${String.format(Locale.US, "%.4f", estUsdt)} USDT)", color = MoonColors.Emerald, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            GlowButton("Request", {
                if (amt <= 0 || f1.isBlank()) return@GlowButton
                val details = when (method) {
                    "upi" -> mapOf("upiId" to f1, "name" to f2)
                    "redeem" -> mapOf("contact" to f1)
                    "bank" -> mapOf("holder" to f1, "bankName" to f2, "account" to f3, "ifsc" to f4)
                    else -> mapOf("address" to f1)
                }
                onSubmit(method, amt, details)
            }, Modifier.width(120.dp), gold = true)
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = MoonColors.TextMuted) } }
    )
}

@Composable
fun ProfileScreen(vm: MoonViewModel, state: UiState) {
    val user = state.currentUser ?: return
    val clipboard = LocalClipboardManager.current
    var name by remember(user.id, user.name) { mutableStateOf(user.name) }
    var ffUid by remember(user.id, user.ffUid) { mutableStateOf(user.ffUid.takeIf { it != "0000000000" } ?: "") }
    var ffIgn by remember(user.id, user.ffIgn) { mutableStateOf(user.ffIgn) }
    var isEditing by remember(user.id) { mutableStateOf(ffUid.isBlank()) }

    val joinedCount = state.db.tournaments.count { it.joinedUsers.contains(user.id) }
    val initial = user.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Refined Player Header Card
        item {
            GlassCard(borderColor = MoonColors.Cyan.copy(0.38f), padding = 18.dp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    listOf(MoonColors.Cyan, MoonColors.Indigo)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(initial, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(user.username, color = MoonColors.TextMuted, fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        StatusPill(if (user.role == "admin") "ADMIN" else "PLAYER")
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(0.42f))
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatMini("Matches", "$joinedCount", MoonColors.Cyan)
                    StatMini("Balance", "₹${user.totalBalance.toInt()}", MoonColors.Gold)
                    StatMini("Winning", "₹${user.winningBalance.toInt()}", MoonColors.Emerald)
                }
            }
        }

        // Permanent Free Fire ID Card
        item {
            GlassCard(borderColor = if (ffUid.isNotBlank()) MoonColors.Emerald.copy(0.35f) else MoonColors.GlassBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Free Fire Profile", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    if (!isEditing) {
                        Text(
                            "EDIT",
                            color = MoonColors.Cyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { isEditing = true }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (!isEditing && ffUid.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(0.45f))
                            .border(1.dp, MoonColors.Emerald.copy(0.35f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("FREE FIRE UID (SAVED)", color = MoonColors.TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(ffUid, color = MoonColors.Emerald, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Text(
                            "COPY",
                            color = MoonColors.Cyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { clipboard.setText(AnnotatedString(ffUid)) }
                        )
                    }
                    if (ffIgn.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(0.45f))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("IN-GAME NAME (IGN)", color = MoonColors.TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(ffIgn, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                    }
                } else {
                    MoonTextField(name, { name = it }, "Full Name")
                    Spacer(Modifier.height(8.dp))
                    MoonTextField(ffUid, { ffUid = it.filter { ch -> ch.isDigit() } }, "Free Fire UID (digits)")
                    Spacer(Modifier.height(8.dp))
                    MoonTextField(ffIgn, { ffIgn = it }, "Free Fire In-Game Name (IGN)")
                    Spacer(Modifier.height(12.dp))
                    GlowButton(
                        text = "Save Free Fire ID",
                        enabled = ffUid.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            vm.updateProfile(name.ifBlank { user.name }, ffUid, ffIgn)
                            isEditing = false
                        }
                    )
                }
            }
        }

        // Language
        item {
            GlassCard {
                Text("Language", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                LangSwitcher(state.lang) { vm.setLang(it) }
            }
        }

        // Logout
        item {
            OutlinedButton(
                onClick = { vm.logout() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(I18n.t(state.lang, "logout"), color = MoonColors.Rose, fontWeight = FontWeight.Bold)
            }
        }
    }
}

