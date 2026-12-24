# Moon Tournament

Free Fire Esports tournament web app with a Transparent Glow AMOLED Liquid Glass UI, 3 languages (**English**, **Hindi**, **Bengali**), custom authentication (no Google login), Firebase Realtime Database sync, Admin Panel, and Telegram Bot approval system.

## Features
- **Custom Auth:** Login, Sign Up, and Admin Login (no Google login).
- **3 Languages:** English (`EN`), Hindi (`हिं`), Bengali (`বাং`).
- **Wallet System:**
  - Deposit via **UPI** or **USDT TRC20**.
  - 4 Withdrawal methods: **UPI**, **Google Play Redeem Code**, **Bank Transfer**, and **USDT TRC20** (`2%` fee calculated live).
- **Telegram Bot Approvals (`backend/telegram-bot.js`):**
  - Watches Firebase Realtime Database for new deposits/withdrawals from any device.
  - Sends inline **Approve** / **Cancel (Not Received)** buttons with completion receipts.
  - Deduplicated via a separate `/moon_tournament_tg_sent` Firebase node.
- **Admin Panel:** Create/edit/delete tournaments, manage Room ID/Password, approve deposits/withdrawals, adjust user balances, export/import backups, and configure settings.

## Deploy Online
- **Frontend (GitHub Pages / Firebase Hosting / Netlify):**
  Deploy the root folder. `firebase.json` automatically excludes `backend/`.
- **Telegram Bot (24/7 on Render.com):**
  Use `render.yaml` and set `TELEGRAM_BOT_TOKEN`, `TELEGRAM_ADMIN_CHAT_ID`, and `FIREBASE_DB_URL` as environment variables.

> Never commit `backend/.env` — it is ignored by `.gitignore`.

