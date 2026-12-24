package com.moontournament.app.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import java.io.ByteArrayOutputStream
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moontournament.app.data.Tournament
import java.util.Calendar
import java.util.Locale

@Composable
fun AdminScreen(vm: MoonViewModel, state: UiState) {
    var tab by remember { mutableStateOf("tournaments") }
    var showCreate by remember { mutableStateOf(false) }
    var editingTournament by remember { mutableStateOf<Tournament?>(null) }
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
                "notify" to "Notify",
                "settings" to "QR / UPI"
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
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        StatusPill(t.status)
                                        StatusPill(t.mode)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(t.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("${t.map} • ${t.startTime.take(16).replace("T", " ")} • ₹${t.entryFee.toInt()} / ₹${t.prizePool.toInt()}", color = MoonColors.TextMuted, fontSize = 11.sp)
                                    if (t.roomId.isNotBlank()) {
                                        Text("Room: ${t.roomId} / ${t.roomPass}", color = MoonColors.Emerald, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("EDIT", color = MoonColors.Cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.clickable {
                                        editingTournament = t
                                    })
                                    Text("DELETE", color = MoonColors.Rose, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.clickable {
                                        vm.deleteTournament(t.id)
                                    })
                                }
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

                "settings" -> item {
                    val context = LocalContext.current
                    val s = state.db.settings
                    var upiId by remember(s.upiId) { mutableStateOf(s.upiId) }
                    var qrBase64 by remember(s.upiQrBase64) { mutableStateOf(s.upiQrBase64) }
                    var usdtAddr by remember(s.usdtAddress) { mutableStateOf(s.usdtAddress) }
                    var announcement by remember(s.announcement) { mutableStateOf(s.announcement) }

                    val pickQr = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.GetContent()
                    ) { uri ->
                        if (uri != null) {
                            try {
                                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                if (bytes != null) {
                                    val orig = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                    val maxDim = 520
                                    val scale = minOf(1f, maxDim.toFloat() / maxOf(orig.width, orig.height))
                                    val resized = if (scale < 1f) {
                                        Bitmap.createScaledBitmap(orig, (orig.width * scale).toInt(), (orig.height * scale).toInt(), true)
                                    } else orig
                                    val out = ByteArrayOutputStream()
                                    resized.compress(Bitmap.CompressFormat.JPEG, 78, out)
                                    qrBase64 = "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                                }
                            } catch (_: Exception) { }
                        }
                    }

                    GlassCard(borderColor = MoonColors.Cyan.copy(0.4f)) {
                        Text("Payment Settings & UPI QR", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(Modifier.height(10.dp))
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            UpiQrPreview(qrBase64)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { pickQr.launch("image/*") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Upload New QR", color = MoonColors.Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            if (qrBase64.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { qrBase64 = "" },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Reset QR", color = MoonColors.Rose, fontSize = 11.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        MoonTextField(upiId, { upiId = it }, "UPI ID")
                        Spacer(Modifier.height(8.dp))
                        MoonTextField(usdtAddr, { usdtAddr = it }, "USDT TRC20 Deposit Address")
                        Spacer(Modifier.height(8.dp))
                        MoonTextField(announcement, { announcement = it }, "Home Announcement Banner")
                        Spacer(Modifier.height(12.dp))
                        GlowButton(
                            text = "Save Payment Settings",
                            gold = true,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                vm.updateSettings(
                                    s.copy(
                                        upiId = upiId.trim(),
                                        upiQrBase64 = qrBase64,
                                        usdtAddress = usdtAddr.trim(),
                                        announcement = announcement.trim()
                                    )
                                )
                            }
                        )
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

    if (showCreate || editingTournament != null) {
        val editing = editingTournament
        val context = LocalContext.current
        val cal = remember { Calendar.getInstance() }

        val initialDate = editing?.startTime?.take(10)?.takeIf { it.length == 10 }
            ?: String.format(Locale.US, "%04d-%02d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
        val initialTime = editing?.startTime?.drop(11)?.take(5)?.takeIf { it.length == 5 }
            ?: String.format(Locale.US, "%02d:00", (cal.get(Calendar.HOUR_OF_DAY) + 2) % 24)

        var title by remember(editing?.id) { mutableStateOf(editing?.title ?: "") }
        var map by remember(editing?.id) { mutableStateOf(editing?.map ?: "Bermuda") }
        var mode by remember(editing?.id) { mutableStateOf(editing?.mode ?: "Solo") }
        var status by remember(editing?.id) { mutableStateOf(editing?.status ?: "upcoming") }
        var maxSlots by remember(editing?.id) { mutableStateOf((editing?.maxSlots ?: 48).toString()) }
        var entry by remember(editing?.id) { mutableStateOf((editing?.entryFee ?: 20.0).toInt().toString()) }
        var prize by remember(editing?.id) { mutableStateOf((editing?.prizePool ?: 1000.0).toInt().toString()) }
        var perKill by remember(editing?.id) { mutableStateOf((editing?.perKill ?: 15.0).toInt().toString()) }
        var matchDate by remember(editing?.id) { mutableStateOf(initialDate) }
        var matchTime by remember(editing?.id) { mutableStateOf(initialTime) }
        var roomId by remember(editing?.id) { mutableStateOf(editing?.roomId ?: "") }
        var roomPass by remember(editing?.id) { mutableStateOf(editing?.roomPass ?: "") }

        AlertDialog(
            onDismissRequest = { showCreate = false; editingTournament = null },
            containerColor = MoonColors.GlassStrong,
            title = {
                Text(
                    if (editing == null) "Create Tournament" else "Edit Tournament",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MoonTextField(title, { title = it }, "Title")

                    // Map selector pills
                    Text("Map", color = MoonColors.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Bermuda", "Purgatory", "Kalahari", "Alpine", "Nexterra").forEach { m ->
                            val active = map == m
                            Box(
                                Modifier.clip(RoundedCornerShape(8.dp))
                                    .background(if (active) MoonColors.Cyan.copy(0.26f) else Color.White.copy(0.06f))
                                    .border(1.dp, if (active) MoonColors.Cyan else Color.White.copy(0.12f), RoundedCornerShape(8.dp))
                                    .clickable { map = m }.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) { Text(m, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        }
                    }

                    // Mode + Status pills
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Solo", "Duo", "Squad").forEach { md ->
                            val active = mode == md
                            Box(
                                Modifier.weight(1f).clip(RoundedCornerShape(8.dp))
                                    .background(if (active) MoonColors.Cyan.copy(0.26f) else Color.White.copy(0.06f))
                                    .border(1.dp, if (active) MoonColors.Cyan else Color.White.copy(0.12f), RoundedCornerShape(8.dp))
                                    .clickable { mode = md }.padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) { Text(md, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("upcoming" to "Upcoming", "live" to "Live", "completed" to "Done").forEach { (st, lbl) ->
                            val active = status == st
                            Box(
                                Modifier.weight(1f).clip(RoundedCornerShape(8.dp))
                                    .background(if (active) MoonColors.Gold.copy(0.26f) else Color.White.copy(0.06f))
                                    .border(1.dp, if (active) MoonColors.Gold else Color.White.copy(0.12f), RoundedCornerShape(8.dp))
                                    .clickable { status = st }.padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) { Text(lbl, color = if (active) MoonColors.Gold else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        }
                    }

                    // Native Android Date & Time Pickers
                    Text("Match Date & Time", color = MoonColors.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(0.45f))
                                .border(1.dp, MoonColors.Cyan.copy(0.4f), RoundedCornerShape(10.dp))
                                .clickable {
                                    val c = Calendar.getInstance()
                                    DatePickerDialog(
                                        context,
                                        { _, y, m, d ->
                                            matchDate = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                                        },
                                        c.get(Calendar.YEAR),
                                        c.get(Calendar.MONTH),
                                        c.get(Calendar.DAY_OF_MONTH)
                                    ).show()
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📅 $matchDate", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(0.45f))
                                .border(1.dp, MoonColors.Cyan.copy(0.4f), RoundedCornerShape(10.dp))
                                .clickable {
                                    val c = Calendar.getInstance()
                                    TimePickerDialog(
                                        context,
                                        { _, h, min ->
                                            matchTime = String.format(Locale.US, "%02d:%02d", h, min)
                                        },
                                        c.get(Calendar.HOUR_OF_DAY),
                                        c.get(Calendar.MINUTE),
                                        true
                                    ).show()
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⏰ $matchTime", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MoonTextField(entry, { entry = it }, "Entry ₹", Modifier.weight(1f))
                        MoonTextField(prize, { prize = it }, "Prize ₹", Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MoonTextField(perKill, { perKill = it }, "Per Kill ₹", Modifier.weight(1f))
                        MoonTextField(maxSlots, { maxSlots = it }, "Max Slots", Modifier.weight(1f))
                    }

                    // Room ID & Password only needed when editing / at match time!
                    if (editing != null) {
                        Text("Room Details (share at match time)", color = MoonColors.Emerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MoonTextField(roomId, { roomId = it }, "Room ID", Modifier.weight(1f))
                            MoonTextField(roomPass, { roomPass = it }, "Password", Modifier.weight(1f))
                        }
                    } else {
                        Text("Room ID & Password can be added later via Edit at match time.", color = MoonColors.TextMuted, fontSize = 10.5.sp)
                    }
                }
            },
            confirmButton = {
                GlowButton(if (editing == null) "Create" else "Save", {
                    if (title.isNotBlank()) {
                        val tObj = Tournament(
                            id = editing?.id ?: "",
                            title = title.trim(),
                            map = map,
                            mode = mode,
                            status = status,
                            entryFee = entry.toDoubleOrNull() ?: 0.0,
                            prizePool = prize.toDoubleOrNull() ?: 0.0,
                            perKill = perKill.toDoubleOrNull() ?: 0.0,
                            maxSlots = maxSlots.toIntOrNull()?.coerceAtLeast(2) ?: 48,
                            joinedUsers = editing?.joinedUsers ?: emptyList(),
                            roomId = roomId.trim(),
                            roomPass = roomPass.trim(),
                            startTime = "${matchDate}T${matchTime}"
                        )
                        if (editing == null) vm.createTournament(tObj) else vm.updateTournament(tObj)
                        showCreate = false
                        editingTournament = null
                    }
                }, Modifier.width(110.dp), gold = true)
            },
            dismissButton = {
                TextButton(onClick = { showCreate = false; editingTournament = null }) {
                    Text("Cancel", color = MoonColors.TextMuted)
                }
            }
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

