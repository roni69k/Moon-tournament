(function () {
  const LANG_KEY = 'moon_tournament_lang';

  const translations = {
    en: {
      appSubtitle: 'Free Fire Esports Arena',
      login: 'Login',
      register: 'Sign Up',
      adminLogin: 'Admin Login',
      usernameOrPhone: 'Phone Number or Username',
      password: 'Password',
      loginBtn: 'Sign In to Arena',
      fullName: 'Full Name',
      ffUid: 'Free Fire UID',
      ffIgn: 'Free Fire In-Game Name (IGN)',
      createAccount: 'Create Account',
      demoAccounts: 'Quick Demo Accounts',
      playerDemo: 'Player',
      adminDemo: 'Admin',
      localDbNote: 'No Google login required • Local DB active (Online DB ready)',

      navHome: 'Home',
      navMatches: 'My Matches',
      navWallet: 'Wallet',
      navProfile: 'Profile',
      navAdmin: 'Admin',

      heroBadge: 'FREE FIRE ESPORTS',
      heroTitle: 'Compete Under the Moon. Win Big Daily.',
      heroDesc: 'Join Solo, Duo & Squad custom rooms. Instant Room ID drop & fast payouts via UPI, Redeem Code, Bank & USDT.',
      depositFunds: 'Add Money',
      viewMyMatches: 'My Matches',
      liveNow: 'Live',
      upcoming: 'Upcoming',
      totalPrize: 'Prize Pool',

      filterAll: 'All',
      statusLive: 'Live',
      statusUpcoming: 'Upcoming',
      statusCompleted: 'Completed',

      entry: 'Entry',
      prizePool: 'Prize Pool',
      perKill: 'Per Kill',
      slotsLeft: 'Slots',
      joinNow: 'Join Now',
      joined: 'Joined',
      full: 'Full',
      details: 'Details',
      free: 'FREE',
      roomId: 'Room ID',
      roomPass: 'Password',
      roomPending: 'Room ID & Password will appear here before match starts.',
      copy: 'Copy',
      copied: 'Copied!',

      myMatchesTitle: 'My Joined Matches',
      myMatchesSub: 'View Room ID & Password once released by admin.',
      noMatchesYet: 'You have not joined any tournaments yet. Browse Home to join your first match!',

      walletTitle: 'My Wallet',
      walletSub: 'Deposit funds or withdraw winnings instantly via 4 methods.',
      totalBalance: 'Total Balance',
      depositBtn: '+ Deposit',
      withdrawBtn: 'Withdraw',
      depositBalance: 'Deposit Balance',
      depositBalanceHint: 'Used to join tournaments',
      winningBalance: 'Winning Balance',
      winningBalanceHint: 'Eligible for withdrawal',
      withdrawMethodsTitle: 'Available Withdrawal Methods',
      methodUpi: 'UPI Transfer',
      methodRedeem: 'Google Play Redeem Code',
      methodBank: 'Bank Transfer',
      methodUsdt: 'USDT TRC20',
      zeroFee: '0% Fee',
      usdtFeeTag: '2% Fee',
      txHistory: 'Transaction History',
      noTxYet: 'No transactions yet.',

      profileTitle: 'Player Profile',
      profileSub: 'Manage your Free Fire details & app preferences.',
      saveProfile: 'Save Changes',
      languageSetting: 'App Language',
      languageSettingSub: 'Choose your preferred language for Moon Tournament.',
      appInfo: 'Rules & Support',
      rule1: 'No hacks, scripts, or emulators allowed in mobile lobbies.',
      rule2: 'Room ID & Password appear in My Matches 15 minutes before start.',
      rule3: 'Withdrawals via UPI, Redeem Code & Bank have 0% fee.',
      rule4: 'USDT TRC20 withdrawals include a 2% network/processing fee.',

      adminTitle: 'Admin Control Panel',
      adminSub: 'Create tournaments, manage deposits, withdrawals, users & database.',
      createTournament: '+ Create Tournament',
      adminTabTournaments: 'Tournaments',
      adminTabDeposits: 'Deposits',
      adminTabWithdrawals: 'Withdrawals',
      adminTabUsers: 'Users',
      adminTabNotifications: 'Notifications',
      adminTabSettings: 'Settings & DB',

      depositTitle: 'Deposit Funds',
      payToUpi: 'Pay to UPI ID:',
      depUpiHint: 'Send payment via GPay / PhonePe / Paytm and enter the 12-digit UTR number below.',
      sendUsdtTo: 'Send USDT (TRC20) to:',
      amountInr: 'Amount (₹ INR)',
      utrRef: 'UTR / Transaction Reference ID',
      txHash: 'TRC20 TX Hash',
      depApprovalNote: 'Deposit requests are verified and approved by Admin. (Login as admin to approve instantly in demo mode.)',
      submitDeposit: 'Submit Deposit Request',

      withdrawTitle: 'Withdraw Funds',
      availableWinning: 'Available Winning Balance:',
      selectWithdrawMethod: 'Select Withdrawal Method',
      upiId: 'UPI ID',
      accountHolderName: 'Account Holder Name',
      redeemContact: 'Email or WhatsApp Number (for Redeem Code)',
      redeemHint: 'Your Google Play Redeem Code will also appear directly in your Transaction History once approved by Admin.',
      bankName: 'Bank Name',
      accountNumber: 'Account Number',
      ifscCode: 'IFSC Code',
      usdtAddress: 'USDT TRC20 Wallet Address',
      grossAmount: 'Gross Amount',
      usdtChargeLabel: 'USDT Withdrawal Charge (2%)',
      netPayout: 'Net Payout',
      estUsdt: 'Estimated USDT (TRC20)',
      submitWithdraw: 'Request Withdrawal',

      tourneyTitle: 'Tournament Title',
      mapLabel: 'Map',
      modeLabel: 'Mode',
      statusLabel: 'Status',
      maxSlots: 'Max Slots',
      entryFee: 'Entry Fee (₹)',
      scheduleLabel: 'Date & Time',
      rulesLabel: 'Rules / Notes',
      saveTournament: 'Save Tournament'
    },

    hi: {
      appSubtitle: 'फ्री फायर ईस्पोर्ट्स एरीना',
      login: 'लॉगिन',
      register: 'साइन अप',
      adminLogin: 'एडमिन लॉगिन',
      usernameOrPhone: 'फोन नंबर या यूज़रनेम',
      password: 'पासवर्ड',
      loginBtn: 'लॉगिन करें',
      fullName: 'पूरा नाम',
      ffUid: 'फ्री फायर UID',
      ffIgn: 'फ्री फायर गेम नाम (IGN)',
      createAccount: 'अकाउंट बनाएं',
      demoAccounts: 'डेमो अकाउंट्स',
      playerDemo: 'खिलाड़ी',
      adminDemo: 'एडमिन',
      localDbNote: 'बिना Google लॉगिन • लोकल DB सक्रिय (ऑनलाइन DB तैयार)',

      navHome: 'होम',
      navMatches: 'मेरे मैच',
      navWallet: 'वॉलेट',
      navProfile: 'प्रोफ़ाइल',
      navAdmin: 'एडमिन',

      heroBadge: 'फ्री फायर ईस्पोर्ट्स',
      heroTitle: 'मून टूर्नामेंट में खेलें। रोज़ बड़ा जीतें।',
      heroDesc: 'Solo, Duo और Squad कस्टम रूम में शामिल हों। तुरंत रूम ID और UPI, रिडीम कोड, बैंक व USDT से तेज़ पेआउट।',
      depositFunds: 'पैसे जोड़ें',
      viewMyMatches: 'मेरे मैच',
      liveNow: 'लाइव',
      upcoming: 'आगामी',
      totalPrize: 'प्राइज़ पूल',

      filterAll: 'सभी',
      statusLive: 'लाइव',
      statusUpcoming: 'आगामी',
      statusCompleted: 'पूरा हुआ',

      entry: 'एंट्री',
      prizePool: 'प्राइज़ पूल',
      perKill: 'प्रति किल',
      slotsLeft: 'स्लॉट',
      joinNow: 'जॉइन करें',
      joined: 'जॉइन किया',
      full: 'फुल',
      details: 'विवरण',
      free: 'फ्री',
      roomId: 'रूम ID',
      roomPass: 'पासवर्ड',
      roomPending: 'मैच शुरू होने से पहले रूम ID और पासवर्ड यहाँ दिखेंगे।',
      copy: 'कॉपी',
      copied: 'कॉपी हुआ!',

      myMatchesTitle: 'मेरे जॉइन किए मैच',
      myMatchesSub: 'एडमिन द्वारा रिलीज़ करने पर रूम ID और पासवर्ड देखें।',
      noMatchesYet: 'आपने अभी तक कोई टूर्नामेंट जॉइन नहीं किया है। होम पर जाकर मैच जॉइन करें!',

      walletTitle: 'मेरा वॉलेट',
      walletSub: 'पैसे जोड़ें या 4 तरीकों से तुरंत जीत की राशि निकालें।',
      totalBalance: 'कुल बैलेंस',
      depositBtn: '+ डिपॉज़िट',
      withdrawBtn: 'निकासी',
      depositBalance: 'डिपॉज़िट बैलेंस',
      depositBalanceHint: 'टूर्नामेंट जॉइन करने के लिए',
      winningBalance: 'विनिंग बैलेंस',
      winningBalanceHint: 'निकासी के लिए उपलब्ध',
      withdrawMethodsTitle: 'उपलब्ध निकासी विकल्प',
      methodUpi: 'UPI ट्रांसफर',
      methodRedeem: 'गूगल प्ले रिडीम कोड',
      methodBank: 'बैंक ट्रांसफर',
      methodUsdt: 'USDT TRC20',
      zeroFee: '0% शुल्क',
      usdtFeeTag: '2% शुल्क',
      txHistory: 'लेनदेन इतिहास',
      noTxYet: 'अभी कोई लेनदेन नहीं है।',

      profileTitle: 'खिलाड़ी प्रोफ़ाइल',
      profileSub: 'अपनी फ्री फायर जानकारी और भाषा बदलें।',
      saveProfile: 'बदलाव सेव करें',
      languageSetting: 'ऐप की भाषा',
      languageSettingSub: 'मून टूर्नामेंट के लिए अपनी पसंदीदा भाषा चुनें।',
      appInfo: 'नियम और सहायता',
      rule1: 'मोबाइल लॉबी में हैक, स्क्रिप्ट या एमुलेटर की अनुमति नहीं है।',
      rule2: 'रूम ID और पासवर्ड मैच से 15 मिनट पहले दिखते हैं।',
      rule3: 'UPI, रिडीम कोड और बैंक निकासी पर 0% शुल्क है।',
      rule4: 'USDT TRC20 निकासी पर 2% शुल्क लगता है।',

      adminTitle: 'एडमिन कंट्रोल पैनल',
      adminSub: 'टूर्नामेंट बनाएं, डिपॉज़िट, निकासी, यूज़र और डेटाबेस मैनेज करें।',
      createTournament: '+ नया टूर्नामेंट',
      adminTabTournaments: 'टूर्नामेंट',
      adminTabDeposits: 'डिपॉज़िट',
      adminTabWithdrawals: 'निकासी',
      adminTabUsers: 'यूज़र्स',
      adminTabNotifications: 'नोटिफिकेशन',
      adminTabSettings: 'सेटिंग्स और DB',

      depositTitle: 'पैसे डिपॉज़िट करें',
      payToUpi: 'इस UPI ID पर भेजें:',
      depUpiHint: 'GPay / PhonePe / Paytm से भुगतान करें और नीचे 12 अंकों का UTR नंबर डालें।',
      sendUsdtTo: 'इस पते पर USDT (TRC20) भेजें:',
      amountInr: 'राशि (₹ INR)',
      utrRef: 'UTR / रेफरेंस नंबर',
      txHash: 'TRC20 TX हैश',
      depApprovalNote: 'डिपॉज़िट अनुरोध एडमिन द्वारा सत्यापित किया जाएगा। (डेमो के लिए एडमिन से लॉगिन कर अप्रूव करें।)',
      submitDeposit: 'डिपॉज़िट अनुरोध भेजें',

      withdrawTitle: 'पैसे निकालें (Withdraw)',
      availableWinning: 'उपलब्ध विनिंग बैलेंस:',
      selectWithdrawMethod: 'निकासी का तरीका चुनें',
      upiId: 'UPI ID',
      accountHolderName: 'खाताधारक का नाम',
      redeemContact: 'ईमेल या व्हाट्सएप नंबर (रिडीम कोड के लिए)',
      redeemHint: 'एडमिन द्वारा अप्रूव होते ही गूगल प्ले रिडीम कोड आपके लेनदेन इतिहास में दिख जाएगा।',
      bankName: 'बैंक का नाम',
      accountNumber: 'खाता संख्या',
      ifscCode: 'IFSC कोड',
      usdtAddress: 'USDT TRC20 वॉलेट पता',
      grossAmount: 'कुल राशि',
      usdtChargeLabel: 'USDT निकासी शुल्क (2%)',
      netPayout: 'शुद्ध भुगतान',
      estUsdt: 'अनुमानित USDT (TRC20)',
      submitWithdraw: 'निकासी अनुरोध भेजें',

      tourneyTitle: 'टूर्नामेंट का नाम',
      mapLabel: 'मैप',
      modeLabel: 'मोड',
      statusLabel: 'स्थिति',
      maxSlots: 'अधिकतम स्लॉट',
      entryFee: 'एंट्री फीस (₹)',
      scheduleLabel: 'तारीख और समय',
      rulesLabel: 'नियम / नोट्स',
      saveTournament: 'टूर्नामेंट सेव करें'
    },

    bn: {
      appSubtitle: 'ফ্রি ফায়ার ইস্পোর্টস এরিনা',
      login: 'লগইন',
      register: 'সাইন আপ',
      adminLogin: 'অ্যাডমিন লগইন',
      usernameOrPhone: 'ফোন নম্বর বা ইউজারনেম',
      password: 'পাসওয়ার্ড',
      loginBtn: 'লগইন করুন',
      fullName: 'পুরো নাম',
      ffUid: 'ফ্রি ফায়ার UID',
      ffIgn: 'ফ্রি ফায়ার গেম নাম (IGN)',
      createAccount: 'অ্যাকাউন্ট তৈরি করুন',
      demoAccounts: 'ডেমো অ্যাকাউন্ট',
      playerDemo: 'প্লেয়ার',
      adminDemo: 'অ্যাডমিন',
      localDbNote: 'Google লগইন ছাড়াই • লোকাল DB সক্রিয় (অনলাইন DB প্রস্তুত)',

      navHome: 'হোম',
      navMatches: 'আমার ম্যাচ',
      navWallet: 'ওয়ালেট',
      navProfile: 'প্রোফাইল',
      navAdmin: 'অ্যাডমিন',

      heroBadge: 'ফ্রি ফায়ার ইস্পোর্টস',
      heroTitle: 'মুন টুর্নামেন্টে খেলুন। প্রতিদিন বড় জিতুন।',
      heroDesc: 'Solo, Duo ও Squad কাস্টম রুমে যোগ দিন। তাৎক্ষণিক রুম ID এবং UPI, রিডিম কোড, ব্যাংক ও USDT-তে দ্রুত পেমেন্ট।',
      depositFunds: 'টাকা যোগ করুন',
      viewMyMatches: 'আমার ম্যাচ',
      liveNow: 'লাইভ',
      upcoming: 'আসন্ন',
      totalPrize: 'প্রাইজ পুল',

      filterAll: 'সব',
      statusLive: 'লাইভ',
      statusUpcoming: 'আসন্ন',
      statusCompleted: 'সম্পন্ন',

      entry: 'এন্ট্রি',
      prizePool: 'প্রাইজ পুল',
      perKill: 'প্রতি কিল',
      slotsLeft: 'স্লট',
      joinNow: 'জয়েন করুন',
      joined: 'জয়েন করা হয়েছে',
      full: 'ফুল',
      details: 'বিস্তারিত',
      free: 'ফ্রি',
      roomId: 'রুম ID',
      roomPass: 'পাসওয়ার্ড',
      roomPending: 'ম্যাচ শুরুর আগে রুম ID ও পাসওয়ার্ড এখানে দেখা যাবে।',
      copy: 'কপি',
      copied: 'কপি হয়েছে!',

      myMatchesTitle: 'আমার জয়েন করা ম্যাচ',
      myMatchesSub: 'অ্যাডমিন প্রকাশ করলে রুম ID ও পাসওয়ার্ড দেখুন।',
      noMatchesYet: 'আপনি এখনও কোনো টুর্নামেন্টে জয়েন করেননি। হোম পেজ থেকে ম্যাচ জয়েন করুন!',

      walletTitle: 'আমার ওয়ালেট',
      walletSub: 'টাকা ডিপোজিট করুন অথবা ৪টি মাধ্যমে দ্রুত উইথড্র করুন।',
      totalBalance: 'মোট ব্যালেন্স',
      depositBtn: '+ ডিপোজিট',
      withdrawBtn: 'উইথড্র',
      depositBalance: 'ডিপোজিট ব্যালেন্স',
      depositBalanceHint: 'টুর্নামেন্টে জয়েন করার জন্য',
      winningBalance: 'উইনিং ব্যালেন্স',
      winningBalanceHint: 'উইথড্র করার জন্য উপলব্ধ',
      withdrawMethodsTitle: 'উপলব্ধ উইথড্র মাধ্যম',
      methodUpi: 'UPI ট্রান্সফার',
      methodRedeem: 'গুগল প্লে রিডিম কোড',
      methodBank: 'ব্যাংক ট্রান্সফার',
      methodUsdt: 'USDT TRC20',
      zeroFee: '0% চার্জ',
      usdtFeeTag: '2% চার্জ',
      txHistory: 'লেনদেনের ইতিহাস',
      noTxYet: 'এখনও কোনো লেনদেন হয়নি।',

      profileTitle: 'প্লেয়ার প্রোফাইল',
      profileSub: 'আপনার ফ্রি ফায়ার তথ্য এবং ভাষা পরিবর্তন করুন।',
      saveProfile: 'পরিবর্তন সেভ করুন',
      languageSetting: 'অ্যাপের ভাষা',
      languageSettingSub: 'মুন টুর্নামেন্টের জন্য আপনার পছন্দের ভাষা বেছে নিন।',
      appInfo: 'নিয়ম ও সহায়তা',
      rule1: 'মোবাইল লবিতে হ্যাক, স্ক্রিপ্ট বা এমুলেটর নিষিদ্ধ।',
      rule2: 'ম্যাচ শুরুর ১৫ মিনিট আগে রুম ID ও পাসওয়ার্ড দেওয়া হবে।',
      rule3: 'UPI, রিডিম কোড ও ব্যাংক উইথড্রতে 0% চার্জ।',
      rule4: 'USDT TRC20 উইথড্রতে 2% চার্জ প্রযোজ্য।',

      adminTitle: 'অ্যাডমিন কন্ট্রোল প্যানেল',
      adminSub: 'টুর্নামেন্ট তৈরি, ডিপোজিট, উইথড্র, ইউজার এবং ডেটাবেস পরিচালনা করুন।',
      createTournament: '+ নতুন টুর্নামেন্ট',
      adminTabTournaments: 'টুর্নামেন্ট',
      adminTabDeposits: 'ডিপোজিট',
      adminTabWithdrawals: 'উইথড্র',
      adminTabUsers: 'ইউজার',
      adminTabNotifications: 'নোটিফিকেশন',
      adminTabSettings: 'সেটিংস ও DB',

      depositTitle: 'টাকা ডিপোজিট করুন',
      payToUpi: 'এই UPI ID-তে পাঠান:',
      depUpiHint: 'GPay / PhonePe / Paytm দিয়ে পেমেন্ট করে নিচে ১২ ডিজিটের UTR নম্বর দিন।',
      sendUsdtTo: 'এই অ্যাড্রেসে USDT (TRC20) পাঠান:',
      amountInr: 'পরিমাণ (₹ INR)',
      utrRef: 'UTR / রেফারেন্স নম্বর',
      txHash: 'TRC20 TX হ্যাশ',
      depApprovalNote: 'ডিপোজিট অনুরোধ অ্যাডমিন যাচাই করে অনুমোদন করবেন। (ডেমোর জন্য অ্যাডমিন অ্যাকাউন্ট দিয়ে অনুমোদন করুন।)',
      submitDeposit: 'ডিপোজিট অনুরোধ পাঠান',

      withdrawTitle: 'টাকা উইথড্র করুন',
      availableWinning: 'উপলব্ধ উইনিং ব্যালেন্স:',
      selectWithdrawMethod: 'উইথড্র মাধ্যম নির্বাচন করুন',
      upiId: 'UPI ID',
      accountHolderName: 'অ্যাকাউন্ট হোল্ডারের নাম',
      redeemContact: 'ইমেইল বা হোয়াটসঅ্যাপ নম্বর (রিডিম কোডের জন্য)',
      redeemHint: 'অ্যাডমিন অনুমোদন করলে গুগল প্লে রিডিম কোড সরাসরি আপনার লেনদেনের ইতিহাসে দেখা যাবে।',
      bankName: 'ব্যাংকের নাম',
      accountNumber: 'অ্যাকাউন্ট নম্বর',
      ifscCode: 'IFSC কোড',
      usdtAddress: 'USDT TRC20 ওয়ালেট অ্যাড্রেস',
      grossAmount: 'মোট পরিমাণ',
      usdtChargeLabel: 'USDT উইথড্র চার্জ (2%)',
      netPayout: 'নিট পেমেন্ট',
      estUsdt: 'আনুমানিক USDT (TRC20)',
      submitWithdraw: 'উইথড্র অনুরোধ পাঠান',

      tourneyTitle: 'টুর্নামেন্টের নাম',
      mapLabel: 'ম্যাপ',
      modeLabel: 'মোড',
      statusLabel: 'অবস্থা',
      maxSlots: 'সর্বোচ্চ স্লট',
      entryFee: 'এন্ট্রি ফি (₹)',
      scheduleLabel: 'তারিখ ও সময়',
      rulesLabel: 'নিয়ম / নোট',
      saveTournament: 'টুর্নামেন্ট সেভ করুন'
    }
  };

  let currentLang = localStorage.getItem(LANG_KEY) || 'en';
  if (!translations[currentLang]) currentLang = 'en';

  function t(key) {
    return (translations[currentLang] && translations[currentLang][key]) ||
      translations.en[key] || key;
  }

  function setLang(lang) {
    if (!translations[lang]) return;
    currentLang = lang;
    localStorage.setItem(LANG_KEY, lang);
    document.documentElement.lang = lang;
    applyTranslations();
    window.dispatchEvent(new CustomEvent('moon:langchange', { detail: { lang } }));
  }

  function getLang() {
    return currentLang;
  }

  function applyTranslations() {
    document.querySelectorAll('[data-i18n]').forEach((el) => {
      const key = el.getAttribute('data-i18n');
      if (key) el.textContent = t(key);
    });
    renderSwitchers();
    document.querySelectorAll('[data-set-lang]').forEach((btn) => {
      btn.classList.toggle('active', btn.getAttribute('data-set-lang') === currentLang);
    });
  }

  function renderSwitchers() {
    const langs = [
      { code: 'en', label: 'EN' },
      { code: 'hi', label: 'हिं' },
      { code: 'bn', label: 'বাং' }
    ];
    document.querySelectorAll('[data-lang-switcher]').forEach((wrap) => {
      wrap.innerHTML = langs.map(
        (l) => `<button type="button" class="lang-btn ${l.code === currentLang ? 'active' : ''}" data-lang-pick="${l.code}">${l.label}</button>`
      ).join('');
      wrap.querySelectorAll('[data-lang-pick]').forEach((btn) => {
        btn.addEventListener('click', () => setLang(btn.getAttribute('data-lang-pick')));
      });
    });
  }

  window.MoonI18n = { t, setLang, getLang, applyTranslations };
})();

