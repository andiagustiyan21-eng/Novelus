(() => {
  "use strict";

  // ==================== CONSTANTS ====================
  const STORAGE_KEY = "naskahku_web_state_v1";
  const API_KEY_STORAGE = "naskahku_web_gemini_key";
  const DAILY_RING_CIRCUMFERENCE = 2 * Math.PI * 41;
  const SPRINT_RING_CIRCUMFERENCE = 2 * Math.PI * 42;

  const THEME_MODES = [
    { id: "light", label: "Mode Terang", sub: "Kertas gading bersih" },
    { id: "sepia", label: "Mode Sepia", sub: "Perkamen hangat" },
    { id: "dark", label: "Mode Gelap", sub: "Tinta malam lembut" },
    { id: "system", label: "Ikuti Sistem", sub: "Sesuai perangkat" }
  ];

  const ACCENT_PRESETS = [
    { id: "TERRACOTTA", label: "Terracotta", sub: "Tinta hangat", light: "#7C3A2D", dark: "#E3B26B" },
    { id: "INDIGO", label: "Indigo Laut", sub: "Biru fokus", light: "#2B4C7E", dark: "#8AB4F8" },
    { id: "EMERALD", label: "Zamrud", sub: "Hijau botani", light: "#2E6F5B", dark: "#79C7AA" },
    { id: "PLUM", label: "Plum Senja", sub: "Ungu sastra", light: "#6B3E62", dark: "#D9A2CC" },
    { id: "AMBER", label: "Amber Madu", sub: "Emas antik", light: "#9A6324", dark: "#EBC074" },
    { id: "SLATE", label: "Batu Sabak", sub: "Minimalis", light: "#3E5463", dark: "#9FC1D6" }
  ];

  const WALLPAPERS = [
    { id: "NONE", label: "Polos", src: "", bright: false },
    { id: "PARCHMENT", label: "Perkamen", src: "./assets/wallpaper-parchment.jpg", bright: true },
    { id: "TWILIGHT", label: "Malam", src: "./assets/wallpaper-twilight.jpg", bright: false },
    { id: "BOTANICAL", label: "Botani", src: "./assets/wallpaper-botanical.jpg", bright: true },
    { id: "CUSTOM", label: "Foto Saya", src: "", bright: true }
  ];

  const FONTS = [
    { id: "DM_SANS", label: "DM Sans", css: '"DM Sans", system-ui, sans-serif' },
    { id: "PLUS_JAKARTA", label: "Jakarta Sans", css: '"Plus Jakarta Sans", system-ui, sans-serif' },
    { id: "OUTFIT", label: "Outfit", css: '"Outfit", system-ui, sans-serif' },
    { id: "LITERATA", label: "Literata", css: '"Literata", Georgia, serif' },
    { id: "LORA", label: "Lora", css: '"Lora", Georgia, serif' },
    { id: "MERRIWEATHER", label: "Merriweather", css: '"Merriweather", Georgia, serif' },
    { id: "PLAYFAIR", label: "Playfair", css: '"Playfair Display", Georgia, serif' },
    { id: "JETBRAINS_MONO", label: "Mono Ketik", css: '"JetBrains Mono", monospace' }
  ];

  const NOVEL_STATUSES = ["Semua", "Berjalan", "Ide", "Revisi", "Selesai"];
  const NOVEL_GENRES = ["Romansa", "Fantasi", "Misteri", "Drama", "Sci-Fi", "Horor", "Sejarah"];
  const CHAPTER_STATUSES = ["Ide", "Draf", "Revisi", "Final"];
  const COVER_COLORS = ["#7C3A2D", "#2B4C7E", "#366253", "#6B3E62", "#9A6324", "#37474F"];

  const NOTE_CATEGORIES = [
    { id: "KARAKTER", label: "Karakter", hint: "Peran & ciri tokoh" },
    { id: "DUNIA", label: "Dunia", hint: "Latar, tempat & aturan" },
    { id: "ALUR", label: "Alur", hint: "Konflik & garis waktu" },
    { id: "DIALOG", label: "Dialog", hint: "Kutipan & percakapan" },
    { id: "RISET", label: "Riset", hint: "Catatan referensi" }
  ];

  const AI_ACTIONS = [
    { id: "CONTINUE", title: "Lanjutkan Cerita", sub: "Sambung adegan alami", noteSave: false, prompt: "Lanjutkan adegan atau paragraf berikut secara alami dengan gaya sastra Indonesia yang hidup:" },
    { id: "POLISH", title: "Poles Bahasa", sub: "Rapikan diksi & ritme", noteSave: false, prompt: "Poles diksi, ritme kalimat, dan kekuatan deskripsi teks berikut agar lebih emosional dan mengalir (show, don't tell):" },
    { id: "TWIST", title: "Ide & Plot Twist", sub: "3 ide kejutan alur", noteSave: false, prompt: "Berikan 3 ide kelanjutan alur atau plot twist yang mengejutkan namun masuk akal berdasarkan konteks ini:" },
    { id: "CHARACTER", title: "Buat Karakter", sub: "Profil tokoh lengkap", noteSave: true, prompt: "Rancang 1 profil tokoh novel lengkap (Nama, Peran, Sifat, Rahasia, Motivasi, Ciri Khas) berdasarkan arahan berikut:" },
    { id: "WORLD", title: "Bangun Dunia", sub: "Latar & aturan dunia", noteSave: true, prompt: "Ciptakan detail latar tempat, suasana sensorik, dan aturan unik dunia cerita berdasarkan arahan berikut:" },
    { id: "DIALOGUE", title: "Tulis Dialog", sub: "Percakapan lebih hidup", noteSave: false, prompt: "Susun percakapan yang tajam, alami, dan sarat emosi antar tokoh sesuai arahan ini:" }
  ];

  const ALLOWED_TAGS = new Set(["B", "STRONG", "I", "EM", "U", "H1", "H2", "BLOCKQUOTE", "P", "BR", "DIV", "UL", "LI"]);

  // ==================== HELPERS ====================
  const $ = (sel) => document.querySelector(sel);
  const $$ = (sel) => Array.from(document.querySelectorAll(sel));

  function el(tag, attrs = {}, children = []) {
    const node = document.createElement(tag);
    Object.entries(attrs).forEach(([k, v]) => {
      if (v === null || v === undefined || v === false) return;
      if (k === "className") node.className = v;
      else if (k === "text") node.textContent = String(v);
      else if (k.startsWith("on") && typeof v === "function") node.addEventListener(k.slice(2).toLowerCase(), v);
      else if (k === "style" && typeof v === "object") Object.assign(node.style, v);
      else node.setAttribute(k, v === true ? "" : String(v));
    });
    const list = Array.isArray(children) ? children : [children];
    list.forEach((child) => {
      if (child === null || child === undefined || child === false) return;
      node.appendChild(typeof child === "string" ? document.createTextNode(child) : child);
    });
    return node;
  }

  function svgIcon(pathD, size = 18) {
    const s = document.createElementNS("http://www.w3.org/2000/svg", "svg");
    s.setAttribute("viewBox", "0 0 24 24");
    s.setAttribute("aria-hidden", "true");
    s.style.width = `${size}px`;
    s.style.height = `${size}px`;
    const p = document.createElementNS("http://www.w3.org/2000/svg", "path");
    p.setAttribute("d", pathD);
    s.appendChild(p);
    return s;
  }

  const ICONS = {
    more: "M12 8c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2Zm0 2c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2Zm0 6c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2Z",
    book: "M18 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2ZM6 4h5v8l-2.5-1.5L6 12V4Z",
    note: "M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2Zm0 16H5V5h14v14ZM7 7h10v2H7V7Zm0 4h10v2H7v-2Zm0 4h7v2H7v-2Z",
    pin: "M16 12V4h1V2H7v2h1v8l-2 2v2h5.2v6h1.6v-6H18v-2l-2-2Z",
    pinOutline: "M16 12V4h1V2H7v2h1v8l-2 2v2h5.2v6h1.6v-6H18v-2l-2-2Zm-7.2 2 1.2-1.2V4h4v8.8l1.2 1.2H8.8Z",
    archive: "M20.54 5.23l-1.39-1.68C18.88 3.21 18.47 3 18 3H6c-.47 0-.88.21-1.16.55L3.46 5.23C3.17 5.57 3 6.02 3 6.5V19c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V6.5c0-.48-.17-.93-.46-1.27ZM12 17.5 6.5 12H10v-2h4v2h3.5L12 17.5ZM5.12 5l.81-1h12l.94 1H5.12Z"
  };

  function todayKey() {
    const d = new Date();
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, "0");
    const day = String(d.getDate()).padStart(2, "0");
    return `${y}-${m}-${day}`;
  }

  function genId() {
    return Date.now() + Math.floor(Math.random() * 10000);
  }

  function countWordsFromText(text) {
    const clean = String(text || "").trim();
    if (!clean) return 0;
    return clean.split(/\s+/).filter(Boolean).length;
  }

  function stripHtml(html) {
    const doc = new DOMParser().parseFromString(String(html || ""), "text/html");
    return (doc.body.textContent || "").trim();
  }

  function sanitizeRichHtml(rawHtml) {
    const doc = new DOMParser().parseFromString(String(rawHtml || ""), "text/html");
    const cleanNode = (node) => {
      if (node.nodeType === Node.TEXT_NODE) return document.createTextNode(node.textContent || "");
      if (node.nodeType !== Node.ELEMENT_NODE) return document.createDocumentFragment();
      const tag = node.tagName.toUpperCase();
      if (tag === "SCRIPT" || tag === "STYLE" || tag === "IFRAME" || tag === "OBJECT") {
        return document.createDocumentFragment();
      }
      const frag = document.createDocumentFragment();
      if (!ALLOWED_TAGS.has(tag)) {
        Array.from(node.childNodes).forEach((c) => frag.appendChild(cleanNode(c)));
        return frag;
      }
      const safeTag = tag === "STRONG" ? "B" : tag === "EM" ? "I" : tag;
      const out = document.createElement(safeTag.toLowerCase());
      Array.from(node.childNodes).forEach((c) => out.appendChild(cleanNode(c)));
      return out;
    };
    const holder = document.createElement("div");
    Array.from(doc.body.childNodes).forEach((c) => holder.appendChild(cleanNode(c)));
    return holder.innerHTML;
  }

  function escapeRegExp(str) {
    return str.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
  }

  function estimateMinutes(words) {
    return Math.max(1, Math.ceil(words / 200));
  }

  // ==================== COLOR UTILS ====================
  function hexToHsl(hex) {
    const clean = hex.replace("#", "");
    if (!/^[0-9a-fA-F]{6}$/.test(clean)) return { h: 10, s: 0.47, l: 0.33 };
    const r = parseInt(clean.slice(0, 2), 16) / 255;
    const g = parseInt(clean.slice(2, 4), 16) / 255;
    const b = parseInt(clean.slice(4, 6), 16) / 255;
    const max = Math.max(r, g, b), min = Math.min(r, g, b);
    let h = 0, s = 0;
    const l = (max + min) / 2;
    if (max !== min) {
      const d = max - min;
      s = l > 0.5 ? d / (2 - max - min) : d / (max + min);
      switch (max) {
        case r: h = (g - b) / d + (g < b ? 6 : 0); break;
        case g: h = (b - r) / d + 2; break;
        default: h = (r - g) / d + 4; break;
      }
      h *= 60;
    }
    return { h, s, l };
  }

  function hslCss(h, s, l) {
    const hh = ((h % 360) + 360) % 360;
    const ss = Math.round(Math.max(0, Math.min(1, s)) * 100);
    const ll = Math.round(Math.max(0, Math.min(1, l)) * 100);
    return `hsl(${Math.round(hh)}, ${ss}%, ${ll}%)`;
  }

  function effectiveTheme() {
    const mode = state.settings.themeMode;
    if (mode === "system") {
      return window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
    }
    return mode;
  }

  function applyThemeAndTypography() {
    const theme = effectiveTheme();
    const root = document.documentElement;
    root.setAttribute("data-theme", theme);

    const uiFont = FONTS.find((f) => f.id === state.settings.uiFont) || FONTS[0];
    const edFont = FONTS.find((f) => f.id === state.settings.editorFont) || FONTS[3];
    root.style.setProperty("--font-ui", uiFont.css);
    root.style.setProperty("--font-editor", edFont.css);
    root.style.setProperty("--editor-size", `${state.settings.fontSizePx}px`);
    root.style.setProperty("--editor-leading", String(state.settings.lineHeight));
    root.style.setProperty("--scrim-alpha", String(state.settings.scrimAlpha));

    // Accent adaptive palette
    const preset = ACCENT_PRESETS.find((p) => p.id === state.settings.accentPreset) || ACCENT_PRESETS[0];
    const isDefault = !state.settings.customAccentHex && preset.id === "TERRACOTTA";
    if (isDefault) {
      ["--primary", "--on-primary", "--primary-container", "--on-primary-container"].forEach((p) => root.style.removeProperty(p));
    } else {
      const seedHex = state.settings.customAccentHex || (theme === "dark" ? preset.dark : preset.light);
      const { h, s } = hexToHsl(seedHex);
      const sat = Math.max(0.24, Math.min(0.76, s));
      if (theme === "dark") {
        root.style.setProperty("--primary", hslCss(h, sat * 0.92, 0.72));
        root.style.setProperty("--on-primary", "#1a1410");
        root.style.setProperty("--primary-container", hslCss(h, sat * 0.65, 0.24));
        root.style.setProperty("--on-primary-container", hslCss(h, sat * 0.55, 0.9));
      } else {
        const contL = theme === "sepia" ? 0.85 : 0.91;
        root.style.setProperty("--primary", hslCss(h, sat, 0.36));
        root.style.setProperty("--on-primary", "#fffbf2");
        root.style.setProperty("--primary-container", hslCss(h, sat * 0.68, contL));
        root.style.setProperty("--on-primary-container", hslCss(h, sat * 0.78, 0.16));
      }
    }

    // Wallpaper
    const wpLayer = $("#wallpaper-layer");
    const wp = WALLPAPERS.find((w) => w.id === state.settings.wallpaper) || WALLPAPERS[1];
    const src = wp.id === "CUSTOM" ? state.settings.customWallpaperDataUrl : wp.src;
    if (wp.id !== "NONE" && src) {
      wpLayer.style.backgroundImage = `url("${src.replace(/"/g, "")}")`;
      wpLayer.classList.toggle("is-bright-wallpaper", wp.bright);
    } else {
      wpLayer.style.backgroundImage = "none";
      wpLayer.classList.remove("is-bright-wallpaper");
    }
  }

  // ==================== DEFAULT STATE & STORAGE ====================
  function createDefaultState() {
    const novelId = 1;
    return {
      settings: {
        themeMode: "sepia",
        accentPreset: "TERRACOTTA",
        customAccentHex: "",
        wallpaper: "PARCHMENT",
        customWallpaperDataUrl: "",
        scrimAlpha: 0.72,
        uiFont: "DM_SANS",
        editorFont: "LITERATA",
        fontSizePx: 17,
        lineHeight: 1.6,
        dailyWordGoal: 1000,
        showWordCount: true
      },
      novels: [
        {
          id: novelId,
          title: "Catatan dari Mercusuar",
          author: "Penulis",
          genre: "Misteri",
          synopsis: "Sebuah surat tak bertanggal tiba di pulau kecil bertepatan dengan padamnya lampu mercusuar untuk pertama kalinya.",
          targetWords: 40000,
          status: "Berjalan",
          coverColor: "#7C3A2D",
          createdAt: Date.now()
        }
      ],
      chapters: [
        {
          id: 101,
          novelId,
          number: 1,
          title: "Surat di Ambang Senja",
          summary: "Pertemuan pertama dengan amplop bersegel lilin merah.",
          status: "Draf",
          html: "<p>Angin senja membawa aroma garam laut ke beranda mercusuar. Di atas meja kayu yang mulai lapuk, sebuah amplop krem tergeletak begitu saja tanpa nama pengirim.</p>",
          wordCount: 25,
          alignment: "left"
        }
      ],
      notes: [
        {
          id: 201,
          novelId,
          category: "KARAKTER",
          title: "Raka",
          subtitle: "Penjaga mercusuar",
          html: "<p>Pendiam, teliti mencatat perubahan cuaca, menyimpan kenangan masa kecil di balik menara tua.</p>",
          tags: "utama, penjaga",
          pinned: true
        }
      ],
      dailyLogs: {},
      chatHistory: []
    };
  }

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return createDefaultState();
      const parsed = JSON.parse(raw);
      if (!parsed || typeof parsed !== "object" || !Array.isArray(parsed.novels)) {
        return createDefaultState();
      }
      const def = createDefaultState();
      return {
        settings: { ...def.settings, ...(parsed.settings || {}) },
        novels: parsed.novels,
        chapters: Array.isArray(parsed.chapters) ? parsed.chapters : [],
        notes: Array.isArray(parsed.notes) ? parsed.notes : [],
        dailyLogs: parsed.dailyLogs && typeof parsed.dailyLogs === "object" ? parsed.dailyLogs : {},
        chatHistory: Array.isArray(parsed.chatHistory) ? parsed.chatHistory : []
      };
    } catch {
      return createDefaultState();
    }
  }

  let state = loadState();
  function saveState() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch {
      showToast("Penyimpanan browser penuh. Hapus wallpaper besar atau ekspor cadangan JSON.");
    }
  }

  function recordWordDelta(delta) {
    if (delta <= 0) return;
    const key = todayKey();
    state.dailyLogs[key] = (state.dailyLogs[key] || 0) + delta;
  }

  // ==================== RUNTIME UI STATE ====================
  let currentView = "library";
  let prevView = "library";
  let activeNovelId = null;
  let activeWsTab = "chapters";
  let isWsDrawerOpen = false;
  let activeAiMode = "tools";
  let libStatusFilter = "Semua";
  let libSearch = "";
  let noteCatFilter = null;
  let archiveTab = "novels";

  // Editor state
  let editingTarget = null; // { type: 'chapter'|'note', id }
  let isReadMode = false;
  let isFocusMode = false;
  let editorDirty = false;
  let autoSaveTimer = null;
  const ALIGN_CYCLE = ["left", "center", "justify"];
  let currentAlign = "left";

  // Sprint state
  let sprintMinutes = 25;
  let sprintSecondsLeft = 25 * 60;
  let sprintRunning = false;
  let sprintInterval = null;

  // AI state
  let aiResult = null; // { loading, error, title, text, noteSave }

  // ==================== TOAST & POPOVER & MODAL ====================
  let toastTimer = null;
  function showToast(message) {
    const t = $("#toast");
    t.textContent = message;
    t.classList.remove("is-hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => t.classList.add("is-hidden"), 2800);
  }

  function hideOverflowMenu() {
    const menu = $("#overflow-menu");
    menu.classList.add("is-hidden");
    menu.innerHTML = "";
  }

  function openOverflowMenu(anchorBtn, actions) {
    const menu = $("#overflow-menu");
    menu.innerHTML = "";
    actions.forEach((act) => {
      if (act.dividerBefore) {
        menu.appendChild(el("div", { className: "menu-divider" }));
      }
      const btn = el("button", {
        type: "button",
        className: `menu-item${act.danger ? " is-danger" : ""}`,
        disabled: act.disabled === true,
        text: act.label,
        onClick: () => {
          hideOverflowMenu();
          act.onClick();
        }
      });
      menu.appendChild(btn);
    });
    menu.classList.remove("is-hidden");
    const rect = anchorBtn.getBoundingClientRect();
    const mw = menu.offsetWidth || 190;
    const mh = menu.offsetHeight || 160;
    let left = rect.right - mw;
    if (left < 10) left = 10;
    let top = rect.bottom + 4;
    if (top + mh > window.innerHeight - 10) top = Math.max(10, rect.top - mh - 4);
    menu.style.left = `${left}px`;
    menu.style.top = `${top}px`;
  }

  document.addEventListener("click", (e) => {
    const menu = $("#overflow-menu");
    if (!menu.classList.contains("is-hidden") && !menu.contains(e.target) && !e.target.closest(".overflow-trigger")) {
      hideOverflowMenu();
    }
  });

  function openModal({ title, body, footer }) {
    $("#modal-title").textContent = title;
    const mb = $("#modal-body");
    const mf = $("#modal-footer");
    mb.innerHTML = "";
    mf.innerHTML = "";
    if (body) mb.appendChild(body);
    if (footer) footer.forEach((node) => mf.appendChild(node));
    $("#modal-backdrop").classList.remove("is-hidden");
  }

  function closeModal() {
    $("#modal-backdrop").classList.add("is-hidden");
  }

  $("#btn-modal-close").addEventListener("click", closeModal);
  $("#modal-backdrop").addEventListener("click", (e) => {
    if (e.target.id === "modal-backdrop") closeModal();
  });

  function confirmDelete(title, message, onConfirm) {
    openModal({
      title,
      body: el("p", { className: "muted", text: message }),
      footer: [
        el("button", { type: "button", className: "btn-outline btn-sm", text: "Batal", onClick: closeModal }),
        el("button", {
          type: "button",
          className: "btn-danger btn-sm",
          text: "Hapus",
          onClick: () => {
            closeModal();
            onConfirm();
          }
        })
      ]
    });
  }

  // ==================== NAVIGATION ====================
  function setWsDrawerOpen(open) {
    isWsDrawerOpen = Boolean(open);
    const drawer = $("#ws-drawer");
    const backdrop = $("#ws-drawer-backdrop");
    const trigger = $("#btn-ws-drawer");
    if (drawer) {
      drawer.classList.toggle("is-open", isWsDrawerOpen);
      drawer.setAttribute("aria-hidden", isWsDrawerOpen ? "false" : "true");
    }
    if (backdrop) {
      backdrop.classList.toggle("is-open", isWsDrawerOpen);
      backdrop.setAttribute("aria-hidden", isWsDrawerOpen ? "false" : "true");
    }
    if (trigger) {
      trigger.setAttribute("aria-expanded", isWsDrawerOpen ? "true" : "false");
    }
  }

  function showView(viewName) {
    hideOverflowMenu();
    setWsDrawerOpen(false);
    if (currentView !== viewName) prevView = currentView;
    currentView = viewName;
    $$(".view").forEach((v) => v.classList.toggle("is-active", v.id === `view-${viewName}`));
    if (viewName === "library") renderLibrary();
    else if (viewName === "workspace") renderWorkspace();
    else if (viewName === "settings") renderSettings();
    window.scrollTo({ top: 0 });
  }

  function cycleThemeMode() {
    const order = ["light", "sepia", "dark", "system"];
    const next = order[(order.indexOf(state.settings.themeMode) + 1) % order.length];
    state.settings.themeMode = next;
    saveState();
    applyThemeAndTypography();
    const meta = THEME_MODES.find((m) => m.id === next);
    showToast(`Mode aktif: ${meta ? meta.label : next}`);
    if (currentView === "settings") renderSettings();
  }

  // ==================== LIBRARY VIEW ====================
  function getNovelStats(novelId) {
    const chs = state.chapters.filter((c) => c.novelId === novelId);
    const nts = state.notes.filter((n) => n.novelId === novelId);
    const totalWords = chs.reduce((sum, c) => sum + (c.wordCount || 0), 0);
    return { chapterCount: chs.length, noteCount: nts.length, totalWords };
  }

  function renderLibrary() {
    const todayWords = state.dailyLogs[todayKey()] || 0;
    const goal = Math.max(100, state.settings.dailyWordGoal || 1000);
    const remaining = Math.max(0, goal - todayWords);
    const pct = Math.round((todayWords / goal) * 100);
    const clamped = Math.min(1, todayWords / goal);
    const totalAllWords = state.chapters.reduce((s, c) => s + (c.wordCount || 0), 0);

    $("#hero-goal-words").textContent = `${todayWords} / ${goal} kata`;
    $("#hero-goal-sub").textContent = remaining === 0
      ? "Target hari ini tercapai."
      : `Sisa ${remaining} kata lagi • Ketuk untuk ubah`;
    $("#hero-library-pill").textContent = `${state.novels.length} Naskah • ${totalAllWords} Kata`;

    const arc = $("#daily-ring-arc");
    arc.style.strokeDasharray = `${DAILY_RING_CIRCUMFERENCE}`;
    arc.style.strokeDashoffset = `${DAILY_RING_CIRCUMFERENCE * (1 - clamped)}`;
    $("#daily-ring-pct").textContent = `${Math.min(pct, 999)}%`;
    $("#daily-ring-caption").textContent = remaining === 0 ? "selesai" : "target";

    // Filter chips
    const filtersEl = $("#lib-status-filters");
    filtersEl.innerHTML = "";
    NOVEL_STATUSES.forEach((st) => {
      filtersEl.appendChild(el("button", {
        type: "button",
        className: `chip${libStatusFilter === st ? " is-active" : ""}`,
        text: st,
        onClick: () => {
          libStatusFilter = st;
          renderLibrary();
        }
      }));
    });

    // Filtered list
    const q = libSearch.trim().toLowerCase();
    const list = state.novels.filter((n) => {
      const okSt = libStatusFilter === "Semua" || n.status === libStatusFilter;
      const okQ = !q || n.title.toLowerCase().includes(q) || n.genre.toLowerCase().includes(q) || n.author.toLowerCase().includes(q);
      return okSt && okQ;
    });

    const container = $("#novel-list");
    container.innerHTML = "";
    if (!list.length) {
      container.appendChild(el("div", { className: "empty-state" }, [
        el("div", { className: "empty-icon" }, svgIcon(ICONS.book, 24)),
        el("p", { className: "empty-title", text: "Belum ada naskah yang cocok" }),
        el("p", { className: "empty-sub", text: 'Ketuk "Novel Baru" untuk mulai menulis karya pertamamu.' })
      ]));
      return;
    }

    list.forEach((novel) => {
      const st = getNovelStats(novel.id);
      const prog = Math.min(100, Math.round((st.totalWords / Math.max(1, novel.targetWords)) * 100));

      const moreBtn = el("button", {
        type: "button",
        className: "icon-btn overflow-trigger",
        "aria-label": `Menu aksi ${novel.title}`,
        onClick: (e) => {
          e.stopPropagation();
          openOverflowMenu(moreBtn, [
            { label: "Lihat Detail", onClick: () => openNovelPreview(novel, st) },
            { label: "Ubah Info", onClick: () => openNovelForm(novel) },
            { label: "Hapus Novel", danger: true, dividerBefore: true, onClick: () => deleteNovel(novel) }
          ]);
        }
      }, svgIcon(ICONS.more, 20));

      const card = el("article", {
        className: "novel-card",
        onClick: () => openNovelWorkspace(novel.id)
      }, [
        el("div", { className: "novel-spine", style: { backgroundColor: novel.coverColor || "#7C3A2D" } }),
        el("div", { className: "novel-body" }, [
          el("div", { className: "novel-head" }, [
            el("div", { style: { minWidth: "0", flex: "1" } }, [
              el("h3", { className: "novel-title", text: novel.title }),
              el("p", { className: "novel-meta", text: `${novel.genre} • ${novel.author}` })
            ]),
            el("span", { className: "badge", text: novel.status })
          ]),
          novel.synopsis ? el("p", { className: "novel-synopsis", text: novel.synopsis }) : null,
          el("div", { className: "stack-xs" }, [
            el("div", { className: "stats-row tnum" }, [
              el("span", { className: "muted", text: `${st.chapterCount} Bab • ${st.noteCount} Catatan` }),
              el("span", { className: "accent-label", text: `${st.totalWords} / ${novel.targetWords} kata` })
            ]),
            el("div", { className: "linear-progress" }, el("div", { className: "linear-fill", style: { width: `${prog}%` } }))
          ]),
          el("div", { className: "novel-foot" }, [
            el("button", {
              type: "button",
              className: "btn-outline btn-sm",
              text: "Buka Naskah",
              onClick: (e) => {
                e.stopPropagation();
                openNovelWorkspace(novel.id);
              }
            }),
            moreBtn
          ])
        ])
      ]);
      container.appendChild(card);
    });
  }

  function openDailyGoalModal() {
    let val = String(state.settings.dailyWordGoal || 1000);
    const input = el("input", { type: "number", min: "100", max: "20000", value: val });
    const wrap = el("div", { className: "stack-sm" }, [
      el("p", { className: "muted small", text: `Hari ini tertulis ${state.dailyLogs[todayKey()] || 0} kata baru. Target otomatis direset setiap hari.` }),
      el("div", { className: "chip-wrap" }, [300, 500, 1000, 1500, 2000, 3000].map((p) =>
        el("button", {
          type: "button",
          className: "chip",
          text: `${p} kata`,
          onClick: () => { input.value = String(p); }
        })
      )),
      el("label", { className: "field" }, [
        el("span", { className: "field-label", text: "Target Kustom (100 - 20.000)" }),
        input
      ])
    ]);
    openModal({
      title: "Atur Target Harian",
      body: wrap,
      footer: [
        el("button", { type: "button", className: "btn-outline btn-sm", text: "Batal", onClick: closeModal }),
        el("button", {
          type: "button",
          className: "btn-primary btn-sm",
          text: "Simpan",
          onClick: () => {
            const parsed = parseInt(input.value, 10);
            if (!Number.isFinite(parsed) || parsed < 100 || parsed > 20000) {
              showToast("Masukkan angka antara 100 hingga 20.000 kata.");
              return;
            }
            state.settings.dailyWordGoal = parsed;
            saveState();
            closeModal();
            renderLibrary();
            showToast(`Target harian diubah ke ${parsed} kata.`);
          }
        })
      ]
    });
  }

  function openNovelPreview(novel, st) {
    const body = el("div", { className: "stack-sm" }, [
      el("p", { className: "accent-label", text: `${novel.genre} • ${novel.status} • ${st.totalWords}/${novel.targetWords} kata` }),
      el("p", { className: "muted small", text: `Penulis: ${novel.author} | ${st.chapterCount} Bab • ${st.noteCount} Catatan` }),
      el("p", { style: { margin: "0", whiteSpace: "pre-wrap" }, text: novel.synopsis || "Belum ada sinopsis." })
    ]);
    openModal({
      title: novel.title,
      body,
      footer: [
        el("button", { type: "button", className: "btn-outline btn-sm", text: "Tutup", onClick: closeModal }),
        el("button", {
          type: "button",
          className: "btn-primary btn-sm",
          text: "Ubah Info",
          onClick: () => {
            closeModal();
            openNovelForm(novel);
          }
        })
      ]
    });
  }

  function openNovelForm(existing = null) {
    const titleIn = el("input", { type: "text", value: existing?.title || "", placeholder: "Judul novel..." });
    const authorIn = el("input", { type: "text", value: existing?.author || "Penulis" });
    const genreSel = el("select", {}, NOVEL_GENRES.map((g) => el("option", { value: g, selected: (existing?.genre || "Misteri") === g, text: g })));
    const synIn = el("textarea", { rows: "3", placeholder: "Sinopsis singkat..." });
    synIn.value = existing?.synopsis || "";
    const targetIn = el("input", { type: "number", min: "1000", value: String(existing?.targetWords || 40000) });
    const statusSel = el("select", {}, ["Ide", "Berjalan", "Revisi", "Selesai"].map((s) => el("option", { value: s, selected: (existing?.status || "Berjalan") === s, text: s })));
    let chosenColor = existing?.coverColor || COVER_COLORS[0];

    const swatches = el("div", { className: "chip-wrap" });
    const paintSwatches = () => {
      swatches.innerHTML = "";
      COVER_COLORS.forEach((hex) => {
        swatches.appendChild(el("button", {
          type: "button",
          className: "swatch-dot",
          "aria-label": `Pilih warna ${hex}`,
          style: {
            backgroundColor: hex,
            width: "32px",
            height: "32px",
            cursor: "pointer",
            outline: chosenColor === hex ? "3px solid var(--fg)" : "none",
            outlineOffset: "2px"
          },
          onClick: () => {
            chosenColor = hex;
            paintSwatches();
          }
        }));
      });
    };
    paintSwatches();

    const body = el("div", { className: "stack-sm" }, [
      el("label", { className: "field" }, [el("span", { className: "field-label", text: "Judul Novel" }), titleIn]),
      el("label", { className: "field" }, [el("span", { className: "field-label", text: "Penulis / Nama Pena" }), authorIn]),
      el("div", { className: "option-grid-2" }, [
        el("label", { className: "field" }, [el("span", { className: "field-label", text: "Genre" }), genreSel]),
        el("label", { className: "field" }, [el("span", { className: "field-label", text: "Status" }), statusSel])
      ]),
      el("label", { className: "field" }, [el("span", { className: "field-label", text: "Sinopsis" }), synIn]),
      el("label", { className: "field" }, [el("span", { className: "field-label", text: "Target Total Kata" }), targetIn]),
      el("div", { className: "stack-xs" }, [el("span", { className: "field-label", text: "Warna Sampul" }), swatches])
    ]);

    openModal({
      title: existing ? "Ubah Info Novel" : "Buat Novel Baru",
      body,
      footer: [
        el("button", { type: "button", className: "btn-outline btn-sm", text: "Batal", onClick: closeModal }),
        el("button", {
          type: "button",
          className: "btn-primary btn-sm",
          text: existing ? "Simpan" : "Buat Novel",
          onClick: () => {
            const title = titleIn.value.trim() || "Novel Tanpa Judul";
            const target = Math.max(500, parseInt(targetIn.value, 10) || 40000);
            if (existing) {
              Object.assign(existing, {
                title,
                author: authorIn.value.trim() || "Penulis",
                genre: genreSel.value,
                synopsis: synIn.value.trim(),
                targetWords: target,
                status: statusSel.value,
                coverColor: chosenColor
              });
              showToast("Info novel diperbarui.");
            } else {
              const id = genId();
              state.novels.unshift({
                id,
                title,
                author: authorIn.value.trim() || "Penulis",
                genre: genreSel.value,
                synopsis: synIn.value.trim(),
                targetWords: target,
                status: statusSel.value,
                coverColor: chosenColor,
                createdAt: Date.now()
              });
              state.chapters.push({
                id: genId() + 1,
                novelId: id,
                number: 1,
                title: "Pembuka",
                summary: "",
                status: "Draf",
                html: "",
                wordCount: 0,
                alignment: "left"
              });
              showToast(`Novel "${title}" ditambahkan.`);
            }
            saveState();
            closeModal();
            if (currentView === "library") renderLibrary();
            else if (currentView === "settings") renderSettings();
          }
        })
      ]
    });
  }

  function deleteNovel(novel) {
    confirmDelete(
      "Hapus Novel?",
      `Novel "${novel.title}" beserta seluruh bab dan catatannya akan dihapus permanen dari browser ini.`,
      () => {
        state.novels = state.novels.filter((n) => n.id !== novel.id);
        state.chapters = state.chapters.filter((c) => c.novelId !== novel.id);
        state.notes = state.notes.filter((nt) => nt.novelId !== novel.id);
        if (activeNovelId === novel.id) activeNovelId = null;
        saveState();
        showToast("Novel dihapus.");
        if (currentView === "library") renderLibrary();
        else if (currentView === "settings") renderSettings();
      }
    );
  }

  // ==================== WORKSPACE VIEW ====================
  function openNovelWorkspace(novelId) {
    activeNovelId = novelId;
    activeWsTab = "chapters";
    noteCatFilter = null;
    showView("workspace");
  }

  function getActiveNovel() {
    return state.novels.find((n) => n.id === activeNovelId) || null;
  }

  function getNovelChapters(novelId) {
    return state.chapters.filter((c) => c.novelId === novelId).sort((a, b) => a.number - b.number);
  }

  function renumberChapters(novelId) {
    const chs = getNovelChapters(novelId);
    chs.forEach((c, idx) => { c.number = idx + 1; });
  }

  function renderWorkspace() {
    const novel = getActiveNovel();
    if (!novel) {
      showView("library");
      return;
    }
    const chs = getNovelChapters(novel.id);
    const totalWords = chs.reduce((s, c) => s + (c.wordCount || 0), 0);
    $("#ws-novel-title").textContent = novel.title;
    $("#ws-drawer-novel-title").textContent = novel.title;
    $("#ws-novel-stats").textContent = `${chs.length} Bab • ${totalWords} kata`;

    $$(".ws-drawer-item[data-ws-tab]").forEach((btn) => {
      btn.classList.toggle("is-active", btn.dataset.wsTab === activeWsTab);
    });
    $$("#view-workspace .tab-panel").forEach((panel) => {
      panel.classList.toggle("is-active", panel.id === `ws-tab-${activeWsTab}`);
    });

    if (activeWsTab === "chapters") renderChaptersTab(chs);
    else if (activeWsTab === "notes") renderNotesTab(novel.id);
    else if (activeWsTab === "ai") renderAiTab(novel);
    else if (activeWsTab === "stats") renderStatsTab(novel, chs);
  }

  function renderChaptersTab(chs) {
    const container = $("#chapter-list");
    container.innerHTML = "";
    if (!chs.length) {
      container.appendChild(el("div", { className: "empty-state" }, [
        el("div", { className: "empty-icon" }, svgIcon(ICONS.book, 24)),
        el("p", { className: "empty-title", text: "Belum ada bab" }),
        el("p", { className: "empty-sub", text: 'Ketuk "Bab Baru" untuk mulai menulis bab pertama novelmu.' })
      ]));
      return;
    }
    chs.forEach((ch, idx) => {
      const moreBtn = el("button", {
        type: "button",
        className: "icon-btn overflow-trigger",
        "aria-label": `Menu aksi bab ${ch.number}`,
        onClick: (e) => {
          e.stopPropagation();
          openOverflowMenu(moreBtn, [
            { label: "Pratinjau Bab", onClick: () => openDocPreview(`Bab ${ch.number}: ${ch.title}`, `${ch.status} • ${ch.wordCount} kata`, stripHtml(ch.html), () => openEditor("chapter", ch.id)) },
            { label: "Ubah Info Bab", onClick: () => openChapterForm(ch) },
            { label: "Naikkan Urutan", dividerBefore: true, disabled: idx === 0, onClick: () => moveChapter(ch.id, -1) },
            { label: "Turunkan Urutan", disabled: idx === chs.length - 1, onClick: () => moveChapter(ch.id, 1) },
            { label: "Hapus Bab", danger: true, dividerBefore: true, onClick: () => deleteChapter(ch) }
          ]);
        }
      }, svgIcon(ICONS.more, 20));

      const snippet = ch.summary || stripHtml(ch.html);
      container.appendChild(el("article", {
        className: "item-card",
        onClick: () => openEditor("chapter", ch.id)
      }, [
        el("div", { className: "item-head" }, [
          el("div", { className: "item-title-group" }, [
            el("span", { className: "badge badge-primary tnum", text: `Bab ${ch.number}` }),
            el("h4", { className: "item-title", text: ch.title })
          ]),
          el("span", { className: "badge", text: ch.status })
        ]),
        snippet ? el("p", { className: "item-snippet", text: snippet }) : null,
        el("div", { className: "item-head" }, [
          el("span", { className: "accent-label tnum", text: `${ch.wordCount} kata • ~${estimateMinutes(ch.wordCount)} mnt baca` }),
          moreBtn
        ])
      ]));
    });
  }

  function moveChapter(chapterId, delta) {
    const chs = getNovelChapters(activeNovelId);
    const idx = chs.findIndex((c) => c.id === chapterId);
    const targetIdx = idx + delta;
    if (idx < 0 || targetIdx < 0 || targetIdx >= chs.length) return;
    const tempNum = chs[idx].number;
    chs[idx].number = chs[targetIdx].number;
    chs[targetIdx].number = tempNum;
    renumberChapters(activeNovelId);
    saveState();
    renderWorkspace();
  }

  function openChapterForm(existing = null) {
    const titleIn = el("input", { type: "text", value: existing?.title || "", placeholder: "Judul bab..." });
    const sumIn = el("textarea", { rows: "3", placeholder: "Ringkasan adegan (opsional)..." });
    sumIn.value = existing?.summary || "";
    const statusSel = el("select", {}, CHAPTER_STATUSES.map((s) => el("option", { value: s, selected: (existing?.status || "Draf") === s, text: s })));
    openModal({
      title: existing ? "Ubah Info Bab" : "Bab Baru",
      body: el("div", { className: "stack-sm" }, [
        el("label", { className: "field" }, [el("span", { className: "field-label", text: "Judul Bab" }), titleIn]),
        el("label", { className: "field" }, [el("span", { className: "field-label", text: "Ringkasan Adegan" }), sumIn]),
        el("label", { className: "field" }, [el("span", { className: "field-label", text: "Status" }), statusSel])
      ]),
      footer: [
        el("button", { type: "button", className: "btn-outline btn-sm", text: "Batal", onClick: closeModal }),
        el("button", {
          type: "button",
          className: "btn-primary btn-sm",
          text: "Simpan",
          onClick: () => {
            const title = titleIn.value.trim() || "Bab Tanpa Judul";
            if (existing) {
              existing.title = title;
              existing.summary = sumIn.value.trim();
              existing.status = statusSel.value;
            } else {
              const chs = getNovelChapters(activeNovelId);
              state.chapters.push({
                id: genId(),
                novelId: activeNovelId,
                number: chs.length + 1,
                title,
                summary: sumIn.value.trim(),
                status: statusSel.value,
                html: "",
                wordCount: 0,
                alignment: "left"
              });
            }
            saveState();
            closeModal();
            if (currentView === "workspace") renderWorkspace();
            else if (currentView === "settings") renderSettings();
            showToast(existing ? "Info bab diperbarui." : "Bab baru dibuat.");
          }
        })
      ]
    });
  }

  function deleteChapter(ch) {
    confirmDelete(
      `Hapus Bab ${ch.number}?`,
      `Bab "${ch.title}" (${ch.wordCount} kata) akan dihapus permanen dari browser ini.`,
      () => {
        state.chapters = state.chapters.filter((c) => c.id !== ch.id);
        renumberChapters(ch.novelId);
        saveState();
        showToast("Bab dihapus.");
        if (currentView === "workspace") renderWorkspace();
        else if (currentView === "settings") renderSettings();
      }
    );
  }

  function renderNotesTab(novelId) {
    const allNotes = state.notes
      .filter((n) => n.novelId === novelId)
      .sort((a, b) => (b.pinned ? 1 : 0) - (a.pinned ? 1 : 0) || b.id - a.id);

    const chips = $("#note-cat-filters");
    chips.innerHTML = "";
    chips.appendChild(el("button", {
      type: "button",
      className: `chip${noteCatFilter === null ? " is-active" : ""}`,
      text: `Semua (${allNotes.length})`,
      onClick: () => { noteCatFilter = null; renderNotesTab(novelId); }
    }));
    NOTE_CATEGORIES.forEach((cat) => {
      const cnt = allNotes.filter((n) => n.category === cat.id).length;
      chips.appendChild(el("button", {
        type: "button",
        className: `chip${noteCatFilter === cat.id ? " is-active" : ""}`,
        text: `${cat.label} (${cnt})`,
        onClick: () => { noteCatFilter = cat.id; renderNotesTab(novelId); }
      }));
    });

    const filtered = noteCatFilter ? allNotes.filter((n) => n.category === noteCatFilter) : allNotes;
    const container = $("#note-list");
    container.innerHTML = "";
    if (!filtered.length) {
      container.appendChild(el("div", { className: "empty-state" }, [
        el("div", { className: "empty-icon" }, svgIcon(ICONS.note, 24)),
        el("p", { className: "empty-title", text: "Belum ada catatan di kategori ini" }),
        el("p", { className: "empty-sub", text: "Simpan profil karakter, peta dunia, garis alur, atau ide riset agar novelmu terstruktur." })
      ]));
      return;
    }
    filtered.forEach((nt) => {
      const cat = NOTE_CATEGORIES.find((c) => c.id === nt.category) || NOTE_CATEGORIES[0];
      const pinBtn = el("button", {
        type: "button",
        className: "icon-btn",
        "aria-label": nt.pinned ? "Lepas sematan" : "Sematkan catatan",
        style: { color: nt.pinned ? "var(--primary)" : "var(--fg-muted)" },
        onClick: (e) => {
          e.stopPropagation();
          nt.pinned = !nt.pinned;
          saveState();
          renderNotesTab(novelId);
        }
      }, svgIcon(nt.pinned ? ICONS.pin : ICONS.pinOutline, 18));

      const moreBtn = el("button", {
        type: "button",
        className: "icon-btn overflow-trigger",
        "aria-label": `Menu aksi catatan ${nt.title}`,
        onClick: (e) => {
          e.stopPropagation();
          openOverflowMenu(moreBtn, [
            { label: "Lihat Catatan", onClick: () => openDocPreview(nt.title, `${cat.label}${nt.subtitle ? " • " + nt.subtitle : ""}`, stripHtml(nt.html), () => openEditor("note", nt.id)) },
            { label: "Sunting Catatan", onClick: () => openEditor("note", nt.id) },
            { label: "Hapus Catatan", danger: true, dividerBefore: true, onClick: () => deleteNote(nt) }
          ]);
        }
      }, svgIcon(ICONS.more, 20));

      container.appendChild(el("article", {
        className: "item-card",
        onClick: () => openEditor("note", nt.id)
      }, [
        el("div", { className: "item-head" }, [
          el("span", { className: "badge", text: cat.label }),
          el("div", { className: "item-actions" }, [pinBtn, moreBtn])
        ]),
        el("h4", { className: "item-title", text: nt.title }),
        nt.subtitle ? el("span", { className: "accent-label", text: nt.subtitle }) : null,
        stripHtml(nt.html) ? el("p", { className: "item-snippet", text: stripHtml(nt.html) }) : null
      ]));
    });
  }

  function openNoteForm(existing = null, defaultCat = null) {
    const catSel = el("select", {}, NOTE_CATEGORIES.map((c) => el("option", { value: c.id, selected: (existing?.category || defaultCat || "KARAKTER") === c.id, text: c.label })));
    const titleIn = el("input", { type: "text", value: existing?.title || "", placeholder: "Judul / nama..." });
    const subIn = el("input", { type: "text", value: existing?.subtitle || "", placeholder: "Peran / subjudul..." });
    const bodyIn = el("textarea", { rows: "4", placeholder: "Isi catatan..." });
    bodyIn.value = existing ? stripHtml(existing.html) : "";
    const tagsIn = el("input", { type: "text", value: existing?.tags || "", placeholder: "Tag, pisahkan koma" });

    openModal({
      title: existing ? "Ubah Catatan" : "Catatan Cerita Baru",
      body: el("div", { className: "stack-sm" }, [
        el("label", { className: "field" }, [el("span", { className: "field-label", text: "Kategori" }), catSel]),
        el("label", { className: "field" }, [el("span", { className: "field-label", text: "Judul / Nama" }), titleIn]),
        el("label", { className: "field" }, [el("span", { className: "field-label", text: "Peran / Subjudul" }), subIn]),
        el("label", { className: "field" }, [el("span", { className: "field-label", text: "Isi Catatan" }), bodyIn]),
        el("label", { className: "field" }, [el("span", { className: "field-label", text: "Tag" }), tagsIn])
      ]),
      footer: [
        el("button", { type: "button", className: "btn-outline btn-sm", text: "Batal", onClick: closeModal }),
        el("button", {
          type: "button",
          className: "btn-primary btn-sm",
          text: "Simpan",
          onClick: () => {
            const title = titleIn.value.trim() || "Catatan Tanpa Judul";
            const html = sanitizeRichHtml(bodyIn.value.trim().split(/\n+/).map((p) => `<p>${escapeHtmlText(p)}</p>`).join(""));
            if (existing) {
              Object.assign(existing, { category: catSel.value, title, subtitle: subIn.value.trim(), html, tags: tagsIn.value.trim() });
            } else {
              state.notes.push({ id: genId(), novelId: activeNovelId, category: catSel.value, title, subtitle: subIn.value.trim(), html, tags: tagsIn.value.trim(), pinned: false });
            }
            saveState();
            closeModal();
            if (currentView === "workspace") renderWorkspace();
            else if (currentView === "settings") renderSettings();
            showToast(existing ? "Catatan diperbarui." : "Catatan ditambahkan.");
          }
        })
      ]
    });
  }

  function escapeHtmlText(str) {
    return String(str).replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
  }

  function deleteNote(nt) {
    confirmDelete("Hapus Catatan?", `Catatan "${nt.title}" akan dihapus permanen.`, () => {
      state.notes = state.notes.filter((x) => x.id !== nt.id);
      saveState();
      showToast("Catatan dihapus.");
      if (currentView === "workspace") renderWorkspace();
      else if (currentView === "settings") renderSettings();
    });
  }

  function openDocPreview(title, subtitle, bodyText, onEdit) {
    openModal({
      title,
      body: el("div", { className: "stack-sm" }, [
        subtitle ? el("p", { className: "accent-label", text: subtitle }) : null,
        el("p", { style: { margin: "0", whiteSpace: "pre-wrap", lineHeight: "1.6" }, text: bodyText || "(Belum ada isi teks)" })
      ]),
      footer: [
        el("button", { type: "button", className: "btn-outline btn-sm", text: "Tutup", onClick: closeModal }),
        el("button", {
          type: "button",
          className: "btn-primary btn-sm",
          text: "Edit",
          onClick: () => {
            closeModal();
            onEdit();
          }
        })
      ]
    });
  }

  // ==================== AI GEMINI (OPTIONAL USER KEY) ====================
  function getGeminiKey() {
    try { return (localStorage.getItem(API_KEY_STORAGE) || "").trim(); } catch { return ""; }
  }

  async function callGeminiApi(promptText) {
    const key = getGeminiKey();
    if (!key) {
      throw new Error("API key Gemini belum diisi. Buka Pengaturan → API Key Gemini untuk mengaktifkan fitur AI.");
    }
    const resp = await fetch("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "x-goog-api-key": key
      },
      body: JSON.stringify({
        system_instruction: {
          parts: [{ text: "Kamu adalah editor sastra dan rekan penulis novel berbahasa Indonesia di aplikasi NaskahKu. Jawab langsung, hidup, emosional, dan siap dipakai tanpa basa-basi berlebihan." }]
        },
        contents: [{ role: "user", parts: [{ text: promptText }] }],
        generationConfig: {
          thinkingConfig: { thinkingLevel: "MINIMAL" }
        }
      })
    });
    const data = await resp.json().catch(() => ({}));
    if (!resp.ok) {
      throw new Error(data?.error?.message || `Permintaan AI gagal (HTTP ${resp.status}). Periksa kembali API key Gemini Anda.`);
    }
    const text = data?.candidates?.[0]?.content?.parts?.map((p) => p.text || "").join("").trim();
    if (!text) throw new Error("Gemini tidak mengembalikan teks. Coba ubah arahan Anda.");
    return text;
  }

  function renderAiTab(novel) {
    $("#ai-context-label").textContent = `Konteks aktif: ${novel.title}`;
    $$("#ws-tab-ai .seg-btn").forEach((b) => b.classList.toggle("is-active", b.dataset.aiMode === activeAiMode));
    $("#ai-mode-tools").classList.toggle("is-hidden", activeAiMode !== "tools");
    $("#ai-mode-chat").classList.toggle("is-hidden", activeAiMode !== "chat");

    const grid = $("#ai-action-grid");
    grid.innerHTML = "";
    AI_ACTIONS.forEach((act) => {
      grid.appendChild(el("button", {
        type: "button",
        className: "ai-tile",
        onClick: () => runStudioAiAction(act, novel)
      }, [
        el("span", { className: "ai-tile-title", text: act.title }),
        el("span", { className: "ai-tile-sub", text: act.sub })
      ]));
    });

    const out = $("#ai-output-area");
    out.innerHTML = "";
    if (!aiResult) {
      const hasKey = Boolean(getGeminiKey());
      out.appendChild(el("div", { className: "surface-card" }, [
        el("p", {
          className: "muted small",
          text: hasKey
            ? "Ketuk salah satu kartu di atas untuk membuat karakter, plot twist, dialog, atau lanjutan cerita."
            : "Fitur AI bersifat opsional. Masukkan API key Gemini Anda sendiri di Pengaturan untuk mengaktifkannya."
        }),
        !hasKey ? el("button", {
          type: "button",
          className: "btn-outline btn-sm",
          style: { marginTop: "10px" },
          text: "Buka Pengaturan API Key",
          onClick: () => showView("settings")
        }) : null
      ]));
    } else if (aiResult.loading) {
      out.appendChild(el("div", { className: "surface-card" }, el("p", { className: "muted small", text: "Merangkai gagasan dengan Gemini..." })));
    } else if (aiResult.error) {
      out.appendChild(el("div", { className: "ai-banner-error" }, [
        el("strong", { text: "Tidak dapat menghubungi Gemini" }),
        el("span", { text: aiResult.error })
      ]));
    } else {
      out.appendChild(el("div", { className: "surface-card stack-sm" }, [
        el("h4", { className: "accent-label", text: aiResult.title }),
        el("p", { className: "ai-result-text", text: aiResult.text }),
        el("div", { className: "btn-row" }, [
          el("button", {
            type: "button",
            className: "btn-outline btn-sm",
            text: "Salin",
            onClick: () => copyText(aiResult.text)
          }),
          aiResult.noteSave
            ? el("button", {
              type: "button",
              className: "btn-primary btn-sm",
              text: "Simpan ke Catatan",
              onClick: () => {
                const cat = aiResult.title.includes("Karakter") ? "KARAKTER" : "DUNIA";
                state.notes.push({
                  id: genId(),
                  novelId: novel.id,
                  category: cat,
                  title: `${aiResult.title} (AI)`,
                  subtitle: "Dihasilkan Gemini AI",
                  html: aiResult.text.split(/\n+/).map((p) => `<p>${escapeHtmlText(p)}</p>`).join(""),
                  tags: "ai-gemini",
                  pinned: false
                });
                saveState();
                showToast("Tersimpan ke Catatan!");
              }
            })
            : el("button", {
              type: "button",
              className: "btn-primary btn-sm",
              text: "Jadikan Bab Baru",
              onClick: () => {
                const chs = getNovelChapters(novel.id);
                state.chapters.push({
                  id: genId(),
                  novelId: novel.id,
                  number: chs.length + 1,
                  title: `Draf AI: ${aiResult.title}`,
                  summary: "Dibuat dengan bantuan Gemini AI",
                  status: "Draf",
                  html: aiResult.text.split(/\n+/).map((p) => `<p>${escapeHtmlText(p)}</p>`).join(""),
                  wordCount: countWordsFromText(aiResult.text),
                  alignment: "left"
                });
                saveState();
                showToast("Tersimpan sebagai Bab baru!");
              }
            })
        ])
      ]));
    }

    // Chat rendering
    const chatList = $("#ai-chat-list");
    chatList.innerHTML = "";
    $("#btn-clear-chat").classList.toggle("is-hidden", state.chatHistory.length === 0);
    if (!state.chatHistory.length) {
      chatList.appendChild(el("div", { className: "surface-card stack-xs" }, [
        el("p", { className: "muted small", text: `Tanyakan apa saja tentang "${novel.title}":` }),
        ...["Perkuat motivasi tokoh utama", "Ide konflik untuk bab berikutnya", "Masukan untuk sinopsis novel ini"].map((s) =>
          el("button", { type: "button", className: "chip", style: { alignSelf: "flex-start" }, text: s, onClick: () => sendChat(s) })
        )
      ]));
    } else {
      state.chatHistory.forEach((m) => {
        chatList.appendChild(el("div", { className: `chat-bubble${m.role === "user" ? " is-user" : ""}`, text: m.text }));
      });
    }
  }

  async function runStudioAiAction(action, novel) {
    const chs = getNovelChapters(novel.id);
    const input = $("#ai-prompt-input").value.trim() || stripHtml(chs[chs.length - 1]?.html || "").slice(-1400);
    aiResult = { loading: true };
    renderAiTab(novel);
    try {
      const prompt = `Novel: "${novel.title}" (${novel.genre})\nSinopsis: ${novel.synopsis || "-"}\n\n${action.prompt}\n\n${input || "(Belum ada konteks — berikan ide kreatif yang sesuai genre novel.)"}`;
      const text = await callGeminiApi(prompt);
      aiResult = { loading: false, title: action.title, text, noteSave: action.noteSave };
    } catch (err) {
      aiResult = { loading: false, error: err.message };
    }
    if (currentView === "workspace" && activeWsTab === "ai") renderAiTab(novel);
  }

  async function sendChat(text) {
    const novel = getActiveNovel();
    if (!novel || !text.trim()) return;
    state.chatHistory.push({ id: genId(), role: "user", text: text.trim() });
    state.chatHistory.push({ id: genId() + 1, role: "model", text: "Mengetik..." });
    const placeholder = state.chatHistory[state.chatHistory.length - 1];
    renderAiTab(novel);
    try {
      const reply = await callGeminiApi(`Konteks novel "${novel.title}" (${novel.genre}): ${novel.synopsis || "-"}\n\nPertanyaan penulis: ${text.trim()}`);
      placeholder.text = reply;
    } catch (err) {
      placeholder.text = `Kendala: ${err.message}`;
    }
    saveState();
    if (currentView === "workspace" && activeWsTab === "ai") renderAiTab(novel);
  }

  function copyText(text) {
    if (navigator.clipboard?.writeText) {
      navigator.clipboard.writeText(text).then(() => showToast("Teks disalin.")).catch(() => showToast("Gagal menyalin."));
    } else {
      showToast("Fitur salin tidak tersedia di browser ini.");
    }
  }

  // ==================== STATS & SPRINT ====================
  function renderStatsTab(novel, chs) {
    const total = chs.reduce((s, c) => s + (c.wordCount || 0), 0);
    const target = Math.max(1, novel.targetWords || 40000);
    const pct = Math.min(100, Math.round((total / target) * 100));
    $("#stats-total-words").textContent = `${total} kata`;
    $("#stats-percent").textContent = `${pct}% dari ${target}`;
    $("#stats-progress-bar").style.width = `${pct}%`;
    $("#stats-meta").textContent = `Estimasi baca ~${estimateMinutes(total)} menit • Target harian ${state.settings.dailyWordGoal} kata`;

    const presets = $("#sprint-presets");
    presets.innerHTML = "";
    [10, 15, 25, 45].forEach((m) => {
      presets.appendChild(el("button", {
        type: "button",
        className: `chip tnum${sprintMinutes === m ? " is-active" : ""}`,
        text: `${m}m`,
        onClick: () => {
          stopSprint();
          sprintMinutes = m;
          sprintSecondsLeft = m * 60;
          updateSprintUi();
          renderStatsTab(novel, chs);
        }
      }));
    });
    updateSprintUi();

    const bd = $("#stats-notes-breakdown");
    bd.innerHTML = "";
    const nts = state.notes.filter((n) => n.novelId === novel.id);
    NOTE_CATEGORIES.forEach((cat) => {
      const cnt = nts.filter((n) => n.category === cat.id).length;
      bd.appendChild(el("div", { className: "breakdown-row" }, [
        el("span", { text: cat.label }),
        el("strong", { className: "accent-label tnum", text: `${cnt} catatan` })
      ]));
    });
  }

  function updateSprintUi() {
    const mins = Math.floor(sprintSecondsLeft / 60);
    const secs = sprintSecondsLeft % 60;
    $("#sprint-time").textContent = `${String(mins).padStart(2, "0")}:${String(secs).padStart(2, "0")}`;
    $("#sprint-status").textContent = sprintRunning ? "Fokus menulis" : "Siap dimulai";
    $("#btn-sprint-toggle").textContent = sprintRunning ? "Jeda" : "Mulai Sprint";
    const frac = Math.max(0, Math.min(1, sprintSecondsLeft / Math.max(1, sprintMinutes * 60)));
    const arc = $("#sprint-ring-arc");
    arc.style.strokeDasharray = `${SPRINT_RING_CIRCUMFERENCE}`;
    arc.style.strokeDashoffset = `${SPRINT_RING_CIRCUMFERENCE * (1 - frac)}`;
  }

  function stopSprint() {
    sprintRunning = false;
    clearInterval(sprintInterval);
    sprintInterval = null;
  }

  function toggleSprint() {
    if (sprintRunning) {
      stopSprint();
    } else {
      if (sprintSecondsLeft <= 0) sprintSecondsLeft = sprintMinutes * 60;
      sprintRunning = true;
      sprintInterval = setInterval(() => {
        sprintSecondsLeft -= 1;
        if (sprintSecondsLeft <= 0) {
          sprintSecondsLeft = 0;
          stopSprint();
          showToast("Sprint menulis selesai! Kerja bagus.");
        }
        updateSprintUi();
      }, 1000);
    }
    updateSprintUi();
  }

  // ==================== EDITOR VIEW ====================
  function openEditor(type, id) {
    editingTarget = { type, id };
    isReadMode = false;
    isFocusMode = false;
    editorDirty = false;

    const doc = type === "chapter"
      ? state.chapters.find((c) => c.id === id)
      : state.notes.find((n) => n.id === id);
    if (!doc) return;

    $("#ed-title").value = doc.title || "";
    $("#ed-title").placeholder = type === "chapter" ? "Judul Bab..." : "Judul Catatan...";
    $("#ed-subtitle").value = type === "chapter" ? (doc.summary || "") : (doc.subtitle || "");
    $("#ed-subtitle").placeholder = type === "chapter" ? "Ringkasan adegan (opsional)..." : "Peran / subjudul...";
    $("#ed-body").innerHTML = sanitizeRichHtml(doc.html || "");
    currentAlign = doc.alignment || "left";
    $("#ed-body").style.textAlign = currentAlign;
    $("#ed-header-title").textContent = type === "chapter" ? `Bab ${doc.number}: ${doc.title}` : doc.title;
    $("#ed-find-bar").classList.add("is-hidden");
    applyEditorModes();
    updateEditorStats();
    showView("editor");
  }

  function applyEditorModes() {
    $("#editor-topbar").classList.toggle("is-hidden", isFocusMode);
    $("#editor-toolbar").classList.toggle("is-hidden", isReadMode || isFocusMode);
    $("#btn-exit-focus").classList.toggle("is-hidden", !isFocusMode);
    $("#ed-title").readOnly = isReadMode;
    $("#ed-subtitle").readOnly = isReadMode;
    $("#ed-body").contentEditable = isReadMode ? "false" : "true";
    $("#btn-ed-read").classList.toggle("is-active", isReadMode);
  }

  function updateEditorStats() {
    const words = countWordsFromText($("#ed-body").innerText || "");
    const status = editorDirty ? "Menyimpan..." : "Tersimpan";
    const statusEl = $("#ed-save-status");
    statusEl.classList.toggle("is-hidden", !state.settings.showWordCount);
    $("#ed-save-dot").classList.toggle("is-dirty", editorDirty);
    $("#ed-status-text").textContent = `${words} kata • ~${estimateMinutes(words)} mnt • ${status}`;
    $("#focus-word-count").textContent = `${words} kata`;
  }

  function persistEditorNow() {
    if (!editingTarget) return;
    const { type, id } = editingTarget;
    const doc = type === "chapter"
      ? state.chapters.find((c) => c.id === id)
      : state.notes.find((n) => n.id === id);
    if (!doc) return;

    const cleanHtml = sanitizeRichHtml($("#ed-body").innerHTML);
    const newWords = countWordsFromText(stripHtml(cleanHtml));
    const title = $("#ed-title").value.trim() || (type === "chapter" ? "Bab Tanpa Judul" : "Catatan Tanpa Judul");

    if (type === "chapter") {
      const oldWords = doc.wordCount || 0;
      if (newWords > oldWords) recordWordDelta(newWords - oldWords);
      doc.title = title;
      doc.summary = $("#ed-subtitle").value.trim();
      doc.html = cleanHtml;
      doc.wordCount = newWords;
      doc.alignment = currentAlign;
      $("#ed-header-title").textContent = `Bab ${doc.number}: ${doc.title}`;
    } else {
      doc.title = title;
      doc.subtitle = $("#ed-subtitle").value.trim();
      doc.html = cleanHtml;
      $("#ed-header-title").textContent = doc.title;
    }

    editorDirty = false;
    saveState();
    updateEditorStats();
  }

  function scheduleAutoSave() {
    editorDirty = true;
    updateEditorStats();
    clearTimeout(autoSaveTimer);
    autoSaveTimer = setTimeout(persistEditorNow, 750);
  }

  function execFormat(cmd) {
    if (isReadMode) return;
    const body = $("#ed-body");
    body.focus();
    switch (cmd) {
      case "undo": document.execCommand("undo"); break;
      case "redo": document.execCommand("redo"); break;
      case "bold": document.execCommand("bold"); break;
      case "italic": document.execCommand("italic"); break;
      case "underline": document.execCommand("underline"); break;
      case "h1": document.execCommand("formatBlock", false, "H1"); break;
      case "h2": document.execCommand("formatBlock", false, "H2"); break;
      case "blockquote": document.execCommand("formatBlock", false, "BLOCKQUOTE"); break;
      case "bullet": document.execCommand("insertUnorderedList"); break;
      case "scene": document.execCommand("insertText", false, "\n\n* * *\n\n"); break;
      case "dialogue": document.execCommand("insertText", false, "“”"); break;
      default: break;
    }
    scheduleAutoSave();
  }

  function openEditorAiModal() {
    const novel = getActiveNovel();
    const instrIn = el("textarea", { rows: "2", placeholder: "Arahan tambahan (opsional)..." });
    const outBox = el("div", { className: "stack-sm" });
    const grid = el("div", { className: "ai-grid" });

    AI_ACTIONS.forEach((act) => {
      grid.appendChild(el("button", {
        type: "button",
        className: "ai-tile",
        onClick: async () => {
          outBox.innerHTML = "";
          outBox.appendChild(el("p", { className: "muted small", text: "Gemini sedang merangkai kata..." }));
          try {
            const ctx = ($("#ed-body").innerText || "").slice(-1500);
            const prompt = `Novel: "${novel?.title || "Aktif"}" (${novel?.genre || "-"})\n\n${act.prompt}\n\n${ctx}\n${instrIn.value.trim() ? "\nInstruksi: " + instrIn.value.trim() : ""}`;
            const text = await callGeminiApi(prompt);
            outBox.innerHTML = "";
            outBox.appendChild(el("div", { className: "preview-box stack-sm" }, [
              el("strong", { className: "accent-label", text: act.title }),
              el("p", { className: "ai-result-text", text }),
              el("div", { className: "btn-row" }, [
                el("button", {
                  type: "button",
                  className: "btn-primary btn-sm",
                  text: "Sisipkan ke Naskah",
                  onClick: () => {
                    const ed = $("#ed-body");
                    ed.focus();
                    const p = el("p", { text });
                    ed.appendChild(p);
                    scheduleAutoSave();
                    closeModal();
                    showToast("Teks disisipkan ke naskah.");
                  }
                }),
                el("button", { type: "button", className: "btn-outline btn-sm", text: "Salin", onClick: () => copyText(text) })
              ])
            ]));
          } catch (err) {
            outBox.innerHTML = "";
            outBox.appendChild(el("div", { className: "ai-banner-error" }, [
              el("strong", { text: "Tidak dapat menghubungi Gemini" }),
              el("span", { text: err.message })
            ]));
          }
        }
      }, [
        el("span", { className: "ai-tile-title", text: act.title }),
        el("span", { className: "ai-tile-sub", text: act.sub })
      ]));
    });

    openModal({
      title: "Asisten Menulis Gemini",
      body: el("div", { className: "stack-sm" }, [
        el("label", { className: "field" }, [el("span", { className: "field-label", text: "Arahan tambahan" }), instrIn]),
        grid,
        outBox
      ]),
      footer: [el("button", { type: "button", className: "btn-outline btn-sm", text: "Tutup", onClick: closeModal })]
    });
  }

  function downloadTxt(filename, content) {
    const blob = new Blob([content], { type: "text/plain;charset=utf-8" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    a.remove();
    URL.revokeObjectURL(url);
  }

  // ==================== SETTINGS VIEW ====================
  function renderSettings() {
    // 1. Theme modes
    const tg = $("#set-theme-grid");
    tg.innerHTML = "";
    THEME_MODES.forEach((m) => {
      tg.appendChild(el("button", {
        type: "button",
        className: `option-card${state.settings.themeMode === m.id ? " is-active" : ""}`,
        onClick: () => {
          state.settings.themeMode = m.id;
          saveState();
          applyThemeAndTypography();
          renderSettings();
        }
      }, el("div", {}, [el("strong", { text: m.label }), el("span", { text: m.sub })])));
    });

    // 2. Accent presets
    const ag = $("#set-accent-grid");
    ag.innerHTML = "";
    const darkNow = effectiveTheme() === "dark";
    ACCENT_PRESETS.forEach((p) => {
      const selected = !state.settings.customAccentHex && state.settings.accentPreset === p.id;
      const swatch = darkNow ? p.dark : p.light;
      ag.appendChild(el("button", {
        type: "button",
        className: `option-card${selected ? " is-active" : ""}`,
        onClick: () => {
          state.settings.accentPreset = p.id;
          state.settings.customAccentHex = "";
          saveState();
          applyThemeAndTypography();
          renderSettings();
        }
      }, [
        el("span", { className: "swatch-dot", style: { backgroundColor: swatch } }),
        el("div", {}, [el("strong", { text: p.label }), el("span", { text: p.sub })])
      ]));
    });
    const currentHex = state.settings.customAccentHex || (ACCENT_PRESETS.find((p) => p.id === state.settings.accentPreset)?.light || "#7C3A2D");
    $("#set-accent-color").value = currentHex;
    $("#set-accent-hex").value = currentHex;

    // 3. Wallpapers
    const wr = $("#set-wallpaper-row");
    wr.innerHTML = "";
    WALLPAPERS.forEach((w) => {
      const src = w.id === "CUSTOM" ? state.settings.customWallpaperDataUrl : w.src;
      const thumb = el("div", {
        className: "wp-thumb",
        style: src ? { backgroundImage: `url("${src.replace(/"/g, "")}")` } : {}
      }, w.id === "NONE" ? "Polos" : (!src ? "+" : ""));
      wr.appendChild(el("button", {
        type: "button",
        className: `wp-tile${state.settings.wallpaper === w.id ? " is-active" : ""}`,
        onClick: () => {
          if (w.id === "CUSTOM") {
            $("#set-wallpaper-file").click();
          } else {
            state.settings.wallpaper = w.id;
            saveState();
            applyThemeAndTypography();
            renderSettings();
          }
        }
      }, [thumb, el("span", { className: "wp-label", text: w.label })]));
    });
    $("#set-scrim-range").value = String(Math.round(state.settings.scrimAlpha * 100));
    $("#set-scrim-val").textContent = `${Math.round(state.settings.scrimAlpha * 100)}%`;

    // 4. Dual fonts
    const uiBox = $("#set-ui-fonts");
    uiBox.innerHTML = "";
    const edBox = $("#set-editor-fonts");
    edBox.innerHTML = "";
    FONTS.forEach((f) => {
      uiBox.appendChild(el("button", {
        type: "button",
        className: `chip${state.settings.uiFont === f.id ? " is-active" : ""}`,
        style: { fontFamily: f.css },
        text: f.label,
        onClick: () => { state.settings.uiFont = f.id; saveState(); applyThemeAndTypography(); renderSettings(); }
      }));
      edBox.appendChild(el("button", {
        type: "button",
        className: `chip${state.settings.editorFont === f.id ? " is-active" : ""}`,
        style: { fontFamily: f.css },
        text: f.label,
        onClick: () => { state.settings.editorFont = f.id; saveState(); applyThemeAndTypography(); renderSettings(); }
      }));
    });
    $("#set-fontsize-range").value = String(state.settings.fontSizePx);
    $("#set-fontsize-val").textContent = `${state.settings.fontSizePx}px`;

    const lhBox = $("#set-lineheight-chips");
    lhBox.innerHTML = "";
    [[1.35, "Rapat"], [1.6, "Nyaman"], [1.85, "Lega"]].forEach(([val, lbl]) => {
      lhBox.appendChild(el("button", {
        type: "button",
        className: `chip${Math.abs(state.settings.lineHeight - val) < 0.08 ? " is-active" : ""}`,
        text: lbl,
        onClick: () => { state.settings.lineHeight = val; saveState(); applyThemeAndTypography(); renderSettings(); }
      }));
    });

    const goalBox = $("#set-goal-chips");
    goalBox.innerHTML = "";
    [300, 500, 1000, 1500, 2000, 3000].forEach((g) => {
      goalBox.appendChild(el("button", {
        type: "button",
        className: `chip tnum${state.settings.dailyWordGoal === g ? " is-active" : ""}`,
        text: String(g),
        onClick: () => { state.settings.dailyWordGoal = g; saveState(); renderSettings(); }
      }));
    });
    $("#set-show-wordcount").checked = Boolean(state.settings.showWordCount);

    // 5. Gemini API Key status
    const hasKey = Boolean(getGeminiKey());
    $("#set-gemini-status").textContent = hasKey ? "Status: API key tersimpan di browser ini." : "Status: Belum diatur";
    $("#set-gemini-key").value = "";

    // 6. Archive
    $("#archive-summary").textContent = `Tersimpan: ${state.novels.length} Novel • ${state.chapters.length} Bab • ${state.notes.length} Catatan`;
    $$("[data-archive-tab]").forEach((b) => b.classList.toggle("is-active", b.dataset.archiveTab === archiveTab));
    const listEl = $("#archive-list");
    listEl.innerHTML = "";

    const rows = archiveTab === "novels"
      ? state.novels.map((n) => {
        const st = getNovelStats(n.id);
        return {
          title: n.title,
          sub: `${n.genre} • ${st.chapterCount} bab • ${st.totalWords} kata`,
          onView: () => openNovelPreview(n, st),
          onEdit: () => openNovelForm(n),
          onDelete: () => deleteNovel(n)
        };
      })
      : archiveTab === "chapters"
        ? state.chapters.map((c) => ({
          title: `Bab ${c.number}: ${c.title}`,
          sub: `${c.status} • ${c.wordCount} kata`,
          onView: () => openDocPreview(`Bab ${c.number}: ${c.title}`, `${c.status} • ${c.wordCount} kata`, stripHtml(c.html), () => openEditor("chapter", c.id)),
          onEdit: () => openChapterForm(c),
          onDelete: () => deleteChapter(c)
        }))
        : state.notes.map((nt) => {
          const cat = NOTE_CATEGORIES.find((c) => c.id === nt.category)?.label || nt.category;
          return {
            title: nt.title,
            sub: `${cat}${nt.subtitle ? " • " + nt.subtitle : ""}`,
            onView: () => openDocPreview(nt.title, cat, stripHtml(nt.html), () => openEditor("note", nt.id)),
            onEdit: () => openNoteForm(nt),
            onDelete: () => deleteNote(nt)
          };
        });

    if (!rows.length) {
      listEl.appendChild(el("div", { className: "empty-state" }, [
        el("div", { className: "empty-icon" }, svgIcon(ICONS.archive, 22)),
        el("p", { className: "empty-title", text: "Belum ada data di tab ini" })
      ]));
      return;
    }

    rows.forEach((r) => {
      const moreBtn = el("button", {
        type: "button",
        className: "icon-btn overflow-trigger",
        "aria-label": `Menu aksi ${r.title}`,
        onClick: () => openOverflowMenu(moreBtn, [
          { label: "Pratinjau", onClick: r.onView },
          { label: "Sunting", onClick: r.onEdit },
          { label: "Hapus", danger: true, dividerBefore: true, onClick: r.onDelete }
        ])
      }, svgIcon(ICONS.more, 20));
      listEl.appendChild(el("div", { className: "archive-row" }, [
        el("div", { className: "archive-info" }, [el("strong", { text: r.title }), el("span", { className: "tnum", text: r.sub })]),
        moreBtn
      ]));
    });
  }

  // ==================== BACKUP EXPORT / IMPORT ====================
  function exportJsonBackup() {
    const payload = { app: "NaskahKu", version: 1, exportedAt: new Date().toISOString(), data: state };
    const blob = new Blob([JSON.stringify(payload, null, 2)], { type: "application/json;charset=utf-8" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `naskahku-cadangan-${todayKey()}.json`;
    document.body.appendChild(a);
    a.click();
    a.remove();
    URL.revokeObjectURL(url);
    showToast("Cadangan JSON berhasil diunduh.");
  }

  function handleImportJson(file) {
    if (!file) return;
    if (file.size > 10 * 1024 * 1024) {
      showToast("File cadangan terlalu besar (maks. 10 MB).");
      return;
    }
    const reader = new FileReader();
    reader.onload = () => {
      try {
        const parsed = JSON.parse(String(reader.result || ""));
        const src = parsed?.data && typeof parsed.data === "object" ? parsed.data : parsed;
        if (!Array.isArray(src?.novels) || !Array.isArray(src?.chapters) || !Array.isArray(src?.notes)) {
          throw new Error("Format JSON tidak dikenali sebagai cadangan NaskahKu.");
        }
        confirmDelete(
          "Pulihkan Cadangan JSON?",
          `Ditemukan ${src.novels.length} novel, ${src.chapters.length} bab, dan ${src.notes.length} catatan. Data saat ini di browser akan diganti.`,
          () => {
            const def = createDefaultState();
            state = {
              settings: { ...def.settings, ...(src.settings || {}) },
              novels: src.novels,
              chapters: src.chapters.map((c) => ({ ...c, html: sanitizeRichHtml(c.html || "") })),
              notes: src.notes.map((n) => ({ ...n, html: sanitizeRichHtml(n.html || "") })),
              dailyLogs: src.dailyLogs && typeof src.dailyLogs === "object" ? src.dailyLogs : {},
              chatHistory: Array.isArray(src.chatHistory) ? src.chatHistory : []
            };
            saveState();
            applyThemeAndTypography();
            renderSettings();
            showToast("Cadangan berhasil dipulihkan.");
          }
        );
      } catch (err) {
        showToast(err.message || "Gagal membaca file JSON.");
      }
    };
    reader.readAsText(file);
  }

  // ==================== WIRE EVENTS ====================
  $("#btn-cycle-theme-lib").addEventListener("click", cycleThemeMode);
  $("#btn-cycle-theme-ws").addEventListener("click", cycleThemeMode);
  $("#btn-open-settings-lib").addEventListener("click", () => showView("settings"));
  $("#btn-open-settings-ws").addEventListener("click", () => showView("settings"));
  $("#btn-set-back").addEventListener("click", () => showView(prevView === "settings" ? "library" : prevView));

  $("#hero-daily-goal").addEventListener("click", openDailyGoalModal);
  $("#lib-search").addEventListener("input", (e) => { libSearch = e.target.value; renderLibrary(); });
  $("#fab-new-novel").addEventListener("click", () => openNovelForm());
  $("#btn-new-novel-top").addEventListener("click", () => openNovelForm());

  $("#btn-ws-drawer").addEventListener("click", () => setWsDrawerOpen(!isWsDrawerOpen));
  $("#btn-ws-drawer-close").addEventListener("click", () => setWsDrawerOpen(false));
  $("#ws-drawer-backdrop").addEventListener("click", () => setWsDrawerOpen(false));
  $("#btn-drawer-library").addEventListener("click", () => showView("library"));
  $("#btn-drawer-settings").addEventListener("click", () => showView("settings"));
  $("#btn-ws-export").addEventListener("click", () => {
    const novel = getActiveNovel();
    if (!novel) return;
    const chs = getNovelChapters(novel.id);
    const body = [
      novel.title.toUpperCase(),
      `Oleh ${novel.author} • ${novel.genre}`,
      "",
      novel.synopsis || "",
      "",
      ...chs.map((c) => `\n=== BAB ${c.number}: ${c.title} ===\n\n${stripHtml(c.html)}`)
    ].join("\n");
    downloadTxt(`${novel.title.replace(/[^\w\d-]+/g, "_") || "naskah"}.txt`, body);
    showToast("Naskah diunduh (.txt).");
  });

  $$(".ws-drawer-item[data-ws-tab]").forEach((btn) => {
    btn.addEventListener("click", () => {
      activeWsTab = btn.dataset.wsTab;
      setWsDrawerOpen(false);
      renderWorkspace();
    });
  });

  $("#btn-new-chapter").addEventListener("click", () => openChapterForm());
  $("#btn-new-note").addEventListener("click", () => openNoteForm(null, noteCatFilter));

  $$("#ws-tab-ai .seg-btn").forEach((b) => {
    b.addEventListener("click", () => {
      activeAiMode = b.dataset.aiMode;
      const n = getActiveNovel();
      if (n) renderAiTab(n);
    });
  });
  $("#btn-clear-chat").addEventListener("click", () => {
    state.chatHistory = [];
    saveState();
    const n = getActiveNovel();
    if (n) renderAiTab(n);
  });
  $("#ai-chat-form").addEventListener("submit", (e) => {
    e.preventDefault();
    const val = $("#ai-chat-input").value;
    if (!val.trim()) return;
    $("#ai-chat-input").value = "";
    sendChat(val);
  });

  $("#btn-sprint-toggle").addEventListener("click", toggleSprint);
  $("#btn-sprint-reset").addEventListener("click", () => {
    stopSprint();
    sprintSecondsLeft = sprintMinutes * 60;
    updateSprintUi();
  });

  // Editor events
  $("#btn-ed-back").addEventListener("click", () => {
    clearTimeout(autoSaveTimer);
    persistEditorNow();
    showView("workspace");
  });
  $("#btn-ed-save").addEventListener("click", () => {
    clearTimeout(autoSaveTimer);
    persistEditorNow();
    showToast("Perubahan tersimpan.");
  });
  $("#btn-ed-read").addEventListener("click", () => {
    isReadMode = !isReadMode;
    if (isReadMode) persistEditorNow();
    applyEditorModes();
  });
  $("#btn-ed-focus").addEventListener("click", () => { isFocusMode = true; applyEditorModes(); });
  $("#btn-exit-focus").addEventListener("click", () => { isFocusMode = false; applyEditorModes(); });
  $("#btn-ed-download").addEventListener("click", () => {
    const title = $("#ed-title").value.trim() || "dokumen";
    downloadTxt(`${title.replace(/[^\w\d-]+/g, "_")}.txt`, `${title}\n\n${$("#ed-body").innerText || ""}`);
    showToast("File .txt diunduh.");
  });

  $("#ed-title").addEventListener("input", scheduleAutoSave);
  $("#ed-subtitle").addEventListener("input", scheduleAutoSave);
  $("#ed-body").addEventListener("input", scheduleAutoSave);

  $$("#editor-toolbar [data-cmd]").forEach((btn) => {
    btn.addEventListener("mousedown", (e) => e.preventDefault());
    btn.addEventListener("click", () => execFormat(btn.dataset.cmd));
  });
  $("#btn-ed-align").addEventListener("click", () => {
    currentAlign = ALIGN_CYCLE[(ALIGN_CYCLE.indexOf(currentAlign) + 1) % ALIGN_CYCLE.length];
    $("#ed-body").style.textAlign = currentAlign;
    scheduleAutoSave();
    showToast(`Perataan: ${currentAlign === "left" ? "Rata Kiri" : currentAlign === "center" ? "Tengah" : "Rata Kanan-Kiri"}`);
  });
  $("#btn-ed-find").addEventListener("click", () => {
    $("#ed-find-bar").classList.toggle("is-hidden");
    if (!$("#ed-find-bar").classList.contains("is-hidden")) $("#find-query").focus();
  });
  $("#btn-close-find").addEventListener("click", () => $("#ed-find-bar").classList.add("is-hidden"));
  $("#btn-replace-all").addEventListener("click", () => {
    const find = $("#find-query").value;
    const rep = $("#replace-query").value;
    if (!find) return;
    const regex = new RegExp(escapeRegExp(find), "gi");
    const walker = document.createTreeWalker($("#ed-body"), NodeFilter.SHOW_TEXT);
    let count = 0;
    const nodes = [];
    while (walker.nextNode()) nodes.push(walker.currentNode);
    nodes.forEach((n) => {
      const m = n.nodeValue.match(regex);
      if (m) {
        count += m.length;
        n.nodeValue = n.nodeValue.replace(regex, rep);
      }
    });
    if (count > 0) scheduleAutoSave();
    showToast(count > 0 ? `${count} kemunculan diganti.` : "Teks tidak ditemukan.");
  });
  $("#btn-ed-ai").addEventListener("click", openEditorAiModal);

  // Settings events
  $("#set-accent-color").addEventListener("input", (e) => {
    $("#set-accent-hex").value = e.target.value.toUpperCase();
  });
  $("#btn-apply-accent-hex").addEventListener("click", () => {
    const hex = $("#set-accent-hex").value.trim().toUpperCase();
    if (!/^#[0-9A-F]{6}$/.test(hex)) {
      showToast("Format warna harus 6 digit hex, mis. #2E6F5B.");
      return;
    }
    state.settings.customAccentHex = hex;
    saveState();
    applyThemeAndTypography();
    renderSettings();
    showToast(`Warna aksen diterapkan (${hex}).`);
  });
  $("#set-wallpaper-file").addEventListener("change", (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    if (file.size > 3 * 1024 * 1024) {
      showToast("Ukuran gambar maksimal 3 MB.");
      return;
    }
    const reader = new FileReader();
    reader.onload = () => {
      state.settings.customWallpaperDataUrl = String(reader.result || "");
      state.settings.wallpaper = "CUSTOM";
      saveState();
      applyThemeAndTypography();
      renderSettings();
    };
    reader.readAsDataURL(file);
  });
  $("#set-scrim-range").addEventListener("input", (e) => {
    const v = parseInt(e.target.value, 10) / 100;
    state.settings.scrimAlpha = v;
    $("#set-scrim-val").textContent = `${e.target.value}%`;
    applyThemeAndTypography();
    saveState();
  });
  $("#set-fontsize-range").addEventListener("input", (e) => {
    state.settings.fontSizePx = parseInt(e.target.value, 10);
    $("#set-fontsize-val").textContent = `${e.target.value}px`;
    applyThemeAndTypography();
    saveState();
  });
  $("#set-show-wordcount").addEventListener("change", (e) => {
    state.settings.showWordCount = e.target.checked;
    saveState();
  });
  $("#btn-save-gemini-key").addEventListener("click", () => {
    const k = $("#set-gemini-key").value.trim();
    if (!k) { showToast("Masukkan API key terlebih dahulu."); return; }
    try { localStorage.setItem(API_KEY_STORAGE, k); } catch {}
    $("#set-gemini-key").value = "";
    renderSettings();
    showToast("API key Gemini disimpan lokal di browser ini.");
  });
  $("#btn-clear-gemini-key").addEventListener("click", () => {
    try { localStorage.removeItem(API_KEY_STORAGE); } catch {}
    renderSettings();
    showToast("API key Gemini dihapus dari browser.");
  });
  $("#btn-export-json").addEventListener("click", exportJsonBackup);
  $("#btn-import-json").addEventListener("click", () => $("#import-json-file").click());
  $("#import-json-file").addEventListener("change", (e) => {
    handleImportJson(e.target.files?.[0]);
    e.target.value = "";
  });
  $$("[data-archive-tab]").forEach((btn) => {
    btn.addEventListener("click", () => {
      archiveTab = btn.dataset.archiveTab;
      renderSettings();
    });
  });

  // Keyboard shortcuts
  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") {
      if (!$("#modal-backdrop").classList.contains("is-hidden")) closeModal();
      else if (isWsDrawerOpen) setWsDrawerOpen(false);
      else if (isFocusMode) { isFocusMode = false; applyEditorModes(); }
    } else if ((e.ctrlKey || e.metaKey) && currentView === "editor") {
      if (e.key.toLowerCase() === "s") { e.preventDefault(); persistEditorNow(); showToast("Tersimpan."); }
      else if (e.key.toLowerCase() === "f") { e.preventDefault(); $("#ed-find-bar").classList.remove("is-hidden"); $("#find-query").focus(); }
    }
  });

  // System theme reactivity
  if (window.matchMedia) {
    window.matchMedia("(prefers-color-scheme: dark)").addEventListener("change", () => {
      if (state.settings.themeMode === "system") applyThemeAndTypography();
    });
  }

  // Init
  applyThemeAndTypography();
  renderLibrary();
})();
