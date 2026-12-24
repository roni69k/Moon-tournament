package com.moontournament.app.ui

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.moontournament.app.R
import com.moontournament.app.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class UiState(
    val db: DbState = DbState(),
    val currentUserId: String? = null,
    val lang: String = "en",
    val activeTab: String = "home",
    val message: String? = null,
    val isLoading: Boolean = false
) {
    val currentUser: User? get() = db.users.find { it.id == currentUserId }
}

class MoonViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("moon_prefs", Context.MODE_PRIVATE)
    private val channelId = "moon_alerts"

    private val _state = MutableStateFlow(
        UiState(
            currentUserId = prefs.getString("user_id", null),
            lang = prefs.getString("lang", "en") ?: "en"
        )
    )
    val state: StateFlow<UiState> = _state

    private val notifiedIds = mutableSetOf<String>()

    init {
        createNotificationChannel()
        startLiveSync()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                channelId,
                "Moon Tournament Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Deposit, withdrawal, and tournament notifications"
            }
            val nm = getApplication<Application>().getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(ch)
        }
    }

    private fun postSystemNotification(title: String, body: String) {
        try {
            val nm = getApplication<Application>().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val n = NotificationCompat.Builder(getApplication(), channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()
            nm.notify((System.currentTimeMillis() % 100000).toInt(), n)
        } catch (_: Exception) { }
    }

    private fun startLiveSync() {
        viewModelScope.launch {
            refreshFromCloud()
            while (true) {
                delay(4000)
                refreshFromCloud()
            }
        }
    }

    fun refreshFromCloud() {
        viewModelScope.launch {
            val res = MoonRepository.fetchDb()
            res.onSuccess { fetched ->
                val curId = _state.value.currentUserId
                val curUser = fetched.users.find { it.id == curId }
                if (curUser != null && curUser.isBlocked && curUser.role != "admin") {
                    prefs.edit().remove("user_id").apply()
                    _state.value = _state.value.copy(
                        db = fetched,
                        currentUserId = null,
                        activeTab = "home",
                        message = "Your account has been blocked by Admin."
                    )
                    return@onSuccess
                }
                _state.value = _state.value.copy(db = fetched)
                deliverUnreadNotifications(fetched)
            }
        }
    }

    private suspend fun deliverUnreadNotifications(db: DbState) {
        val uid = _state.value.currentUserId ?: return
        val unread = db.notifications.filter { it.userId == uid && !it.read && it.id !in notifiedIds }
        if (unread.isEmpty()) return
        unread.forEach { n ->
            notifiedIds.add(n.id)
            postSystemNotification(n.title.ifBlank { "Moon Tournament" }, n.message)
            _state.value = _state.value.copy(message = n.message)
        }
        val readSet = unread.map { it.id }.toSet()
        val updated = db.copy(
            notifications = db.notifications.map { if (it.id in readSet) it.copy(read = true) else it }
        )
        _state.value = _state.value.copy(db = updated)
        MoonRepository.saveDb(updated)
    }

    fun clearMessage() { _state.value = _state.value.copy(message = null) }

    fun setLang(lang: String) {
        prefs.edit().putString("lang", lang).apply()
        _state.value = _state.value.copy(lang = lang)
    }

    fun setTab(tab: String) {
        _state.value = _state.value.copy(activeTab = tab)
    }

    fun login(username: String, password: String, requireAdmin: Boolean) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val fetched = MoonRepository.fetchDb().getOrElse { _state.value.db }
            val user = fetched.users.find {
                it.username.equals(username.trim(), ignoreCase = true) && it.password == password
            }
            if (user == null) {
                _state.value = _state.value.copy(isLoading = false, message = "Invalid credentials.")
                return@launch
            }
            if (requireAdmin && user.role != "admin") {
                _state.value = _state.value.copy(isLoading = false, message = "Admin account required.")
                return@launch
            }
            if (user.isBlocked && user.role != "admin") {
                _state.value = _state.value.copy(isLoading = false, message = "Your account has been blocked by Admin.")
                return@launch
            }
            prefs.edit().putString("user_id", user.id).apply()
            _state.value = _state.value.copy(
                db = fetched,
                currentUserId = user.id,
                activeTab = if (user.role == "admin") "admin" else "home",
                isLoading = false,
                message = "Welcome, ${user.name}!"
            )
        }
    }

    fun register(name: String, username: String, ffUid: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val fetched = MoonRepository.fetchDb().getOrElse { _state.value.db }
            if (fetched.users.any { it.username.equals(username.trim(), true) }) {
                _state.value = _state.value.copy(isLoading = false, message = "Username already exists.")
                return@launch
            }
            val newUser = User(
                id = MoonRepository.newId("u"),
                username = username.trim(),
                password = password,
                name = name.trim().ifBlank { username.trim() },
                ffUid = ffUid.trim().ifBlank { "0000000000" },
                role = "player",
                createdAt = MoonRepository.nowIso()
            )
            val updated = fetched.copy(users = fetched.users + newUser)
            MoonRepository.saveDb(updated)
            prefs.edit().putString("user_id", newUser.id).apply()
            _state.value = _state.value.copy(
                db = updated,
                currentUserId = newUser.id,
                activeTab = "home",
                isLoading = false,
                message = "Account created!"
            )
        }
    }

    fun logout() {
        prefs.edit().remove("user_id").apply()
        _state.value = _state.value.copy(currentUserId = null, activeTab = "home")
    }

    fun joinTournament(tournamentId: String) {
        viewModelScope.launch {
            val fetched = MoonRepository.fetchDb().getOrElse { _state.value.db }
            val user = fetched.users.find { it.id == _state.value.currentUserId } ?: return@launch
            val t = fetched.tournaments.find { it.id == tournamentId } ?: return@launch
            if (t.joinedUsers.contains(user.id)) {
                _state.value = _state.value.copy(message = "Already joined.")
                return@launch
            }
            if (t.joinedUsers.size >= t.maxSlots) {
                _state.value = _state.value.copy(message = "Tournament is full.")
                return@launch
            }
            if (user.totalBalance < t.entryFee) {
                _state.value = _state.value.copy(message = "Insufficient balance. Deposit first.")
                return@launch
            }
            val newDep = if (user.depositBalance >= t.entryFee) user.depositBalance - t.entryFee else 0.0
            val newWin = if (user.depositBalance >= t.entryFee) user.winningBalance else user.winningBalance - (t.entryFee - user.depositBalance)
            val newTxs = if (t.entryFee > 0) {
                listOf(
                    Tx(
                        id = MoonRepository.newId("tx"),
                        userId = user.id,
                        type = "entry",
                        method = "wallet",
                        amount = t.entryFee,
                        netAmount = t.entryFee,
                        ref = t.title,
                        status = "approved",
                        note = "Joined ${t.mode} (${t.map})",
                        createdAt = MoonRepository.nowIso()
                    )
                ) + fetched.transactions
            } else fetched.transactions
            val updated = fetched.copy(
                users = fetched.users.map { if (it.id == user.id) it.copy(depositBalance = newDep, winningBalance = newWin) else it },
                tournaments = fetched.tournaments.map { if (it.id == t.id) it.copy(joinedUsers = it.joinedUsers + user.id) else it },
                transactions = newTxs
            )
            MoonRepository.saveDb(updated)
            _state.value = _state.value.copy(db = updated, message = "Joined ${t.title}!")
        }
    }

    fun requestDeposit(method: String, amount: Double, ref: String) {
        viewModelScope.launch {
            val fetched = MoonRepository.fetchDb().getOrElse { _state.value.db }
            val user = fetched.users.find { it.id == _state.value.currentUserId } ?: return@launch
            if (amount < fetched.settings.minDeposit) {
                _state.value = _state.value.copy(message = "Min deposit is ₹${fetched.settings.minDeposit.toInt()}")
                return@launch
            }
            val tx = Tx(
                id = MoonRepository.newId("tx"),
                userId = user.id,
                type = "deposit",
                method = method,
                amount = amount,
                netAmount = amount,
                ref = ref.trim(),
                status = "pending",
                note = "${method.uppercase()} deposit request",
                createdAt = MoonRepository.nowIso()
            )
            val updated = fetched.copy(transactions = listOf(tx) + fetched.transactions)
            MoonRepository.saveDb(updated)
            _state.value = _state.value.copy(db = updated, message = "Deposit sent to Telegram bot for approval!")
        }
    }

    fun requestWithdraw(method: String, amount: Double, details: Map<String, String>) {
        viewModelScope.launch {
            val fetched = MoonRepository.fetchDb().getOrElse { _state.value.db }
            val user = fetched.users.find { it.id == _state.value.currentUserId } ?: return@launch
            if (amount < fetched.settings.minWithdraw) {
                _state.value = _state.value.copy(message = "Min withdraw is ₹${fetched.settings.minWithdraw.toInt()}")
                return@launch
            }
            if (user.winningBalance < amount) {
                _state.value = _state.value.copy(message = "Insufficient winning balance.")
                return@launch
            }
            val feePct = if (method == "usdt") fetched.settings.usdtFeePercent else 0.0
            val fee = (amount * feePct) / 100.0
            val net = amount - fee
            val estUsdt = if (method == "usdt") net / fetched.settings.usdtRateInr else 0.0
            val tx = Tx(
                id = MoonRepository.newId("tx"),
                userId = user.id,
                type = "withdraw",
                method = method,
                amount = amount,
                fee = fee,
                netAmount = net,
                estUsdt = estUsdt,
                status = "pending",
                note = if (method == "usdt") "USDT TRC20 (2% fee)" else "${method.uppercase()} withdrawal",
                details = details,
                createdAt = MoonRepository.nowIso()
            )
            val updated = fetched.copy(
                users = fetched.users.map { if (it.id == user.id) it.copy(winningBalance = it.winningBalance - amount) else it },
                transactions = listOf(tx) + fetched.transactions
            )
            MoonRepository.saveDb(updated)
            _state.value = _state.value.copy(db = updated, message = "Withdrawal request submitted!")
        }
    }

    fun updateProfile(name: String, ffUid: String, ffIgn: String) {
        viewModelScope.launch {
            val uid = _state.value.currentUserId ?: return@launch
            val cleanName = name.trim()
            val cleanUid = ffUid.trim()
            val cleanIgn = ffIgn.trim()

            // Save locally immediately so UI never flickers back
            prefs.edit()
                .putString("ff_uid_$uid", cleanUid)
                .putString("ff_ign_$uid", cleanIgn)
                .apply()

            val localUpdated = _state.value.db.copy(
                users = _state.value.db.users.map {
                    if (it.id == uid) it.copy(
                        name = cleanName.ifBlank { it.name },
                        ffUid = cleanUid.ifBlank { it.ffUid },
                        ffIgn = cleanIgn
                    ) else it
                }
            )
            _state.value = _state.value.copy(db = localUpdated)

            // Fetch latest Firebase state, merge ONLY this user's profile fields, then persist permanently
            val fetched = MoonRepository.fetchDb().getOrElse { localUpdated }
            val merged = fetched.copy(
                users = fetched.users.map {
                    if (it.id == uid) it.copy(
                        name = cleanName.ifBlank { it.name },
                        ffUid = cleanUid.ifBlank { it.ffUid },
                        ffIgn = cleanIgn
                    ) else it
                }
            )
            val saveRes = MoonRepository.saveDb(merged)
            _state.value = _state.value.copy(
                db = merged,
                message = if (saveRes.isSuccess) "Free Fire ID saved permanently!" else "Saved locally (sync pending)."
            )
        }
    }

    // --- ADMIN ACTIONS ---
    fun createTournament(t: Tournament) {
        viewModelScope.launch {
            val fetched = MoonRepository.fetchDb().getOrElse { _state.value.db }
            val updated = fetched.copy(tournaments = listOf(t.copy(id = MoonRepository.newId("t"))) + fetched.tournaments)
            MoonRepository.saveDb(updated)
            _state.value = _state.value.copy(db = updated, message = "Tournament created!")
        }
    }

    fun updateTournament(t: Tournament) {
        viewModelScope.launch {
            val fetched = MoonRepository.fetchDb().getOrElse { _state.value.db }
            val updated = fetched.copy(
                tournaments = fetched.tournaments.map { existing ->
                    if (existing.id == t.id) t.copy(joinedUsers = existing.joinedUsers) else existing
                }
            )
            MoonRepository.saveDb(updated)
            _state.value = _state.value.copy(db = updated, message = "Tournament updated!")
        }
    }

    fun deleteTournament(id: String) {
        viewModelScope.launch {
            val fetched = MoonRepository.fetchDb().getOrElse { _state.value.db }
            val updated = fetched.copy(tournaments = fetched.tournaments.filterNot { it.id == id })
            MoonRepository.saveDb(updated)
            _state.value = _state.value.copy(db = updated, message = "Tournament deleted.")
        }
    }

    fun deleteAllTournaments() {
        viewModelScope.launch {
            val fetched = MoonRepository.fetchDb().getOrElse { _state.value.db }
            val updated = fetched.copy(tournaments = emptyList())
            MoonRepository.saveDb(updated)
            _state.value = _state.value.copy(db = updated, message = "All tournaments deleted!")
        }
    }

    fun setUserBlocked(userId: String, blocked: Boolean) {
        viewModelScope.launch {
            val fetched = MoonRepository.fetchDb().getOrElse { _state.value.db }
            val updated = fetched.copy(
                users = fetched.users.map {
                    if (it.id == userId && it.role != "admin") it.copy(isBlocked = blocked) else it
                }
            )
            MoonRepository.saveDb(updated)
            _state.value = _state.value.copy(
                db = updated,
                message = if (blocked) "User blocked!" else "User unblocked!"
            )
        }
    }

    fun processDeposit(txId: String, approve: Boolean) {
        viewModelScope.launch {
            val fetched = MoonRepository.fetchDb().getOrElse { _state.value.db }
            val tx = fetched.transactions.find { it.id == txId && it.status == "pending" } ?: return@launch
            val notif = AppNotification(
                id = MoonRepository.newId("n"),
                userId = tx.userId,
                title = if (approve) "Deposit Approved" else "Deposit Cancelled",
                message = if (approve) "₹${tx.amount} added to your wallet!" else "Payment not received for ₹${tx.amount}.",
                type = if (approve) "success" else "error",
                createdAt = MoonRepository.nowIso()
            )
            val updated = fetched.copy(
                users = if (approve) fetched.users.map {
                    if (it.id == tx.userId) it.copy(depositBalance = it.depositBalance + tx.amount) else it
                } else fetched.users,
                transactions = fetched.transactions.map {
                    if (it.id == txId) it.copy(
                        status = if (approve) "approved" else "rejected",
                        note = if (approve) "Approved by Admin" else "Payment not received"
                    ) else it
                },
                notifications = listOf(notif) + fetched.notifications
            )
            MoonRepository.saveDb(updated)
            _state.value = _state.value.copy(db = updated, message = if (approve) "Deposit approved!" else "Deposit cancelled.")
        }
    }

    fun processWithdraw(txId: String, approve: Boolean, redeemCode: String = "") {
        viewModelScope.launch {
            val fetched = MoonRepository.fetchDb().getOrElse { _state.value.db }
            val tx = fetched.transactions.find { it.id == txId && it.status == "pending" } ?: return@launch
            val notif = AppNotification(
                id = MoonRepository.newId("n"),
                userId = tx.userId,
                title = if (approve) "Withdrawal Approved" else "Withdrawal Refunded",
                message = if (approve) "Payout of ₹${tx.netAmount} approved!" else "₹${tx.amount} refunded to winning balance.",
                type = if (approve) "success" else "error",
                createdAt = MoonRepository.nowIso()
            )
            val updated = fetched.copy(
                users = if (!approve) fetched.users.map {
                    if (it.id == tx.userId) it.copy(winningBalance = it.winningBalance + tx.amount) else it
                } else fetched.users,
                transactions = fetched.transactions.map {
                    if (it.id == txId) it.copy(
                        status = if (approve) "approved" else "rejected",
                        redeemCode = redeemCode.trim().ifBlank { it.redeemCode }
                    ) else it
                },
                notifications = listOf(notif) + fetched.notifications
            )
            MoonRepository.saveDb(updated)
            _state.value = _state.value.copy(db = updated, message = if (approve) "Withdrawal approved!" else "Refunded.")
        }
    }

    fun sendNotification(targetUserId: String, title: String, message: String) {
        viewModelScope.launch {
            val fetched = MoonRepository.fetchDb().getOrElse { _state.value.db }
            val targets = if (targetUserId == "all") {
                fetched.users.filter { it.role != "admin" }
            } else {
                fetched.users.filter { it.id == targetUserId }
            }
            if (targets.isEmpty()) {
                _state.value = _state.value.copy(message = "No target users.")
                return@launch
            }
            val newNotifs = targets.map { u ->
                AppNotification(
                    id = MoonRepository.newId("n"),
                    userId = u.id,
                    title = title.ifBlank { "Moon Tournament" },
                    message = message.trim(),
                    type = "info",
                    createdAt = MoonRepository.nowIso()
                )
            }
            val updated = fetched.copy(notifications = newNotifs + fetched.notifications)
            MoonRepository.saveDb(updated)
            _state.value = _state.value.copy(db = updated, message = "Sent to ${targets.size} user(s)!")
        }
    }

    fun adjustBalance(userId: String, winning: Boolean, delta: Double) {
        viewModelScope.launch {
            val fetched = MoonRepository.fetchDb().getOrElse { _state.value.db }
            val updated = fetched.copy(
                users = fetched.users.map {
                    if (it.id == userId) {
                        if (winning) it.copy(winningBalance = (it.winningBalance + delta).coerceAtLeast(0.0))
                        else it.copy(depositBalance = (it.depositBalance + delta).coerceAtLeast(0.0))
                    } else it
                }
            )
            MoonRepository.saveDb(updated)
            _state.value = _state.value.copy(db = updated, message = "Balance updated!")
        }
    }

    fun updateSettings(settings: AppSettings) {
        viewModelScope.launch {
            val fetched = MoonRepository.fetchDb().getOrElse { _state.value.db }
            val updated = fetched.copy(settings = settings)
            val res = MoonRepository.saveDb(updated)
            _state.value = _state.value.copy(
                db = updated,
                message = if (res.isSuccess) "Payment settings & QR saved!" else "Save failed."
            )
        }
    }
}

