/**
 * Moon Tournament — Private Telegram Bot Server (Deposits & Withdrawals)
 * Zero external npm dependencies (uses built-in Node.js http + fetch).
 * Uses Telegram Long Polling (getUpdates) so it works locally OR on any free host without webhooks.
 *
 * Run:
 *   node --env-file=backend/.env backend/telegram-bot.js
 */

const http = require('http');

const PORT = Number(process.env.PORT || 4190);
const BOT_TOKEN = (process.env.TELEGRAM_BOT_TOKEN || '').trim();
const ADMIN_CHAT_ID = String(process.env.TELEGRAM_ADMIN_CHAT_ID || '').trim();
const FIREBASE_DB_URL = (
  process.env.FIREBASE_DB_URL ||
  'https://moon-tournament-default-rtdb.asia-southeast1.firebasedatabase.app'
).replace(/\/+$/, '');

const TG_API = BOT_TOKEN ? `https://api.telegram.org/bot${BOT_TOKEN}` : '';

function sendJson(res, status, data) {
  res.writeHead(status, {
    'Content-Type': 'application/json',
    'Access-Control-Allow-Origin': '*',
    'Access-Control-Allow-Methods': 'GET,POST,OPTIONS',
    'Access-Control-Allow-Headers': 'Content-Type'
  });
  res.end(JSON.stringify(data));
}

function readJson(req) {
  return new Promise((resolve, reject) => {
    const chunks = [];
    req.on('data', (c) => chunks.push(c));
    req.on('end', () => {
      try {
        resolve(JSON.parse(Buffer.concat(chunks).toString('utf8') || '{}'));
      } catch (e) {
        reject(e);
      }
    });
    req.on('error', reject);
  });
}

