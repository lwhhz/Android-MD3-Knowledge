/* ==========================================================================
   Expressive Journal — 交互脚本（零依赖，原生 JS）
   ========================================================================== */
(function () {
  "use strict";

  var reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  /* ---------------- 主题切换 ---------------- */
  var root = document.documentElement;
  var themeBtn = document.querySelector("[data-theme-toggle]");

  function applyTheme(mode) {
    if (mode === "dark" || mode === "light") {
      root.setAttribute("data-theme", mode);
    } else {
      root.removeAttribute("data-theme");
    }
    if (themeBtn) {
      var isDark = root.getAttribute("data-theme") === "dark" ||
        (!root.getAttribute("data-theme") && window.matchMedia("(prefers-color-scheme: dark)").matches);
      themeBtn.setAttribute("aria-label", isDark ? "切换到浅色主题" : "切换到深色主题");
      themeBtn.setAttribute("aria-pressed", String(isDark));
    }
  }

  function readStoredTheme() {
    try {
      var v = localStorage.getItem("ej-theme");
      return v === "dark" || v === "light" ? v : null;
    } catch (e) { return null; }
  }

  function readQueryTheme() {
    try {
      var q = new URLSearchParams(window.location.search).get("theme");
      return q === "dark" || q === "light" ? q : null;
    } catch (e) { return null; }
  }

  if (themeBtn) {
    themeBtn.addEventListener("click", function () {
      var current = root.getAttribute("data-theme");
      var systemDark = window.matchMedia("(prefers-color-scheme: dark)").matches;
      var isDark = current ? current === "dark" : systemDark;
      var next = isDark ? "light" : "dark";
      applyTheme(next);
      try { localStorage.setItem("ej-theme", next); } catch (e) { /* 隐私模式下忽略 */ }
    });
    // 优先级：显式 ?theme= 参数 > 上次保存的偏好 > 跟随系统
    applyTheme(readQueryTheme() || readStoredTheme());
  } else {
    applyTheme(readStoredTheme());
  }

  /* ---------------- 顶栏滚动状态 ---------------- */
  var header = document.querySelector(".site-header");
  if (header) {
    var onScrollHeader = function () {
      header.classList.toggle("is-stuck", window.scrollY > 8);
    };
    onScrollHeader();
    window.addEventListener("scroll", onScrollHeader, { passive: true });
  }

  /* ---------------- 移动端菜单 ---------------- */
  var menuBtn = document.querySelector("[data-menu-toggle]");
  var navLinks = document.querySelector(".nav__links");
  if (menuBtn && navLinks) {
    menuBtn.addEventListener("click", function () {
      var open = navLinks.classList.toggle("is-open");
      menuBtn.setAttribute("aria-expanded", String(open));
    });
    navLinks.addEventListener("click", function (e) {
      if (e.target.closest("a")) {
        navLinks.classList.remove("is-open");
        menuBtn.setAttribute("aria-expanded", "false");
      }
    });
    document.addEventListener("keydown", function (e) {
      if (e.key === "Escape") {
        navLinks.classList.remove("is-open");
        menuBtn.setAttribute("aria-expanded", "false");
      }
    });
  }

  /* ---------------- 滚动进入 ---------------- */
  var revealables = document.querySelectorAll(".reveal");
  if (revealables.length) {
    if (reduceMotion || !("IntersectionObserver" in window)) {
      revealables.forEach(function (el) { el.classList.add("is-in"); });
    } else {
      var io = new IntersectionObserver(function (entries) {
        entries.forEach(function (entry) {
          if (entry.isIntersecting) {
            var el = entry.target;
            var delay = parseInt(el.getAttribute("data-delay") || "0", 10);
            setTimeout(function () { el.classList.add("is-in"); }, delay);
            io.unobserve(el);
          }
        });
      }, { rootMargin: "0px 0px -8% 0px", threshold: 0.12 });
      revealables.forEach(function (el) { io.observe(el); });
    }
  }

  /* ---------------- 阅读进度 ---------------- */
  var progress = document.querySelector(".progress");
  if (progress) {
    var updateProgress = function () {
      var doc = document.documentElement;
      var max = doc.scrollHeight - window.innerHeight;
      var pct = max > 0 ? Math.min(1, Math.max(0, window.scrollY / max)) : 0;
      progress.style.width = (pct * 100).toFixed(2) + "%";
      progress.setAttribute("role", "progressbar");
      progress.setAttribute("aria-valuenow", String(Math.round(pct * 100)));
    };
    updateProgress();
    window.addEventListener("scroll", updateProgress, { passive: true });
    window.addEventListener("resize", updateProgress);
  }

  /* ---------------- 目录高亮 ---------------- */
  var tocLinks = Array.prototype.slice.call(document.querySelectorAll(".toc a[href^='#']"));
  if (tocLinks.length && "IntersectionObserver" in window) {
    var targets = tocLinks.map(function (a) {
      return document.getElementById(decodeURIComponent(a.getAttribute("href").slice(1)));
    }).filter(Boolean);
    var tocObs = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        if (!entry.isIntersecting) return;
        tocLinks.forEach(function (a) {
          var id = decodeURIComponent(a.getAttribute("href").slice(1));
          a.classList.toggle("is-active", id === entry.target.id);
        });
      });
    }, { rootMargin: "-18% 0px -70% 0px", threshold: 0 });
    targets.forEach(function (t) { tocObs.observe(t); });
  }

  /* ---------------- 返回顶部 ---------------- */
  var toTop = document.querySelector(".to-top");
  if (toTop) {
    var shown = false;
    window.addEventListener("scroll", function () {
      var should = window.scrollY > 640;
      if (should !== shown) {
        shown = should;
        toTop.classList.toggle("is-on", should);
      }
    }, { passive: true });
    toTop.addEventListener("click", function () {
      window.scrollTo({ top: 0, behavior: reduceMotion ? "auto" : "smooth" });
    });
  }

  /* ---------------- 代码复制 ---------------- */
  document.querySelectorAll(".code-block .copy").forEach(function (btn) {
    btn.addEventListener("click", function () {
      var block = btn.closest(".code-block");
      var code = block ? block.querySelector("pre") : null;
      if (!code) return;
      var text = code.innerText;
      var done = function () {
        btn.textContent = "已复制";
        btn.classList.add("is-done");
        setTimeout(function () { btn.textContent = "复制"; btn.classList.remove("is-done"); }, 1600);
      };
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(text).then(done, function () { fallback(); });
      } else { fallback(); }
      function fallback() {
        var ta = document.createElement("textarea");
        ta.value = text;
        ta.style.position = "fixed";
        ta.style.opacity = "0";
        document.body.appendChild(ta);
        ta.select();
        try { document.execCommand("copy"); done(); } catch (e) { btn.textContent = "复制失败"; }
        document.body.removeChild(ta);
      }
    });
  });

  /* ---------------- 图片降级：远程照片失败时换成站内生成的图形 ---------------- */
  var ART = {
    "1618005182384-a83a8bd57fbe": "art-home.svg",
    "1550684376-efcbd6e3f031": "art-expressive.svg",
    "1557683316-973673baf926": "art-color.svg",
    "1620121692029-d088224ddc74": "art-typography.svg",
    "1635776062127-d379bfcba9f8": "art-shape.svg",
    "1604871000636-074fa5117945": "art-motion.svg",
    "1519681393784-d120267933ba": "art-components.svg",
    "1550745165-9bc0b252726f": "art-about.svg"
  };
  var imgBase = "assets/img/";
  if (document.currentScript && document.currentScript.src) {
    imgBase = document.currentScript.src.replace(/js\/site\.js.*$/, "img/");
  }

  document.querySelectorAll("img[data-fallback]").forEach(function (img) {
    var onFail = function () {
      var m = (img.getAttribute("src") || "").match(/photo-([0-9a-f-]+)/);
      var art = m ? ART[m[1]] : null;
      if (art && img.getAttribute("data-art-tried") !== "1") {
        img.setAttribute("data-art-tried", "1");
        img.setAttribute("src", imgBase + art);
        return;
      }
      img.classList.add("is-broken");
      var parent = img.closest(".card__media, .feature__media, .article-cover");
      if (parent) parent.classList.add("media-fallback");
      img.style.display = "none";
    };
    img.addEventListener("error", onFail);
    if (img.complete && img.naturalWidth === 0) onFail();
  });

  /* ---------------- 归档页筛选与搜索 ---------------- */
  var archive = document.querySelector("[data-archive]");
  if (archive) {
    var cards = Array.prototype.slice.call(archive.querySelectorAll("[data-card]"));
    var chips = Array.prototype.slice.call(document.querySelectorAll("[data-filter]"));
    var searchInput = document.querySelector("[data-search]");
    var countEl = document.querySelector("[data-count]");
    var emptyEl = document.querySelector(".empty-state");
    var activeTag = "all";
    try {
      var qs = new URLSearchParams(window.location.search).get("tag");
      if (qs) {
        var match = chips.filter(function (c) { return c.getAttribute("data-filter") === qs; })[0];
        if (match) {
          activeTag = qs;
          chips.forEach(function (c) { c.setAttribute("aria-pressed", String(c === match)); });
        }
      }
    } catch (e) { /* 老浏览器没有 URLSearchParams 时忽略 */ }

    var applyFilters = function () {
      var q = searchInput ? searchInput.value.trim().toLowerCase() : "";
      var visible = 0;
      cards.forEach(function (card) {
        var tags = (card.getAttribute("data-tags") || "").split(" ");
        var hay = (card.getAttribute("data-title") || "") + " " + (card.getAttribute("data-text") || "");
        var tagOk = activeTag === "all" || tags.indexOf(activeTag) !== -1;
        var qOk = !q || hay.toLowerCase().indexOf(q) !== -1;
        var show = tagOk && qOk;
        card.classList.toggle("is-hidden", !show);
        if (show) visible++;
      });
      if (countEl) countEl.textContent = "显示 " + visible + " / " + cards.length + " 篇";
      if (emptyEl) emptyEl.classList.toggle("is-on", visible === 0);
    };

    chips.forEach(function (chip) {
      chip.addEventListener("click", function () {
        activeTag = chip.getAttribute("data-filter");
        chips.forEach(function (c) { c.setAttribute("aria-pressed", String(c === chip)); });
        applyFilters();
      });
    });
    if (searchInput) {
      var t;
      searchInput.addEventListener("input", function () {
        clearTimeout(t);
        t = setTimeout(applyFilters, 120);
      });
    }
    applyFilters();
  }

  /* ---------------- 弹簧演示 ---------------- */
  document.querySelectorAll(".spring-demo").forEach(function (demo) {
    if ("IntersectionObserver" in window && !reduceMotion) {
      var obs = new IntersectionObserver(function (entries) {
        entries.forEach(function (entry) {
          if (entry.isIntersecting) {
            entry.target.querySelectorAll(".spring-track").forEach(function (track, i) {
              setTimeout(function () {
                track.classList.add("is-run");
                setTimeout(function () { track.classList.remove("is-run"); }, 1200);
              }, 180 + i * 160);
            });
            obs.unobserve(entry.target);
          }
        });
      }, { threshold: 0.5 });
      obs.observe(demo);
    }
  });

  /* ---------------- 首屏形状轻微视差 ---------------- */
  var stage = document.querySelector(".stage");
  if (stage && !reduceMotion && window.matchMedia("(pointer: fine)").matches) {
    var blobs = stage.querySelectorAll(".blob");
    stage.addEventListener("pointermove", function (e) {
      var rect = stage.getBoundingClientRect();
      var dx = (e.clientX - rect.left) / rect.width - 0.5;
      var dy = (e.clientY - rect.top) / rect.height - 0.5;
      blobs.forEach(function (b, i) {
        var depth = (i + 1) * 5;
        b.style.translate = (dx * depth).toFixed(2) + "px " + (dy * depth).toFixed(2) + "px";
      });
    });
    stage.addEventListener("pointerleave", function () {
      blobs.forEach(function (b) { b.style.translate = "0 0"; });
    });
  }

  /* ---------------- 年份 ---------------- */
  document.querySelectorAll("[data-year]").forEach(function (el) {
    el.textContent = String(new Date().getFullYear());
  });
})();
