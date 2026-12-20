/* ==========================================================================
   OFFBEAT · app.js
   Vanilla JS only. No external libraries, fonts, audio files or images.
   Sections: theme → shape morph → shared UI → tickets → dialogs → local synth.
   ========================================================================== */

(() => {
  "use strict";

  const doc = document;
  const root = doc.documentElement;
  root.classList.add("js");

  const $ = (selector, context = doc) => context.querySelector(selector);
  const $$ = (selector, context = doc) => Array.from(context.querySelectorAll(selector));
  const clamp = (value, min, max) => Math.min(max, Math.max(min, value));
  const pad2 = (number) => String(number).padStart(2, "0");
  const reduceQuery = window.matchMedia("(prefers-reduced-motion: reduce)");
  let reduceMotion = reduceQuery.matches;

  const NIGHT_TO_MOOD = { "12.18": "open", "12.19": "distortion", "12.20": "afterglow" };
  const LETTERS = ["A", "B", "C"];
  const TIERS = {
    single: {
      name: "单夜票",
      price: 268,
      note: "任选一夜，周五至周日均可入场。",
      code: "NIGHT",
    },
    pass: {
      name: "三日通票",
      price: 598,
      note: "三夜都在，一张手环走完全程。",
      code: "PASS",
    },
    duo: {
      name: "双人通票",
      price: 1096,
      note: "两人同行，三夜不落，仅限同一订单。",
      code: "DUO",
    },
  };

  const THEME_KEY = "offbeat-theme";
  const queryTheme = new URLSearchParams(location.search).get("theme");

  function safeGet(key) {
    try {
      return localStorage.getItem(key);
    } catch (error) {
      return null;
    }
  }

  function safeSet(key, value) {
    try {
      localStorage.setItem(key, value);
    } catch (error) {
      /* file:// privacy modes can disable storage; the theme still applies for this page view. */
    }
  }

  function formatPrice(value) {
    return `¥${Number(value).toLocaleString("en-US")}`;
  }

  function hashString(text) {
    let hash = 2166136261;
    for (let index = 0; index < text.length; index += 1) {
      hash ^= text.charCodeAt(index);
      hash = Math.imul(hash, 16777619);
    }
    return Math.abs(hash) || 1;
  }

  function mulberry32(seed) {
    let value = seed >>> 0;
    return () => {
      value = (value + 0x6d2b79f5) | 0;
      let t = Math.imul(value ^ (value >>> 15), 1 | value);
      t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
  }

  /* ---------- DOM references ---------- */

  const el = {
    metaTheme: $("#meta-theme-color"),
    header: $("#site-header"),
    hero: $("#hero"),
    menuToggle: $("#menu-toggle"),
    themeToggles: $$("[data-theme-toggle]"),
    navDialog: $("#nav-dialog"),
    tickerBand: $(".ticker-band"),
    tickerToggle: $("[data-ticker-toggle]"),
    heroSplit: $("#hero-split"),
    splitMain: $("[data-split-main]"),
    splitToggle: $("[data-split-toggle]"),
    splitMenu: $("#split-menu"),
    nightsTrack: $("#nights-track"),
    nightCards: $$("[data-night-card]"),
    nightsPrev: $("#nights-prev"),
    nightsNext: $("#nights-next"),
    carouselCurrent: $("#carousel-current"),
    nightsStatus: $("#nights-status"),
    lineupGroup: $('[data-segmented="lineup"]'),
    lineupList: $("#lineup-list"),
    lineupItems: $$("#lineup-list .lineup__item"),
    lineupRows: $$("#lineup-list .artist-row"),
    lineupEmpty: $("#lineup-empty"),
    lineupCount: $("#lineup-count"),
    lineupTitle: $("#lineup-title"),
    filterReset: $("[data-filter-reset]"),
    deckPlay: $("#deck-play"),
    deckNext: $("#deck-next"),
    deckNow: $("#deck-now"),
    deckSub: $("#deck-sub"),
    deckBpm: $("#deck-bpm"),
    deckLabel: $("#deck-progress-label"),
    deckTime: $("#deck-time"),
    deckCanvas: $("#deck-canvas"),
    wavies: $$("[data-wavy]"),
    playerToolbar: $("#player-toolbar"),
    playerTitle: $("#player-title"),
    playerSub: $("#player-sub"),
    playerPlay: $("#player-play"),
    playerNext: $("#player-next"),
    playerClose: $("#player-close"),
    announcer: $("#player-announcer"),
    tierGroup: $('[data-segmented="tiers"]'),
    tierButtons: $$('[data-segmented="tiers"] [data-tier]'),
    tierNote: $("#tier-note"),
    summaryTier: $("#summary-tier"),
    summaryQty: $("#summary-qty"),
    summaryTotal: $("#summary-total"),
    qtyRoot: $("[data-quantity]"),
    ticketDialog: $("#ticket-dialog"),
    ticketSheet: $("#ticket-sheet"),
    sheetHandle: $("#sheet-handle"),
    sheetBody: $("#ticket-body"),
    ticketTitle: $("#ticket-title"),
    sheetTier: $("#sheet-tier"),
    sheetQty: $("#sheet-qty"),
    sheetTotal: $("#sheet-total"),
    ticketConfirm: $("#ticket-confirm"),
    ticketDone: $("#ticket-done"),
    ticketSuccessTitle: $("#ticket-success-title"),
    ticketStepConfirm: $('[data-ticket-step="confirm"]'),
    ticketStepSuccess: $('[data-ticket-step="success"]'),
    credTier: $("#cred-tier"),
    credCode: $("#cred-code"),
    credQr: $("#cred-qr"),
    openTicketButtons: $$("[data-open-ticket]"),
    bookNightButtons: $$("[data-book-night]"),
    filterNightButtons: $$("[data-filter-night]"),
    fabRoot: $("#fab-root"),
    fabTrigger: $("#fab-trigger"),
    fabMenu: $("#fab-menu"),
    shareButtons: $$("[data-share]"),
    snackbar: $("#snackbar"),
  };

  const fabState = { heroOut: false, playerOpen: false, modalOpen: false };
  const order = { tier: "pass", quantity: 1 };

  /* ======================================================================
     THEME
     ====================================================================== */

  let sealMorph = null;

  function applyTheme(theme, { persist = false } = {}) {
    const next = theme === "dark" ? "dark" : "light";
    root.setAttribute("data-theme", next);
    if (el.metaTheme) {
      el.metaTheme.setAttribute("content", next === "dark" ? "#0A0B0C" : "#F2EEE3");
    }
    el.themeToggles.forEach((button) => {
      button.setAttribute("aria-label", next === "dark" ? "切换为浅色主题" : "切换为深色主题");
    });
    if (persist) safeSet(THEME_KEY, next);
  }

  function toggleTheme(event) {
    const trigger = event.currentTarget instanceof Element ? event.currentTarget : null;
    const next = root.getAttribute("data-theme") === "dark" ? "light" : "dark";
    const rect = trigger ? trigger.getBoundingClientRect() : { left: innerWidth / 2, top: 32, width: 0, height: 0 };
    const x = rect.left + rect.width / 2;
    const y = rect.top + rect.height / 2;
    const radius = Math.hypot(Math.max(x, innerWidth - x), Math.max(y, innerHeight - y));
    root.style.setProperty("--theme-x", `${x}px`);
    root.style.setProperty("--theme-y", `${y}px`);
    root.style.setProperty("--theme-r", `${radius}px`);

    const commit = () => {
      applyTheme(next, { persist: true });
      if (sealMorph) sealMorph.next();
    };

    if (typeof doc.startViewTransition === "function" && !reduceMotion) {
      const transition = doc.startViewTransition(commit);
      if (transition && transition.finished && typeof transition.finished.catch === "function") {
        transition.finished.catch(() => {});
      }
    } else {
      commit();
    }
  }

  /* ======================================================================
     SHAPE MORPH
     A small original morph engine: 48 radial samples → Catmull-Rom → cubic Bézier.
     It is a web approximation, not the official MaterialShapes geometry.
     ====================================================================== */

  const SHAPE_SAMPLES = 48;
  const SHAPE_COUNT = 7;

  function shapeRadii(index, base) {
    const radii = new Array(SHAPE_SAMPLES);
    const safeBase = base || 36;
    for (let sample = 0; sample < SHAPE_SAMPLES; sample += 1) {
      const angle = (sample / SHAPE_SAMPLES) * Math.PI * 2;
      const cos = Math.cos(angle);
      const sin = Math.sin(angle);
      let radius;
      switch (index % SHAPE_COUNT) {
        case 0:
          radius = safeBase;
          break;
        case 1:
          radius =
            (0.86 * safeBase) /
            Math.pow(Math.pow(Math.abs(cos), 4) + Math.pow(Math.abs(sin), 4), 0.25);
          break;
        case 2:
          radius = safeBase * (0.84 + 0.16 * Math.cos(4 * angle));
          break;
        case 3:
          radius = safeBase * (0.82 + 0.18 * Math.cos(7 * angle + Math.PI / 2));
          break;
        case 4:
          radius = safeBase * (0.88 + 0.12 * Math.cos(8 * angle));
          break;
        case 5:
          radius =
            1 /
            Math.sqrt(
              Math.pow(cos / (safeBase * 1.12), 2) + Math.pow(sin / (safeBase * 0.88), 2)
            );
          break;
        default:
          radius = safeBase * (1 + 0.16 * Math.cos(angle - Math.PI / 2));
          break;
      }
      radii[sample] = radius;
    }
    return radii;
  }

  function pathFromRadii(radii) {
    const points = radii.map((radius, index) => {
      const angle = (index / SHAPE_SAMPLES) * Math.PI * 2;
      return [50 + radius * Math.cos(angle), 50 + radius * Math.sin(angle)];
    });
    let path = `M ${points[0][0].toFixed(2)} ${points[0][1].toFixed(2)}`;
    for (let index = 0; index < SHAPE_SAMPLES; index += 1) {
      const previous = points[(index - 1 + SHAPE_SAMPLES) % SHAPE_SAMPLES];
      const current = points[index];
      const next = points[(index + 1) % SHAPE_SAMPLES];
      const following = points[(index + 2) % SHAPE_SAMPLES];
      const controlOne = [
        current[0] + (next[0] - previous[0]) / 6,
        current[1] + (next[1] - previous[1]) / 6,
      ];
      const controlTwo = [
        next[0] - (following[0] - current[0]) / 6,
        next[1] - (following[1] - current[1]) / 6,
      ];
      path += ` C ${controlOne[0].toFixed(2)} ${controlOne[1].toFixed(2)} ${controlTwo[0].toFixed(2)} ${controlTwo[1].toFixed(2)} ${next[0].toFixed(2)} ${next[1].toFixed(2)}`;
    }
    return `${path} Z`;
  }

  function createShapeMorph(pathElement, { baseRadius = 36, loop = false, interval = 420, duration = 360 } = {}) {
    let index = 0;
    let current = shapeRadii(0, baseRadius);
    let target = current.slice();
    let from = current.slice();
    let animationStart = 0;
    let animationDuration = duration;
    let animating = false;
    let animationFrame = 0;
    let intervalTimer = 0;
    let destroyed = false;

    const paint = (radii) => {
      pathElement.setAttribute("d", pathFromRadii(radii));
    };

    const sample = (now) => {
      if (!animating) return current;
      const progress = clamp((now - animationStart) / animationDuration, 0, 1);
      const eased = 1 - Math.pow(1 - progress, 3);
      current = from.map((value, pointIndex) => value + (target[pointIndex] - value) * eased);
      if (progress >= 1) {
        animating = false;
        current = target.slice();
      }
      return current;
    };

    const frame = (now) => {
      if (destroyed) return;
      paint(sample(now));
      if (animating) animationFrame = requestAnimationFrame(frame);
    };

    const morphTo = (nextIndex) => {
      if (destroyed) return;
      index = ((nextIndex % SHAPE_COUNT) + SHAPE_COUNT) % SHAPE_COUNT;
      if (reduceMotion) {
        animating = false;
        cancelAnimationFrame(animationFrame);
        current = shapeRadii(index, baseRadius);
        paint(current);
        return;
      }
      const now = performance.now();
      from = sample(now).slice();
      target = shapeRadii(index, baseRadius);
      animationStart = now;
      animationDuration = duration;
      animating = true;
      cancelAnimationFrame(animationFrame);
      animationFrame = requestAnimationFrame(frame);
    };

    const destroy = () => {
      destroyed = true;
      cancelAnimationFrame(animationFrame);
      clearInterval(intervalTimer);
    };

    paint(current);
    if (loop && !reduceMotion) {
      intervalTimer = setInterval(() => morphTo(index + 1), interval);
    }

    return {
      morphTo,
      next: () => morphTo(index + 1),
      destroy,
      get index() {
        return index;
      },
    };
  }

  /* ======================================================================
     SHARED FEEDBACK: snackbar + clipboard
     ====================================================================== */

  let snackTimer = 0;
  let snackHideTimer = 0;

  function showSnackbar(message) {
    if (!el.snackbar) return;
    clearTimeout(snackTimer);
    clearTimeout(snackHideTimer);
    el.snackbar.textContent = message;
    el.snackbar.hidden = false;
    requestAnimationFrame(() => el.snackbar.classList.add("is-visible"));
    snackTimer = setTimeout(() => {
      el.snackbar.classList.remove("is-visible");
      snackHideTimer = setTimeout(
        () => {
          el.snackbar.hidden = true;
        },
        reduceMotion ? 0 : 240
      );
    }, 4500);
  }

  async function copyText(text) {
    try {
      if (navigator.clipboard && window.isSecureContext) {
        await navigator.clipboard.writeText(text);
        return true;
      }
    } catch (error) {
      /* fall through to execCommand */
    }
    try {
      const area = doc.createElement("textarea");
      area.value = text;
      area.setAttribute("readonly", "");
      area.style.position = "fixed";
      area.style.opacity = "0";
      doc.body.appendChild(area);
      area.select();
      const copied = doc.execCommand("copy");
      area.remove();
      return copied;
    } catch (error) {
      return false;
    }
  }

  /* ======================================================================
     HEADER, SCROLLSPY, TICKER
     ====================================================================== */

  function initHeader() {
    let ticking = false;
    const update = () => {
      if (el.header) el.header.classList.toggle("is-scrolled", window.scrollY > 8);
      ticking = false;
    };
    window.addEventListener(
      "scroll",
      () => {
        if (!ticking) {
          ticking = true;
          requestAnimationFrame(update);
        }
      },
      { passive: true }
    );
    update();
  }

  function initScrollSpy() {
    const links = $$("[data-nav-link]");
    const setActive = (id) => {
      links.forEach((link) => {
        const href = link.getAttribute("href");
        if (href === `#${id}`) link.setAttribute("aria-current", "location");
        else link.removeAttribute("aria-current");
      });
    };
    const sectionIds = ["hero", "nights", "lineup", "listen", "tickets"];
    if (!("IntersectionObserver" in window)) return;
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (!entry.isIntersecting) return;
          setActive(entry.target.id === "hero" ? "" : entry.target.id);
        });
      },
      { rootMargin: "-35% 0px -60% 0px", threshold: 0 }
    );
    sectionIds.forEach((id) => {
      const section = doc.getElementById(id);
      if (section) observer.observe(section);
    });
  }

  function scrollToSection(id, { focus = true } = {}) {
    if (id === "top") {
      window.scrollTo({ top: 0, behavior: reduceMotion ? "auto" : "smooth" });
      const brand = $(".site-header .brand");
      if (brand) brand.focus({ preventScroll: true });
      return;
    }
    const target = doc.getElementById(id);
    if (!target) return;
    target.scrollIntoView({ behavior: reduceMotion ? "auto" : "smooth", block: "start" });
    if (focus) {
      const heading = target.querySelector("h2[tabindex='-1'], h1[tabindex='-1'], h2");
      if (heading) {
        if (!heading.hasAttribute("tabindex")) heading.setAttribute("tabindex", "-1");
        heading.focus({ preventScroll: true });
      }
    }
  }

  function initTicker() {
    if (!el.tickerBand || !el.tickerToggle) return;
    el.tickerToggle.addEventListener("click", () => {
      const paused = el.tickerBand.dataset.tickerPaused === "true";
      el.tickerBand.dataset.tickerPaused = paused ? "false" : "true";
      el.tickerToggle.setAttribute("aria-label", paused ? "暂停滚动速览" : "继续滚动速览");
    });
  }

  /* ======================================================================
     FAB MENU + SHARE
     ====================================================================== */

  let fabOpen = false;
  let fabCloseTimer = 0;

  function updateFabVisibility() {
    if (!el.fabRoot) return;
    const show = fabState.heroOut && !fabState.playerOpen && !fabState.modalOpen;
    if (show) {
      if (!el.fabRoot.hidden) return;
      el.fabRoot.hidden = false;
      return;
    }
    if (fabOpen) closeFab({ immediate: true });
    if (!el.fabRoot.hidden) el.fabRoot.hidden = true;
  }

  function openFab() {
    if (fabOpen || el.fabRoot.hidden) return;
    fabOpen = true;
    clearTimeout(fabCloseTimer);
    el.fabTrigger.setAttribute("aria-expanded", "true");
    el.fabTrigger.setAttribute("aria-label", "关闭分享选项");
    el.fabMenu.hidden = false;
    requestAnimationFrame(() => {
      if (fabOpen) el.fabRoot.classList.add("is-open");
    });
  }

  function closeFab({ returnFocus = false, immediate = false } = {}) {
    if (!fabOpen) {
      if (!el.fabMenu.hidden) el.fabMenu.hidden = true;
      return;
    }
    fabOpen = false;
    el.fabTrigger.setAttribute("aria-expanded", "false");
    el.fabTrigger.setAttribute("aria-label", "打开分享选项");
    el.fabRoot.classList.remove("is-open");
    clearTimeout(fabCloseTimer);
    const finish = () => {
      if (!fabOpen) el.fabMenu.hidden = true;
    };
    if (immediate || reduceMotion) finish();
    else fabCloseTimer = setTimeout(finish, 260);
    if (returnFocus) el.fabTrigger.focus({ preventScroll: true });
  }

  function buildPosterSvg() {
    return `<svg xmlns="http://www.w3.org/2000/svg" width="1200" height="1600" viewBox="0 0 1200 1600">
  <defs><pattern id="dots" width="28" height="28" patternUnits="userSpaceOnUse"><circle cx="2" cy="2" r="2" fill="#111210" opacity="0.16"/></pattern></defs>
  <rect width="1200" height="1600" fill="#D7FF3F"/>
  <rect width="1200" height="1600" fill="url(#dots)"/>
  <rect x="56" y="56" width="1088" height="1488" rx="76" fill="none" stroke="#111210" stroke-width="6"/>
  <circle cx="880" cy="500" r="260" fill="#2533E8"/>
  <circle cx="880" cy="500" r="160" fill="none" stroke="#F7F3E7" stroke-width="4" opacity="0.45"/>
  <circle cx="880" cy="500" r="70" fill="#FF5B2E" stroke="#111210" stroke-width="6"/>
  <text x="108" y="170" font-family="Arial Black, Segoe UI, sans-serif" font-weight="900" font-size="34" letter-spacing="6" fill="#111210">OFFBEAT LIVE 2026</text>
  <text x="108" y="218" font-family="Arial Black, Noto Sans SC, Microsoft YaHei, sans-serif" font-weight="900" font-size="26" letter-spacing="4" fill="#111210">WINTER EDITION / SHANGHAI</text>
  <line x1="108" y1="252" x2="1092" y2="252" stroke="#111210" stroke-width="4"/>
  <text x="84" y="730" font-family="Arial Black, Noto Sans SC, Microsoft YaHei, sans-serif" font-weight="900" font-size="420" letter-spacing="-30" fill="#111210">离</text>
  <text x="390" y="1100" font-family="Arial Black, Noto Sans SC, Microsoft YaHei, sans-serif" font-weight="900" font-size="420" letter-spacing="-30" fill="#111210">拍</text>
  <text x="860" y="840" font-family="Arial Black, sans-serif" font-weight="900" font-size="72" fill="#111210" transform="rotate(90 860 840)">OFFBEAT</text>
  <line x1="108" y1="1240" x2="1092" y2="1240" stroke="#111210" stroke-width="4"/>
  <text x="108" y="1324" font-family="Arial Black, sans-serif" font-weight="900" font-size="78" fill="#111210">12.18—12.20</text>
  <text x="108" y="1388" font-family="Arial Black, Noto Sans SC, Microsoft YaHei, sans-serif" font-weight="700" font-size="32" fill="#111210">3 NIGHTS · 12 ACTS · 2 STAGES</text>
  <text x="108" y="1446" font-family="Arial Black, Noto Sans SC, Microsoft YaHei, sans-serif" font-weight="700" font-size="32" fill="#111210">上海 · 滨江声仓 / 周末，离拍一点。</text>
  <text x="1092" y="1470" text-anchor="end" font-family="monospace" font-size="22" letter-spacing="4" fill="#111210">OFFBEAT 2026 / DEMO POSTER</text>
</svg>`;
  }

  function downloadPoster() {
    const blob = new Blob([buildPosterSvg()], { type: "image/svg+xml;charset=utf-8" });
    const url = URL.createObjectURL(blob);
    const anchor = doc.createElement("a");
    anchor.href = url;
    anchor.download = "offbeat-26-poster.svg";
    anchor.rel = "noopener";
    doc.body.appendChild(anchor);
    anchor.click();
    anchor.remove();
    setTimeout(() => URL.revokeObjectURL(url), 2000);
    showSnackbar("海报已开始下载");
  }

  async function performShare(action) {
    const url = location.href;
    if (action === "copy") {
      const copied = await copyText(url);
      showSnackbar(copied ? "链接已复制" : "复制失败，请手动复制地址栏链接");
      return;
    }
    if (action === "invite") {
      const copied = await copyText(
        `周末，离拍一点。OFFBEAT 离拍 2026 冬季现场季：12.18—12.20，上海 · 滨江声仓。${url}`
      );
      showSnackbar(copied ? "邀请文案已复制" : "复制失败，请手动复制地址栏链接");
      return;
    }
    downloadPoster();
  }

  function initFloatingUi() {
    if ("IntersectionObserver" in window && el.hero) {
      const heroObserver = new IntersectionObserver(
        (entries) => {
          entries.forEach((entry) => {
            fabState.heroOut = !entry.isIntersecting;
            updateFabVisibility();
          });
        },
        { threshold: 0.02 }
      );
      heroObserver.observe(el.hero);
    } else {
      fabState.heroOut = true;
      updateFabVisibility();
    }

    el.fabTrigger.addEventListener("click", () => {
      if (fabOpen) closeFab({ returnFocus: true });
      else openFab();
    });

    document.addEventListener("pointerdown", (event) => {
      if (!fabOpen) return;
      if (!el.fabRoot.contains(event.target)) closeFab();
    });

    el.fabRoot.addEventListener("focusout", (event) => {
      if (!fabOpen) return;
      if (event.relatedTarget && !el.fabRoot.contains(event.relatedTarget)) closeFab();
    });

    document.addEventListener("keydown", (event) => {
      if (event.key !== "Escape") return;
      if (fabOpen) {
        closeFab({ returnFocus: true });
      }
    });

    el.shareButtons.forEach((button) => {
      button.addEventListener("click", () => {
        const action = button.dataset.share;
        closeFab({ returnFocus: true });
        performShare(action);
      });
    });
  }

  /* ======================================================================
     SPLIT BUTTON
     ====================================================================== */

  let splitOpen = false;
  let splitTimer = 0;

  function openSplit() {
    if (splitOpen) return;
    splitOpen = true;
    clearTimeout(splitTimer);
    el.splitToggle.setAttribute("aria-expanded", "true");
    el.splitMenu.hidden = false;
    requestAnimationFrame(() => {
      if (splitOpen) el.splitMenu.classList.add("is-open");
    });
    const firstItem = $('[role="menuitem"]', el.splitMenu);
    if (firstItem) firstItem.focus({ preventScroll: true });
  }

  function closeSplit({ returnFocus = false, immediate = false } = {}) {
    if (!splitOpen) {
      if (!el.splitMenu.hidden) el.splitMenu.hidden = true;
      return;
    }
    splitOpen = false;
    el.splitToggle.setAttribute("aria-expanded", "false");
    el.splitMenu.classList.remove("is-open");
    clearTimeout(splitTimer);
    const finish = () => {
      if (!splitOpen) el.splitMenu.hidden = true;
    };
    if (immediate || reduceMotion) finish();
    else splitTimer = setTimeout(finish, 220);
    if (returnFocus) el.splitToggle.focus({ preventScroll: true });
  }

  function initSplitButton() {
    if (!el.heroSplit) return;

    el.splitToggle.addEventListener("click", () => {
      if (splitOpen) closeSplit({ returnFocus: true });
      else openSplit();
    });

    el.splitMenu.addEventListener("keydown", (event) => {
      const items = $$('[role="menuitem"]', el.splitMenu);
      const currentIndex = items.indexOf(doc.activeElement);
      if (event.key === "Escape") {
        event.preventDefault();
        closeSplit({ returnFocus: true });
        return;
      }
      if (event.key === "Tab") {
        closeSplit();
        el.splitToggle.focus({ preventScroll: true });
        return;
      }
      let next = currentIndex;
      if (event.key === "ArrowDown") next = (currentIndex + 1) % items.length;
      else if (event.key === "ArrowUp") next = (currentIndex - 1 + items.length) % items.length;
      else if (event.key === "Home") next = 0;
      else if (event.key === "End") next = items.length - 1;
      else return;
      event.preventDefault();
      if (items[next]) items[next].focus();
    });

    $$('[data-tier-choice]', el.splitMenu).forEach((item) => {
      item.addEventListener("click", () => {
        const tier = item.dataset.tierChoice;
        closeSplit();
        setTier(tier);
        openTicketSheet(el.splitMain);
      });
    });

    document.addEventListener("pointerdown", (event) => {
      if (!splitOpen) return;
      if (!el.heroSplit.contains(event.target)) closeSplit();
    });

    document.addEventListener("keydown", (event) => {
      if (event.key !== "Escape" || !splitOpen) return;
      closeSplit({ returnFocus: true });
    });
  }

  /* ======================================================================
     CONNECTED BUTTON GROUPS (shared keyboard model)
     ====================================================================== */

  function initSegmentedGroup(group, onSelect) {
    if (!group) return;
    const buttons = $$(".segmented__btn", group);
    const focusAt = (index) => {
      buttons.forEach((button, buttonIndex) => {
        button.tabIndex = buttonIndex === index ? 0 : -1;
      });
      buttons[index].focus({ preventScroll: true });
    };
    group.addEventListener("click", (event) => {
      const button = event.target.closest(".segmented__btn");
      if (!button || !group.contains(button)) return;
      const index = buttons.indexOf(button);
      buttons.forEach((entry, entryIndex) => {
        entry.tabIndex = entryIndex === index ? 0 : -1;
      });
      onSelect(button);
    });
    group.addEventListener("keydown", (event) => {
      const button = event.target.closest(".segmented__btn");
      if (!button) return;
      const index = buttons.indexOf(button);
      let next = index;
      switch (event.key) {
        case "ArrowRight":
        case "ArrowDown":
          next = (index + 1) % buttons.length;
          break;
        case "ArrowLeft":
        case "ArrowUp":
          next = (index - 1 + buttons.length) % buttons.length;
          break;
        case "Home":
          next = 0;
          break;
        case "End":
          next = buttons.length - 1;
          break;
        default:
          return;
      }
      event.preventDefault();
      focusAt(next);
    });
  }

  /* ======================================================================
     ORDER STATE + TICKET DETAILS
     ====================================================================== */

  function addBump(node) {
    if (!node || reduceMotion) return;
    node.classList.remove("is-bump");
    void node.offsetWidth;
    node.classList.add("is-bump");
  }

  function syncOrderSummary({ bump = false } = {}) {
    const tier = TIERS[order.tier];
    if (!tier) return;
    if (el.tierNote) el.tierNote.textContent = tier.note;
    if (el.summaryTier) el.summaryTier.textContent = tier.name;
    if (el.summaryQty) el.summaryQty.textContent = `${order.quantity} 张`;
    if (el.summaryTotal) {
      el.summaryTotal.textContent = formatPrice(tier.price * order.quantity);
      if (bump) addBump(el.summaryTotal);
    }
  }

  function setTier(tierKey, { bump = true } = {}) {
    if (!TIERS[tierKey]) return;
    order.tier = tierKey;
    el.tierButtons.forEach((button) => {
      const active = button.dataset.tier === tierKey;
      button.setAttribute("aria-pressed", String(active));
      button.tabIndex = active ? 0 : -1;
    });
    syncOrderSummary({ bump });
  }

  function initQuantityField() {
    const quantityRoot = el.qtyRoot;
    if (!quantityRoot) return;
    const scroller = $("[data-qty-scroll]", quantityRoot);
    const activeButton = $("[data-qty-value]", quantityRoot);
    const previousButton = $('[data-qty-step="-1"]', quantityRoot);
    const nextButton = $('[data-qty-step="1"]', quantityRoot);
    const toggle = $("[data-qty-toggle]", quantityRoot);
    const inputWrap = $(".qty__input-wrap", quantityRoot);
    const input = $("[data-qty-input]", quantityRoot);
    const error = $("#qty-error");
    const min = Number(quantityRoot.dataset.min) || 1;
    const max = Number(quantityRoot.dataset.max) || 6;
    let editing = false;
    let drag = null;
    let suppressClick = false;
    let wheelLock = 0;

    const render = (bump = true) => {
      const value = order.quantity;
      activeButton.textContent = String(value);
      activeButton.setAttribute("aria-valuenow", String(value));
      activeButton.setAttribute("aria-valuetext", `${value} 张`);
      previousButton.textContent = value > min ? String(value - 1) : "—";
      nextButton.textContent = value < max ? String(value + 1) : "—";
      previousButton.disabled = value <= min;
      nextButton.disabled = value >= max;
      quantityRoot.dataset.value = String(value);
      if (!editing) input.value = String(value);
      if (bump) addBump(activeButton);
    };

    const apply = (nextValue, { bump = true } = {}) => {
      const numeric = Number(nextValue);
      if (!Number.isFinite(numeric)) return false;
      const next = clamp(Math.round(numeric), min, max);
      if (next === order.quantity) return false;
      order.quantity = next;
      error.hidden = true;
      input.removeAttribute("aria-invalid");
      render(bump);
      syncOrderSummary({ bump });
      return true;
    };

    const setInputMode = (on, { focus = true } = {}) => {
      if (on === editing) return;
      editing = on;
      toggle.setAttribute("aria-pressed", String(on));
      toggle.setAttribute("aria-label", on ? "改用滚动选择数量" : "改用键盘输入数量");
      scroller.hidden = on;
      inputWrap.hidden = !on;
      error.hidden = true;
      input.removeAttribute("aria-invalid");
      if (on) {
        input.value = String(order.quantity);
        if (focus) {
          input.focus({ preventScroll: true });
          input.select();
        }
      } else {
        render(false);
        if (focus) activeButton.focus({ preventScroll: true });
      }
    };

    const commitInput = () => {
      const raw = input.value.trim();
      const numeric = /^[0-9]+$/.test(raw) ? Number(raw) : NaN;
      if (!Number.isInteger(numeric) || numeric < min || numeric > max) {
        error.hidden = false;
        input.setAttribute("aria-invalid", "true");
        input.focus({ preventScroll: true });
        return false;
      }
      apply(numeric);
      return true;
    };

    toggle.addEventListener("click", () => {
      if (!editing) {
        setInputMode(true);
      } else if (commitInput()) {
        setInputMode(false, { focus: false });
      }
    });

    input.addEventListener("keydown", (event) => {
      if (event.key === "Enter") {
        event.preventDefault();
        if (commitInput()) setInputMode(false, { focus: true });
      } else if (event.key === "Escape") {
        event.preventDefault();
        error.hidden = true;
        input.removeAttribute("aria-invalid");
        setInputMode(false, { focus: true });
      }
    });

    input.addEventListener("input", () => {
      error.hidden = true;
      input.removeAttribute("aria-invalid");
    });

    activeButton.addEventListener("click", (event) => {
      if (suppressClick) {
        event.preventDefault();
        return;
      }
      setInputMode(true);
    });

    activeButton.addEventListener("keydown", (event) => {
      let handled = true;
      if (event.key === "ArrowUp" || event.key === "ArrowRight") apply(order.quantity + 1);
      else if (event.key === "ArrowDown" || event.key === "ArrowLeft") apply(order.quantity - 1);
      else if (event.key === "PageUp") apply(order.quantity + 2);
      else if (event.key === "PageDown") apply(order.quantity - 2);
      else if (event.key === "Home") apply(min);
      else if (event.key === "End") apply(max);
      else handled = false;
      if (handled) event.preventDefault();
    });

    [previousButton, nextButton].forEach((button) => {
      button.addEventListener("click", () => {
        apply(order.quantity + Number(button.dataset.qtyStep));
      });
    });

    scroller.addEventListener("pointerdown", (event) => {
      if (event.pointerType === "mouse" && event.button !== 0) return;
      if (event.target.closest("[data-qty-step]")) return;
      drag = {
        id: event.pointerId,
        startY: event.clientY,
        lastY: event.clientY,
        startValue: order.quantity,
        moved: false,
      };
      try {
        scroller.setPointerCapture(event.pointerId);
      } catch (error) {
        /* pointer capture is a progressive enhancement */
      }
      scroller.classList.add("is-dragging");
    });

    scroller.addEventListener("pointermove", (event) => {
      if (!drag || event.pointerId !== drag.id) return;
      event.preventDefault();
      const offset = event.clientY - drag.startY;
      drag.lastY = event.clientY;
      if (Math.abs(offset) > 8) drag.moved = true;
      const steps = Math.trunc(offset / 26);
      apply(drag.startValue - steps);
    });

    const finishDrag = (event) => {
      if (!drag) return;
      if (event && event.pointerId !== drag.id) return;
      const moved = drag.moved;
      try {
        scroller.releasePointerCapture(drag.id);
      } catch (error) {
        /* already released */
      }
      scroller.classList.remove("is-dragging");
      drag = null;
      if (moved) {
        suppressClick = true;
        setTimeout(() => {
          suppressClick = false;
        }, 0);
      }
    };

    scroller.addEventListener("pointerup", finishDrag);
    scroller.addEventListener("pointercancel", finishDrag);

    quantityRoot.addEventListener(
      "wheel",
      (event) => {
        if (editing) return;
        if (!quantityRoot.contains(doc.activeElement)) return;
        if (Math.abs(event.deltaY) < 1) return;
        event.preventDefault();
        const now = performance.now();
        if (now < wheelLock) return;
        apply(order.quantity + (event.deltaY > 0 ? 1 : -1));
        wheelLock = now + 170;
      },
      { passive: false }
    );

    render(false);
  }

  /* ======================================================================
     LINEUP
     ====================================================================== */

  function applyLineupFilter(filter, { focusSelected = false } = {}) {
    const value = filter || "all";
    const buttons = $$(".segmented__btn", el.lineupGroup);
    buttons.forEach((button) => {
      const active = button.dataset.filter === value;
      button.setAttribute("aria-pressed", String(active));
      button.tabIndex = active ? 0 : -1;
      if (active && focusSelected) button.focus({ preventScroll: true });
    });

    let visible = 0;
    el.lineupItems.forEach((item) => {
      const show = value === "all" || item.dataset.night === value;
      item.hidden = !show;
      if (show) visible += 1;
    });

    el.lineupCount.textContent = `显示 ${visible} / ${el.lineupItems.length} 组`;
    el.lineupList.hidden = visible === 0;
    el.lineupEmpty.hidden = visible !== 0;

    if (playerState.active && playerState.artistId) {
      const row = el.lineupRows.find((entry) => entry.dataset.artist === playerState.artistId);
      if (row && row.closest(".lineup__item").hidden) closePlayer();
    }
  }

  function initLineup() {
    initSegmentedGroup(el.lineupGroup, (button) => {
      applyLineupFilter(button.dataset.filter);
    });
    if (el.filterReset) {
      el.filterReset.addEventListener("click", () => {
        applyLineupFilter("all", { focusSelected: true });
      });
    }
    el.lineupRows.forEach((row) => {
      row.dataset.baseAria = row.getAttribute("aria-label") || "";
      row.addEventListener("click", () => {
        playArtist(row);
      });
    });
    el.filterNightButtons.forEach((button) => {
      button.addEventListener("click", () => {
        applyLineupFilter(button.dataset.filterNight);
        scrollToSection("lineup");
      });
    });
  }

  /* ======================================================================
     CAROUSEL
     ====================================================================== */

  function initCarousel() {
    if (!el.nightsTrack || !el.nightCards.length) return;
    let currentIndex = 0;
    let scrollTimer = 0;

    const setCurrent = (index) => {
      const next = clamp(index, 0, el.nightCards.length - 1);
      currentIndex = next;
      el.nightCards.forEach((card, cardIndex) => {
        card.classList.toggle("is-current", cardIndex === next);
      });
      if (el.carouselCurrent) el.carouselCurrent.textContent = pad2(next + 1);
      el.nightsPrev.disabled = next === 0;
      el.nightsNext.disabled = next === el.nightCards.length - 1;
      if (el.nightsStatus) {
        el.nightsStatus.textContent =
          el.nightCards[next].getAttribute("aria-label") || `第 ${next + 1} 夜，共 ${el.nightCards.length} 夜`;
      }
    };

    const targetFor = (index) => {
      const first = el.nightCards[0];
      return el.nightCards[index].offsetLeft - first.offsetLeft;
    };

    const goTo = (index) => {
      const next = clamp(index, 0, el.nightCards.length - 1);
      setCurrent(next);
      const target = targetFor(next);
      if (typeof el.nightsTrack.scrollTo === "function") {
        el.nightsTrack.scrollTo({ left: target, behavior: reduceMotion ? "auto" : "smooth" });
      } else {
        el.nightsTrack.scrollLeft = target;
      }
    };

    const currentFromScroll = () => {
      const maxScroll = el.nightsTrack.scrollWidth - el.nightsTrack.clientWidth;
      if (maxScroll > 0 && el.nightsTrack.scrollLeft >= maxScroll - 2) {
        return el.nightCards.length - 1;
      }
      const trackRect = el.nightsTrack.getBoundingClientRect();
      let closestIndex = 0;
      let closestDistance = Infinity;
      el.nightCards.forEach((card, index) => {
        const rect = card.getBoundingClientRect();
        const distance = Math.abs(rect.left - trackRect.left - 2);
        if (distance < closestDistance) {
          closestDistance = distance;
          closestIndex = index;
        }
      });
      return closestIndex;
    };

    el.nightsPrev.addEventListener("click", () => goTo(currentIndex - 1));
    el.nightsNext.addEventListener("click", () => goTo(currentIndex + 1));

    el.nightsTrack.addEventListener(
      "scroll",
      () => {
        clearTimeout(scrollTimer);
        scrollTimer = setTimeout(() => {
          const fromScroll = currentFromScroll();
          if (fromScroll !== currentIndex) setCurrent(fromScroll);
        }, 90);
      },
      { passive: true }
    );

    window.addEventListener("resize", () => {
      clearTimeout(scrollTimer);
      scrollTimer = setTimeout(() => {
        setCurrent(currentFromScroll());
      }, 140);
    });

    setCurrent(0);
  }

  /* ======================================================================
     LOCAL SYNTH (Web Audio, no files)
     ====================================================================== */

  const AudioCtor = window.AudioContext || window.webkitAudioContext;
  const audioSupported = typeof AudioCtor === "function";

  const MOODS = {
    open: {
      key: "open",
      name: "开灯夜",
      bpm: 104,
      root: 45,
      scale: [0, 3, 5, 7, 10, 12],
      kicks: [0, 6, 10, 16, 22, 26],
      snares: [4, 12, 20, 28],
      bassBase: [
        0, null, null, 0, null, null, 2, null,
        4, null, null, null, 2, null, 1, null,
        0, null, null, 0, null, null, 2, null,
        4, null, 5, null, 4, null, 2, null,
      ],
      bassDur: 1.25,
      arpDur: 0.15,
      arpLevel: 0.07,
      bassLevel: 0.15,
      wet: 0.3,
    },
    distortion: {
      key: "distortion",
      name: "失真夜",
      bpm: 124,
      root: 40,
      scale: [0, 3, 5, 7, 10, 12],
      kicks: [0, 4, 8, 12, 16, 20, 24, 28],
      snares: [4, 12, 20, 28],
      bassBase: [
        0, null, 0, 0, null, 0, 3, null,
        0, null, 0, 5, null, 3, 0, null,
        0, null, 0, 0, null, 0, 3, null,
        5, null, 4, 3, null, 0, 3, 0,
      ],
      bassDur: 0.85,
      arpDur: 0.105,
      arpLevel: 0.06,
      bassLevel: 0.155,
      wet: 0.22,
    },
    afterglow: {
      key: "afterglow",
      name: "余波夜",
      bpm: 88,
      root: 48,
      scale: [0, 2, 3, 7, 10, 12],
      kicks: [0, 10, 16, 26],
      snares: [12, 28],
      bassBase: [
        0, null, null, null, null, null, 3, null,
        0, null, null, null, null, null, 2, null,
        0, null, null, null, 2, null, 3, null,
        4, null, null, null, null, null, 1, null,
      ],
      bassDur: 2.4,
      arpDur: 0.27,
      arpLevel: 0.085,
      bassLevel: 0.13,
      wet: 0.42,
    },
  };

  function midiToFreq(midi) {
    return 440 * Math.pow(2, (midi - 69) / 12);
  }

  function buildPattern(moodKey, variation, seed) {
    const mood = MOODS[moodKey] || MOODS.open;
    const v = ((variation % 3) + 3) % 3;
    const rng = mulberry32((Number(seed) ^ Math.imul(v + 1, 2654435761)) >>> 0);
    const hats = [];
    for (let index = 0; index < 32; index += 2) hats.push(index);
    if (v === 1) for (let index = 1; index < 32; index += 4) hats.push(index);
    if (v === 2) for (let index = 3; index < 32; index += 4) hats.push(index);
    if (mood.key === "distortion") for (let index = 2; index < 32; index += 4) hats.push(index);

    const bass = mood.bassBase.map((degree) =>
      degree === null ? null : mood.root + mood.scale[(degree + v * 2) % mood.scale.length]
    );
    const arp = new Array(32).fill(null);
    const density = [0.6, 0.72, 0.5][v];
    for (let step = 0; step < 32; step += 1) {
      const strong = step % 4 === 0;
      const chance = strong ? density + 0.16 : 0.3;
      if (rng() < chance && rng() < density + (strong ? 0.18 : 0)) {
        const octave = [12, 24, 24, 36, 36][Math.floor(rng() * 5)];
        arp[step] = mood.root + octave + mood.scale[Math.floor(rng() * mood.scale.length)];
      }
    }
    if (!arp.some((note) => note !== null)) {
      arp[0] = mood.root + 24 + mood.scale[2];
    }

    return {
      key: `${mood.key}:${v}:${seed}`,
      moodKey: mood.key,
      name: mood.name,
      bpm: mood.bpm,
      kicks: mood.kicks,
      snares: mood.snares,
      hats: Array.from(new Set(hats)).sort((a, b) => a - b),
      bass,
      arp,
      bassDur: mood.bassDur,
      arpDur: mood.arpDur,
      arpLevel: mood.arpLevel,
      bassLevel: mood.bassLevel,
      wet: mood.wet,
    };
  }

  function loopLengthFor(moodKey) {
    const mood = MOODS[moodKey] || MOODS.open;
    const stepSeconds = 60 / mood.bpm / 4;
    return stepSeconds * 32 * 1000 * 4;
  }

  class SynthEngine {
    constructor() {
      this.ctx = null;
      this.master = null;
      this.compressor = null;
      this.analyser = null;
      this.noise = null;
      this.timer = 0;
      this.suspendTimer = 0;
      this.bus = null;
      this.delay = null;
      this.pattern = null;
      this.currentKey = null;
      this.playing = false;
      this.step = 0;
      this.nextTime = 0;
    }

    async ensure() {
      if (!audioSupported) throw new Error("AudioContext is not available");
      if (!this.ctx) {
        const ctx = new AudioCtor();
        this.ctx = ctx;
        this.master = ctx.createGain();
        this.master.gain.value = 0.31;
        this.compressor = ctx.createDynamicsCompressor();
        this.compressor.threshold.value = -18;
        this.compressor.knee.value = 22;
        this.compressor.ratio.value = 4;
        this.compressor.attack.value = 0.004;
        this.compressor.release.value = 0.22;
        this.analyser = ctx.createAnalyser();
        this.analyser.fftSize = 256;
        this.analyser.smoothingTimeConstant = 0.82;
        this.master.connect(this.compressor);
        this.compressor.connect(this.analyser);
        this.analyser.connect(ctx.destination);
        const buffer = ctx.createBuffer(1, Math.floor(ctx.sampleRate), ctx.sampleRate);
        const data = buffer.getChannelData(0);
        for (let index = 0; index < data.length; index += 1) {
          data[index] = Math.random() * 2 - 1;
        }
        this.noise = buffer;
      }
      if (this.ctx.state === "suspended") await this.ctx.resume();
    }

    clearTimer() {
      clearInterval(this.timer);
      this.timer = 0;
    }

    fadeOutCurrent() {
      if (!this.ctx || !this.bus) {
        this.bus = null;
        this.delay = null;
        return;
      }
      const ctx = this.ctx;
      const now = ctx.currentTime;
      const oldBus = this.bus;
      const oldDelay = this.delay;
      try {
        oldBus.gain.cancelScheduledValues(now);
        oldBus.gain.setValueAtTime(oldBus.gain.value, now);
        oldBus.gain.linearRampToValueAtTime(0.0001, now + 0.13);
      } catch (error) {
        /* the bus may already be disconnected */
      }
      this.bus = null;
      this.delay = null;
      setTimeout(() => {
        try {
          oldBus.disconnect();
          if (oldDelay) {
            oldDelay.node.disconnect();
            oldDelay.feedback.disconnect();
            oldDelay.wet.disconnect();
          }
        } catch (error) {
          /* already gone */
        }
      }, 240);
    }

    async start(pattern) {
      await this.ensure();
      const ctx = this.ctx;
      this.clearTimer();
      this.fadeOutCurrent();
      this.pattern = pattern;
      this.currentKey = pattern.key;

      const bus = ctx.createGain();
      bus.gain.setValueAtTime(0.0001, ctx.currentTime);
      bus.gain.exponentialRampToValueAtTime(1, ctx.currentTime + 0.08);
      bus.connect(this.compressor);

      const delay = ctx.createDelay(1.2);
      delay.delayTime.value = Math.min(0.82, (60 / pattern.bpm) * 0.75);
      const feedback = ctx.createGain();
      feedback.gain.value = 0.34;
      const wet = ctx.createGain();
      wet.gain.value = pattern.wet;
      delay.connect(feedback);
      feedback.connect(delay);
      delay.connect(wet);
      wet.connect(this.compressor);

      this.bus = bus;
      this.delay = { node: delay, feedback, wet };
      this.step = 0;
      this.nextTime = ctx.currentTime + 0.09;
      this.playing = true;
      this.timer = setInterval(() => this.schedule(), 25);
      this.schedule();
    }

    schedule() {
      if (!this.playing || !this.ctx || !this.pattern) return;
      const now = this.ctx.currentTime;
      if (this.nextTime < now - 0.25) this.nextTime = now + 0.05;
      while (this.nextTime < now + 0.12) {
        this.scheduleStep(this.step, this.nextTime, this.pattern);
        this.nextTime += 60 / this.pattern.bpm / 4;
        this.step = (this.step + 1) % 32;
      }
    }

    scheduleStep(step, time, pattern) {
      const index = step % 32;
      if (pattern.kicks.includes(index)) this.kick(time);
      if (pattern.snares.includes(index)) this.snare(time);
      if (pattern.hats.includes(index)) this.hat(time, index % 4 === 2 ? 0.075 : 0.045);
      const bassNote = pattern.bass[index];
      if (bassNote !== null) this.bass(time, bassNote, pattern);
      const arpNote = pattern.arp[index];
      if (arpNote !== null) this.pluck(time, arpNote, pattern);
    }

    kick(time) {
      const ctx = this.ctx;
      const oscillator = ctx.createOscillator();
      const gain = ctx.createGain();
      oscillator.type = "sine";
      oscillator.frequency.setValueAtTime(150, time);
      oscillator.frequency.exponentialRampToValueAtTime(48, time + 0.14);
      gain.gain.setValueAtTime(0.0001, time);
      gain.gain.exponentialRampToValueAtTime(0.9, time + 0.006);
      gain.gain.exponentialRampToValueAtTime(0.0001, time + 0.3);
      oscillator.connect(gain);
      gain.connect(this.bus);
      oscillator.start(time);
      oscillator.stop(time + 0.32);
    }

    snare(time) {
      const ctx = this.ctx;
      const noise = ctx.createBufferSource();
      noise.buffer = this.noise;
      const band = ctx.createBiquadFilter();
      band.type = "bandpass";
      band.frequency.value = 1700;
      band.Q.value = 0.7;
      const noiseGain = ctx.createGain();
      noiseGain.gain.setValueAtTime(0.0001, time);
      noiseGain.gain.exponentialRampToValueAtTime(0.25, time + 0.006);
      noiseGain.gain.exponentialRampToValueAtTime(0.0001, time + 0.16);
      noise.connect(band);
      band.connect(noiseGain);
      noiseGain.connect(this.bus);
      noise.start(time);
      noise.stop(time + 0.2);

      const body = ctx.createOscillator();
      body.type = "triangle";
      body.frequency.setValueAtTime(190, time);
      body.frequency.exponentialRampToValueAtTime(110, time + 0.1);
      const bodyGain = ctx.createGain();
      bodyGain.gain.setValueAtTime(0.0001, time);
      bodyGain.gain.exponentialRampToValueAtTime(0.11, time + 0.006);
      bodyGain.gain.exponentialRampToValueAtTime(0.0001, time + 0.12);
      body.connect(bodyGain);
      bodyGain.connect(this.bus);
      body.start(time);
      body.stop(time + 0.16);
    }

    hat(time, level) {
      const ctx = this.ctx;
      const noise = ctx.createBufferSource();
      noise.buffer = this.noise;
      const highPass = ctx.createBiquadFilter();
      highPass.type = "highpass";
      highPass.frequency.value = 7600;
      const gain = ctx.createGain();
      gain.gain.setValueAtTime(0.0001, time);
      gain.gain.exponentialRampToValueAtTime(level, time + 0.004);
      gain.gain.exponentialRampToValueAtTime(0.0001, time + 0.065);
      noise.connect(highPass);
      highPass.connect(gain);
      gain.connect(this.bus);
      noise.start(time);
      noise.stop(time + 0.1);
    }

    bass(time, midi, pattern) {
      const ctx = this.ctx;
      const frequency = midiToFreq(midi);
      const duration = (60 / pattern.bpm) * pattern.bassDur;
      const oscillator = ctx.createOscillator();
      const sub = ctx.createOscillator();
      const lowPass = ctx.createBiquadFilter();
      const gain = ctx.createGain();
      oscillator.type = "sawtooth";
      sub.type = "sine";
      oscillator.frequency.setValueAtTime(frequency, time);
      sub.frequency.setValueAtTime(frequency, time);
      lowPass.type = "lowpass";
      lowPass.Q.value = 1.1;
      lowPass.frequency.setValueAtTime(Math.min(1400, 260 + frequency * 2.2), time);
      lowPass.frequency.exponentialRampToValueAtTime(150, time + duration);
      oscillator.connect(lowPass);
      sub.connect(lowPass);
      lowPass.connect(gain);
      gain.connect(this.bus);
      gain.gain.setValueAtTime(0.0001, time);
      gain.gain.exponentialRampToValueAtTime(pattern.bassLevel, time + 0.018);
      gain.gain.exponentialRampToValueAtTime(0.0001, time + duration);
      oscillator.start(time);
      sub.start(time);
      oscillator.stop(time + duration + 0.06);
      sub.stop(time + duration + 0.06);
    }

    pluck(time, midi, pattern) {
      const ctx = this.ctx;
      const frequency = midiToFreq(midi);
      const duration = Math.max(0.12, pattern.arpDur * 3.2);
      const oscillator = ctx.createOscillator();
      const overtone = ctx.createOscillator();
      const overtoneGain = ctx.createGain();
      const gain = ctx.createGain();
      oscillator.type = "triangle";
      overtone.type = "sine";
      oscillator.frequency.setValueAtTime(frequency, time);
      overtone.frequency.setValueAtTime(frequency * 2, time);
      overtoneGain.gain.value = 0.16;
      overtone.connect(overtoneGain);
      overtoneGain.connect(gain);
      oscillator.connect(gain);
      gain.gain.setValueAtTime(0.0001, time);
      gain.gain.exponentialRampToValueAtTime(pattern.arpLevel, time + 0.008);
      gain.gain.exponentialRampToValueAtTime(0.0001, time + duration);
      gain.connect(this.bus);
      if (this.delay) gain.connect(this.delay.node);
      oscillator.start(time);
      overtone.start(time);
      oscillator.stop(time + duration + 0.05);
      overtone.stop(time + duration + 0.05);
    }

    pause() {
      if (!this.ctx) return;
      this.clearTimer();
      this.playing = false;
      try {
        const result = this.ctx.suspend();
        if (result && typeof result.catch === "function") result.catch(() => {});
      } catch (error) {
        /* context may be closed */
      }
    }

    async resume() {
      if (!this.ctx || !this.pattern) return;
      await this.ctx.resume();
      this.clearTimer();
      this.playing = true;
      this.nextTime = Math.max(this.nextTime, this.ctx.currentTime + 0.04);
      this.timer = setInterval(() => this.schedule(), 25);
      this.schedule();
    }

    stop() {
      this.clearTimer();
      this.playing = false;
      this.pattern = null;
      this.currentKey = null;
      this.fadeOutCurrent();
      if (!this.ctx) return;
      const ctx = this.ctx;
      clearTimeout(this.suspendTimer);
      this.suspendTimer = setTimeout(() => {
        if (!this.pattern && ctx.state === "running") {
          const result = ctx.suspend();
          if (result && typeof result.catch === "function") result.catch(() => {});
        }
      }, 280);
    }
  }

  const engine = new SynthEngine();
  const playerState = {
    active: false,
    playing: false,
    artistId: null,
    artistName: "",
    night: "12.18",
    moodKey: "open",
    variation: 0,
    elapsed: 0,
    lastTs: 0,
    loopMs: 0,
  };

  /* ======================================================================
     PLAYER UI + VISUALIZER
     ====================================================================== */

  let uiFrame = 0;
  let lastShownSecond = -1;
  let lastProgressAria = -1;
  let toolbarHideTimer = 0;
  let audioBusy = false;

  function currentSeed() {
    return playerState.artistId ? hashString(playerState.artistId) : 7;
  }

  function patternKeyForState() {
    return `${playerState.moodKey}:${playerState.variation}:${currentSeed()}`;
  }

  function currentLabel() {
    const mood = MOODS[playerState.moodKey] || MOODS.open;
    const letter = LETTERS[playerState.variation] || "A";
    return playerState.artistName
      ? `${playerState.artistName} · ${mood.name}`
      : `${mood.name} · 即兴片段 ${letter}`;
  }

  function currentSubtitle() {
    const mood = MOODS[playerState.moodKey] || MOODS.open;
    const letter = LETTERS[playerState.variation] || "A";
    const status = playerState.playing ? "正在播放" : playerState.active ? "已暂停" : "待机中";
    return `${status} / 即兴 ${letter} / ${mood.bpm} BPM`;
  }

  function announce(message) {
    if (!el.announcer) return;
    el.announcer.textContent = "";
    window.setTimeout(() => {
      el.announcer.textContent = message;
    }, 30);
  }

  function setToolbarVisible(visible) {
    if (!el.playerToolbar) return;
    if (visible) {
      clearTimeout(toolbarHideTimer);
      el.playerToolbar.hidden = false;
      document.body.classList.add("has-player");
      fabState.playerOpen = true;
      updateFabVisibility();
      requestAnimationFrame(() => {
        el.playerToolbar.classList.add("is-open");
      });
    } else {
      document.body.classList.remove("has-player");
      el.playerToolbar.classList.remove("is-open");
      clearTimeout(toolbarHideTimer);
      const finish = () => {
        el.playerToolbar.hidden = true;
        fabState.playerOpen = false;
        updateFabVisibility();
      };
      if (reduceMotion) finish();
      else toolbarHideTimer = setTimeout(finish, 280);
    }
  }

  function syncPlayerUI() {
    const mood = MOODS[playerState.moodKey] || MOODS.open;
    const letter = LETTERS[playerState.variation] || "A";
    const label = currentLabel();
    const subtitle = currentSubtitle();
    const isPlaying = playerState.playing;

    el.deckNow.textContent = label;
    el.deckSub.textContent = subtitle;
    el.deckBpm.textContent = `${mood.bpm} BPM`;
    el.deckPlay.setAttribute("aria-pressed", String(isPlaying));
    el.deckPlay.setAttribute("aria-label", isPlaying ? "暂停生成式节拍" : "播放生成式节拍");
    el.deckLabel.textContent = playerState.active ? (isPlaying ? "PLAYING" : "PAUSED") : "READY";

    el.playerTitle.textContent = label;
    el.playerTitle.setAttribute("title", label);
    el.playerSub.textContent = `${isPlaying ? "正在播放" : "已暂停"} · 即兴 ${letter} · ${mood.bpm} BPM`;
    el.playerPlay.setAttribute("aria-pressed", String(isPlaying));
    el.playerPlay.setAttribute("aria-label", isPlaying ? "暂停试听" : "播放试听");
    el.playerToolbar.classList.toggle("is-playing", isPlaying);

    el.wavies.forEach((wavy) => {
      wavy.classList.toggle("is-playing", isPlaying);
    });

    el.lineupRows.forEach((row) => {
      const active = playerState.active && playerState.artistId === row.dataset.artist;
      const rowPlaying = active && isPlaying;
      row.classList.toggle("is-active", active);
      row.classList.toggle("is-playing", rowPlaying);
      const labelSpan = $(".artist-row__label", row);
      if (labelSpan) labelSpan.textContent = active ? (rowPlaying ? "暂停" : "继续") : "试听";
      const base = row.dataset.baseAria || "";
      if (!base) return;
      let aria = base;
      if (active && rowPlaying) aria = base.replace(/^试听/, "暂停试听");
      else if (active) aria = base.replace(/^试听/, "继续试听");
      row.setAttribute("aria-label", aria);
    });
  }

  function updateProgressUI(force = false) {
    const loop = playerState.loopMs || 1;
    const ratio = clamp(playerState.elapsed / loop, 0, 1);
    const percent = `${(ratio * 100).toFixed(2)}%`;
    el.wavies.forEach((wavy) => {
      if (wavy.style.getPropertyValue("--progress") !== percent) {
        wavy.style.setProperty("--progress", percent);
      }
    });
    const seconds = Math.floor(playerState.elapsed / 1000);
    if (force || seconds !== lastShownSecond) {
      lastShownSecond = seconds;
      el.deckTime.textContent = `${pad2(Math.floor(seconds / 60))}:${pad2(seconds % 60)}`;
    }
    const ariaValue = Math.round(ratio * 100);
    if (force || ariaValue !== lastProgressAria) {
      lastProgressAria = ariaValue;
      el.wavies.forEach((wavy) => wavy.setAttribute("aria-valuenow", String(ariaValue)));
    }
  }

  function resetProgressUI() {
    playerState.elapsed = 0;
    lastShownSecond = -1;
    lastProgressAria = -1;
    el.wavies.forEach((wavy) => {
      wavy.style.setProperty("--progress", "0%");
      wavy.setAttribute("aria-valuenow", "0");
    });
    el.deckTime.textContent = "00:00";
    updateProgressUI(true);
  }

  function advanceElapsed(timestamp) {
    if (!playerState.playing) return;
    const delta = clamp(timestamp - playerState.lastTs, 0, 250);
    playerState.lastTs = timestamp;
    const loop = playerState.loopMs || loopLengthFor(playerState.moodKey);
    playerState.elapsed = (playerState.elapsed + delta) % loop;
  }

  function stopUiLoop() {
    if (uiFrame) cancelAnimationFrame(uiFrame);
    uiFrame = 0;
  }

  function startUiLoop() {
    if (uiFrame) return;
    playerState.lastTs = performance.now();
    uiFrame = requestAnimationFrame(uiTick);
  }

  function uiTick(timestamp) {
    if (!playerState.playing) {
      uiFrame = 0;
      return;
    }
    advanceElapsed(timestamp);
    updateProgressUI();
    if (!reduceMotion) drawVisualizer();
    uiFrame = requestAnimationFrame(uiTick);
  }

  let visualContext = null;
  let visualWidth = 0;
  let visualHeight = 0;
  let visualDpr = 1;

  function sizeCanvas() {
    if (!el.deckCanvas) return;
    const rect = el.deckCanvas.getBoundingClientRect();
    if (rect.width < 1 || rect.height < 1) return;
    visualDpr = Math.min(window.devicePixelRatio || 1, 2);
    visualWidth = rect.width;
    visualHeight = rect.height;
    el.deckCanvas.width = Math.round(rect.width * visualDpr);
    el.deckCanvas.height = Math.round(rect.height * visualDpr);
  }

  function drawVisualizer() {
    if (!visualContext || !visualWidth || !visualHeight) return;
    const ctx = visualContext;
    const width = visualWidth;
    const height = visualHeight;
    const centerX = width / 2;
    const centerY = height / 2;
    const minSide = Math.min(width, height);
    const innerRadius = minSide * 0.225;
    const outerRadius = minSide * 0.463;
    const diameter = minSide * 0.405;
    ctx.setTransform(visualDpr, 0, 0, visualDpr, 0, 0);
    ctx.clearRect(0, 0, width, height);

    // Decorative guides.
    ctx.lineWidth = 1.4;
    ctx.strokeStyle = "rgba(247, 243, 231, 0.18)";
    [0.3, 0.4, 0.46].forEach((factor) => {
      ctx.beginPath();
      ctx.arc(centerX, centerY, minSide * factor, 0, Math.PI * 2);
      ctx.stroke();
    });

    let analyserData = null;
    const live = playerState.playing && !reduceMotion && engine.analyser;
    if (live) {
      analyserData = new Uint8Array(engine.analyser.frequencyBinCount);
      engine.analyser.getByteFrequencyData(analyserData);
    }
    const bars = 64;
    const barInner = innerRadius + 5;
    const barMax = outerRadius - barInner;
    for (let index = 0; index < bars; index += 1) {
      const angle = (index / bars) * Math.PI * 2 - Math.PI / 2;
      let amount;
      if (analyserData) {
        const bin = Math.min(
          analyserData.length - 1,
          1 + Math.floor((index / bars) * analyserData.length * 0.72)
        );
        amount = analyserData[bin] / 255;
      } else if (!playerState.playing || reduceMotion) {
        amount = 0.1 + 0.07 * Math.abs(Math.sin(index * 0.8 + 0.6));
        if (reduceMotion && playerState.playing) {
          amount = 0.3 + 0.14 * Math.abs(Math.sin(index * 0.6 + 0.3));
        }
      } else {
        amount = 0.1 + 0.07 * Math.abs(Math.sin(index * 0.8));
      }
      const length = Math.max(2, Math.pow(amount, 0.85) * barMax);
      const x1 = centerX + Math.cos(angle) * barInner;
      const y1 = centerY + Math.sin(angle) * barInner;
      const x2 = centerX + Math.cos(angle) * (barInner + length);
      const y2 = centerY + Math.sin(angle) * (barInner + length);
      ctx.beginPath();
      ctx.moveTo(x1, y1);
      ctx.lineTo(x2, y2);
      ctx.lineWidth = 3.2;
      ctx.lineCap = "round";
      ctx.strokeStyle = index % 4 === 0 ? "#D7FF3F" : "#F7F3E7";
      ctx.stroke();
    }

    // Center counterweight.
    ctx.beginPath();
    ctx.arc(centerX, centerY, diameter / 2, 0, Math.PI * 2);
    ctx.fillStyle = "#111210";
    ctx.fill();
    ctx.lineWidth = 2;
    ctx.strokeStyle = "rgba(215, 255, 63, 0.9)";
    ctx.stroke();
    ctx.beginPath();
    ctx.arc(centerX, centerY, diameter * 0.17, 0, Math.PI * 2);
    ctx.fillStyle = playerState.playing ? "#D7FF3F" : "rgba(247, 243, 231, 0.35)";
    ctx.fill();
  }

  function initVisualizer() {
    if (!el.deckCanvas) return;
    visualContext = el.deckCanvas.getContext("2d");
    if (!visualContext) return;
    sizeCanvas();
    drawVisualizer();
    if ("ResizeObserver" in window) {
      const observer = new ResizeObserver(() => {
        sizeCanvas();
        drawVisualizer();
      });
      observer.observe(el.deckCanvas);
    } else {
      window.addEventListener("resize", () => {
        sizeCanvas();
        drawVisualizer();
      });
    }
  }

  async function handlePlayToggle() {
    if (audioBusy) return;
    if (!audioSupported) {
      showSnackbar("当前浏览器不支持 Web Audio，无法播放生成式试听。");
      return;
    }
    if (playerState.playing) {
      pausePlayback();
      return;
    }
    audioBusy = true;
    const key = patternKeyForState();
    const needsStart = engine.currentKey !== key;
    try {
      if (needsStart) await engine.start(buildPattern(playerState.moodKey, playerState.variation, currentSeed()));
      else await engine.resume();
    } catch (error) {
      showSnackbar("声场启动失败，请再试一次。");
      audioBusy = false;
      return;
    }
    audioBusy = false;
    playerState.active = true;
    playerState.playing = true;
    if (needsStart) {
      playerState.elapsed = 0;
      playerState.loopMs = loopLengthFor(playerState.moodKey);
    }
    playerState.lastTs = performance.now();
    setToolbarVisible(true);
    if (needsStart) resetProgressUI();
    else updateProgressUI(true);
    syncPlayerUI();
    startUiLoop();
    drawVisualizer();
    announce(`正在播放：${currentLabel()}，${(MOODS[playerState.moodKey] || MOODS.open).bpm} BPM`);
    if (sealMorph) sealMorph.next();
  }

  function pausePlayback() {
    if (!playerState.playing) return;
    advanceElapsed(performance.now());
    engine.pause();
    playerState.playing = false;
    stopUiLoop();
    updateProgressUI(true);
    syncPlayerUI();
    drawVisualizer();
    announce(`已暂停：${currentLabel()}`);
  }

  async function playArtist(row) {
    if (audioBusy) return;
    if (!audioSupported) {
      showSnackbar("当前浏览器不支持 Web Audio，无法播放生成式试听。");
      return;
    }
    const id = row.dataset.artist;
    if (playerState.active && playerState.artistId === id) {
      await handlePlayToggle();
      return;
    }
    audioBusy = true;
    const next = {
      artistId: id,
      artistName: row.dataset.name || "",
      night: row.dataset.night || "12.18",
      moodKey: NIGHT_TO_MOOD[row.dataset.night] || "open",
      variation: 0,
    };
    const seed = hashString(id);
    stopUiLoop();
    try {
      await engine.start(buildPattern(next.moodKey, next.variation, seed));
    } catch (error) {
      showSnackbar("声场启动失败，请再试一次。");
      audioBusy = false;
      return;
    }
    audioBusy = false;
    playerState.artistId = next.artistId;
    playerState.artistName = next.artistName;
    playerState.night = next.night;
    playerState.moodKey = next.moodKey;
    playerState.variation = 0;
    playerState.active = true;
    playerState.playing = true;
    playerState.elapsed = 0;
    playerState.loopMs = loopLengthFor(playerState.moodKey);
    playerState.lastTs = performance.now();
    setToolbarVisible(true);
    resetProgressUI();
    syncPlayerUI();
    startUiLoop();
    drawVisualizer();
    announce(`正在播放：${currentLabel()}，${(MOODS[playerState.moodKey] || MOODS.open).bpm} BPM`);
  }

  async function nextVariation() {
    if (audioBusy) return;
    if (!audioSupported) {
      showSnackbar("当前浏览器不支持 Web Audio，无法播放生成式试听。");
      return;
    }
    const wasPlaying = playerState.playing;
    const wasActive = playerState.active;
    playerState.variation = (playerState.variation + 1) % 3;
    playerState.loopMs = loopLengthFor(playerState.moodKey);
    playerState.elapsed = 0;
    if (wasPlaying) {
      audioBusy = true;
      stopUiLoop();
      try {
        await engine.start(buildPattern(playerState.moodKey, playerState.variation, currentSeed()));
      } catch (error) {
        audioBusy = false;
        playerState.playing = false;
        engine.stop();
        syncPlayerUI();
        showSnackbar("换段失败，请再试一次。");
        return;
      }
      audioBusy = false;
      playerState.lastTs = performance.now();
      startUiLoop();
    }
    resetProgressUI();
    syncPlayerUI();
    drawVisualizer();
    if (wasPlaying) {
      announce(`已换到：${currentLabel()}，即兴片段 ${LETTERS[playerState.variation]}`);
    } else if (wasActive) {
      announce(`已换到即兴片段 ${LETTERS[playerState.variation]}，按播放继续`);
    } else {
      announce(`已选择即兴片段 ${LETTERS[playerState.variation]}`);
    }
  }

  function closePlayer() {
    engine.stop();
    playerState.active = false;
    playerState.playing = false;
    playerState.elapsed = 0;
    stopUiLoop();
    syncPlayerUI();
    resetProgressUI();
    setToolbarVisible(false);
    drawVisualizer();
    announce("已关闭试听播放器");
  }

  function initPlayer() {
    playerState.loopMs = loopLengthFor(playerState.moodKey);
    const wavePath = `M 0 8${" q 10 -5.2 20 0 t 20 0".repeat(20)}`;
    $$(".wavy__path").forEach((path) => path.setAttribute("d", wavePath));
    initVisualizer();
    el.deckPlay.addEventListener("click", handlePlayToggle);
    el.playerPlay.addEventListener("click", handlePlayToggle);
    el.deckNext.addEventListener("click", nextVariation);
    el.playerNext.addEventListener("click", nextVariation);
    el.playerClose.addEventListener("click", closePlayer);
    syncPlayerUI();
    resetProgressUI();
    drawVisualizer();
  }

  /* ======================================================================
     TICKET SHEET (dialog; bottom sheet ↔ side sheet by CSS breakpoint)
     ====================================================================== */

  let ticketTrigger = null;
  let ticketCloseTimer = 0;
  let ticketBusy = false;
  let confirmMorph = null;
  let confirmDefaultHtml = "";
  let ticketBooked = null;

  function makeFakeQr(seedText) {
    const size = 21;
    const grid = Array.from({ length: size }, () => Array(size).fill(0));
    const rng = mulberry32(hashString(seedText));
    const inFinderZone = (x, y) =>
      (x < 8 && y < 8) || (x >= size - 8 && y < 8) || (x < 8 && y >= size - 8);
    for (let y = 0; y < size; y += 1) {
      for (let x = 0; x < size; x += 1) {
        if (!inFinderZone(x, y)) grid[y][x] = rng() < 0.46 ? 1 : 0;
      }
    }
    const finder = (originX, originY) => {
      for (let y = 0; y < 7; y += 1) {
        for (let x = 0; x < 7; x += 1) {
          const on = x === 0 || x === 6 || y === 0 || y === 6 || (x >= 2 && x <= 4 && y >= 2 && y <= 4);
          grid[originY + y][originX + x] = on ? 1 : 0;
        }
      }
    };
    finder(0, 0);
    finder(size - 7, 0);
    finder(0, size - 7);
    for (let index = 8; index < size - 8; index += 1) {
      grid[6][index] = index % 2 === 0 ? 1 : 0;
      grid[index][6] = index % 2 === 0 ? 1 : 0;
    }
    let cells = "";
    for (let y = 0; y < size; y += 1) {
      for (let x = 0; x < size; x += 1) {
        if (grid[y][x]) cells += `<rect x="${x}" y="${y}" width="1" height="1"/>`;
      }
    }
    return `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${size} ${size}" shape-rendering="crispEdges" fill="#111210" aria-hidden="true">${cells}</svg>`;
  }

  function makeCode(tierKey, quantity) {
    const alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    let suffix = "";
    for (let index = 0; index < 4; index += 1) {
      suffix += alphabet[Math.floor(Math.random() * alphabet.length)];
    }
    const tier = TIERS[tierKey] || TIERS.pass;
    return `OBF-26-${tier.code}-${pad2(quantity)}-${suffix}`;
  }

  function resetTicketSheet() {
    clearTimeout(ticketCloseTimer);
    if (ticketBooked && ticketBooked.timer) clearTimeout(ticketBooked.timer);
    ticketBusy = false;
    if (confirmMorph) {
      confirmMorph.destroy();
      confirmMorph = null;
    }
    el.ticketSheet.classList.remove("is-tall");
    el.ticketSheet.removeAttribute("aria-busy");
    el.sheetHandle.setAttribute("aria-expanded", "false");
    el.sheetHandle.setAttribute("aria-label", "展开票务面板");
    el.ticketSheet.style.transform = "";
    el.ticketSheet.style.transition = "";
    el.ticketTitle.textContent = "确认你的席位";
    el.ticketStepConfirm.hidden = false;
    el.ticketStepSuccess.hidden = true;
    el.ticketConfirm.hidden = false;
    el.ticketConfirm.removeAttribute("aria-busy");
    el.ticketConfirm.removeAttribute("aria-disabled");
    el.ticketConfirm.classList.remove("is-loading");
    el.ticketConfirm.innerHTML = confirmDefaultHtml;
    el.ticketDone.hidden = true;
    el.sheetBody.scrollTop = 0;
    ticketBooked = null;
  }

  function syncSheetSummary() {
    const tier = TIERS[order.tier];
    if (!tier) return;
    if (el.sheetTier) el.sheetTier.textContent = tier.name;
    if (el.sheetQty) el.sheetQty.textContent = `${order.quantity} 张`;
    if (el.sheetTotal) el.sheetTotal.textContent = formatPrice(tier.price * order.quantity);
  }

  function setSheetTall(tall) {
    el.ticketSheet.classList.toggle("is-tall", Boolean(tall));
    el.sheetHandle.setAttribute("aria-expanded", String(Boolean(tall)));
    el.sheetHandle.setAttribute("aria-label", tall ? "收起票务面板" : "展开票务面板");
  }

  function openTicketSheet(trigger) {
    if (!el.ticketDialog || el.ticketDialog.open) return;
    if (el.navDialog && el.navDialog.open) {
      closeNav({ action: () => openTicketSheet(trigger) });
      return;
    }
    if (splitOpen) closeSplit({ immediate: true });
    if (fabOpen) closeFab({ immediate: true });
    ticketTrigger = trigger instanceof HTMLElement ? trigger : doc.activeElement;
    resetTicketSheet();
    syncSheetSummary();
    el.ticketDialog.classList.remove("is-open", "is-closing");
    el.ticketDialog.showModal();
    root.classList.add("is-locked");
    fabState.modalOpen = true;
    updateFabVisibility();
    if (reduceMotion) el.ticketDialog.classList.add("is-open");
    else requestAnimationFrame(() => el.ticketDialog.classList.add("is-open"));
    requestAnimationFrame(() => {
      const close = $(".sheet__header [data-ticket-close]", el.ticketDialog);
      if (close) close.focus({ preventScroll: true });
    });
  }

  function finishTicketClose() {
    el.ticketDialog.classList.remove("is-closing");
    if (el.ticketDialog.open) el.ticketDialog.close();
    root.classList.remove("is-locked");
    fabState.modalOpen = Boolean(el.navDialog && el.navDialog.open);
    updateFabVisibility();
    const trigger = ticketTrigger;
    ticketTrigger = null;
    if (trigger && doc.contains(trigger) && typeof trigger.focus === "function") {
      trigger.focus({ preventScroll: true });
    }
  }

  function closeTicketSheet() {
    if (!el.ticketDialog.open || el.ticketDialog.classList.contains("is-closing")) return;
    clearTimeout(ticketCloseTimer);
    if (ticketBooked && ticketBooked.timer) clearTimeout(ticketBooked.timer);
    ticketBusy = false;
    if (confirmMorph) {
      confirmMorph.destroy();
      confirmMorph = null;
    }
    el.ticketDialog.classList.remove("is-open");
    el.ticketDialog.classList.add("is-closing");
    ticketCloseTimer = setTimeout(finishTicketClose, reduceMotion ? 0 : 300);
  }

  function startBooking() {
    if (ticketBusy) return;
    ticketBusy = true;
    ticketBooked = { tier: order.tier, quantity: order.quantity };
    const label = el.ticketConfirm.querySelector(".btn__label");
    if (!label) return;
    el.ticketConfirm.setAttribute("aria-disabled", "true");
    el.ticketConfirm.setAttribute("aria-busy", "true");
    el.ticketConfirm.classList.add("is-loading");
    el.ticketSheet.setAttribute("aria-busy", "true");

    const spinner = doc.createElement("span");
    spinner.className = "loading-indicator";
    spinner.setAttribute("role", "progressbar");
    spinner.setAttribute("aria-label", "正在锁定席位");
    const svg = doc.createElementNS("http://www.w3.org/2000/svg", "svg");
    svg.setAttribute("viewBox", "0 0 100 100");
    svg.setAttribute("aria-hidden", "true");
    const path = doc.createElementNS("http://www.w3.org/2000/svg", "path");
    path.setAttribute("class", "loading-indicator__path");
    path.setAttribute("d", pathFromRadii(shapeRadii(0, 36)));
    svg.appendChild(path);
    spinner.appendChild(svg);
    label.textContent = "正在锁定席位";
    el.ticketConfirm.insertBefore(spinner, label);

    confirmMorph = createShapeMorph(path, {
      baseRadius: 36,
      loop: true,
      interval: 430,
      duration: 360,
    });

    clearTimeout(ticketBooked.timer);
    ticketBooked.timer = setTimeout(() => {
      finishBooking();
    }, 1400);
  }

  function finishBooking() {
    if (!ticketBooked) return;
    const booking = ticketBooked;
    booking.timer = 0;
    ticketBusy = false;
    if (confirmMorph) {
      confirmMorph.destroy();
      confirmMorph = null;
    }
    el.ticketConfirm.removeAttribute("aria-busy");
    el.ticketConfirm.removeAttribute("aria-disabled");
    el.ticketConfirm.classList.remove("is-loading");
    el.ticketSheet.removeAttribute("aria-busy");

    const tier = TIERS[booking.tier] || TIERS.pass;
    const total = formatPrice(tier.price * booking.quantity);
    const code = makeCode(booking.tier, booking.quantity);
    el.credTier.textContent = `${tier.name} × ${booking.quantity}`;
    el.credCode.textContent = code;
    el.credQr.innerHTML = makeFakeQr(code);

    el.ticketTitle.textContent = "演示凭证";
    el.ticketStepConfirm.hidden = true;
    el.ticketStepSuccess.hidden = false;
    el.ticketConfirm.hidden = true;
    el.ticketDone.hidden = false;
    el.sheetBody.scrollTop = 0;
    setSheetTall(true);
    requestAnimationFrame(() => {
      el.ticketSuccessTitle.focus({ preventScroll: true });
    });
  }

  function initTicketDialog() {
    if (!el.ticketDialog || !el.ticketSheet) return;
    confirmDefaultHtml = el.ticketConfirm.innerHTML;

    initSegmentedGroup(el.tierGroup, (button) => {
      setTier(button.dataset.tier);
    });
    setTier(order.tier, { bump: false });
    initQuantityField();
    syncOrderSummary();

    el.openTicketButtons.forEach((button) => {
      button.addEventListener("click", () => {
        openTicketSheet(button);
      });
    });

    el.bookNightButtons.forEach((button) => {
      button.addEventListener("click", () => {
        setTier("single", { bump: false });
        openTicketSheet(button);
      });
    });

    el.ticketDone.addEventListener("click", closeTicketSheet);
    el.ticketConfirm.addEventListener("click", () => {
      if (ticketBusy) return;
      startBooking();
    });

    el.ticketDialog.addEventListener("click", (event) => {
      const closer = event.target.closest("[data-ticket-close]");
      if (closer) closeTicketSheet();
    });

    el.ticketDialog.addEventListener("cancel", (event) => {
      event.preventDefault();
      closeTicketSheet();
    });

    el.ticketDialog.addEventListener("close", () => {
      if (el.ticketDialog.classList.contains("is-closing")) return;
      root.classList.remove("is-locked");
      fabState.modalOpen = Boolean(el.navDialog && el.navDialog.open);
      updateFabVisibility();
    });

    // Drag-to-dismiss / drag-to-expand, only in the compact bottom-sheet layout.
    let drag = null;
    let suppressHandleClick = false;
    const isCompactSheet = () => !window.matchMedia("(min-width: 840px)").matches;

    el.sheetHandle.addEventListener("pointerdown", (event) => {
      if (!isCompactSheet()) return;
      if (event.pointerType === "mouse" && event.button !== 0) return;
      if (!el.ticketDialog.open) return;
      drag = {
        id: event.pointerId,
        startY: event.clientY,
        lastY: event.clientY,
        startTime: performance.now(),
        tall: el.ticketSheet.classList.contains("is-tall"),
        moved: false,
      };
      try {
        el.sheetHandle.setPointerCapture(event.pointerId);
      } catch (error) {
        /* pointer capture is optional */
      }
      el.ticketSheet.style.transition = "none";
    });

    el.sheetHandle.addEventListener("pointermove", (event) => {
      if (!drag || event.pointerId !== drag.id) return;
      event.preventDefault();
      const offset = event.clientY - drag.startY;
      drag.lastY = event.clientY;
      if (Math.abs(offset) > 6) drag.moved = true;
      const transform = offset >= 0 ? offset : Math.max(offset * 0.16, -8);
      el.ticketSheet.style.transform = `translateY(${transform}px)`;
    });

    const finishHandleDrag = (event, cancelled = false) => {
      if (!drag || (event && event.pointerId !== drag.id)) return;
      const gesture = drag;
      drag = null;
      try {
        el.sheetHandle.releasePointerCapture(gesture.id);
      } catch (error) {
        /* already released */
      }
      const endY = event ? event.clientY : gesture.lastY;
      const offset = endY - gesture.startY;
      const elapsed = Math.max(1, performance.now() - gesture.startTime);
      const velocity = offset / elapsed;
      el.ticketSheet.style.transition = "";
      if (gesture.moved) {
        suppressHandleClick = true;
        setTimeout(() => {
          suppressHandleClick = false;
        }, 0);
      }

      let action = "snap";
      if (!cancelled) {
        if (gesture.tall) {
          if (offset > 185 && velocity > 0.65) action = "close";
          else if (offset > 48) action = "collapse";
          else if (offset < -36) action = "snap";
        } else if (offset > 100 || velocity > 0.5) {
          action = "close";
        } else if (offset < -36) {
          action = "tall";
        }
      }

      if (action === "close") {
        el.ticketSheet.style.transform = "";
        closeTicketSheet();
      } else if (action === "tall") {
        el.ticketSheet.style.transform = "";
        setSheetTall(true);
      } else if (action === "collapse") {
        el.ticketSheet.style.transform = "";
        setSheetTall(false);
      } else {
        const from = el.ticketSheet.style.transform;
        el.ticketSheet.style.transform = from;
        requestAnimationFrame(() => {
          el.ticketSheet.style.transform = "";
        });
      }
    };

    el.sheetHandle.addEventListener("pointerup", (event) => finishHandleDrag(event, false));
    el.sheetHandle.addEventListener("pointercancel", (event) => finishHandleDrag(event, true));
    el.sheetHandle.addEventListener("click", () => {
      if (suppressHandleClick || !isCompactSheet()) return;
      setSheetTall(!el.ticketSheet.classList.contains("is-tall"));
    });
  }

  /* ======================================================================
     FULL-SCREEN NAV DIALOG
     ====================================================================== */

  let navTrigger = null;
  let navCloseTimer = 0;
  let navPendingAction = null;

  function openNav() {
    if (!el.navDialog || el.navDialog.open) return;
    if (fabOpen) closeFab({ immediate: true });
    navTrigger = doc.activeElement instanceof HTMLElement ? doc.activeElement : el.menuToggle;
    navPendingAction = null;
    el.navDialog.showModal();
    root.classList.add("is-locked");
    fabState.modalOpen = true;
    updateFabVisibility();
    el.navDialog.classList.remove("is-closing");
    if (reduceMotion) el.navDialog.classList.add("is-open");
    else requestAnimationFrame(() => el.navDialog.classList.add("is-open"));
    requestAnimationFrame(() => {
      const close = $("[data-close-nav]", el.navDialog);
      if (close) close.focus({ preventScroll: true });
    });
  }

  function finishNavClose() {
    el.navDialog.classList.remove("is-closing");
    if (el.navDialog.open) el.navDialog.close();
    root.classList.remove("is-locked");
    fabState.modalOpen = Boolean(el.ticketDialog && el.ticketDialog.open);
    updateFabVisibility();
    const action = navPendingAction;
    const trigger = navTrigger;
    navPendingAction = null;
    navTrigger = null;
    if (action) {
      action();
    } else if (trigger && doc.contains(trigger) && typeof trigger.focus === "function") {
      trigger.focus({ preventScroll: true });
    }
  }

  function closeNav({ action = null } = {}) {
    if (!el.navDialog || !el.navDialog.open) {
      if (action) action();
      return;
    }
    navPendingAction = action;
    el.navDialog.classList.remove("is-open");
    el.navDialog.classList.add("is-closing");
    clearTimeout(navCloseTimer);
    navCloseTimer = setTimeout(finishNavClose, reduceMotion ? 0 : 300);
  }

  function initNavDialog() {
    if (!el.navDialog) return;
    el.menuToggle.addEventListener("click", openNav);

    el.navDialog.addEventListener("click", (event) => {
      const closer = event.target.closest("[data-close-nav]");
      if (closer) {
        closeNav();
        return;
      }
      const link = event.target.closest("a[data-nav-link]");
      if (link) {
        const href = link.getAttribute("href");
        if (!href || !href.startsWith("#")) return;
        event.preventDefault();
        if (href === "#top") {
          closeNav({
            action: () => {
              window.scrollTo({ top: 0, behavior: reduceMotion ? "auto" : "smooth" });
              const brand = $(".site-header .brand");
              if (brand) brand.focus({ preventScroll: true });
            },
          });
        } else {
          closeNav({
            action: () => scrollToSection(href.slice(1)),
          });
        }
        return;
      }
      const ticketCta = event.target.closest("[data-nav-ticket]");
      if (ticketCta) {
        closeNav({
          action: () => openTicketSheet(el.menuToggle),
        });
      }
    });

    el.navDialog.addEventListener("cancel", (event) => {
      event.preventDefault();
      closeNav();
    });

    el.navDialog.addEventListener("close", () => {
      if (el.navDialog.classList.contains("is-closing")) return;
      root.classList.remove("is-locked");
      fabState.modalOpen = Boolean(el.ticketDialog && el.ticketDialog.open);
      updateFabVisibility();
    });
  }

  /* ======================================================================
     REDUCED MOTION CHANGES
     ====================================================================== */

  function onReduceChange(event) {
    reduceMotion = event.matches;
    if (reduceMotion) {
      if (el.hero && el.hero.querySelector(".hero__stage")) {
        el.hero.querySelector(".hero__stage").classList.remove("is-tilting");
        el.hero.querySelector(".hero__stage").style.removeProperty("--tilt-x");
        el.hero.querySelector(".hero__stage").style.removeProperty("--tilt-y");
      }
    }
    drawVisualizer();
  }

  if (typeof reduceQuery.addEventListener === "function") {
    reduceQuery.addEventListener("change", onReduceChange);
  } else if (typeof reduceQuery.addListener === "function") {
    reduceQuery.addListener(onReduceChange);
  }

  /* ======================================================================
     HERO POINTER TILT (pointer: fine only; never needed for meaning)
     ====================================================================== */

  function initHeroTilt() {
    const stage = el.hero ? $(".hero__stage", el.hero) : null;
    if (!stage) return;
    const canHover = window.matchMedia("(hover: hover) and (pointer: fine)");
    let frame = 0;
    let nextX = 0;
    let nextY = 0;

    const apply = () => {
      frame = 0;
      stage.style.setProperty("--tilt-x", `${nextY}deg`);
      stage.style.setProperty("--tilt-y", `${nextX}deg`);
    };

    stage.addEventListener("pointermove", (event) => {
      if (reduceMotion || !canHover.matches) return;
      const rect = stage.getBoundingClientRect();
      const x = (event.clientX - rect.left) / rect.width - 0.5;
      const y = (event.clientY - rect.top) / rect.height - 0.5;
      nextX = clamp(x * 10, -5, 5);
      nextY = clamp(-y * 8, -4, 4);
      stage.classList.add("is-tilting");
      if (!frame) frame = requestAnimationFrame(apply);
    });

    const reset = () => {
      stage.classList.remove("is-tilting");
      nextX = 0;
      nextY = 0;
      if (!frame) frame = requestAnimationFrame(apply);
    };

    stage.addEventListener("pointerleave", reset);
    stage.addEventListener("pointercancel", reset);
  }

  /* ======================================================================
     BOOT
     ====================================================================== */

  applyTheme(root.getAttribute("data-theme") === "dark" ? "dark" : "light", { persist: false });
  el.themeToggles.forEach((button) => button.addEventListener("click", toggleTheme));

  const darkQuery = window.matchMedia("(prefers-color-scheme: dark)");
  const onSystemThemeChange = (event) => {
    if (queryTheme === "dark" || queryTheme === "light") return;
    const stored = safeGet(THEME_KEY);
    if (stored === "dark" || stored === "light") return;
    applyTheme(event.matches ? "dark" : "light", { persist: false });
  };
  if (typeof darkQuery.addEventListener === "function") {
    darkQuery.addEventListener("change", onSystemThemeChange);
  } else if (typeof darkQuery.addListener === "function") {
    darkQuery.addListener(onSystemThemeChange);
  }

  const sealBlob = $("[data-seal-blob]");
  if (sealBlob) {
    sealMorph = createShapeMorph(sealBlob, { baseRadius: 36, loop: false });
    sealMorph.morphTo(2);
  }

  initHeader();
  initScrollSpy();
  initTicker();
  initFloatingUi();
  initSplitButton();
  initCarousel();
  initLineup();
  initPlayer();
  initNavDialog();
  initTicketDialog();
  initHeroTilt();
})();
