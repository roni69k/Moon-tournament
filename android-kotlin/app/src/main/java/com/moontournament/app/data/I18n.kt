package com.moontournament.app.data

object I18n {
    private val strings = mapOf(
        "en" to mapOf(
            "login" to "Login",
            "signup" to "Sign Up",
            "adminLogin" to "Admin Login",
            "home" to "Home",
            "matches" to "Matches",
            "wallet" to "Wallet",
            "profile" to "Profile",
            "admin" to "Admin",
            "deposit" to "Deposit",
            "withdraw" to "Withdraw",
            "totalBalance" to "Total Balance",
            "depositBalance" to "Deposit Balance",
            "winningBalance" to "Winning Balance",
            "joinNow" to "Join Now",
            "joined" to "Joined",
            "full" to "Full",
            "prizePool" to "Prize",
            "perKill" to "Per Kill",
            "entry" to "Entry",
            "free" to "FREE",
            "roomId" to "Room ID",
            "password" to "Password",
            "txHistory" to "Transactions",
            "sendAlert" to "Send Notification",
            "logout" to "Logout"
        ),
        "hi" to mapOf(
            "login" to "लॉगिन",
            "signup" to "साइन अप",
            "adminLogin" to "एडमिन लॉगिन",
            "home" to "होम",
            "matches" to "मेरे मैच",
            "wallet" to "वॉलेट",
            "profile" to "प्रोफ़ाइल",
            "admin" to "एडमिन",
            "deposit" to "डिपॉज़िट",
            "withdraw" to "निकासी",
            "totalBalance" to "कुल बैलेंस",
            "depositBalance" to "डिपॉज़िट बैलेंस",
            "winningBalance" to "विनिंग बैलेंस",
            "joinNow" to "जॉइन करें",
            "joined" to "जॉइन किया",
            "full" to "फुल",
            "prizePool" to "प्राइज़",
            "perKill" to "प्रति किल",
            "entry" to "एंट्री",
            "free" to "फ्री",
            "roomId" to "रूम ID",
            "password" to "पासवर्ड",
            "txHistory" to "लेनदेन",
            "sendAlert" to "नोटिफिकेशन भेजें",
            "logout" to "लॉगआउट"
        ),
        "bn" to mapOf(
            "login" to "লগইন",
            "signup" to "সাইন আপ",
            "adminLogin" to "অ্যাডমিন লগইন",
            "home" to "হোম",
            "matches" to "আমার ম্যাচ",
            "wallet" to "ওয়ালেট",
            "profile" to "প্রোফাইল",
            "admin" to "অ্যাডমিন",
            "deposit" to "ডিপোজিট",
            "withdraw" to "উইথড্র",
            "totalBalance" to "মোট ব্যালেন্স",
            "depositBalance" to "ডিপোজিট ব্যালেন্স",
            "winningBalance" to "উইনিং ব্যালেন্স",
            "joinNow" to "জয়েন করুন",
            "joined" to "জয়েনড",
            "full" to "ফুল",
            "prizePool" to "প্রাইজ",
            "perKill" to "প্রতি কিল",
            "entry" to "এন্ট্রি",
            "free" to "ফ্রি",
            "roomId" to "রুম ID",
            "password" to "পাসওয়ার্ড",
            "txHistory" to "লেনদেন",
            "sendAlert" to "নোটিফিকেশন পাঠান",
            "logout" to "লগআউট"
        )
    )

    fun t(lang: String, key: String): String {
        return strings[lang]?.get(key) ?: strings["en"]?.get(key) ?: key
    }
}

