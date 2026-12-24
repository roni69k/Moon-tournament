(function () {
  let activeTab = 'tournaments';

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

  function userNameById(id) {
    const u = window.MoonDB.getUsers().find((x) => x.id === id);
    return u ? `${u.name} (${u.username})` : id;
  }

  function openTourneyModal(tourney) {
    const modal = document.getElementById('admin-tourney-modal');
    const titleEl = document.getElementById('atm-title');
    titleEl.textContent = tourney ? 'Edit Tournament' : window.MoonI18n.t('createTournament');

    document.getElementById('at-id').value = tourney ? tourney.id : '';
    document.getElementById('at-title').value = tourney ? tourney.title : '';
    document.getElementById('at-map').value = tourney ? tourney.map : 'Bermuda';
    document.getElementById('at-mode').value = tourney ? tourney.mode : 'Solo';
    document.getElementById('at-status').value = tourney ? tourney.status : 'upcoming';
    document.getElementById('at-slots').value = tourney ? tourney.maxSlots : 48;
    document.getElementById('at-entry').value = tourney ? tourney.entryFee : 20;
    document.getElementById('at-prize').value = tourney ? tourney.prizePool : 1000;
    document.getElementById('at-perkill').value = tourney ? tourney.perKill : 15;
    document.getElementById('at-roomid').value = tourney ? (tourney.roomId || '') : '';
    document.getElementById('at-roompass').value = tourney ? (tourney.roomPass || '') : '';
    document.getElementById('at-rules').value = tourney ? (tourney.rules || '') : '';

    if (tourney && tourney.startTime) {
      document.getElementById('at-time').value = tourney.startTime.slice(0, 16);
    } else {
      const d = new Date(Date.now() + 2 * 3600 * 1000);
      const pad = (n) => String(n).padStart(2, '0');
      document.getElementById('at-time').value =
        `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
    }

    modal.classList.remove('hidden');
  }

  function renderStats() {
    const users = window.MoonDB.getUsers();
    const tourneys = window.MoonDB.getTournaments();
    const txs = window.MoonDB.getAllTransactions();

    const pendingDep = txs.filter((t) => t.type === 'deposit' && t.status === 'pending').length;
    const pendingWd = txs.filter((t) => t.type === 'withdraw' && t.status === 'pending').length;
    const liveCount = tourneys.filter((t) => t.status === 'live').length;
    const totalPrize = tourneys.reduce((s, t) => s + Number(t.prizePool || 0), 0);

    document.getElementById('admin-stats-grid').innerHTML = `
      <div class="admin-stat"><small>Total Users</small><strong>${users.length}</strong></div>
      <div class="admin-stat"><small>Tournaments</small><strong>${tourneys.length}</strong></div>
      <div class="admin-stat"><small>Live Matches</small><strong>${liveCount}</strong></div>
      <div class="admin-stat ${pendingDep ? 'warn' : ''}"><small>Pending Deposits</small><strong>${pendingDep}</strong></div>
      <div class="admin-stat ${pendingWd ? 'warn' : ''}"><small>Pending Withdrawals</small><strong>${pendingWd}</strong></div>
      <div class="admin-stat"><small>Total Prize Pool</small><strong>₹${totalPrize.toLocaleString('en-IN')}</strong></div>
    `;
  }

  function renderTournamentsTab(container) {
    const list = window.MoonDB.getTournaments();
    if (!list.length) {
      container.innerHTML = `
        <div class="empty-state">
          <div class="empty-icon">
            <svg aria-hidden="true" viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="2"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
          </div>
          <strong>No Tournaments Live</strong>
          <p>Create your first Free Fire custom room and players will see it immediately.</p>
          <button type="button" class="btn btn-primary btn-sm" id="empty-create-t">+ Create Tournament</button>
        </div>`;
      const ct = document.getElementById('empty-create-t');
      if (ct) ct.addEventListener('click', () => openTourneyModal(null));
      return;
    }

    container.innerHTML = `
      <div class="admin-list-header">
        <span class="muted small">${list.length} Tournaments</span>
        <button type="button" class="btn btn-sm btn-danger" id="admin-delete-all-t">Delete All</button>
      </div>
      <div class="admin-card-list">
        ${list.map((t) => `
          <div class="admin-item-card">
            <div class="aic-top">
              <div class="aic-title-wrap">
                <div class="t-badges">
                  <span class="badge badge-${esc(t.status)}">${esc(cap(t.status))}</span>
                  <span class="badge badge-mode">${esc(t.mode)}</span>
                  <span class="badge badge-mode">${esc(t.map)}</span>
                </div>
                <strong class="aic-title">${esc(t.title)}</strong>
                <div class="muted small meta-inline"><span>${formatDate(t.startTime)}</span><span>${t.joinedUsers.length}/${t.maxSlots} slots</span></div>
              </div>
              <div class="aic-amount">
                <span class="gold-txt">${fmtInr(t.prizePool)}</span>
                <small class="muted">Entry ${fmtInr(t.entryFee)}</small>
              </div>
            </div>
            <div class="aic-meta-row">
              <span>${t.roomId ? `Room: <code>${esc(t.roomId)}</code> / <code>${esc(t.roomPass || '-')}</code>` : '<span class="muted">Room ID not set yet</span>'}</span>
            </div>
            <div class="aic-actions">
              <button type="button" class="btn btn-sm btn-ghost" data-edit-t="${esc(t.id)}">Edit</button>
              <button type="button" class="btn btn-sm btn-danger" data-del-t="${esc(t.id)}">Delete</button>
            </div>
          </div>
        `).join('')}
      </div>
    `;

    const delAllBtn = document.getElementById('admin-delete-all-t');
    if (delAllBtn) {
      delAllBtn.addEventListener('click', () => {
        if (!confirm(`Delete ALL ${list.length} tournaments? This cannot be undone.`)) return;
        window.MoonDB.deleteAllTournaments();
        window.MoonApp.toast('All tournaments deleted!', 'info');
        render();
        window.MoonApp.refreshAll();
      });
    }
    container.querySelectorAll('[data-edit-t]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const found = window.MoonDB.getTournaments().find((x) => x.id === btn.getAttribute('data-edit-t'));
        if (found) openTourneyModal(found);
      });
    });
    container.querySelectorAll('[data-del-t]').forEach((btn) => {
      btn.addEventListener('click', () => {
        if (!confirm('Delete this tournament?')) return;
        window.MoonDB.deleteTournament(btn.getAttribute('data-del-t'));
        window.MoonApp.toast('Tournament deleted.', 'info');
        render();
        window.MoonApp.refreshAll();
      });
    });
  }

  function renderDepositsTab(container) {
    const deposits = window.MoonDB.getAllTransactions().filter((t) => t.type === 'deposit');
    if (!deposits.length) {
      container.innerHTML = `<div class="empty-state">No deposit requests yet.</div>`;
      return;
    }

    container.innerHTML = `
      <div class="admin-card-list">
        ${deposits.map((tx) => `
          <div class="admin-item-card">
            <div class="aic-top">
              <div class="aic-title-wrap">
                <strong class="aic-title">${esc(userNameById(tx.userId))}</strong>
                <div class="muted small meta-inline"><span>${formatDate(tx.createdAt)}</span><span>${esc(tx.method.toUpperCase())}</span></div>
              </div>
              <div class="aic-amount">
                <span class="${tx.status === 'rejected' ? 'muted' : 'emerald-txt'}">+${fmtInr(tx.amount, 2)}</span>
                <span class="badge badge-${esc(tx.status)}">${esc(cap(tx.status))}</span>
              </div>
            </div>
            <div class="aic-meta-row">
              <span>UTR / Ref: <code>${esc(tx.ref || '-')}</code></span>
            </div>
            ${tx.status === 'pending' ? `
              <div class="aic-actions">
                <button type="button" class="btn btn-sm btn-success" data-dep-approve="${esc(tx.id)}">Approve</button>
                <button type="button" class="btn btn-sm btn-danger" data-dep-reject="${esc(tx.id)}">Reject</button>
              </div>
            ` : ''}
          </div>
        `).join('')}
      </div>
    `;

    container.querySelectorAll('[data-dep-approve]').forEach((btn) => {
      btn.addEventListener('click', () => {
        window.MoonDB.processDeposit(btn.getAttribute('data-dep-approve'), true);
        window.MoonApp.toast('Deposit approved & balance credited!', 'success');
        render();
        window.MoonApp.refreshAll();
      });
    });
    container.querySelectorAll('[data-dep-reject]').forEach((btn) => {
      btn.addEventListener('click', () => {
        window.MoonDB.processDeposit(btn.getAttribute('data-dep-reject'), false);
        window.MoonApp.toast('Deposit rejected.', 'info');
        render();
        window.MoonApp.refreshAll();
      });
    });
  }

  function renderWithdrawDetails(tx) {
    const d = tx.details || {};
    if (tx.method === 'upi') {
      return `<div><strong>UPI:</strong> <code>${esc(d.upiId || '-')}</code></div><div class="muted small">${esc(d.name || '')}</div>`;
    }
    if (tx.method === 'redeem') {
      return `<div><strong>Google Play Code</strong></div><div class="muted small">Send to: ${esc(d.contact || '-')}</div>${tx.redeemCode ? `<span class="tx-code-pill">${esc(tx.redeemCode)}</span>` : ''}`;
    }
    if (tx.method === 'bank') {
      return `<div><strong>${esc(d.bankName || 'Bank')}</strong> ${esc(d.holder || '')}</div><div class="muted small">A/C: ${esc(d.account || '-')} | IFSC: ${esc(d.ifsc || '-')}</div>`;
    }
    if (tx.method === 'usdt') {
      return `<div><strong>TRC20:</strong> <code>${esc(d.address || '-')}</code></div><div class="muted small">2% fee: ₹${Number(tx.fee || 0).toFixed(2)} | Net: ₹${Number(tx.netAmount || 0).toFixed(2)} (~${tx.estUsdt || 0} USDT)</div>`;
    }
    return '-';
  }

  function renderWithdrawalsTab(container) {
    const wds = window.MoonDB.getAllTransactions().filter((t) => t.type === 'withdraw');
    if (!wds.length) {
      container.innerHTML = `<div class="empty-state">No withdrawal requests yet.</div>`;
      return;
    }

    container.innerHTML = `
      <div class="admin-card-list">
        ${wds.map((tx) => `
          <div class="admin-item-card">
            <div class="aic-top">
              <div class="aic-title-wrap">
                <strong class="aic-title">${esc(userNameById(tx.userId))}</strong>
                <div class="muted small meta-inline"><span>${formatDate(tx.createdAt)}</span><span>${esc(tx.method.toUpperCase())}</span></div>
              </div>
              <div class="aic-amount">
                <span class="rose-txt">-${fmtInr(tx.amount, 2)}</span>
                <span class="badge badge-${esc(tx.status)}">${esc(cap(tx.status))}</span>
              </div>
            </div>
            <div class="aic-meta-row aic-stack">
              ${renderWithdrawDetails(tx)}
              ${tx.fee > 0 ? `<div class="small fee-line">2% fee: -${fmtInr(tx.fee, 2)} | Pay: <strong>${fmtInr(tx.netAmount, 2)}</strong></div>` : ''}
            </div>
            ${tx.status === 'pending' ? `
              ${tx.method === 'redeem' ? `<input type="text" class="aic-code-input" id="wd-code-${esc(tx.id)}" placeholder="Paste Google Play Redeem Code" />` : ''}
              <div class="aic-actions">
                <button type="button" class="btn btn-sm btn-success" data-wd-approve="${esc(tx.id)}">Approve</button>
                <button type="button" class="btn btn-sm btn-danger" data-wd-reject="${esc(tx.id)}">Reject & Refund</button>
              </div>
            ` : ''}
          </div>
        `).join('')}
      </div>
    `;

    container.querySelectorAll('[data-wd-approve]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const id = btn.getAttribute('data-wd-approve');
        const codeInput = document.getElementById(`wd-code-${id}`);
        const extra = codeInput ? codeInput.value.trim() : '';
        window.MoonDB.processWithdraw(id, true, extra);
        window.MoonApp.toast('Withdrawal marked approved!', 'success');
        render();
        window.MoonApp.refreshAll();
      });
    });
    container.querySelectorAll('[data-wd-reject]').forEach((btn) => {
      btn.addEventListener('click', () => {
        window.MoonDB.processWithdraw(btn.getAttribute('data-wd-reject'), false);
        window.MoonApp.toast('Withdrawal rejected & refunded to user winning balance.', 'info');
        render();
        window.MoonApp.refreshAll();
      });
    });
  }

  function renderUsersTab(container) {
    const users = window.MoonDB.getUsers();
    container.innerHTML = `
      <div class="admin-card-list">
        ${users.map((u) => `
          <div class="admin-item-card ${u.isBlocked ? 'is-blocked' : ''}">
            <div class="aic-top">
              <div class="aic-title-wrap">
                <strong class="aic-title">${esc(u.name)}</strong>
                <div class="muted small meta-inline"><span>${esc(u.username)}</span><span>UID: <code>${esc(u.ffUid)}</code></span></div>
              </div>
              <span class="badge ${u.isBlocked ? 'badge-rejected' : (u.role === 'admin' ? 'badge-pending' : 'badge-mode')}">${u.isBlocked ? 'Blocked' : esc(cap(u.role))}</span>
            </div>
            <div class="aic-bal-grid">
              <div><small>Deposit</small><strong>${fmtInr(u.depositBalance, 2)}</strong></div>
              <div><small>Winning</small><strong class="emerald-txt">${fmtInr(u.winningBalance, 2)}</strong></div>
            </div>
            <div class="aic-adjust-row">
              <input type="number" class="aic-amt-input" id="adj-amt-${esc(u.id)}" placeholder="₹ Amt" value="100" />
              <button type="button" class="btn btn-sm btn-success" data-add-win="${esc(u.id)}">+Win</button>
              <button type="button" class="btn btn-sm btn-danger" data-rem-win="${esc(u.id)}">-Win</button>
              <button type="button" class="btn btn-sm btn-ghost" data-add-dep="${esc(u.id)}">+Dep</button>
              <button type="button" class="btn btn-sm btn-danger" data-rem-dep="${esc(u.id)}">-Dep</button>
            </div>
            ${u.role !== 'admin' ? `
              <div class="aic-actions">
                <button type="button" class="btn btn-sm ${u.isBlocked ? 'btn-success' : 'btn-danger'} btn-block" data-toggle-block="${esc(u.id)}" data-blocked="${u.isBlocked ? '1' : '0'}">${u.isBlocked ? 'Unblock User' : 'Block User'}</button>
              </div>
            ` : ''}
          </div>
        `).join('')}
      </div>
    `;

    function getAdjAmt(id) {
      const el = document.getElementById(`adj-amt-${id}`);
      const val = Number(el ? el.value : 0);
      return Number.isFinite(val) && val > 0 ? val : 0;
    }
    container.querySelectorAll('[data-add-win]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const id = btn.getAttribute('data-add-win');
        const amt = getAdjAmt(id);
        if (!amt) return window.MoonApp.toast('Enter valid amount.', 'error');
        window.MoonDB.adjustUserBalance(id, 'winningBalance', amt);
        window.MoonApp.toast(`Added ₹${amt} to winning balance.`, 'success');
        render();
        window.MoonApp.refreshAll();
      });
    });
    container.querySelectorAll('[data-rem-win]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const id = btn.getAttribute('data-rem-win');
        const amt = getAdjAmt(id);
        if (!amt) return window.MoonApp.toast('Enter valid amount.', 'error');
        window.MoonDB.adjustUserBalance(id, 'winningBalance', -amt);
        window.MoonApp.toast(`Removed ₹${amt} from winning balance.`, 'info');
        render();
        window.MoonApp.refreshAll();
      });
    });
    container.querySelectorAll('[data-add-dep]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const id = btn.getAttribute('data-add-dep');
        const amt = getAdjAmt(id);
        if (!amt) return window.MoonApp.toast('Enter valid amount.', 'error');
        window.MoonDB.adjustUserBalance(id, 'depositBalance', amt);
        window.MoonApp.toast(`Added ₹${amt} to deposit balance.`, 'success');
        render();
        window.MoonApp.refreshAll();
      });
    });
    container.querySelectorAll('[data-rem-dep]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const id = btn.getAttribute('data-rem-dep');
        const amt = getAdjAmt(id);
        if (!amt) return window.MoonApp.toast('Enter valid amount.', 'error');
        window.MoonDB.adjustUserBalance(id, 'depositBalance', -amt);
        window.MoonApp.toast(`Removed ₹${amt} from deposit balance.`, 'info');
        render();
        window.MoonApp.refreshAll();
      });
    });
    container.querySelectorAll('[data-toggle-block]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const id = btn.getAttribute('data-toggle-block');
        const currentlyBlocked = btn.getAttribute('data-blocked') === '1';
        window.MoonDB.setUserBlocked(id, !currentlyBlocked);
        window.MoonApp.toast(!currentlyBlocked ? 'User blocked!' : 'User unblocked!', !currentlyBlocked ? 'info' : 'success');
        render();
        window.MoonApp.refreshAll();
      });
    });
  }

  function renderSettingsTab(container) {
    const s = window.MoonDB.getSettings();
    const cloud = window.MoonDB.getCloudConfig();

    container.innerHTML = `
      <div class="profile-grid">
        <div class="panel-card">
          <h3 class="panel-title">Payment & App Settings</h3>
          <form id="admin-settings-form" class="form-stack">
            <div class="form-group">
              <label>Deposit UPI ID</label>
              <input type="text" id="set-upi" value="${esc(s.upiId)}" required />
            </div>
            <div class="form-group">
              <label>UPI QR Code Image</label>
              <div class="qr-settings-row">
                <img id="set-qr-preview" src="${s.upiQrBase64 || 'assets/upi_qr.jpg'}" alt="QR Preview" class="qr-preview-img" />
                <div class="qr-upload-actions">
                  <label class="btn btn-ghost btn-sm file-btn-label">
                    Upload New QR
                    <input type="file" id="set-qr-upload" accept="image/*" class="file-input-hidden" />
                  </label>
                  <button type="button" class="btn btn-danger btn-sm" id="set-qr-reset">Reset Default QR</button>
                </div>
              </div>
            </div>
            <div class="form-group">
              <label>Deposit USDT TRC20 Address</label>
              <input type="text" id="set-usdt" value="${esc(s.usdtAddress)}" required />
            </div>
            <div class="form-row-2">
              <div class="form-group">
                <label>1 USDT = ₹ INR Rate</label>
                <input type="number" step="0.1" id="set-rate" value="${esc(s.usdtRateInr)}" required />
              </div>
              <div class="form-group">
                <label>USDT Withdrawal Fee (%)</label>
                <input type="number" step="0.1" id="set-fee" value="${esc(s.usdtFeePercent)}" required />
              </div>
            </div>
            <div class="form-row-2">
              <div class="form-group">
                <label>Min Deposit (₹)</label>
                <input type="number" id="set-mindep" value="${esc(s.minDeposit)}" required />
              </div>
              <div class="form-group">
                <label>Min Withdrawal (₹)</label>
                <input type="number" id="set-minwd" value="${esc(s.minWithdraw)}" required />
              </div>
            </div>
            <div class="form-group">
              <label>Announcement Banner</label>
              <textarea id="set-announcement" rows="2">${esc(s.announcement)}</textarea>
            </div>
            <div class="divider"></div>
            <div class="form-group">
              <label>Telegram Bot Bridge URL</label>
              <input type="url" id="set-tg-url" value="${esc(s.telegramBridgeUrl || 'http://127.0.0.1:4190')}" placeholder="http://127.0.0.1:4190" />
            </div>
            <label class="check-row">
              <input type="checkbox" id="set-tg-enabled" ${s.telegramEnabled !== false ? 'checked' : ''} />
              Forward Deposit & Withdrawal Requests to Telegram Bot
            </label>
            <button type="submit" class="btn btn-primary">Save Settings</button>
          </form>
        </div>

        <div class="panel-card">
          <h3 class="panel-title">Local DB & Free Online DB Sync</h3>
          <p class="muted small">
            Currently using fast <strong>localStorage DB</strong>. Optionally connect a free <strong>Firebase Realtime Database</strong> URL to sync online across devices.
          </p>
          <form id="cloud-db-form" class="form-stack">
            <div class="form-group">
              <label>Firebase Realtime DB URL (free tier)</label>
              <input type="url" id="cloud-url" value="${esc(cloud.firebaseUrl || '')}" placeholder="https://your-project-default-rtdb.firebaseio.com" />
            </div>
            <label class="check-row">
              <input type="checkbox" id="cloud-enabled" ${cloud.enabled ? 'checked' : ''} />
              Enable Online Cloud Sync
            </label>
            <div class="action-group">
              <button type="submit" class="btn btn-primary btn-sm">Save Cloud Config</button>
              <button type="button" class="btn btn-ghost btn-sm" id="cloud-pull-btn">Pull Online Data</button>
            </div>
          </form>

          <div class="divider"></div>
          <h4 class="rules-heading">GitHub Self-Updater</h4>
          <div class="update-row">
            <div class="update-row-meta">
              <span class="small muted">Version: <strong class="measured" data-app-version>v3.3.0</strong></span>
              <span class="small muted" data-update-status>Not checked yet</span>
            </div>
            <div class="action-group">
              <button type="button" class="btn btn-ghost btn-sm" data-check-update>Check GitHub</button>
              <button type="button" class="btn btn-primary btn-sm hidden" data-update-install-trigger>Install Update</button>
              <button type="button" class="btn btn-ghost btn-sm hidden" id="admin-notify-update-btn">Notify Players</button>
            </div>
          </div>

          <div class="divider"></div>
          <h4 class="rules-heading">Backup & Reset</h4>
          <div class="action-group">
            <button type="button" class="btn btn-ghost btn-sm" id="export-db-btn">Export JSON</button>
            <label class="btn btn-ghost btn-sm file-btn-label">
              Import JSON
              <input type="file" id="import-db-input" accept=".json" class="file-input-hidden" />
            </label>
            <button type="button" class="btn btn-danger btn-sm" id="reset-db-btn">Reset Demo Data</button>
          </div>
        </div>
      </div>
    `;

    let pendingQrBase64 = s.upiQrBase64 || '';
    const qrUpload = document.getElementById('set-qr-upload');
    const qrPreview = document.getElementById('set-qr-preview');
    const qrReset = document.getElementById('set-qr-reset');
    if (qrUpload) {
      qrUpload.addEventListener('change', (e) => {
        const file = e.target.files[0];
        if (!file) return;
        const reader = new FileReader();
        reader.onload = () => {
          const img = new Image();
          img.onload = () => {
            const maxDim = 520;
            const scale = Math.min(1, maxDim / Math.max(img.width, img.height));
            const canvas = document.createElement('canvas');
            canvas.width = Math.round(img.width * scale);
            canvas.height = Math.round(img.height * scale);
            canvas.getContext('2d').drawImage(img, 0, 0, canvas.width, canvas.height);
            pendingQrBase64 = canvas.toDataURL('image/jpeg', 0.78);
            if (qrPreview) qrPreview.src = pendingQrBase64;
            window.MoonApp.toast('QR ready — click Save Settings!', 'info');
          };
          img.src = reader.result;
        };
        reader.readAsDataURL(file);
      });
    }
    if (qrReset) {
      qrReset.addEventListener('click', () => {
        pendingQrBase64 = '';
        if (qrPreview) qrPreview.src = 'assets/upi_qr.jpg';
        window.MoonApp.toast('Reset to default QR — click Save Settings!', 'info');
      });
    }

    document.getElementById('admin-settings-form').addEventListener('submit', (e) => {
      e.preventDefault();
      window.MoonDB.updateSettings({
        upiId: document.getElementById('set-upi').value.trim(),
        upiQrBase64: pendingQrBase64,
        usdtAddress: document.getElementById('set-usdt').value.trim(),
        usdtRateInr: Number(document.getElementById('set-rate').value) || 84,
        usdtFeePercent: Number(document.getElementById('set-fee').value) || 2,
        minDeposit: Number(document.getElementById('set-mindep').value) || 10,
        minWithdraw: Number(document.getElementById('set-minwd').value) || 50,
        announcement: document.getElementById('set-announcement').value.trim(),
        telegramBridgeUrl: document.getElementById('set-tg-url').value.trim().replace(/\/+$/, ''),
        telegramEnabled: document.getElementById('set-tg-enabled').checked
      });
      window.MoonApp.toast('Settings saved!', 'success');
      window.MoonApp.refreshAll();
    });

    document.getElementById('cloud-db-form').addEventListener('submit', (e) => {
      e.preventDefault();
      const cfg = {
        firebaseUrl: document.getElementById('cloud-url').value.trim(),
        enabled: document.getElementById('cloud-enabled').checked
      };
      window.MoonDB.setCloudConfig(cfg);
      if (cfg.enabled && cfg.firebaseUrl) window.MoonDB.syncPushToCloud();
      window.MoonApp.updateDbBadge();
      window.MoonApp.toast(cfg.enabled ? 'Cloud sync enabled!' : 'Using local DB only.', 'success');
    });

    document.getElementById('cloud-pull-btn').addEventListener('click', async () => {
      const res = await window.MoonDB.syncPullFromCloud();
      if (res.ok) {
        window.MoonApp.toast('Synced data from online DB!', 'success');
        render();
        window.MoonApp.refreshAll();
      } else {
        window.MoonApp.toast(res.error || 'Could not pull data.', 'error');
      }
    });

    document.getElementById('export-db-btn').addEventListener('click', () => {
      const blob = new Blob([window.MoonDB.exportJson()], { type: 'application/json' });
      const a = document.createElement('a');
      a.href = URL.createObjectURL(blob);
      a.download = 'moon-tournament-backup.json';
      a.click();
      URL.revokeObjectURL(a.href);
    });

    document.getElementById('import-db-input').addEventListener('change', (e) => {
      const file = e.target.files[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = () => {
        try {
          window.MoonDB.importJson(reader.result);
          window.MoonApp.toast('Backup imported successfully!', 'success');
          render();
          window.MoonApp.refreshAll();
        } catch (err) {
          window.MoonApp.toast(err.message, 'error');
        }
      };
      reader.readAsText(file);
    });

    document.getElementById('reset-db-btn').addEventListener('click', () => {
      if (!confirm('Reset all local data back to default demo data?')) return;
      window.MoonDB.resetDemo();
      window.MoonApp.toast('Demo data restored.', 'info');
      render();
      window.MoonApp.refreshAll();
    });

    if (window.MoonUpdater && window.MoonUpdater.bindDynamicControls) {
      window.MoonUpdater.bindDynamicControls(container);
    }
  }

  function renderNotificationsTab(container) {
    const users = window.MoonDB.getUsers().filter((u) => u.role !== 'admin');
    const recent = window.MoonDB.getAllNotifications().slice(0, 25);

    container.innerHTML = `
      <div class="profile-grid">
        <div class="panel-card">
          <h3 class="panel-title">Send Notification to Users</h3>
          <form id="admin-notify-form" class="form-stack">
            <div class="form-group">
              <label>Send To</label>
              <select id="notif-target">
                <option value="all">All Players (${users.length})</option>
                ${users.map((u) => `<option value="${esc(u.id)}">${esc(u.name)} (${esc(u.username)})</option>`).join('')}
              </select>
            </div>
            <div class="form-group">
              <label>Title</label>
              <input type="text" id="notif-title" value="Moon Tournament" required placeholder="e.g. Room ID Dropped!" />
            </div>
            <div class="form-group">
              <label>Message</label>
              <textarea id="notif-message" rows="3" required placeholder="e.g. Match starts in 10 minutes! Check My Matches for Room ID & Password."></textarea>
            </div>
            <div class="form-group">
              <label>Alert Style</label>
              <select id="notif-type">
                <option value="info">Info (Blue)</option>
                <option value="success">Success (Green)</option>
                <option value="error">Important / Warning (Red)</option>
              </select>
            </div>
            <button type="submit" class="btn btn-primary btn-block">Send Notification Now</button>
          </form>
        </div>

        <div class="panel-card">
          <h3 class="panel-title">Recent Sent Alerts</h3>
          ${recent.length ? `
            <div class="tx-list">
              ${recent.map((n) => `
                <div class="tx-item">
                  <div class="tx-left">
                    <span class="tx-title">${esc(n.title || 'Moon Tournament')}</span>
                    <span class="tx-meta">${esc(n.message)}</span>
                    <span class="small muted meta-inline"><span>To: ${esc(userNameById(n.userId))}</span><span>${formatDate(n.createdAt)}</span></span>
                  </div>
                  <span class="badge ${n.read ? 'badge-completed' : 'badge-upcoming'}">${n.read ? 'Delivered' : 'Queued'}</span>
                </div>
              `).join('')}
            </div>
          ` : `<div class="empty-state">No notifications sent yet.</div>`}
        </div>
      </div>
    `;

    document.getElementById('admin-notify-form').addEventListener('submit', (e) => {
      e.preventDefault();
      const res = window.MoonDB.sendAdminNotification({
        targetUserId: document.getElementById('notif-target').value,
        title: document.getElementById('notif-title').value,
        message: document.getElementById('notif-message').value,
        type: document.getElementById('notif-type').value
      });
      if (!res.ok) return window.MoonApp.toast(res.error, 'error');
      window.MoonApp.toast(`Notification sent to ${res.count} user(s)!`, 'success');
      render();
    });
  }

  function render() {
    renderStats();
    const container = document.getElementById('admin-tab-content');
    if (!container) return;
    if (activeTab === 'tournaments') renderTournamentsTab(container);
    else if (activeTab === 'deposits') renderDepositsTab(container);
    else if (activeTab === 'withdrawals') renderWithdrawalsTab(container);
    else if (activeTab === 'users') renderUsersTab(container);
    else if (activeTab === 'notifications') renderNotificationsTab(container);
    else if (activeTab === 'settings') renderSettingsTab(container);
  }

  function init() {
    document.getElementById('admin-new-tourney-btn').addEventListener('click', () => openTourneyModal(null));

    document.querySelectorAll('[data-admin-tab]').forEach((btn) => {
      btn.addEventListener('click', () => {
        activeTab = btn.getAttribute('data-admin-tab');
        document.querySelectorAll('[data-admin-tab]').forEach((b) => b.classList.toggle('active', b === btn));
        render();
      });
    });

    document.getElementById('admin-tourney-form').addEventListener('submit', (e) => {
      e.preventDefault();
      const id = document.getElementById('at-id').value.trim();
      window.MoonDB.saveTournament({
        id: id || undefined,
        title: document.getElementById('at-title').value.trim(),
        map: document.getElementById('at-map').value,
        mode: document.getElementById('at-mode').value,
        status: document.getElementById('at-status').value,
        maxSlots: Number(document.getElementById('at-slots').value) || 48,
        entryFee: Number(document.getElementById('at-entry').value) || 0,
        prizePool: Number(document.getElementById('at-prize').value) || 0,
        perKill: Number(document.getElementById('at-perkill').value) || 0,
        startTime: document.getElementById('at-time').value,
        roomId: document.getElementById('at-roomid').value.trim(),
        roomPass: document.getElementById('at-roompass').value.trim(),
        rules: document.getElementById('at-rules').value.trim()
      });
      document.getElementById('admin-tourney-modal').classList.add('hidden');
      window.MoonApp.toast(id ? 'Tournament updated!' : 'New tournament created!', 'success');
      render();
      window.MoonApp.refreshAll();
    });
  }

  window.MoonAdmin = { init, render };
})();

