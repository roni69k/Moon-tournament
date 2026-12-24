(function () {
  const DB_KEY = 'moon_tournament_db_v1';
  const SESSION_KEY = 'moon_tournament_session';
  const CLOUD_CFG_KEY = 'moon_tournament_cloud_cfg';

  function uid(prefix) {
    return prefix + '_' + Date.now().toString(36) + '_' + Math.random().toString(36).slice(2, 6);
  }

  function futureIso(hoursFromNow) {
    const d = new Date(Date.now() + hoursFromNow * 3600 * 1000);
    d.setMinutes(0, 0, 0);
    const pad = (n) => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
  }

  function getSeedData() {
    return {
      settings: {
        upiId: 'BHARATPE2N0P0P1H6R03068@unitype',
        upiQrBase64: '',
        usdtAddress: 'TQn9Y2khEsLJW1ChVWFMSMeRDow5KcbLSE',
        usdtRateInr: 84,
        usdtFeePercent: 2,
        minDeposit: 10,
        minWithdraw: 50,
        telegramEnabled: true,
        telegramBridgeUrl: 'http://127.0.0.1:4190',
        announcement: '🔥 Mega Midnight Bermuda Squad Tonight — ₹5,000 Prize Pool! Fast payouts via UPI, Redeem Code, Bank & USDT TRC20.'
      },
      users: [
        {
          id: 'u_admin',
          username: 'admin',
          password: 'admin123',
          name: 'Moon Admin',
          ffUid: '100000001',
          ffIgn: 'MOON×BOSS',
          role: 'admin',
          depositBalance: 5000,
          winningBalance: 2500,
          createdAt: new Date().toISOString()
        },
        {
          id: 'u_player1',
          username: '9876543210',
          password: '1234',
          name: 'Rahul Sharma',
          ffUid: '1984726150',
          ffIgn: 'SHADOW×FF',
          role: 'player',
          depositBalance: 150,
          winningBalance: 420,
          createdAt: new Date().toISOString()
        },
        {
          id: 'u_player2',
          username: '9123456789',
          password: '1234',
          name: 'Arjun Das',
          ffUid: '2839104756',
          ffIgn: 'BENGAL×KING',
          role: 'player',
          depositBalance: 80,
          winningBalance: 160,
          createdAt: new Date().toISOString()
        },
        {
          id: 'u_8768457768',
          username: '8768457768',
          password: '100ksoon',
          name: '8768457768',
          ffUid: '0000000000',
          ffIgn: '',
          role: 'player',
          depositBalance: 0,
          winningBalance: 0,
          createdAt: new Date().toISOString()
        }
      ],
      tournaments: [
        {
          id: 't_bermuda_live',
          title: 'Lunar Bermuda Solo Rush',
          map: 'Bermuda',
          mode: 'Solo',
          status: 'live',
          entryFee: 20,
          prizePool: 1200,
          perKill: 15,
          maxSlots: 48,
          joinedUsers: ['u_player1', 'u_player2'],
          startTime: futureIso(1),
          roomId: '88412093',
          roomPass: 'MOON77',
          rules: 'Mobile players only. No hacks, no teaming, no emulator. Screenshots required for prize claims.'
        },
        {
          id: 't_purgatory_squad',
          title: 'Midnight Purgatory Squad Cup',
          map: 'Purgatory',
          mode: 'Squad',
          status: 'upcoming',
          entryFee: 80,
          prizePool: 5000,
          perKill: 25,
          maxSlots: 48,
          joinedUsers: ['u_player2'],
          startTime: futureIso(5),
          roomId: '',
          roomPass: '',
          rules: 'Squad captain must register with valid FF UID. Room ID drops 15 mins before match.'
        },
        {
          id: 't_kalahari_duo',
          title: 'Desert Kalahari Duo Clash',
          map: 'Kalahari',
          mode: 'Duo',
          status: 'upcoming',
          entryFee: 40,
          prizePool: 2000,
          perKill: 20,
          maxSlots: 48,
          joinedUsers: [],
          startTime: futureIso(12),
          roomId: '',
          roomPass: '',
          rules: 'Classic Battle Royale custom room. Top 3 teams + highest kill reward.'
        },
        {
          id: 't_alpine_free',
          title: 'Moon Practice Free Lobby',
          map: 'Alpine',
          mode: 'Solo',
          status: 'upcoming',
          entryFee: 0,
          prizePool: 200,
          perKill: 5,
          maxSlots: 48,
          joinedUsers: ['u_player1'],
          startTime: futureIso(24),
          roomId: '',
          roomPass: '',
          rules: 'Free entry warm-up match! Great for new players.'
        },
        {
          id: 't_nexterra_done',
          title: 'Eclipse Nexterra Showdown',
          map: 'Nexterra',
          mode: 'Squad',
          status: 'completed',
          entryFee: 50,
          prizePool: 2500,
          perKill: 20,
          maxSlots: 48,
          joinedUsers: ['u_player1', 'u_player2'],
          startTime: futureIso(-6),
          roomId: '55129044',
          roomPass: 'DONE',
          rules: 'Completed tournament. Prizes distributed to winning wallets.'
        }
      ],
      transactions: [
        {
          id: 'tx_seed_1',
          userId: 'u_player1',
          type: 'deposit',
          method: 'upi',
          amount: 150,
          fee: 0,
          netAmount: 150,
          ref: '412398765432',
          status: 'approved',
          note: 'Initial demo deposit',
          createdAt: new Date(Date.now() - 86400000).toISOString()
        },
        {
          id: 'tx_seed_2',
          userId: 'u_player1',
          type: 'prize',
          method: 'match',
          amount: 420,
          fee: 0,
          netAmount: 420,
          ref: 'Eclipse Nexterra Showdown',
          status: 'approved',
          note: 'Rank #2 + 6 kills',
          createdAt: new Date(Date.now() - 43200000).toISOString()
        },
        {
          id: 'tx_seed_3',
          userId: 'u_player2',
          type: 'deposit',
          method: 'upi',
          amount: 100,
          fee: 0,
          netAmount: 100,
          ref: '519087654321',
          status: 'pending',
          note: 'UPI payment submitted',
          createdAt: new Date(Date.now() - 3600000).toISOString()
        },
        {
          id: 'tx_seed_4',
          userId: 'u_player1',
          type: 'withdraw',
          method: 'redeem',
          amount: 100,
          fee: 0,
          netAmount: 100,
          details: { contact: 'rahul@gmail.com' },
          status: 'pending',
          redeemCode: '',
          note: 'Google Play Redeem Code request',
          createdAt: new Date(Date.now() - 1800000).toISOString()
        }
      ]
    };
  }

  let cache = null;

  function load() {
    if (cache) return cache;
    try {
      const raw = localStorage.getItem(DB_KEY);
      if (!raw) {
        cache = getSeedData();
        save();
      } else {
        cache = normalizeDb(JSON.parse(raw));
      }
    } catch (e) {
      cache = getSeedData();
      save();
    }
    return cache;
  }

  function save() {
    try {
      localStorage.setItem(DB_KEY, JSON.stringify(cache));
      syncPushToCloud();
    } catch (e) {
      console.error('MoonDB save error:', e);
    }
  }

  const DEFAULT_CLOUD_CFG = {
    enabled: true,
    firebaseUrl: 'https://moon-tournament-default-rtdb.asia-southeast1.firebasedatabase.app'
  };

  // Optional Free Online Database Adapter (Firebase Realtime Database REST URL)
  function getCloudConfig() {
    try {
      const raw = localStorage.getItem(CLOUD_CFG_KEY);
      if (!raw) return { ...DEFAULT_CLOUD_CFG };
      const parsed = JSON.parse(raw);
      return parsed && parsed.firebaseUrl ? parsed : { ...DEFAULT_CLOUD_CFG };
    } catch {
      return { ...DEFAULT_CLOUD_CFG };
    }
  }

  function setCloudConfig(cfg) {
    localStorage.setItem(CLOUD_CFG_KEY, JSON.stringify(cfg));
  }

  function buildFirebaseEndpoint(url) {
    const clean = (url || '').trim().replace(/\/+$/, '');
    if (!clean) return '';
    return clean.endsWith('.json') ? clean : `${clean}/moon_tournament.json`;
  }

  async function syncPushToCloud() {
    const cfg = getCloudConfig();
    if (!cfg.enabled || !cfg.firebaseUrl) return;
    const endpoint = buildFirebaseEndpoint(cfg.firebaseUrl);
    if (!endpoint) return;
    try {
      // Merge with remote FIRST so the browser can NEVER overwrite an approved/rejected Telegram decision!
      const sep = endpoint.includes('?') ? '&' : '?';
      const getRes = await fetch(`${endpoint}${sep}_ts=${Date.now()}`, { cache: 'no-store' });
      const remote = getRes.ok ? await getRes.json() : null;
      if (remote && Array.isArray(remote.transactions) && Array.isArray(cache.transactions)) {
        const remoteTxMap = new Map(remote.transactions.map((t) => [t.id, t]));
        cache.transactions = cache.transactions.map((localTx) => {
          const rTx = remoteTxMap.get(localTx.id);
          // If Telegram/Admin already processed this tx remotely, ALWAYS trust remote status & note
          if (rTx && rTx.status !== 'pending' && localTx.status === 'pending') {
            return { ...localTx, status: rTx.status, note: rTx.note, redeemCode: rTx.redeemCode || localTx.redeemCode };
          }
          return localTx;
        });
        // Preserve any remote-only transactions too
        const localIds = new Set(cache.transactions.map((t) => t.id));
        for (const rTx of remote.transactions) {
          if (!localIds.has(rTx.id)) cache.transactions.push(rTx);
        }
      }
      await fetch(endpoint, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(cache)
      });
    } catch (err) {
      console.warn('Cloud push failed (local DB remains safe):', err);
    }
  }

  function normalizeDb(data) {
    const defaults = getSeedData().settings;
    data.settings = { ...defaults, ...(data.settings || {}) };
    data.users = Array.isArray(data.users) ? data.users : Object.values(data.users || {});
    data.transactions = Array.isArray(data.transactions) ? data.transactions : Object.values(data.transactions || {});
    data.notifications = Array.isArray(data.notifications) ? data.notifications : Object.values(data.notifications || {});
    data.tournaments = Array.isArray(data.tournaments) ? data.tournaments : Object.values(data.tournaments || {});
    data.tournaments = data.tournaments.map((t) => ({
      ...t,
      joinedUsers: Array.isArray(t.joinedUsers)
        ? t.joinedUsers
        : (t.joinedUsers ? Object.values(t.joinedUsers) : [])
    }));
    return data;
  }

  async function syncPullFromCloud() {
    const cfg = getCloudConfig();
    if (!cfg.enabled || !cfg.firebaseUrl) return { ok: false, error: 'Cloud sync disabled' };
    const endpoint = buildFirebaseEndpoint(cfg.firebaseUrl);
    try {
      // Cache-busting query param + no-store so browsers NEVER return stale pending status!
      const sep = endpoint.includes('?') ? '&' : '?';
      const res = await fetch(`${endpoint}${sep}_ts=${Date.now()}`, { cache: 'no-store' });
      if (!res.ok) throw new Error('HTTP ' + res.status);
      const data = await res.json();
      if (data && data.users) {
        cache = normalizeDb(data);
        localStorage.setItem(DB_KEY, JSON.stringify(cache));
        return { ok: true };
      }
      return { ok: false, error: 'Remote database is empty. Push local data first.' };
    } catch (err) {
      return { ok: false, error: err.message };
    }
  }

  // Auth helpers (No Google Login)
  function getCurrentUser() {
    const db = load();
    const id = localStorage.getItem(SESSION_KEY);
    if (!id) return null;
    return db.users.find((u) => u.id === id) || null;
  }

  function login(username, password) {
    const db = load();
    const uName = username.trim().toLowerCase();
    const user = db.users.find(
      (u) => u.username.toLowerCase() === uName && u.password === password
    );
    if (!user) return { ok: false, error: 'Invalid username/phone or password.' };
    if (user.isBlocked && user.role !== 'admin') {
      return { ok: false, error: 'Your account has been blocked by Admin.' };
    }
    localStorage.setItem(SESSION_KEY, user.id);
    return { ok: true, user };
  }

  function register({ name, username, ffUid, password }) {
    const db = load();
    const cleanUser = username.trim();
    if (!cleanUser || !password || password.length < 4) {
      return { ok: false, error: 'Username and password (min 4 chars) are required.' };
    }
    const exists = db.users.some((u) => u.username.toLowerCase() === cleanUser.toLowerCase());
    if (exists) return { ok: false, error: 'Phone number or username already registered.' };
    const newUser = {
      id: uid('u'),
      username: cleanUser,
      password,
      name: name.trim() || cleanUser,
      ffUid: ffUid.trim() || '0000000000',
      ffIgn: '',
      role: 'player',
      depositBalance: 0,
      winningBalance: 0,
      createdAt: new Date().toISOString()
    };
    db.users.push(newUser);
    save();
    localStorage.setItem(SESSION_KEY, newUser.id);
    return { ok: true, user: newUser };
  }

  function logout() {
    localStorage.removeItem(SESSION_KEY);
  }

  function updateProfile(userId, patch) {
    const db = load();
    const user = db.users.find((u) => u.id === userId);
    if (!user) return null;
    if (typeof patch.name === 'string') user.name = patch.name.trim();
    if (typeof patch.ffUid === 'string') user.ffUid = patch.ffUid.trim();
    if (typeof patch.ffIgn === 'string') user.ffIgn = patch.ffIgn.trim();
    save();
    return user;
  }

  // Tournaments
  function getTournaments() {
    return [...load().tournaments].sort((a, b) => {
      const order = { live: 0, upcoming: 1, completed: 2 };
      return (order[a.status] ?? 9) - (order[b.status] ?? 9);
    });
  }

  function saveTournament(data) {
    const db = load();
    if (data.id) {
      const idx = db.tournaments.findIndex((t) => t.id === data.id);
      if (idx !== -1) {
        const previous = db.tournaments[idx];
        db.tournaments[idx] = { ...previous, ...data };
        if (previous.status !== 'live' && db.tournaments[idx].status === 'live') {
          const t = db.tournaments[idx];
          for (const user of db.users) {
            if (user.role !== 'admin') {
              pushUserNotification(user.id, `${t.title} is live! Room ID: ${t.roomId || '—'} | Password: ${t.roomPass || '—'}`, 'info', t.title);
            }
          }
        }
        save();
        return db.tournaments[idx];
      }
    }
    const created = {
      ...data,
      id: uid('t'),
      joinedUsers: []
    };
    db.tournaments.unshift(created);
    save();
    return created;
  }

  function deleteTournament(id) {
    const db = load();
    db.tournaments = db.tournaments.filter((t) => t.id !== id);
    save();
  }

  function deleteAllTournaments() {
    const db = load();
    db.tournaments = [];
    save();
  }

  function setUserBlocked(userId, blocked) {
    const db = load();
    const u = db.users.find((x) => x.id === userId);
    if (!u || u.role === 'admin') return { ok: false };
    u.isBlocked = Boolean(blocked);
    save();
    return { ok: true, user: u };
  }

  function joinTournament(tourneyId, userId) {
    const db = load();
    const t = db.tournaments.find((x) => x.id === tourneyId);
    const u = db.users.find((x) => x.id === userId);
    if (!t || !u) return { ok: false, error: 'Tournament or user not found.' };
    if (t.status === 'completed') return { ok: false, error: 'Tournament has already ended.' };
    if (t.joinedUsers.includes(userId)) return { ok: false, error: 'You already joined this tournament.' };
    if (t.joinedUsers.length >= t.maxSlots) return { ok: false, error: 'Tournament is full.' };

    const fee = Number(t.entryFee) || 0;
    const totalBal = Number(u.depositBalance) + Number(u.winningBalance);
    if (totalBal < fee) return { ok: false, error: 'Insufficient balance. Please deposit funds first.' };

    // Deduct from deposit balance first, then winning balance
    if (fee > 0) {
      if (u.depositBalance >= fee) {
        u.depositBalance -= fee;
      } else {
        const rem = fee - u.depositBalance;
        u.depositBalance = 0;
        u.winningBalance -= rem;
      }
      db.transactions.unshift({
        id: uid('tx'),
        userId,
        type: 'entry',
        method: 'wallet',
        amount: fee,
        fee: 0,
        netAmount: fee,
        ref: t.title,
        status: 'approved',
        note: `Joined ${t.mode} (${t.map})`,
        createdAt: new Date().toISOString()
      });
    }

    t.joinedUsers.push(userId);
    save();
    return { ok: true, tournament: t };
  }

  // Deposits & Withdrawals
  function requestDeposit({ userId, method, amount, ref }) {
    const db = load();
    const amt = Number(amount);
    if (!amt || amt < db.settings.minDeposit) {
      return { ok: false, error: `Minimum deposit is ₹${db.settings.minDeposit}.` };
    }
    const tx = {
      id: uid('tx'),
      userId,
      type: 'deposit',
      method,
      amount: amt,
      fee: 0,
      netAmount: amt,
      ref: (ref || '').trim(),
      status: 'pending',
      note: method === 'usdt' ? 'USDT TRC20 deposit request' : 'UPI deposit request',
      createdAt: new Date().toISOString()
    };
    db.transactions.unshift(tx);
    save();
    return { ok: true, tx };
  }

  function requestWithdraw({ userId, method, amount, details }) {
    const db = load();
    const u = db.users.find((x) => x.id === userId);
    if (!u) return { ok: false, error: 'User not found.' };
    const amt = Number(amount);
    if (!amt || amt < db.settings.minWithdraw) {
      return { ok: false, error: `Minimum withdrawal is ₹${db.settings.minWithdraw}.` };
    }
    if (u.winningBalance < amt) {
      return { ok: false, error: 'Insufficient winning balance.' };
    }

    // 2% charge for USDT TRC20 withdrawal
    const feePercent = method === 'usdt' ? Number(db.settings.usdtFeePercent || 2) : 0;
    const fee = Number(((amt * feePercent) / 100).toFixed(2));
    const netAmount = Number((amt - fee).toFixed(2));
    const usdtRate = Number(db.settings.usdtRateInr || 84);
    const estUsdt = method === 'usdt' ? Number((netAmount / usdtRate).toFixed(4)) : 0;

    u.winningBalance = Number((u.winningBalance - amt).toFixed(2));

    const tx = {
      id: uid('tx'),
      userId,
      type: 'withdraw',
      method,
      amount: amt,
      fee,
      netAmount,
      estUsdt,
      details: details || {},
      status: 'pending',
      redeemCode: '',
      note: method === 'usdt'
        ? `USDT TRC20 (2% fee: ₹${fee.toFixed(2)})`
        : `${method.toUpperCase()} withdrawal`,
      createdAt: new Date().toISOString()
    };
    db.transactions.unshift(tx);
    save();
    return { ok: true, tx };
  }

  function pushUserNotification(userId, message, type, title) {
    const db = load();
    if (!Array.isArray(db.notifications)) db.notifications = [];
    db.notifications.unshift({
      id: uid('n'),
      userId,
      title: title || 'Moon Tournament',
      message,
      type: type || 'info',
      read: false,
      createdAt: new Date().toISOString()
    });
    if (db.notifications.length > 200) db.notifications = db.notifications.slice(0, 200);
  }

  function sendAdminNotification({ targetUserId, title, message, type }) {
    const db = load();
    const cleanMsg = (message || '').trim();
    const cleanTitle = (title || 'Moon Tournament').trim();
    if (!cleanMsg) return { ok: false, error: 'Message is required.' };
    if (targetUserId === 'all') {
      let count = 0;
      for (const u of db.users) {
        if (u.role !== 'admin') {
          pushUserNotification(u.id, cleanMsg, type || 'info', cleanTitle);
          count++;
        }
      }
      save();
      return { ok: true, count };
    }
    const target = db.users.find((u) => u.id === targetUserId);
    if (!target) return { ok: false, error: 'Selected user not found.' };
    pushUserNotification(target.id, cleanMsg, type || 'info', cleanTitle);
    save();
    return { ok: true, count: 1 };
  }

  function getAllNotifications() {
    return Array.isArray(load().notifications) ? [...load().notifications] : [];
  }

  function getSyncSignature() {
    const db = load();
    return JSON.stringify({
      u: db.users,
      t: db.tournaments,
      tx: db.transactions,
      n: (db.notifications || []).map((x) => `${x.id}:${x.read ? 1 : 0}`),
      s: db.settings
    });
  }

  function consumeUnreadNotifications(userId) {
    const db = load();
    if (!Array.isArray(db.notifications)) return [];
    const unread = db.notifications.filter((n) => n.userId === userId && !n.read);
    if (unread.length) {
      unread.forEach((n) => { n.read = true; });
      save();
    }
    return unread;
  }

  async function notifyTelegram(tx) {
    const db = load();
    const s = db.settings || {};
    if (s.telegramEnabled === false) return;
    // Always save to Firebase first so the online Telegram watcher delivers it from ANY device
    await syncPushToCloud();
    const isLocalHost = location.hostname === '127.0.0.1' || location.hostname === 'localhost';
    const bridgeUrl = s.telegramBridgeUrl || (isLocalHost ? 'http://127.0.0.1:4190' : '');
    // When hosted over HTTPS on the internet, skip localhost bridge calls to avoid mixed-content errors
    if (!bridgeUrl || (!isLocalHost && bridgeUrl.includes('127.0.0.1'))) return;
    const user = db.users.find((u) => u.id === tx.userId);
    const endpoint = bridgeUrl.replace(/\/+$/, '') + '/api/telegram/notify';
    try {
      await fetch(endpoint, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          tx,
          user: user ? { id: user.id, name: user.name, username: user.username } : null
        })
      });
    } catch (err) {
      console.warn('Direct bridge unreachable, Firebase watcher will deliver:', err.message);
    }
  }

  function processDeposit(txId, approve) {
    const db = load();
    const tx = db.transactions.find((x) => x.id === txId && x.type === 'deposit');
    if (!tx || tx.status !== 'pending') return { ok: false };
    const u = db.users.find((x) => x.id === tx.userId);
    if (!u) return { ok: false };
    if (approve) {
      tx.status = 'approved';
      u.depositBalance = Number((u.depositBalance + Number(tx.amount)).toFixed(2));
      pushUserNotification(u.id, `✅ Deposit of ₹${Number(tx.amount).toFixed(2)} approved & added to your wallet!`, 'success');
    } else {
      tx.status = 'rejected';
      tx.note = 'Payment not received';
      pushUserNotification(u.id, `❌ Deposit of ₹${Number(tx.amount).toFixed(2)} cancelled: Payment not received.`, 'error');
    }
    save();
    return { ok: true };
  }

  function processWithdraw(txId, approve, extraNoteOrCode) {
    const db = load();
    const tx = db.transactions.find((x) => x.id === txId && x.type === 'withdraw');
    if (!tx || tx.status !== 'pending') return { ok: false };
    const u = db.users.find((x) => x.id === tx.userId);
    if (!u) return { ok: false };

    if (approve) {
      tx.status = 'approved';
      if (tx.method === 'redeem' && extraNoteOrCode) {
        tx.redeemCode = extraNoteOrCode.trim();
      } else if (extraNoteOrCode) {
        tx.note = `${tx.note} | Ref: ${extraNoteOrCode.trim()}`;
      }
    } else {
      tx.status = 'rejected';
      // Refund full amount to winning balance
      u.winningBalance = Number((u.winningBalance + Number(tx.amount)).toFixed(2));
      tx.note = `${tx.note} (Rejected & Refunded)`;
    }
    save();
    return { ok: true };
  }

  function adjustUserBalance(userId, field, delta) {
    const db = load();
    const u = db.users.find((x) => x.id === userId);
    if (!u) return { ok: false };
    const amount = Number(delta);
    if (!Number.isFinite(amount) || amount === 0) return { ok: false };
    u[field] = Math.max(0, Number(((u[field] || 0) + amount).toFixed(2)));
    db.transactions.unshift({
      id: uid('tx'),
      userId,
      type: amount > 0 ? 'prize' : 'adjustment',
      method: 'admin',
      amount: Math.abs(amount),
      fee: 0,
      netAmount: Math.abs(amount),
      ref: 'Admin Adjustment',
      status: 'approved',
      note: `${field === 'winningBalance' ? 'Winning' : 'Deposit'} balance ${amount > 0 ? '+' : '-'}₹${Math.abs(amount)}`,
      createdAt: new Date().toISOString()
    });
    save();
    return { ok: true, user: u };
  }

  function getSettings() {
    return { ...load().settings };
  }

  function updateSettings(patch) {
    const db = load();
    db.settings = { ...db.settings, ...patch };
    save();
    return db.settings;
  }

  function getUserTransactions(userId) {
    return load().transactions.filter((tx) => tx.userId === userId);
  }

  function getAllTransactions() {
    return [...load().transactions];
  }

  function getUsers() {
    return [...load().users];
  }

  function exportJson() {
    return JSON.stringify(load(), null, 2);
  }

  function importJson(jsonStr) {
    const parsed = JSON.parse(jsonStr);
    if (!parsed || !Array.isArray(parsed.users)) {
      throw new Error('Invalid Moon Tournament backup JSON.');
    }
    cache = normalizeDb(parsed);
    save();
  }

  function resetDemo() {
    cache = getSeedData();
    save();
  }

  window.MoonDB = {
    load,
    getCurrentUser,
    login,
    register,
    logout,
    updateProfile,
    getTournaments,
    saveTournament,
    deleteTournament,
    deleteAllTournaments,
    setUserBlocked,
    joinTournament,
    requestDeposit,
    requestWithdraw,
    processDeposit,
    processWithdraw,
    adjustUserBalance,
    getSettings,
    updateSettings,
    getUserTransactions,
    getAllTransactions,
    getUsers,
    getCloudConfig,
    setCloudConfig,
    syncPushToCloud,
    syncPullFromCloud,
    notifyTelegram,
    consumeUnreadNotifications,
    sendAdminNotification,
    getAllNotifications,
    getSyncSignature,
    exportJson,
    importJson,
    resetDemo
  };
})();

