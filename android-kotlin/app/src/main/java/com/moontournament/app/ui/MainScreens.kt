package com.moontournament.app.ui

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moontournament.app.data.I18n
import com.moontournament.app.data.Tournament
import java.util.Locale

@Composable
fun HomeScreen(vm: MoonViewModel, state: UiState) {
    var modeFilter by remember { mutableStateOf("All") }
    val user = state.currentUser ?: return
    val list = state.db.tournaments.filter { modeFilter == "All" || it.mode == modeFilter }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(borderColor = MoonColors.Cyan.copy(0.32f), padding = 14.dp) {
                Text(state.db.settings.announcement, color = Color(0xFF9FF3FF), fontSize = 12.sp)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Solo", "Duo", "Squad").forEach { m ->
                    val active = modeFilter == m
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) Color.White.copy(0.16f) else Color.White.copy(0.05f))
                            .border(1.dp, if (active) MoonColors.Cyan else MoonColors.GlassBorder, RoundedCornerShape(999.dp))
                            .clickable { modeFilter = m }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(m, color = if (active) Color.White else MoonColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        items(list, key = { it.id }) { t ->
            TournamentCard(t, user.id, state.lang, showRoom = false) { vm.joinTournament(t.id) }
        }
    }
}

@Composable
fun MyMatchesScreen(vm: MoonViewModel, state: UiState) {
    val user = state.currentUser ?: return
    val joined = state.db.tournaments.filter { it.joinedUsers.contains(user.id) }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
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
                TournamentCard(t, user.id, state.lang, showRoom = true) {}
            }
        }
    }
}

@Composable
private fun TournamentCard(
    t: Tournament,
    userId: String,
    lang: String,
    showRoom: Boolean,
    onJoin: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val isJoined = t.joinedUsers.contains(userId)
    val isFull = t.joinedUsers.size >= t.maxSlots
    val progress = (t.joinedUsers.size.toFloat() / t.maxSlots.coerceAtLeast(1)).coerceIn(0f, 1f)

    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(t.status)
                    StatusPill(t.mode)
                    if (isJoined) StatusPill("joined")
                }
                Spacer(Modifier.height(6.dp))
                Text(t.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("${t.map} • ${t.startTime.take(16).replace("T", " ")}", color = MoonColors.TextMuted, fontSize = 11.sp)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(MoonColors.Gold.copy(0.16f))
                    .border(1.dp, MoonColors.Gold.copy(0.45f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    if (t.entryFee <= 0.0) I18n.t(lang, "free") else "₹${t.entryFee.toInt()}",
                    color = MoonColors.Gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Black.copy(0.42f))
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatMini(I18n.t(lang, "prizePool"), "₹${t.prizePool.toInt()}", MoonColors.Gold)
            StatMini(I18n.t(lang, "perKill"), "₹${t.perKill.toInt()}", Color.White)
            StatMini("Slots", "${t.joinedUsers.size}/${t.maxSlots}", MoonColors.Cyan)
        }

        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(999.dp)),
            color = MoonColors.Cyan,
            trackColor = Color.White.copy(0.1f)
        )

        if (showRoom && isJoined) {
            Spacer(Modifier.height(10.dp))
            GlassCard(borderColor = MoonColors.Emerald.copy(0.45f), padding = 10.dp) {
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

        if (!showRoom) {
            Spacer(Modifier.height(10.dp))
            GlowButton(
                text = when {
                    isJoined -> "✓ ${I18n.t(lang, "joined")}"
                    t.status == "completed" -> "COMPLETED"
                    isFull -> I18n.t(lang, "full")
                    else -> I18n.t(lang, "joinNow")
                },
                enabled = !isJoined && !isFull && t.status != "completed",
                modifier = Modifier.fillMaxWidth(),
                onClick = onJoin
            )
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
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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

