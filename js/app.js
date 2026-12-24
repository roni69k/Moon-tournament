(function () {
  let activeView = 'home';
  let filterMode = 'all';
  let filterStatus = 'all';
  let depositMethod = 'upi';
  let withdrawMethod = 'upi';

  function esc(str) {
    return String(str ?? '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;');
  }

  function fmtInr(val, dec = 0) {
    const n = Number(val || 0);
    return '₹' + n.toLocaleString('en-IN', { minimumFractionDigits: dec, maximumFractionDigits: dec });
  }

  function fmtInrDusk(val) {
    const n = Number(val || 0);
    const fixed = n.toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    const [whole, frac] = fixed.split('.');
    return `₹${whole}<span class="cents">.${frac}</span>`;
  }

  function cap(str) {
    const s = String(str ?? '');
    return s ? s.charAt(0).toUpperCase() + s.slice(1) : '';
  }

  function formatDate(iso) {
    if (!iso) return '-';
    const d = new Date(iso);
    if (isNaN(d.getTime())) return iso;
    return d.toLocaleString('en-IN', {
      day: '2-digit',
      month: 'short',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  function toast(message, type = 'info') {
    const wrap = document.getElementById('toast-container');
    const el = document.createElement('div');
    el.className = `toast ${type}`;
    el.textContent = message;
    wrap.appendChild(el);
    setTimeout(() => el.remove(), 3400);
  }

  function copyText(text) {
    if (!text) return;
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(text).then(() => toast(window.MoonI18n.t('copied'), 'success'))
        .catch(() => fallbackCopy(text));
    } else {
      fallbackCopy(text);
    }
  }

  function fallbackCopy(text) {
    const ta = document.createElement('textarea');
    ta.value = text;
    document.body.appendChild(ta);
    ta.select();
    try { document.execCommand('copy'); toast(window.MoonI18n.t('copied'), 'success'); } catch { }
    ta.remove();
  }

  function updateDbBadge() {
    const badge = document.getElementById('db-status-badge');
    if (!badge) return;
    const cloud = window.MoonDB.getCloudConfig();
    if (cloud.enabled && cloud.firebaseUrl) {
      badge.textContent = 'ONLINE DB SYNC';
      badge.classList.add('cloud');
    } else {
      badge.textContent = 'LOCAL DB';
      badge.classList.remove('cloud');
    }
  }

  function switchView(view) {
    const user = window.MoonDB.getCurrentUser();
    if (view === 'admin' && (!user || user.role !== 'admin')) {
      view = 'home';
    }
    activeView = view;
    document.querySelectorAll('.view').forEach((v) => v.classList.toggle('active', v.id === `view-${view}`));
    document.querySelectorAll('.nav-item').forEach((b) => b.classList.toggle('active', b.getAttribute('data-view') === view));
    if (view === 'admin') window.MoonAdmin.render();
    if (view === 'wallet') renderWallet();
    if (view === 'matches') renderMyMatches();
    if (view === 'profile') renderProfile();
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  function buildTournamentCard(t, user, showRoomAlways) {
    const joinedUsers = Array.isArray(t.joinedUsers) ? t.joinedUsers : [];
    const isJoined = joinedUsers.includes(user.id);
    const isFull = joinedUsers.length >= t.maxSlots;
    const pct = Math.min(100, Math.round((joinedUsers.length / Math.max(1, t.maxSlots)) * 100));
    const tr = window.MoonI18n.t;

    const statusLabel = t.status === 'live' ? tr('statusLive')
      : t.status === 'completed' ? tr('statusCompleted')
        : tr('statusUpcoming');

    let actionBtn = '';
    if (isJoined) {
      actionBtn = `<button type="button" class="btn btn-success btn-block btn-sm" disabled>${tr('joined')}</button>`;
    } else if (t.status === 'completed') {
      actionBtn = `<button type="button" class="btn btn-ghost btn-block btn-sm" disabled>${tr('statusCompleted')}</button>`;
    } else if (isFull) {
      actionBtn = `<button type="button" class="btn btn-danger btn-block btn-sm" disabled>${tr('full')}</button>`;
    } else {
      actionBtn = `<button type="button" class="btn btn-primary btn-block btn-sm" data-join-t="${esc(t.id)}">${tr('joinNow')}</button>`;
    }

    const roomSection = (showRoomAlways && isJoined) ? `
      <div class="room-box">
        ${t.roomId ? `
          <div class="room-box-row">
            <span>${tr('roomId')}: <strong>${esc(t.roomId)}</strong></span>
            <button type="button" class="btn-mini" data-copy="${esc(t.roomId)}">${tr('copy')}</button>
          </div>
          <div class="room-box-row">
            <span>${tr('roomPass')}: <strong>${esc(t.roomPass || '-')}</strong></span>
            <button type="button" class="btn-mini" data-copy="${esc(t.roomPass || '')}">${tr('copy')}</button>
          </div>
        ` : `<div class="muted">${tr('roomPending')}</div>`}
      </div>
    ` : '';

    return `
      <article class="t-card">
        <div class="t-card-banner map-${esc(t.map)}">
          <div>
            <div class="t-badges">
              <span class="badge badge-${esc(t.status)}">${esc(statusLabel)}</span>
              <span class="badge badge-mode">${esc(t.mode)}</span>
              ${isJoined ? `<span class="badge badge-joined">${tr('joined')}</span>` : ''}
            </div>
            <h3 class="t-title">${esc(t.title)}</h3>
            <div class="t-meta meta-inline"><span>${esc(t.map)}</span><span>${formatDate(t.startTime)}</span></div>
          </div>
          <div class="t-entry-pill">${Number(t.entryFee) === 0 ? tr('free') : fmtInr(t.entryFee)}</div>
        </div>
        <div class="t-card-body">
          <div class="t-stats">
            <div><small>${tr('prizePool')}</small><strong class="prize-val">${fmtInr(t.prizePool)}</strong></div>
            <div><small>${tr('perKill')}</small><strong>${fmtInr(t.perKill)}</strong></div>
            <div><small>${tr('entry')}</small><strong>${Number(t.entryFee) === 0 ? tr('free') : fmtInr(t.entryFee)}</strong></div>
          </div>
          <div class="slot-progress-wrap">
            <div class="slot-progress-bar"><div class="slot-progress-fill" style="transform:scaleX(${(pct / 100).toFixed(3)})"></div></div>
            <div class="slot-progress-meta">
              <span>${joinedUsers.length}/${t.maxSlots} ${tr('slotsLeft')}</span>
              <span>${Math.max(0, t.maxSlots - joinedUsers.length)} left</span>
            </div>
          </div>
          ${roomSection}
          <div class="t-card-footer">
            ${actionBtn}
            <button type="button" class="btn btn-ghost btn-sm" data-view-t="${esc(t.id)}">${tr('details')}</button>
          </div>
        </div>
      </article>
    `;
  }

  function wireTournamentButtons(container) {
    container.querySelectorAll('[data-join-t]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const user = window.MoonDB.getCurrentUser();
        const res = window.MoonDB.joinTournament(btn.getAttribute('data-join-t'), user.id);
        if (!res.ok) {
          toast(res.error, 'error');
          if (res.error.toLowerCase().includes('balance')) openDepositModal();
          return;
        }
        toast(`Joined "${res.tournament.title}" successfully!`, 'success');
        refreshAll();
      });
    });

    container.querySelectorAll('[data-view-t]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const t = window.MoonDB.getTournaments().find((x) => x.id === btn.getAttribute('data-view-t'));
        if (t) openTourneyDetails(t);
      });
    });

    container.querySelectorAll('[data-copy]').forEach((btn) => {
      btn.addEventListener('click', () => copyText(btn.getAttribute('data-copy')));
    });
  }

  function openTourneyDetails(t) {
    const user = window.MoonDB.getCurrentUser();
    const joinedUsers = Array.isArray(t.joinedUsers) ? t.joinedUsers : [];
    const isJoined = joinedUsers.includes(user.id);
    const tr = window.MoonI18n.t;

    document.getElementById('tm-title').textContent = t.title;
    document.getElementById('tm-body').innerHTML = `
      <div class="t-badges">
        <span class="badge badge-${esc(t.status)}">${esc(cap(t.status))}</span>
        <span class="badge badge-mode">${esc(t.map)}</span>
        <span class="badge badge-mode">${esc(t.mode)}</span>
      </div>
      <div class="t-stats">
        <div><small>${tr('prizePool')}</small><strong class="prize-val">${fmtInr(t.prizePool)}</strong></div>
        <div><small>${tr('perKill')}</small><strong>${fmtInr(t.perKill)}</strong></div>
        <div><small>${tr('entry')}</small><strong>${t.entryFee == 0 ? tr('free') : fmtInr(t.entryFee)}</strong></div>
      </div>
      <div class="form-note info">
        <strong>Schedule:</strong> ${formatDate(t.startTime)}<br />
        <strong>Slots:</strong> ${joinedUsers.length} / ${t.maxSlots}
      </div>
      ${isJoined ? `
        <div class="room-box">
          ${t.roomId ? `
            <div class="room-box-row"><span>${tr('roomId')}: <strong>${esc(t.roomId)}</strong></span><button type="button" class="btn-mini" id="tm-copy-id">${tr('copy')}</button></div>
            <div class="room-box-row"><span>${tr('roomPass')}: <strong>${esc(t.roomPass || '-')}</strong></span><button type="button" class="btn-mini" id="tm-copy-pass">${tr('copy')}</button></div>
          ` : `<div>${tr('roomPending')}</div>`}
        </div>
      ` : ''}
      <div>
        <h4 class="rules-heading">Rules</h4>
        <p class="muted small">${esc(t.rules || 'Standard fair-play Free Fire custom room rules apply.')}</p>
      </div>
    `;
    document.getElementById('tourney-modal').classList.remove('hidden');
    const c1 = document.getElementById('tm-copy-id');
    const c2 = document.getElementById('tm-copy-pass');
    if (c1) c1.addEventListener('click', () => copyText(t.roomId));
    if (c2) c2.addEventListener('click', () => copyText(t.roomPass));
  }

  function renderHome() {
    const user = window.MoonDB.getCurrentUser();
    if (!user) return;
    const settings = window.MoonDB.getSettings();
    document.getElementById('announcement-text').textContent = settings.announcement;

    const all = window.MoonDB.getTournaments();
    document.getElementById('stat-live-count').textContent = all.filter((t) => t.status === 'live').length;
    document.getElementById('stat-upcoming-count').textContent = all.filter((t) => t.status === 'upcoming').length;
    const totalPrize = all.reduce((sum, t) => sum + Number(t.prizePool || 0), 0);
    document.getElementById('stat-prize-total').textContent = '₹' + totalPrize.toLocaleString('en-IN');

    const filtered = all.filter((t) => {
      const mOk = filterMode === 'all' || t.mode === filterMode;
      const sOk = filterStatus === 'all' || t.status === filterStatus;
      return mOk && sOk;
    });

    const grid = document.getElementById('tournaments-grid');
    if (!filtered.length) {
      grid.innerHTML = `
        <div class="empty-state grid-span-full">
          <div class="empty-icon">
            <svg aria-hidden="true" viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="2"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
          </div>
          <strong>No Matches Available</strong>
          <p>No tournaments match this filter yet. Check back soon or clear your filters.</p>
          <button type="button" class="btn btn-ghost btn-sm" id="empty-reset-filters">Show All Matches</button>
        </div>`;
      const rf = document.getElementById('empty-reset-filters');
      if (rf) rf.addEventListener('click', () => {
        filterMode = 'all';
        filterStatus = 'all';
        document.querySelectorAll('#mode-filters .chip').forEach((c) => c.classList.toggle('active', c.getAttribute('data-mode') === 'all'));
        document.querySelectorAll('#status-filters .chip').forEach((c) => c.classList.toggle('active', c.getAttribute('data-status') === 'all'));
        renderHome();
      });
      return;
    }
    grid.innerHTML = filtered.map((t) => buildTournamentCard(t, user, false)).join('');
    wireTournamentButtons(grid);
  }

  function renderMyMatches() {
    const user = window.MoonDB.getCurrentUser();
    if (!user) return;
    const joined = window.MoonDB.getTournaments().filter((t) => Array.isArray(t.joinedUsers) && t.joinedUsers.includes(user.id));
    const grid = document.getElementById('my-matches-grid');
    if (!joined.length) {
      grid.innerHTML = `
        <div class="empty-state grid-span-full">
          <div class="empty-icon">
            <svg aria-hidden="true" viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" y1="3" x2="12" y2="15"/></svg>
          </div>
          <strong>No Joined Matches Yet</strong>
          <p>${window.MoonI18n.t('noMatchesYet')}</p>
          <button type="button" class="btn btn-primary btn-sm" id="empty-go-home">Browse Tournaments</button>
        </div>`;
      const gh = document.getElementById('empty-go-home');
      if (gh) gh.addEventListener('click', () => switchView('home'));
      return;
    }
    grid.innerHTML = joined.map((t) => buildTournamentCard(t, user, true)).join('');
    wireTournamentButtons(grid);
  }

  function renderWallet() {
    const user = window.MoonDB.getCurrentUser();
    if (!user) return;
    const total = Number(user.depositBalance || 0) + Number(user.winningBalance || 0);
    document.getElementById('wallet-total').innerHTML = fmtInrDusk(total);
    document.getElementById('wallet-deposit').innerHTML = fmtInrDusk(user.depositBalance);
    document.getElementById('wallet-winning').innerHTML = fmtInrDusk(user.winningBalance);
    document.getElementById('header-balance').textContent = fmtInr(total, 0);

    const txs = window.MoonDB.getUserTransactions(user.id);
    const list = document.getElementById('transactions-list');
    if (!txs.length) {
      list.innerHTML = `
        <div class="empty-state">
          <div class="empty-icon">
            <svg aria-hidden="true" viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="2"><rect x="2" y="5" width="20" height="14" rx="2"/><line x1="2" y1="10" x2="22" y2="10"/></svg>
          </div>
          <strong>No Transactions Yet</strong>
          <p>Deposit funds via UPI or USDT to join your first match.</p>
          <button type="button" class="btn btn-primary btn-sm" id="empty-open-dep">+ Deposit Funds</button>
        </div>`;
      const ed = document.getElementById('empty-open-dep');
      if (ed) ed.addEventListener('click', openDepositModal);
      return;
    }

    list.innerHTML = txs.map((tx) => {
      const isPlus = tx.type === 'deposit' || tx.type === 'prize';
      const titleMap = {
        deposit: `Deposit (${(tx.method || '').toUpperCase()})`,
        withdraw: `Withdraw (${tx.method === 'redeem' ? 'Google Play Code' : (tx.method || '').toUpperCase()})`,
        entry: 'Tournament Entry Fee',
        prize: 'Prize / Bonus Credit',
        adjustment: 'Wallet Adjustment'
      };
      return `
        <div class="tx-item">
          <div class="tx-left">
            <span class="tx-title">${esc(titleMap[tx.type] || tx.type)}</span>
            <span class="tx-meta meta-inline"><span>${formatDate(tx.createdAt)}</span>${tx.note || tx.ref ? `<span>${esc(tx.note || tx.ref)}</span>` : ''}</span>
            ${tx.redeemCode ? `<span class="tx-code-pill">Code: ${esc(tx.redeemCode)}</span>` : ''}
          </div>
          <div class="tx-right">
            <span class="tx-amt ${tx.status === 'rejected' ? 'muted' : (isPlus ? 'plus' : 'minus')}">${isPlus ? '+' : '-'}${fmtInr(tx.amount, 2)}</span>
            ${tx.fee > 0 ? `<span class="small muted">Fee: ${fmtInr(tx.fee, 2)} | Net: ${fmtInr(tx.netAmount, 2)}</span>` : ''}
            <span class="badge badge-${esc(tx.status)}">${esc(cap(tx.status))}</span>
          </div>
        </div>
      `;
    }).join('');
  }

  function renderProfile() {
    const user = window.MoonDB.getCurrentUser();
    if (!user) return;
    document.getElementById('profile-avatar').textContent = (user.name || 'P').charAt(0).toUpperCase();
    document.getElementById('profile-name').textContent = user.name;
    document.getElementById('profile-role-badge').textContent = user.role === 'admin' ? 'Administrator Account' : 'Player Account';
    document.getElementById('prof-name').value = user.name;
    document.getElementById('prof-ffuid').value = user.ffUid;
    document.getElementById('prof-ffign').value = user.ffIgn || '';
  }

  function openDepositModal() {
    const s = window.MoonDB.getSettings();
    document.getElementById('cfg-upi-display').textContent = s.upiId;
    const qrImg = document.getElementById('cfg-upi-qr-img');
    if (qrImg) qrImg.src = s.upiQrBase64 || 'assets/upi_qr.jpg';
    document.getElementById('cfg-usdt-display').textContent = s.usdtAddress;
    document.getElementById('dep-usdt-rate-hint').textContent = `1 USDT ≈ ₹${s.usdtRateInr}`;
    document.getElementById('deposit-modal').classList.remove('hidden');
  }

  function setWithdrawMethod(method) {
    withdrawMethod = method;
    document.querySelectorAll('[data-wd-method]').forEach((b) => {
      b.classList.toggle('active', b.getAttribute('data-wd-method') === method);
    });
    ['upi', 'redeem', 'bank', 'usdt'].forEach((m) => {
      document.getElementById(`wd-fields-${m}`).classList.toggle('hidden', m !== method);
    });
    updateUsdtBreakdown();
  }

  function updateUsdtBreakdown() {
    const s = window.MoonDB.getSettings();
    const amt = Math.max(0, Number(document.getElementById('wd-amount').value) || 0);
    const feePct = Number(s.usdtFeePercent || 2);
    const fee = (amt * feePct) / 100;
    const net = Math.max(0, amt - fee);
    const rate = Number(s.usdtRateInr || 84);
    const usdt = rate > 0 ? net / rate : 0;

    document.getElementById('fb-gross').textContent = `₹${amt.toFixed(2)}`;
    document.getElementById('fb-fee').textContent = `-₹${fee.toFixed(2)}`;
    document.getElementById('fb-net').textContent = `₹${net.toFixed(2)}`;
    document.getElementById('fb-usdt').textContent = `${usdt.toFixed(4)} USDT`;
  }

  function openWithdrawModal(method = 'upi') {
    const user = window.MoonDB.getCurrentUser();
    if (!user) return;
    document.getElementById('wd-avail-balance').textContent = fmtInr(user.winningBalance, 2);
    setWithdrawMethod(method);
    document.getElementById('withdraw-modal').classList.remove('hidden');
  }

  function refreshAll() {
    const user = window.MoonDB.getCurrentUser();
    const authScreen = document.getElementById('auth-screen');
    const mainShell = document.getElementById('main-shell');

    if (user && user.isBlocked && user.role !== 'admin') {
      window.MoonDB.logout();
      toast('Your account has been blocked by Admin.', 'error');
      authScreen.classList.remove('hidden');
      mainShell.classList.add('hidden');
      window.MoonI18n.applyTranslations();
      return;
    }

    if (!user) {
      authScreen.classList.remove('hidden');
      mainShell.classList.add('hidden');
      window.MoonI18n.applyTranslations();
      return;
    }

    authScreen.classList.add('hidden');
    mainShell.classList.remove('hidden');

    const adminNav = document.getElementById('nav-admin-btn');
    adminNav.classList.toggle('hidden', user.role !== 'admin');

    const total = Number(user.depositBalance || 0) + Number(user.winningBalance || 0);
    document.getElementById('header-balance').textContent = fmtInr(total, 0);

    updateDbBadge();
    renderHome();
    renderMyMatches();
    renderWallet();
    renderProfile();
    if (user.role === 'admin' && activeView === 'admin') window.MoonAdmin.render();
    window.MoonI18n.applyTranslations();
  }

  function initEvents() {
    // Auth Tabs (Login / Sign Up / Admin Login)
    document.querySelectorAll('[data-auth-tab]').forEach((tab) => {
      tab.addEventListener('click', () => {
        const mode = tab.getAttribute('data-auth-tab');
        document.querySelectorAll('[data-auth-tab]').forEach((b) => b.classList.toggle('active', b === tab));
        document.getElementById('login-form').classList.toggle('hidden', mode !== 'login');
        document.getElementById('register-form').classList.toggle('hidden', mode !== 'register');
        document.getElementById('admin-login-form').classList.toggle('hidden', mode !== 'admin');
      });
    });

    // Player Login
    document.getElementById('login-form').addEventListener('submit', (e) => {
      e.preventDefault();
      const res = window.MoonDB.login(
        document.getElementById('login-username').value,
        document.getElementById('login-password').value
      );
      if (!res.ok) return toast(res.error, 'error');
      toast(`Welcome back, ${res.user.name}!`, 'success');
      switchView(res.user.role === 'admin' ? 'admin' : 'home');
      refreshAll();
    });

    // Admin Login
    document.getElementById('admin-login-form').addEventListener('submit', (e) => {
      e.preventDefault();
      const res = window.MoonDB.login(
        document.getElementById('admin-login-username').value,
        document.getElementById('admin-login-password').value
      );
      if (!res.ok) return toast(res.error, 'error');
      if (res.user.role !== 'admin') {
        window.MoonDB.logout();
        return toast('Admin account required.', 'error');
      }
      toast(`Welcome, ${res.user.name}!`, 'success');
      switchView('admin');
      refreshAll();
    });

    // Register
    document.getElementById('register-form').addEventListener('submit', (e) => {
      e.preventDefault();
      const res = window.MoonDB.register({
        name: document.getElementById('reg-name').value,
        username: document.getElementById('reg-username').value,
        ffUid: document.getElementById('reg-ffuid').value,
        password: document.getElementById('reg-password').value
      });
      if (!res.ok) return toast(res.error, 'error');
      toast('Account created! Welcome to Moon Tournament.', 'success');
      switchView('home');
      refreshAll();
    });

    // Logout
    document.getElementById('logout-btn').addEventListener('click', () => {
      window.MoonDB.logout();
      toast('Logged out.', 'info');
      refreshAll();
    });

    // Nav
    document.querySelectorAll('.nav-item').forEach((btn) => {
      btn.addEventListener('click', () => switchView(btn.getAttribute('data-view')));
    });

    document.getElementById('header-wallet-btn').addEventListener('click', () => switchView('wallet'));
    document.getElementById('hero-deposit-btn').addEventListener('click', openDepositModal);
    document.getElementById('hero-matches-btn').addEventListener('click', () => switchView('matches'));
    document.getElementById('open-deposit-btn').addEventListener('click', openDepositModal);
    document.getElementById('open-withdraw-btn').addEventListener('click', () => openWithdrawModal('upi'));

    document.querySelectorAll('[data-quick-withdraw]').forEach((btn) => {
      btn.addEventListener('click', () => openWithdrawModal(btn.getAttribute('data-quick-withdraw')));
    });

    // Filters
    document.querySelectorAll('#mode-filters .chip').forEach((chip) => {
      chip.addEventListener('click', () => {
        filterMode = chip.getAttribute('data-mode');
        document.querySelectorAll('#mode-filters .chip').forEach((c) => c.classList.toggle('active', c === chip));
        renderHome();
      });
    });
    document.querySelectorAll('#status-filters .chip').forEach((chip) => {
      chip.addEventListener('click', () => {
        filterStatus = chip.getAttribute('data-status');
        document.querySelectorAll('#status-filters .chip').forEach((c) => c.classList.toggle('active', c === chip));
        renderHome();
      });
    });

    // Close modals
    document.querySelectorAll('[data-close-modal]').forEach((el) => {
      el.addEventListener('click', () => {
        document.getElementById(el.getAttribute('data-close-modal')).classList.add('hidden');
      });
    });

    // Deposit Modal
    document.querySelectorAll('[data-dep-method]').forEach((btn) => {
      btn.addEventListener('click', () => {
        depositMethod = btn.getAttribute('data-dep-method');
        document.querySelectorAll('[data-dep-method]').forEach((b) => b.classList.toggle('active', b === btn));
        document.getElementById('dep-upi-box').classList.toggle('hidden', depositMethod !== 'upi');
        document.getElementById('dep-usdt-box').classList.toggle('hidden', depositMethod !== 'usdt');
        document.getElementById('dep-ref-label').textContent = depositMethod === 'usdt'
          ? window.MoonI18n.t('txHash')
          : window.MoonI18n.t('utrRef');
      });
    });
    document.querySelectorAll('[data-set-dep]').forEach((btn) => {
      btn.addEventListener('click', () => {
        document.getElementById('dep-amount').value = btn.getAttribute('data-set-dep');
      });
    });
    document.getElementById('copy-dep-upi').addEventListener('click', () => copyText(window.MoonDB.getSettings().upiId));
    document.getElementById('copy-dep-usdt').addEventListener('click', () => copyText(window.MoonDB.getSettings().usdtAddress));

    document.getElementById('deposit-form').addEventListener('submit', (e) => {
      e.preventDefault();
      const user = window.MoonDB.getCurrentUser();
      const res = window.MoonDB.requestDeposit({
        userId: user.id,
        method: depositMethod,
        amount: document.getElementById('dep-amount').value,
        ref: document.getElementById('dep-ref').value
      });
      if (!res.ok) return toast(res.error, 'error');
      window.MoonDB.notifyTelegram(res.tx);
      document.getElementById('deposit-modal').classList.add('hidden');
      document.getElementById('deposit-form').reset();
      toast('Deposit request sent! Waiting for approval.', 'success');
      refreshAll();
    });

    // Withdraw Modal
    document.querySelectorAll('[data-wd-method]').forEach((btn) => {
      btn.addEventListener('click', () => setWithdrawMethod(btn.getAttribute('data-wd-method')));
    });
    document.getElementById('wd-amount').addEventListener('input', updateUsdtBreakdown);

    document.getElementById('withdraw-form').addEventListener('submit', (e) => {
      e.preventDefault();
      const user = window.MoonDB.getCurrentUser();
      const amount = Number(document.getElementById('wd-amount').value);
      let details = {};

      if (withdrawMethod === 'upi') {
        const upiId = document.getElementById('wd-upi-id').value.trim();
        const name = document.getElementById('wd-upi-name').value.trim();
        if (!upiId) return toast('Please enter your UPI ID.', 'error');
        details = { upiId, name };
      } else if (withdrawMethod === 'redeem') {
        const contact = document.getElementById('wd-redeem-contact').value.trim();
        if (!contact) return toast('Please enter email or WhatsApp number for the Redeem Code.', 'error');
        details = { contact };
      } else if (withdrawMethod === 'bank') {
        const holder = document.getElementById('wd-bank-holder').value.trim();
        const bankName = document.getElementById('wd-bank-name').value.trim();
        const account = document.getElementById('wd-bank-acc').value.trim();
        const ifsc = document.getElementById('wd-bank-ifsc').value.trim();
        if (!holder || !account || !ifsc) return toast('Please fill all required bank details.', 'error');
        details = { holder, bankName, account, ifsc };
      } else if (withdrawMethod === 'usdt') {
        const address = document.getElementById('wd-usdt-address').value.trim();
        if (!address || !address.startsWith('T')) {
          return toast('Please enter a valid USDT TRC20 address (starts with T).', 'error');
        }
        details = { address };
      }

      const res = window.MoonDB.requestWithdraw({ userId: user.id, method: withdrawMethod, amount, details });
      if (!res.ok) return toast(res.error, 'error');
      window.MoonDB.notifyTelegram(res.tx);

      document.getElementById('withdraw-modal').classList.add('hidden');
      document.getElementById('withdraw-form').reset();
      updateUsdtBreakdown();
      toast(
        withdrawMethod === 'usdt'
          ? `USDT withdrawal requested! 2% fee ₹${res.tx.fee.toFixed(2)}, Net ₹${res.tx.netAmount.toFixed(2)}.`
          : 'Withdrawal request submitted!',
        'success'
      );
      refreshAll();
    });

    // Profile
    document.getElementById('profile-form').addEventListener('submit', (e) => {
      e.preventDefault();
      const user = window.MoonDB.getCurrentUser();
      window.MoonDB.updateProfile(user.id, {
        name: document.getElementById('prof-name').value,
        ffUid: document.getElementById('prof-ffuid').value,
        ffIgn: document.getElementById('prof-ffign').value
      });
      toast('Profile updated!', 'success');
      refreshAll();
    });

    document.querySelectorAll('[data-set-lang]').forEach((btn) => {
      btn.addEventListener('click', () => window.MoonI18n.setLang(btn.getAttribute('data-set-lang')));
    });

    window.addEventListener('moon:langchange', () => refreshAll());
  }

  let lastSyncSig = '';

  async function fireNativeNotification(title, body) {
    try {
      const cap = window.Capacitor;
      const LN = cap && cap.Plugins && cap.Plugins.LocalNotifications;
      if (LN) {
        const id = Math.floor(Date.now() % 2147483000);
        await LN.schedule({
          notifications: [{
            id,
            title: title || 'Moon Tournament',
            body: body || '',
            schedule: { at: new Date(Date.now() + 200) }
          }]
        });
      }
    } catch (e) {
      // Fall back quietly to in-app toast
    }
  }

  async function requestNotificationPermission() {
    try {
      const cap = window.Capacitor;
      const LN = cap && cap.Plugins && cap.Plugins.LocalNotifications;
      if (LN && LN.requestPermissions) {
        await LN.requestPermissions();
      }
    } catch { }
  }

  function showPendingNotifications() {
    const user = window.MoonDB.getCurrentUser();
    if (!user) return;
    const notes = window.MoonDB.consumeUnreadNotifications(user.id);
    notes.forEach((n) => {
      const title = n.title || 'Moon Tournament';
      toast(n.message, n.type || 'info');
      fireNativeNotification(title, n.message);
    });
  }

  async function init() {
    window.MoonDB.load();
    window.MoonI18n.applyTranslations();
    window.MoonAdmin.init();
    initEvents();
    refreshAll();
    lastSyncSig = window.MoonDB.getSyncSignature();
    if (window.MoonUpdater) window.MoonUpdater.init();
    requestNotificationPermission();
    showPendingNotifications();

    const cloud = window.MoonDB.getCloudConfig();
    if (cloud.enabled && cloud.firebaseUrl) {
      const res = await window.MoonDB.syncPullFromCloud();
      if (res.ok) {
        lastSyncSig = window.MoonDB.getSyncSignature();
        refreshAll();
        showPendingNotifications();
      } else if (res.error && res.error.toLowerCase().includes('empty')) {
        await window.MoonDB.syncPushToCloud();
      }

      // Smart diff polling: ONLY re-render DOM when data actually changes (keeps Android silky 60fps!)
      setInterval(async () => {
        const pull = await window.MoonDB.syncPullFromCloud();
        if (pull.ok) {
          const sig = window.MoonDB.getSyncSignature();
          if (sig !== lastSyncSig) {
            lastSyncSig = sig;
            refreshAll();
            showPendingNotifications();
          }
        }
      }, 3500);
    }
  }

  window.MoonApp = { toast, refreshAll, updateDbBadge, switchView };
  document.addEventListener('DOMContentLoaded', init);
})();

