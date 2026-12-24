package com.moontournament.app.data

data class AppSettings(
    val upiId: String = "BHARATPE2N0P0P1H6R03068@unitype",
    val upiQrBase64: String = "",
    val usdtAddress: String = "TQn9Y2khEsLJW1ChVWFMSMeRDow5KcbLSE",
    val usdtRateInr: Double = 84.0,
    val usdtFeePercent: Double = 2.0,
    val minDeposit: Double = 10.0,
    val minWithdraw: Double = 50.0,
    val announcement: String = "Welcome to Moon Tournament! Daily Free Fire Custom Rooms."
)

data class User(
    val id: String,
    val username: String,
    val password: String,
    val name: String,
    val ffUid: String = "0000000000",
    val ffIgn: String = "",
    val role: String = "player",
    val depositBalance: Double = 0.0,
    val winningBalance: Double = 0.0,
    val isBlocked: Boolean = false,
    val createdAt: String = ""
) {
    val totalBalance: Double get() = depositBalance + winningBalance
}

data class Tournament(
    val id: String,
    val title: String,
    val map: String = "Bermuda",
    val mode: String = "Solo",
    val status: String = "upcoming",
    val entryFee: Double = 0.0,
    val prizePool: Double = 0.0,
    val perKill: Double = 0.0,
    val maxSlots: Int = 48,
    val joinedUsers: List<String> = emptyList(),
    val startTime: String = "",
    val roomId: String = "",
    val roomPass: String = "",
    val rules: String = ""
)

data class Tx(
    val id: String,
    val userId: String,
    val type: String, // deposit, withdraw, entry, prize, adjustment
    val method: String = "upi",
    val amount: Double = 0.0,
    val fee: Double = 0.0,
    val netAmount: Double = 0.0,
    val estUsdt: Double = 0.0,
    val ref: String = "",
    val status: String = "pending", // pending, approved, rejected
    val note: String = "",
    val redeemCode: String = "",
    val details: Map<String, String> = emptyMap(),
    val createdAt: String = ""
)

data class AppNotification(
    val id: String,
    val userId: String,
    val title: String = "Moon Tournament",
    val message: String = "",
    val type: String = "info",
    val read: Boolean = false,
    val createdAt: String = ""
)

data class DbState(
    val settings: AppSettings = AppSettings(),
    val users: List<User> = emptyList(),
    val tournaments: List<Tournament> = emptyList(),
    val transactions: List<Tx> = emptyList(),
    val notifications: List<AppNotification> = emptyList()
)