async function tgCall(method, body) {
  if (!TG_API || !ADMIN_CHAT_ID) {
    throw new Error('Set TELEGRAM_BOT_TOKEN and TELEGRAM_ADMIN_CHAT_ID in backend/.env first.');
  }
  const res = await fetch(`${TG_API}/${method}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  });
  const data = await res.json();
  if (!data.ok) {
    throw new Error(data.description || `Telegram API error (${method})`);
  }
  return data.result;
}

async function fbGetDb() {
  const res = await fetch(`${FIREBASE_DB_URL}/moon_tournament.json`);
  if (!res.ok) throw new Error(`Firebase GET failed: HTTP ${res.status}`);
  return res.json();
}

async function fbSaveDb(db) {
  const res = await fetch(`${FIREBASE_DB_URL}/moon_tournament.json`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(db)
  });
  if (!res.ok) throw new Error(`Firebase PUT failed: HTTP ${res.status}`);
}

function pushNotification(db, userId, message, type) {
  if (!Array.isArray(db.notifications)) db.notifications = [];
  db.notifications.unshift({
    id: `n_${Date.now()}_${Math.random().toString(36).slice(2, 5)}`,
    userId,
    message,
    type,
    read: false,
    createdAt: new Date().toISOString()
  });
  if (db.notifications.length > 200) db.notifications = db.notifications.slice(0, 200);
}

async function sendDepositToTelegram(tx, user) {
  const lines = [
    '🌙 *NEW DEPOSIT REQUEST*',
    `• *User:* ${user ? user.name : 'Unknown'} (\`${user ? user.username : '-'}\`)`,
    `• *User ID:* \`${tx.userId}\``,
    `• *Order ID:* \`${tx.id}\``,
    `• *Method:* ${(tx.method || 'UPI').toUpperCase()}`,
    `• *Amount:* ₹${Number(tx.amount).toFixed(2)}`,
    `• *UTR / Ref:* \`${tx.ref || '-'}\``
  ];

  await tgCall('sendMessage', {
    chat_id: ADMIN_CHAT_ID,
    text: lines.join('\n'),
    parse_mode: 'Markdown',
    reply_markup: {
      inline_keyboard: [[
        { text: '✅ Approve Deposit', callback_data: `dep_ok:${tx.id}` },
        { text: '❌ Cancel (Not Received)', callback_data: `dep_no:${tx.id}` }
      ]]
    }
  });
}

async function sendWithdrawToTelegram(tx, user) {
  const d = tx.details || {};
  let detailLine = '-';
  if (tx.method === 'upi') detailLine = `UPI: \`${d.upiId || '-'}\` (${d.name || ''})`;
  else if (tx.method === 'redeem') detailLine = `Redeem To: \`${d.contact || '-'}\``;
  else if (tx.method === 'bank') detailLine = `${d.bankName || 'Bank'} • A/C: \`${d.account || '-'}\` • IFSC: \`${d.ifsc || '-'}\``;
  else if (tx.method === 'usdt') detailLine = `TRC20: \`${d.address || '-'}\` (~${tx.estUsdt || 0} USDT after 2% fee)`;

  const lines = [
    '💸 *NEW WITHDRAWAL REQUEST*',
    `• *User:* ${user ? user.name : 'Unknown'} (\`${user ? user.username : '-'}\`)`,
    `• *User ID:* \`${tx.userId}\``,
    `• *Method:* ${(tx.method || '').toUpperCase()}`,
    `• *Amount:* ₹${Number(tx.amount).toFixed(2)}${tx.fee > 0 ? ` (2% fee: ₹${Number(tx.fee).toFixed(2)}, Net: ₹${Number(tx.netAmount).toFixed(2)})` : ''}`,
    `• *Details:* ${detailLine}`
  ];

  await tgCall('sendMessage', {
    chat_id: ADMIN_CHAT_ID,
    text: lines.join('\n'),
    parse_mode: 'Markdown',
    reply_markup: {
      inline_keyboard: [[
        { text: '✅ Approve Payout', callback_data: `wd_ok:${tx.id}` },
        { text: '❌ Reject & Refund', callback_data: `wd_no:${tx.id}` }
      ]]
    }
  });
}

async function handleCallback(cb) {
  const fromChatId = String(cb.message && cb.message.chat ? cb.message.chat.id : '');
  if (fromChatId !== ADMIN_CHAT_ID) {
    await tgCall('answerCallbackQuery', {
      callback_query_id: cb.id,
      text: 'Unauthorized admin.',
      show_alert: true
    });
    return;
  }

  const [action, txId] = String(cb.data || '').split(':');
  const db = await fbGetDb();
  if (!db || !Array.isArray(db.transactions) || !Array.isArray(db.users)) {
    await tgCall('answerCallbackQuery', {
      callback_query_id: cb.id,
      text: 'Database not initialized.',
      show_alert: true
    });
    return;
  }

  const tx = db.transactions.find((t) => t.id === txId);
  if (!tx) {
    await tgCall('answerCallbackQuery', { callback_query_id: cb.id, text: 'Request not found.', show_alert: true });
    return;
  }
  if (tx.status !== 'pending') {
    await tgCall('answerCallbackQuery', { callback_query_id: cb.id, text: `Already ${tx.status}.` });
    return;
  }

  const user = db.users.find((u) => u.id === tx.userId);
  if (!user) {
    await tgCall('answerCallbackQuery', { callback_query_id: cb.id, text: 'User not found.', show_alert: true });
    return;
  }

  let statusBanner = '';
  let toastText = '';
  let summaryText = '';

  const whenStr = new Date().toLocaleString('en-IN', {
    day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit'
  });

  if (action === 'dep_ok' && tx.type === 'deposit') {
    tx.status = 'approved';
    tx.note = 'Approved via Telegram';
    user.depositBalance = Number(((Number(user.depositBalance) || 0) + Number(tx.amount)).toFixed(2));
    pushNotification(db, user.id, `✅ Deposit of ₹${Number(tx.amount).toFixed(2)} approved & added to your wallet!`, 'success');
    statusBanner = `\n\n━━━━━━━━━━━━━━\n✅ ORDER COMPLETED (APPROVED)\n₹${Number(tx.amount).toFixed(2)} added to ${user.name}'s wallet\n${whenStr}`;
    summaryText = `✅ Deposit Completed\nOrder: ${tx.id}\nUser: ${user.name} (${user.id})\nAmount: ₹${Number(tx.amount).toFixed(2)}\nNew Deposit Balance: ₹${Number(user.depositBalance).toFixed(2)}`;
    toastText = 'Deposit approved & wallet credited!';
  } else if (action === 'dep_no' && tx.type === 'deposit') {
    tx.status = 'rejected';
    tx.note = 'Payment not received';
    pushNotification(db, user.id, `❌ Deposit of ₹${Number(tx.amount).toFixed(2)} cancelled: Payment not received.`, 'error');
    statusBanner = `\n\n━━━━━━━━━━━━━━\n❌ ORDER REJECTED (CANCELLED)\nReason: Payment not received\nUser notified • ${whenStr}`;
    summaryText = `❌ Deposit Rejected\nOrder: ${tx.id}\nUser: ${user.name} (${user.id})\nAmount: ₹${Number(tx.amount).toFixed(2)}\nStatus: User notified (Payment not received)`;
    toastText = 'Deposit cancelled & user notified.';
  } else if (action === 'wd_ok' && tx.type === 'withdraw') {
    tx.status = 'approved';
    tx.note = `${tx.note || ''} | Approved via Telegram`.trim();
    pushNotification(db, user.id, `✅ Withdrawal of ₹${Number(tx.netAmount || tx.amount).toFixed(2)} approved!`, 'success');
    statusBanner = `\n\n━━━━━━━━━━━━━━\n✅ ORDER COMPLETED (PAYOUT APPROVED)\nNet Paid: ₹${Number(tx.netAmount || tx.amount).toFixed(2)}\n${whenStr}`;
    summaryText = `✅ Withdrawal Completed\nOrder: ${tx.id}\nUser: ${user.name} (${user.id})\nNet Payout: ₹${Number(tx.netAmount || tx.amount).toFixed(2)}`;
    toastText = 'Withdrawal approved!';
  } else if (action === 'wd_no' && tx.type === 'withdraw') {
    tx.status = 'rejected';
    tx.note = `${tx.note || ''} (Rejected & Refunded)`.trim();
    user.winningBalance = Number(((Number(user.winningBalance) || 0) + Number(tx.amount)).toFixed(2));
    pushNotification(db, user.id, `❌ Withdrawal of ₹${Number(tx.amount).toFixed(2)} rejected & refunded to winning balance.`, 'error');
    statusBanner = `\n\n━━━━━━━━━━━━━━\n❌ ORDER REJECTED & REFUNDED\n₹${Number(tx.amount).toFixed(2)} refunded to winning balance\n${whenStr}`;
    summaryText = `❌ Withdrawal Rejected & Refunded\nOrder: ${tx.id}\nUser: ${user.name} (${user.id})\nRefunded: ₹${Number(tx.amount).toFixed(2)}\nNew Winning Balance: ₹${Number(user.winningBalance).toFixed(2)}`;
    toastText = 'Withdrawal rejected & refunded.';
  } else {
    await tgCall('answerCallbackQuery', { callback_query_id: cb.id, text: 'Invalid action.' });
    return;
  }

  await fbSaveDb(db);
  await tgCall('answerCallbackQuery', { callback_query_id: cb.id, text: toastText });

  // Update the original message (plain text so underscores never break Telegram parsing) and remove old buttons
  await tgCall('editMessageText', {
    chat_id: cb.message.chat.id,
    message_id: cb.message.message_id,
    text: (cb.message.text || '') + statusBanner,
    reply_markup: { inline_keyboard: [] }
  });

  // Also send a clear confirmation receipt reply
  await tgCall('sendMessage', {
    chat_id: cb.message.chat.id,
    reply_to_message_id: cb.message.message_id,
    text: summaryText
  });
}

// Deduplication registry: stored in memory AND at a separate Firebase node (/moon_tournament_tg_sent)
// so frontend saves to /moon_tournament.json can NEVER wipe it and cause duplicate Telegram alerts!
const sentTxIds = new Set();

async function fbGetSentMap() {
  try {
    const res = await fetch(`${FIREBASE_DB_URL}/moon_tournament_tg_sent.json`);
    if (!res.ok) return {};
    return (await res.json()) || {};
  } catch {
    return {};
  }
}

async function fbMarkSent(txId) {
  sentTxIds.add(txId);
  try {
    await fetch(`${FIREBASE_DB_URL}/moon_tournament_tg_sent/${encodeURIComponent(txId)}.json`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: 'true'
    });
  } catch (err) {
    console.warn('Could not persist tg_sent flag:', err.message);
  }
}

