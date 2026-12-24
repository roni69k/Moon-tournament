package com.moontournament.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

object MoonRepository {
    const val FIREBASE_URL =
        "https://moon-tournament-default-rtdb.asia-southeast1.firebasedatabase.app/moon_tournament.json"

    fun nowIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    fun newId(prefix: String): String =
        "${prefix}_${System.currentTimeMillis().toString(36)}_${UUID.randomUUID().toString().take(4)}"

    suspend fun fetchDb(): Result<DbState> = withContext(Dispatchers.IO) {
        try {
            val url = URL("$FIREBASE_URL?_ts=${System.currentTimeMillis()}")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10000
                readTimeout = 10000
                useCaches = false
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = BufferedReader(InputStreamReader(stream)).use { it.readText() }
            conn.disconnect()
            if (code !in 200..299) {
                return@withContext Result.failure(Exception("HTTP $code"))
            }
            if (body.isBlank() || body.trim() == "null") {
                return@withContext Result.success(DbState())
            }
            Result.success(parseDb(JSONObject(body)))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveDb(state: DbState): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val url = URL(FIREBASE_URL)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "PUT"
                connectTimeout = 10000
                readTimeout = 10000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
            OutputStreamWriter(conn.outputStream).use { it.write(toJson(state).toString()) }
            val code = conn.responseCode
            conn.disconnect()
            if (code in 200..299) Result.success(Unit)
            else Result.failure(Exception("Firebase PUT HTTP $code"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseDb(obj: JSONObject): DbState {
        val sObj = obj.optJSONObject("settings") ?: JSONObject()
        val settings = AppSettings(
            upiId = sObj.optString("upiId", "BHARATPE2N0P0P1H6R03068@unitype"),
            upiQrBase64 = sObj.optString("upiQrBase64", ""),
            usdtAddress = sObj.optString("usdtAddress", "TQn9Y2khEsLJW1ChVWFMSMeRDow5KcbLSE"),
            usdtRateInr = sObj.optDouble("usdtRateInr", 84.0),
            usdtFeePercent = sObj.optDouble("usdtFeePercent", 2.0),
            minDeposit = sObj.optDouble("minDeposit", 10.0),
            minWithdraw = sObj.optDouble("minWithdraw", 50.0),
            announcement = sObj.optString("announcement", "Welcome to Moon Tournament!")
        )

        val users = mutableListOf<User>()
        extractArray(obj, "users").forEach { u ->
            users.add(
                User(
                    id = u.optString("id"),
                    username = u.optString("username"),
                    password = u.optString("password"),
                    name = u.optString("name", u.optString("username")),
                    ffUid = u.optString("ffUid", "0000000000"),
                    ffIgn = u.optString("ffIgn", ""),
                    role = u.optString("role", "player"),
                    depositBalance = u.optDouble("depositBalance", 0.0),
                    winningBalance = u.optDouble("winningBalance", 0.0),
                    isBlocked = u.optBoolean("isBlocked", false),
                    createdAt = u.optString("createdAt", "")
                )
            )
        }

        val tournaments = mutableListOf<Tournament>()
        extractArray(obj, "tournaments").forEach { t ->
            val joined = mutableListOf<String>()
            val jArr = t.optJSONArray("joinedUsers")
            if (jArr != null) {
                for (i in 0 until jArr.length()) {
                    val v = jArr.optString(i)
                    if (v.isNotBlank()) joined.add(v)
                }
            } else {
                val jObj = t.optJSONObject("joinedUsers")
                if (jObj != null) {
                    jObj.keys().forEach { k ->
                        val v = jObj.optString(k)
                        if (v.isNotBlank()) joined.add(v)
                    }
                }
            }
            tournaments.add(
                Tournament(
                    id = t.optString("id"),
                    title = t.optString("title"),
                    map = t.optString("map", "Bermuda"),
                    mode = t.optString("mode", "Solo"),
                    status = t.optString("status", "upcoming"),
                    entryFee = t.optDouble("entryFee", 0.0),
                    prizePool = t.optDouble("prizePool", 0.0),
                    perKill = t.optDouble("perKill", 0.0),
                    maxSlots = t.optInt("maxSlots", 48),
                    joinedUsers = joined,
                    startTime = t.optString("startTime", ""),
                    roomId = t.optString("roomId", ""),
                    roomPass = t.optString("roomPass", ""),
                    rules = t.optString("rules", "")
                )
            )
        }

        val transactions = mutableListOf<Tx>()
        extractArray(obj, "transactions").forEach { tx ->
            val detailsMap = mutableMapOf<String, String>()
            val dObj = tx.optJSONObject("details")
            dObj?.keys()?.forEach { k -> detailsMap[k] = dObj.optString(k, "") }
            transactions.add(
                Tx(
                    id = tx.optString("id"),
                    userId = tx.optString("userId"),
                    type = tx.optString("type"),
                    method = tx.optString("method", "upi"),
                    amount = tx.optDouble("amount", 0.0),
                    fee = tx.optDouble("fee", 0.0),
                    netAmount = tx.optDouble("netAmount", tx.optDouble("amount", 0.0)),
                    estUsdt = tx.optDouble("estUsdt", 0.0),
                    ref = tx.optString("ref", ""),
                    status = tx.optString("status", "pending"),
                    note = tx.optString("note", ""),
                    redeemCode = tx.optString("redeemCode", ""),
                    details = detailsMap,
                    createdAt = tx.optString("createdAt", "")
                )
            )
        }

        val notifications = mutableListOf<AppNotification>()
        extractArray(obj, "notifications").forEach { n ->
            notifications.add(
                AppNotification(
                    id = n.optString("id"),
                    userId = n.optString("userId"),
                    title = n.optString("title", "Moon Tournament"),
                    message = n.optString("message", ""),
                    type = n.optString("type", "info"),
                    read = n.optBoolean("read", false),
                    createdAt = n.optString("createdAt", "")
                )
            )
        }

        return DbState(settings, users, tournaments, transactions, notifications)
    }

    private fun extractArray(parent: JSONObject, key: String): List<JSONObject> {
        val list = mutableListOf<JSONObject>()
        val arr = parent.optJSONArray(key)
        if (arr != null) {
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { list.add(it) }
        } else {
            val obj = parent.optJSONObject(key)
            obj?.keys()?.forEach { k -> obj.optJSONObject(k)?.let { list.add(it) } }
        }
        return list
    }

    private fun toJson(state: DbState): JSONObject {
        val root = JSONObject()
        root.put(
            "settings",
            JSONObject().apply {
                put("upiId", state.settings.upiId)
                put("upiQrBase64", state.settings.upiQrBase64)
                put("usdtAddress", state.settings.usdtAddress)
                put("usdtRateInr", state.settings.usdtRateInr)
                put("usdtFeePercent", state.settings.usdtFeePercent)
                put("minDeposit", state.settings.minDeposit)
                put("minWithdraw", state.settings.minWithdraw)
                put("announcement", state.settings.announcement)
                put("telegramEnabled", true)
            }
        )

        val uArr = JSONArray()
        state.users.forEach { u ->
            uArr.put(JSONObject().apply {
                put("id", u.id)
                put("username", u.username)
                put("password", u.password)
                put("name", u.name)
                put("ffUid", u.ffUid)
                put("ffIgn", u.ffIgn)
                put("role", u.role)
                put("depositBalance", u.depositBalance)
                put("winningBalance", u.winningBalance)
                put("isBlocked", u.isBlocked)
                put("createdAt", u.createdAt)
            })
        }
        root.put("users", uArr)

        val tArr = JSONArray()
        state.tournaments.forEach { t ->
            tArr.put(JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                put("map", t.map)
                put("mode", t.mode)
                put("status", t.status)
                put("entryFee", t.entryFee)
                put("prizePool", t.prizePool)
                put("perKill", t.perKill)
                put("maxSlots", t.maxSlots)
                put("joinedUsers", JSONArray(t.joinedUsers))
                put("startTime", t.startTime)
                put("roomId", t.roomId)
                put("roomPass", t.roomPass)
                put("rules", t.rules)
            })
        }
        root.put("tournaments", tArr)

        val txArr = JSONArray()
        state.transactions.forEach { tx ->
            txArr.put(JSONObject().apply {
                put("id", tx.id)
                put("userId", tx.userId)
                put("type", tx.type)
                put("method", tx.method)
                put("amount", tx.amount)
                put("fee", tx.fee)
                put("netAmount", tx.netAmount)
                if (tx.estUsdt > 0.0) put("estUsdt", tx.estUsdt)
                put("ref", tx.ref)
                put("status", tx.status)
                put("note", tx.note)
                put("redeemCode", tx.redeemCode)
                if (tx.details.isNotEmpty()) put("details", JSONObject(tx.details))
                put("createdAt", tx.createdAt)
            })
        }
        root.put("transactions", txArr)

        val nArr = JSONArray()
        state.notifications.take(200).forEach { n ->
            nArr.put(JSONObject().apply {
                put("id", n.id)
                put("userId", n.userId)
                put("title", n.title)
                put("message", n.message)
                put("type", n.type)
                put("read", n.read)
                put("createdAt", n.createdAt)
            })
        }
        root.put("notifications", nArr)
        return root
    }
}

