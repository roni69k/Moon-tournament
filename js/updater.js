(function () {
  const CHECK_CACHE_KEY = 'moon_updater_last_check';
  const NOTIFIED_TAG_KEY = 'moon_updater_notified_tag';
  const DISMISSED_TAG_KEY = 'moon_updater_dismissed_tag';
  const CHECK_COOLDOWN_MS = 15 * 60 * 1000;

  let latestRelease = null;
  let lastStatus = 'Not checked yet';
  let lastState = 'idle'; // idle | checking | latest | available | error | downloading
  let isDownloading = false;
  let progressListener = null;

  function getCurrentVersion() {
    return String(window.MOON_APP_VERSION || '0.0.0').replace(/^v/i, '').trim();
  }

  function getRepo() {
    return String(window.MOON_GITHUB_REPO || 'roni69k/Moon-tournament').trim();
  }

  function isNativeAndroid() {
    const cap = window.Capacitor;
    if (!cap) return false;
    if (typeof cap.getPlatform === 'function') return cap.getPlatform() === 'android';
    return Boolean(cap.Plugins && cap.Plugins.AppUpdater);
  }

  function getUpdaterPlugin() {
    const cap = window.Capacitor;
    return (cap && cap.Plugins && cap.Plugins.AppUpdater) ? cap.Plugins.AppUpdater : null;
  }

  function parseVersion(ver) {
    return String(ver || '0.0.0')
      .replace(/^v/i, '')
      .split('-')[0]
      .split('.')
      .map((n) => parseInt(n, 10) || 0);
  }

  function isNewerVersion(remote, local) {
    const a = parseVersion(remote);
    const b = parseVersion(local);
    const len = Math.max(a.length, b.length, 3);
    for (let i = 0; i < len; i++) {
      const av = a[i] || 0;
      const bv = b[i] || 0;
      if (av !== bv) return av > bv;
    }
    return false;
  }

  function fmtBytes(bytes) {
    const n = Number(bytes || 0);
    if (!n) return '';
    return (n / (1024 * 1024)).toFixed(1) + ' MB';
  }

  function updateStatusUI() {
    const cur = getCurrentVersion();
    const curText = `v${cur}`;
    document.querySelectorAll('[data-app-version]').forEach((el) => {
      el.textContent = curText;
    });
    document.querySelectorAll('[data-update-status]').forEach((el) => {
      el.textContent = lastStatus;
      el.classList.remove('cool-txt', 'gold-txt', 'emerald-txt', 'rose-txt');
      if (lastState === 'available') el.classList.add('gold-txt');
      else if (lastState === 'latest') el.classList.add('emerald-txt');
      else if (lastState === 'error') el.classList.add('rose-txt');
      else if (lastState === 'checking' || lastState === 'downloading') el.classList.add('cool-txt');
    });

    const installBtns = document.querySelectorAll('[data-update-install-trigger]');
    installBtns.forEach((btn) => {
      btn.classList.toggle('hidden', !latestRelease || !latestRelease.hasUpdate);
    });

    const banner = document.getElementById('update-banner');
    if (banner) {
      const dismissed = sessionStorage.getItem(DISMISSED_TAG_KEY);
      const show = Boolean(latestRelease && latestRelease.hasUpdate && dismissed !== latestRelease.tag);
      banner.classList.toggle('hidden', !show);
      if (show) {
        const textEl = document.getElementById('update-banner-text');
        if (textEl) {
          const sz = latestRelease.apkSize ? ` (${fmtBytes(latestRelease.apkSize)})` : '';
          textEl.textContent = `Update available: v${cur} -> ${latestRelease.tag}${sz}`;
        }
      }
    }

    const adminNotifyBtn = document.getElementById('admin-notify-update-btn');
    if (adminNotifyBtn) {
      adminNotifyBtn.classList.toggle('hidden', !latestRelease || !latestRelease.hasUpdate);
    }
  }

  function setProgress(pct, labelText) {
    const wrap = document.getElementById('update-progress-wrap');
    const fill = document.getElementById('update-progress-fill');
    const label = document.getElementById('update-progress-label');
    if (wrap) wrap.classList.remove('hidden');
    const clamped = Math.max(0, Math.min(100, Math.round(pct)));
    if (fill) fill.style.transform = `scaleX(${(clamped / 100).toFixed(3)})`;
    if (label) label.textContent = labelText || `${clamped}%`;
  }

  function hideProgress() {
    const wrap = document.getElementById('update-progress-wrap');
    if (wrap) wrap.classList.add('hidden');
  }

  function setModalNote(text, showPermBtn) {
    const note = document.getElementById('update-modal-note');
    const permBtn = document.getElementById('update-perm-btn');
    if (note) {
      note.textContent = text || '';
      note.classList.toggle('hidden', !text);
    }
    if (permBtn) {
      permBtn.classList.toggle('hidden', !showPermBtn);
    }
  }

  function openUpdateModal() {
    if (!latestRelease) return;
    const modal = document.getElementById('update-modal');
    if (!modal) return;
    const cur = getCurrentVersion();
    const curEl = document.getElementById('um-current-ver');
    const newEl = document.getElementById('um-new-ver');
    const sizeEl = document.getElementById('um-apk-size');
    const notesEl = document.getElementById('um-release-notes');
    const primaryBtn = document.getElementById('um-install-btn');
    const browserLink = document.getElementById('um-release-link');

    if (curEl) curEl.textContent = `v${cur}`;
    if (newEl) newEl.textContent = latestRelease.tag;
    if (sizeEl) sizeEl.textContent = latestRelease.apkSize ? fmtBytes(latestRelease.apkSize) : 'APK';
    if (notesEl) {
      notesEl.textContent = (latestRelease.notes || '').trim()
        || 'Latest Moon Tournament improvements and fixes from GitHub Releases.';
    }
    if (browserLink) {
      browserLink.href = latestRelease.apkUrl || latestRelease.htmlUrl;
    }
    if (primaryBtn) {
      primaryBtn.disabled = false;
      primaryBtn.textContent = isNativeAndroid()
        ? (getUpdaterPlugin() ? 'Download & Install APK' : 'Download Latest APK')
        : 'Reload Latest Web App';
    }

    hideProgress();
    setModalNote('', false);
    modal.classList.remove('hidden');
  }

  async function maybeNotifyNative(release) {
    try {
      const notified = localStorage.getItem(NOTIFIED_TAG_KEY);
      if (notified === release.tag) return;
      localStorage.setItem(NOTIFIED_TAG_KEY, release.tag);
      const cap = window.Capacitor;
      const LN = cap && cap.Plugins && cap.Plugins.LocalNotifications;
      if (LN && LN.schedule) {
        await LN.schedule({
          notifications: [{
            id: Math.floor(Date.now() % 2147483000),
            title: 'Moon Tournament Update',
            body: `Version ${release.tag} is ready to install from GitHub.`,
            schedule: { at: new Date(Date.now() + 250) }
          }]
        });
      }
    } catch { }
  }

  async function checkForUpdates(opts = {}) {
    const silent = Boolean(opts.silent);
    const force = Boolean(opts.force);

    if (silent && !force) {
      const lastTs = Number(localStorage.getItem(CHECK_CACHE_KEY) || 0);
      if (Date.now() - lastTs < CHECK_COOLDOWN_MS) {
        updateStatusUI();
        return null;
      }
    }

    lastState = 'checking';
    lastStatus = 'Checking GitHub...';
    updateStatusUI();

    try {
      const repo = getRepo();
      const res = await fetch(`https://api.github.com/repos/${repo}/releases/latest?_ts=${Date.now()}`, {
        cache: 'no-store',
        headers: { Accept: 'application/vnd.github+json' }
      });
      if (!res.ok) {
        throw new Error(`GitHub returned ${res.status}`);
      }
      const data = await res.json();
      localStorage.setItem(CHECK_CACHE_KEY, String(Date.now()));

      const tag = String(data.tag_name || '').trim();
      const assets = Array.isArray(data.assets) ? data.assets : [];
      const apkAsset = assets.find((a) => a && /\.apk$/i.test(a.name || '')) || null;
      const hasUpdate = Boolean(tag && isNewerVersion(tag, getCurrentVersion()));

      latestRelease = {
        tag,
        hasUpdate,
        notes: data.body || '',
        publishedAt: data.published_at || '',
        htmlUrl: data.html_url || `https://github.com/${repo}/releases/latest`,
        apkUrl: apkAsset ? apkAsset.browser_download_url : (data.html_url || `https://github.com/${repo}/releases/latest`),
        apkSize: apkAsset ? Number(apkAsset.size || 0) : 0,
        apkName: apkAsset ? apkAsset.name : 'Moon-Tournament.apk'
      };

      if (hasUpdate) {
        lastState = 'available';
        lastStatus = `Update ready: ${tag}`;
        updateStatusUI();
        maybeNotifyNative(latestRelease);
        if (!silent && window.MoonApp) {
          window.MoonApp.toast(`Update ${tag} available!`, 'info');
          openUpdateModal();
        }
      } else {
        lastState = 'latest';
        lastStatus = `Up to date (${tag || 'v' + getCurrentVersion()})`;
        updateStatusUI();
        if (!silent && window.MoonApp) {
          window.MoonApp.toast(`You are on the latest version (v${getCurrentVersion()}).`, 'success');
        }
      }
      return latestRelease;
    } catch (err) {
      lastState = 'error';
      lastStatus = 'Check failed';
      updateStatusUI();
      if (!silent && window.MoonApp) {
        window.MoonApp.toast('Could not check GitHub updates. Try again.', 'error');
      }
      return null;
    }
  }

  async function startDownloadAndInstall() {
    if (!latestRelease || isDownloading) return;

    if (!isNativeAndroid()) {
      const url = new URL(window.location.href);
      url.searchParams.set('u', String(Date.now()));
      window.location.href = url.toString();
      return;
    }

    const plugin = getUpdaterPlugin();
    if (!plugin) {
      window.open(latestRelease.apkUrl || latestRelease.htmlUrl, '_blank');
      return;
    }

    const primaryBtn = document.getElementById('um-install-btn');
    setModalNote('', false);

    try {
      const perm = await plugin.canInstallPackages();
      if (perm && perm.allowed === false) {
        setModalNote(
          'Allow "Install unknown apps" for Moon Tournament once, then return and tap Download & Install APK.',
          true
        );
        return;
      }
    } catch { }

    isDownloading = true;
    lastState = 'downloading';
    lastStatus = 'Downloading APK...';
    updateStatusUI();
    if (primaryBtn) {
      primaryBtn.disabled = true;
      primaryBtn.textContent = 'Downloading...';
    }
    setProgress(2, 'Connecting to GitHub...');

    try {
      if (progressListener && typeof progressListener.remove === 'function') {
        await progressListener.remove();
        progressListener = null;
      }
      if (plugin.addListener) {
        progressListener = await plugin.addListener('downloadProgress', (ev) => {
          const pct = Number(ev && ev.percent || 0);
          const got = fmtBytes(ev && ev.downloaded || 0);
          const tot = fmtBytes(ev && ev.total || latestRelease.apkSize || 0);
          const txt = tot ? `${got} / ${tot} (${pct}%)` : `${pct}%`;
          setProgress(pct, txt);
        });
      }

      const result = await plugin.downloadAndInstall({
        url: latestRelease.apkUrl,
        fileName: latestRelease.apkName || 'Moon-Tournament.apk'
      });

      if (result && result.status === 'permission_required') {
        hideProgress();
        setModalNote('Enable "Install unknown apps" permission, then tap Download & Install APK again.', true);
      } else {
        setProgress(100, 'Installer opened!');
        setModalNote('Tap "Install" on Android\'s prompt to finish updating. If Android reports a signature conflict, uninstall the old APK first once.', false);
      }
    } catch (err) {
      hideProgress();
      const msg = (err && err.message) ? err.message : 'Download failed.';
      setModalNote(`${msg} You can also use "Open Release Page" below.`, false);
      if (window.MoonApp) window.MoonApp.toast('Update download failed.', 'error');
    } finally {
      isDownloading = false;
      lastState = latestRelease && latestRelease.hasUpdate ? 'available' : 'idle';
      lastStatus = latestRelease && latestRelease.hasUpdate ? `Update ready: ${latestRelease.tag}` : `v${getCurrentVersion()}`;
      updateStatusUI();
      if (primaryBtn) {
        primaryBtn.disabled = false;
        primaryBtn.textContent = 'Download & Install APK';
      }
    }
  }

  async function openInstallPermission() {
    const plugin = getUpdaterPlugin();
    if (plugin && plugin.openInstallPermission) {
      try {
        await plugin.openInstallPermission();
      } catch { }
    }
  }

  function wireStaticControls() {
    const bannerUpdateBtn = document.getElementById('update-banner-open');
    const bannerLaterBtn = document.getElementById('update-banner-dismiss');
    const modalInstallBtn = document.getElementById('um-install-btn');
    const modalPermBtn = document.getElementById('update-perm-btn');

    if (bannerUpdateBtn) {
      bannerUpdateBtn.addEventListener('click', openUpdateModal);
    }
    if (bannerLaterBtn) {
      bannerLaterBtn.addEventListener('click', () => {
        if (latestRelease && latestRelease.tag) {
          sessionStorage.setItem(DISMISSED_TAG_KEY, latestRelease.tag);
        }
        updateStatusUI();
      });
    }
    if (modalInstallBtn) {
      modalInstallBtn.addEventListener('click', startDownloadAndInstall);
    }
    if (modalPermBtn) {
      modalPermBtn.addEventListener('click', openInstallPermission);
    }

    document.querySelectorAll('[data-check-update]').forEach((btn) => {
      btn.addEventListener('click', () => checkForUpdates({ silent: false, force: true }));
    });
    document.querySelectorAll('[data-update-install-trigger]').forEach((btn) => {
      btn.addEventListener('click', openUpdateModal);
    });
  }

  function bindDynamicControls(root) {
    if (!root) return;
    root.querySelectorAll('[data-check-update]').forEach((btn) => {
      btn.addEventListener('click', () => checkForUpdates({ silent: false, force: true }));
    });
    root.querySelectorAll('[data-update-install-trigger]').forEach((btn) => {
      btn.addEventListener('click', openUpdateModal);
    });
    const notifyBtn = root.querySelector('#admin-notify-update-btn');
    if (notifyBtn) {
      notifyBtn.addEventListener('click', () => {
        if (!latestRelease || !latestRelease.hasUpdate) return;
        const res = window.MoonDB.sendAdminNotification({
          targetUserId: 'all',
          title: 'App Update Available',
          message: `Moon Tournament ${latestRelease.tag} is live! Open Profile -> Check for Updates to install.`,
          type: 'info'
        });
        if (res.ok && window.MoonApp) {
          window.MoonApp.toast(`Update alert sent to ${res.count} player(s)!`, 'success');
        }
      });
    }
    updateStatusUI();
  }

  function init() {
    wireStaticControls();
    updateStatusUI();
    setTimeout(() => checkForUpdates({ silent: true }), 2500);
  }

  window.MoonUpdater = {
    init,
    checkForUpdates,
    openUpdateModal,
    bindDynamicControls,
    getCurrentVersion,
    getLatestRelease: () => latestRelease,
    updateStatusUI
  };
})();
