package com.moontournament.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moontournament.app.data.Tournament
import java.util.Locale

@Composable
fun AdminScreen(vm: MoonViewModel, state: UiState) {
    var tab by remember { mutableStateOf("tournaments") }
    var showCreate by remember { mutableStateOf(false) }
    var confirmDeleteAll by remember { mutableStateOf(false) }
    var balanceTargetUser by remember { mutableStateOf<com.moontournament.app.data.User?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Admin Panel", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            GlowButton("+ Match", { showCreate = true }, Modifier.width(100.dp), gold = true)
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "tournaments" to "Matches",
                "deposits" to "Deposits",
                "withdrawals" to "Withdraws",
                "users" to "Users",
                "notify" to "Notify"
            ).forEach { (key, label) ->
                val active = tab == key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (active) MoonColors.Gold.copy(0.24f) else Color.White.copy(0.06f))
                        .clickable { tab = key }
                        .padding(horizontal = 13.dp, vertical = 7.dp)
                ) {
                    Text(label, color = if (active) MoonColors.Gold else MoonColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            when (tab) {
                "tournaments" -> {
                    if (state.db.tournaments.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${state.db.tournaments.size} Tournaments", color = MoonColors.TextMuted, fontSize = 12.sp)
                                OutlinedButton(
                                    onClick = { confirmDeleteAll = true },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Delete All", color = MoonColors.Rose, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    items(state.db.tournaments, key = { it.id }) { t ->
                        GlassCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(t.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("${t.map} • ${t.mode} • ₹${t.entryFee.toInt()} / Prize ₹${t.prizePool.toInt()}", color = MoonColors.TextMuted, fontSize = 11.sp)
                                }
                                Text("DELETE", color = MoonColors.Rose, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.clickable {
                                    vm.deleteTournament(t.id)
                                })
                            }
                        }
                    }
                }

                "deposits" -> items(state.db.transactions.filter { it.type == "deposit" }, key = { it.id }) { tx ->
                    GlassCard {
                        Text("₹${String.format(Locale.US, "%.2f", tx.amount)} • ${tx.method.uppercase()} • Ref: ${tx.ref}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("User: ${tx.userId}", color = MoonColors.TextMuted, fontSize = 11.sp)
                        Spacer(Modifier.height(6.dp))
                        if (tx.status == "pending") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GlowButton("Approve", { vm.processDeposit(tx.id, true) }, Modifier.weight(1f))
                                OutlinedButton(onClick = { vm.processDeposit(tx.id, false) }, modifier = Modifier.weight(1f)) {
                                    Text("Cancel", color = MoonColors.Rose, fontSize = 12.sp)
                                }
                            }
                        } else {
                            StatusPill(tx.status)
                        }
                    }
                }

                "withdrawals" -> items(state.db.transactions.filter { it.type == "withdraw" }, key = { it.id }) { tx ->
                    var redeem by remember(tx.id) { mutableStateOf("") }
                    GlassCard {
                        Text("₹${String.format(Locale.US, "%.2f", tx.amount)} • ${tx.method.uppercase()}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Net: ₹${String.format(Locale.US, "%.2f", tx.netAmount)} • ${tx.details}", color = MoonColors.TextMuted, fontSize = 11.sp)
                        Spacer(Modifier.height(6.dp))
                        if (tx.status == "pending") {
                            if (tx.method == "redeem") {
                                MoonTextField(redeem, { redeem = it }, "Google Play Redeem Code")
                                Spacer(Modifier.height(6.dp))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GlowButton("Approve", { vm.processWithdraw(tx.id, true, redeem) }, Modifier.weight(1f))
                                OutlinedButton(onClick = { vm.processWithdraw(tx.id, false) }, modifier = Modifier.weight(1f)) {
                                    Text("Refund", color = MoonColors.Rose, fontSize = 12.sp)
                                }
                            }
                        } else {
                            StatusPill(tx.status)
                        }
                    }
                }

                "users" -> items(state.db.users, key = { it.id }) { u ->
                    GlassCard(
                        borderColor = if (u.isBlocked) MoonColors.Rose.copy(0.55f) else Color.White.copy(0.11f)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("${u.name} (${u.username})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Dep: ₹${u.depositBalance.toInt()} • Win: ₹${u.winningBalance.toInt()} • UID: ${u.ffUid}", color = MoonColors.TextMuted, fontSize = 11.sp)
                            }
                            if (u.isBlocked) StatusPill("blocked")
                            else if (u.role == "admin") StatusPill("admin")
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { balanceTargetUser = u },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Add / Remove ₹", color = MoonColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            if (u.role != "admin") {
                                OutlinedButton(
                                    onClick = { vm.setUserBlocked(u.id, !u.isBlocked) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        if (u.isBlocked) "Unblock" else "Block User",
                                        color = if (u.isBlocked) MoonColors.Emerald else MoonColors.Rose,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                "notify" -> item {
                    var target by remember { mutableStateOf("all") }
                    var title by remember { mutableStateOf("Moon Tournament") }
                    var body by remember { mutableStateOf("") }
                    GlassCard(borderColor = MoonColors.Cyan.copy(0.4f)) {
                        Text("Send Native Notification", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            Box(
                                Modifier.clip(RoundedCornerShape(8.dp))
                                    .background(if (target == "all") MoonColors.Cyan.copy(0.24f) else Color.White.copy(0.06f))
                                    .clickable { target = "all" }.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) { Text("All Players", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            state.db.users.filter { it.role != "admin" }.forEach { u ->
                                Box(
                                    Modifier.clip(RoundedCornerShape(8.dp))
                                        .background(if (target == u.id) MoonColors.Cyan.copy(0.24f) else Color.White.copy(0.06f))
                                        .clickable { target = u.id }.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) { Text(u.name, color = Color.White, fontSize = 11.sp) }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        MoonTextField(title, { title = it }, "Notification Title")
                        Spacer(Modifier.height(8.dp))
                        MoonTextField(body, { body = it }, "Message")
                        Spacer(Modifier.height(10.dp))
                        GlowButton(
                            "Send Notification",
                            onClick = {
                                if (body.isNotBlank()) {
                                    vm.sendNotification(target, title, body)
                                    body = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    if (showCreate) {
        var title by remember { mutableStateOf("") }
        var map by remember { mutableStateOf("Bermuda") }
        var mode by remember { mutableStateOf("Solo") }
        var entry by remember { mutableStateOf("20") }
        var prize by remember { mutableStateOf("1000") }
        var perKill by remember { mutableStateOf("15") }
        var roomId by remember { mutableStateOf("") }
        var roomPass by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            containerColor = MoonColors.GlassStrong,
            title = { Text("Create Tournament", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoonTextField(title, { title = it }, "Title")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MoonTextField(map, { map = it }, "Map", Modifier.weight(1f))
                        MoonTextField(mode, { mode = it }, "Mode", Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MoonTextField(entry, { entry = it }, "Entry ₹", Modifier.weight(1f))
                        MoonTextField(prize, { prize = it }, "Prize ₹", Modifier.weight(1f))
                    }
                    MoonTextField(perKill, { perKill = it }, "Per Kill ₹")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MoonTextField(roomId, { roomId = it }, "Room ID", Modifier.weight(1f))
                        MoonTextField(roomPass, { roomPass = it }, "Pass", Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                GlowButton("Create", {
                    if (title.isNotBlank()) {
                        vm.createTournament(
                            Tournament(
                                id = "",
                                title = title.trim(),
                                map = map.trim().ifBlank { "Bermuda" },
                                mode = mode.trim().ifBlank { "Solo" },
                                status = "upcoming",
                                entryFee = entry.toDoubleOrNull() ?: 0.0,
                                prizePool = prize.toDoubleOrNull() ?: 0.0,
                                perKill = perKill.toDoubleOrNull() ?: 0.0,
                                roomId = roomId.trim(),
                                roomPass = roomPass.trim(),
                                startTime = "2026-12-25T20:00"
                            )
                        )
                        showCreate = false
                    }
                }, Modifier.width(110.dp), gold = true)
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel", color = MoonColors.TextMuted) } }
        )
    }

    if (confirmDeleteAll) {
        AlertDialog(
            onDismissRequest = { confirmDeleteAll = false },
            containerColor = MoonColors.GlassStrong,
            title = { Text("Delete ALL Tournaments?", color = MoonColors.Rose, fontWeight = FontWeight.Bold) },
            text = { Text("This will permanently remove all ${state.db.tournaments.size} tournaments.", color = Color.White, fontSize = 12.5.sp) },
            confirmButton = {
                OutlinedButton(onClick = {
                    vm.deleteAllTournaments()
                    confirmDeleteAll = false
                }) { Text("Delete All", color = MoonColors.Rose, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteAll = false }) { Text("Cancel", color = MoonColors.TextMuted) }
            }
        )
    }

    balanceTargetUser?.let { target ->
        var amountStr by remember(target.id) { mutableStateOf("") }
        var isWinning by remember(target.id) { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { balanceTargetUser = null },
            containerColor = MoonColors.GlassStrong,
            title = { Text("Wallet: ${target.name}", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Deposit: ₹${target.depositBalance.toInt()}  •  Winning: ₹${target.winningBalance.toInt()}",
                        color = MoonColors.TextSoft,
                        fontSize = 12.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(false to "Deposit Bal", true to "Winning Bal").forEach { (win, label) ->
                            val active = isWinning == win
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (active) MoonColors.Cyan.copy(0.22f) else Color.White.copy(0.06f))
                                    .clickable { isWinning = win }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    MoonTextField(amountStr, { amountStr = it.filter { ch -> ch.isDigit() || ch == '.' } }, "Amount (₹)")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlowButton(
                            text = "+ Add",
                            modifier = Modifier.weight(1f).height(40.dp),
                            onClick = {
                                val amt = amountStr.toDoubleOrNull() ?: 0.0
                                if (amt > 0) {
                                    vm.adjustBalance(target.id, winning = isWinning, delta = amt)
                                    balanceTargetUser = null
                                }
                            }
                        )
                        GlowButton(
                            text = "- Remove",
                            gold = true,
                            modifier = Modifier.weight(1f).height(40.dp),
                            onClick = {
                                val amt = amountStr.toDoubleOrNull() ?: 0.0
                                if (amt > 0) {
                                    vm.adjustBalance(target.id, winning = isWinning, delta = -amt)
                                    balanceTargetUser = null
                                }
                            }
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { balanceTargetUser = null }) { Text("Close", color = MoonColors.TextMuted) }
            }
        )
    }
}