async function deliverOnce(tx, user, sentMap) {
  if (!tx || !tx.id) return false;
  if (sentTxIds.has(tx.id) || (sentMap && sentMap[tx.id]) || tx.tgSent) {
    sentTxIds.add(tx.id);
    return false;
  }
  // Reserve immediately BEFORE network call to prevent race-condition duplicates
  sentTxIds.add(tx.id);
  await fbMarkSent(tx.id);
  if (tx.type === 'deposit') {
    await sendDepositToTelegram(tx, user);
  } else if (tx.type === 'withdraw') {
    await sendWithdrawToTelegram(tx, user);
  }
  return true;
}

// HTTP Bridge API (called by Moon Tournament web app)
const server = http.createServer(async (req, res) => {
  if (req.method === 'OPTIONS') return sendJson(res, 200, { ok: true });
  const urlPath = (req.url || '/').split('?')[0];

  if (req.method === 'GET' && urlPath === '/health') {
    return sendJson(res, 200, {
      ok: true,
      configured: Boolean(BOT_TOKEN && ADMIN_CHAT_ID)
    });
  }

  if (req.method === 'POST' && urlPath === '/api/telegram/notify') {
    try {
      const { tx, user } = await readJson(req);
      if (!tx || !tx.id) return sendJson(res, 400, { ok: false, error: 'Missing tx payload.' });
      const sentMap = await fbGetSentMap();
      const sent = await deliverOnce(tx, user, sentMap);
      return sendJson(res, 200, { ok: true, duplicate: !sent });
    } catch (err) {
      return sendJson(res, 500, { ok: false, error: err.message });
    }
  }

  return sendJson(res, 404, { ok: false, error: 'Not found' });
});

