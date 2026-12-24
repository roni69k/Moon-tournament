# Moon Tournament

Unified **Free Fire Esports Tournament App** (Web + Android APK from a single codebase) with a sleek glowing Liquid Glass UI, 3 languages (**English**, **Hindi**, **Bengali**), custom auth (no Google login), Google Cloud Firebase Realtime Database sync, Full Admin Panel, and 24/7 Telegram Bot payment approvals.

## Features
- **Single Unified Codebase:** Same crisp UI & features on both **Android APK** (`Moon-Tournament.apk`) and **Web App**.
- **Custom Auth:** Login, Sign Up, and Admin Login (no Google login).
- **3 Languages:** English (`EN`), Hindi (`हिं`), Bengali (`বাং`).
- **HD Map Banners:** Bundled offline banners for Bermuda, Purgatory, Kalahari, Alpine, and Nexterra.
- **Wallet & Payments:**
  - Deposit via **UPI (BharatPe QR + editable UPI ID + Admin QR Upload)** or **USDT TRC20**.
  - 4 Withdrawal methods: **UPI**, **Google Play Redeem Code**, **Bank Transfer**, and **USDT TRC20** (`2%` fee calculated live).
- **24/7 Telegram Bot (`backend/telegram-bot.js`):** Watches Firebase and sends inline **Approve / Cancel** buttons with completion receipts.
- **Full Admin Control:** Create/Edit tournaments (Date/Time + Room ID at match time), Delete/Delete All, Add/Remove user balance, Block/Unblock users, **Send Notifications** (with native Android status-bar alerts), and QR/UPI settings.

## Deploy
- **Web:** Auto-deployed to GitHub Pages on push to `main`.
- **Android APK:** Auto-built via Capacitor + GitHub Actions on `v*` tag push and attached to GitHub Releases.
- **Telegram Bot:** Hosted 24/7 on Render via `render.yaml`.

> Never commit `backend/.env` — it is ignored by `.gitignore`.