// Telegram Long Polling loop
let offset = 0;
async function pollTelegram() {
  if (!TG_API || !ADMIN_CHAT_ID) {
    console.warn('Telegram bot not configured yet. Set TELEGRAM_BOT_TOKEN & TELEGRAM_ADMIN_CHAT_ID in backend/.env');
    return;
  }
  while (true) {
    try {
      const res = await fetch(`${TG_API}/getUpdates?timeout=25&offset=${offset}`);
      const data = await res.json();
      if (data.ok && Array.isArray(data.result)) {
        for (const upd of data.result) {
          offset = upd.update_id + 1;
          if (upd.callback_query) {
            await handleCallback(upd.callback_query).catch((e) => console.error('Callback error:', e.message));
          }
        }
      }
    } catch (err) {
      console.warn('Polling retry in 3s:', err.message);
      await new Promise((r) => setTimeout(r, 3000));
    }
  }
}

      // Live Firebase Watcher: picks up pending deposits/withdrawals from ANY phone over the internet
      // Uses /moon_tournament_tg_sent so frontend writes can NEVER cause duplicate alerts!
      let watcherBusy = false;
      async function watchFirebaseForNewRequests() {
        if (watcherBusy || !TG_API || !ADMIN_CHAT_ID) return;
        watcherBusy = true;
        try {
          const [db, sentMap] = await Promise.all([fbGetDb(), fbGetSentMap()]);
          if (!db || !Array.isArray(db.transactions)) return;
          for (const tx of db.transactions) {
            if (tx.status === 'pending' && (tx.type === 'deposit' || tx.type === 'withdraw')) {
              const user = Array.isArray(db.users) ? db.users.find((u) => u.id === tx.userId) : null;
              await deliverOnce(tx, user, sentMap);
            }
          }
        } catch (err) {
          console.warn('Firebase watcher retry:', err.message);
        } finally {
          watcherBusy = false;
        }
      }

      server.listen(PORT, () => {
        console.log(`Moon Tournament Telegram Bot Bridge running on http://127.0.0.1:${PORT}`);
        pollTelegram();
        watchFirebaseForNewRequests();
        setInterval(watchFirebaseForNewRequests, 4000);
      });

