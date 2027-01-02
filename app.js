/* SiAdmin BI SMP — Core Web App & PWA (v3.0.0 / Build 23)
 * Standar 26 Pilar PAKETAPLIKASI.MD milik Ilyas Auliya Alqarany
 * Memuat 33 Perangkat Deep Learning Nyata (Kelas VII, VIII, IX), Lintas Periode,
 * Kalender Agenda Interaktif, Command Palette (Ctrl+K), Ekspor Excel (.xlsx),
 * Mode Baca Publik (?mode=publik), Parade Foto Sinar Mitra & Koreksi LJK Presisi.
 */
(function () {
  "use strict";

  const APP_NAME = "SiAdmin BI SMP";
  const DEVELOPER = "Ilyas Auliya Alqarany";
  const VERSION = "3.18.0";
  const BUILD_NUMBER = "41";
  const STORE_KEY = "siadmin_bi_smp_web_state_v18";
  const DISMISS_KEY = "siadmin_dismissed_build";
  const TOOLTIP_PREF_KEY = "siadmin_tooltips_enabled";
  const ONBOARDING_KEY = "siadmin_onboarding_done_v3";

  const DEFAULT_PROFILE = {
    governmentName: "PEMERINTAH KABUPATEN MOJOKERTO",
    departmentName: "DINAS PENDIDIKAN",
    schoolName: "SMPN 1 GONDANG",
    schoolAddress: "Jalan Raya Karangkuten, Kecamatan Gondang, Kabupaten Mojokerto 61372",
    schoolNpsn: "20502646",
    cityName: "Kabupaten Mojokerto",
    skNumber: "",
    whatsappNumber: "+6285645556908",
    academicYear: "2026/2027",
    semester: "Ganjil",
    principalName: "SUBAI, S.Pd.",
    principalNip: "196812071997031003",
    teacherName: "ILYAS, S.Pd.",
    teacherNip: "196908052007011026",
    leftLogoDataUrl: "",
    rightLogoDataUrl: ""
  };

  function getDeepLearningDevices() {
    const dl = window.SIADMIN_DEEP_LEARNING;
    if (dl && Array.isArray(dl.devices) && dl.devices.length) {
      return dl.devices.map((d) => ({ ...d }));
    }
    return [];
  }

  const DEFAULT_JOURNALS = [
    { id: "j1", date: todayIso(), grade: 7, classGroup: "VII-A", period: "1–2 (2 JP)", jp: 2, topic: "Bab 1 Jelajah Nusantara: Teks Deskripsi", activity: "Mindful observation taman sekolah dan identifikasi kata konkret pancaindra.", absent: "Nihil", reflection: "Siswa aktif menyusun kalimat perincian & majas personifikasi." },
    { id: "j2", date: todayIso(), grade: 8, classGroup: "VIII-A", period: "3–4 (2 JP)", jp: 2, topic: "Bab 1 Laporan Hasil Observasi", activity: "Diskusi kelompok membedakan kalimat fakta, data objektif, dan opini.", absent: "1 Izin", reflection: "Perlu penguatan penulisan istilah daerah/asing sesuai EYD V." }
  ];

  const DEFAULT_STUDENTS = [
    { id: "s1", name: "Ahmad Fajar Ramadhan", nisn: "0123456001", gender: "L", grade: 7, classGroup: "VII-A" },
    { id: "s2", name: "Aulia Rahmawati", nisn: "0123456002", gender: "P", grade: 7, classGroup: "VII-A" },
    { id: "s3", name: "Dimas Pratama Putra", nisn: "0123456003", gender: "L", grade: 8, classGroup: "VIII-A" },
    { id: "s4", name: "Nadia Safira Putri", nisn: "0123456004", gender: "P", grade: 8, classGroup: "VIII-A" },
    { id: "s5", name: "Raka Mahendra", nisn: "0123456005", gender: "L", grade: 9, classGroup: "IX-A" },
    { id: "s6", name: "Siti Nurhaliza", nisn: "0123456006", gender: "P", grade: 9, classGroup: "IX-A" }
  ];

  const DEFAULT_ASSESSMENTS = [
    { id: "a1", date: todayIso(), studentName: "Ahmad Fajar Ramadhan", grade: 7, classGroup: "VII-A", type: "Formatif", title: "Teks Deskripsi Jelajah Nusantara", score: 86 },
    { id: "a2", date: todayIso(), studentName: "Aulia Rahmawati", grade: 7, classGroup: "VII-A", type: "Formatif", title: "Teks Deskripsi Jelajah Nusantara", score: 92 },
    { id: "a3", date: todayIso(), studentName: "Dimas Pratama Putra", grade: 8, classGroup: "VIII-A", type: "Sumatif LM", title: "Laporan Hasil Observasi", score: 74 },
    { id: "a4", date: todayIso(), studentName: "Nadia Safira Putri", grade: 8, classGroup: "VIII-A", type: "Sumatif LM", title: "Laporan Hasil Observasi", score: 89 }
  ];

  const DEFAULT_CALENDAR_EVENTS = [
    { id: "cal-1", dateIso: todayIso(), title: "Review Perangkat Deep Learning Bab 1", category: "Kurikulum", notes: "Sinkronisasi ATP, KKTP & Modul Ajar Fase D." },
    { id: "cal-2", dateIso: offsetIso(3), title: "Deadline Tugas Proyek Teks Deskripsi", category: "Tugas", notes: "Pengumpulan proyek siswa Kelas VII." },
    { id: "cal-3", dateIso: offsetIso(7), title: "Asesmen Sumatif Lingkup Materi", category: "Ujian", notes: "Siapkan LJK Presisi & Analisis KKTP." }
  ];

  const LITERARY_BANK = [
    { cat: "Majas", sub: "Metafora", phrase: "Raja siang mulai tenggelam di ufuk barat.", meaning: "Menyamakan matahari secara langsung dengan raja siang.", grade: 7 },
    { cat: "Majas", sub: "Simile", phrase: "Wajahnya bersinar bagaikan bulan purnama.", meaning: "Perbandingan menggunakan kata bagai, seperti, laksana.", grade: 7 },
    { cat: "Majas", sub: "Personifikasi", phrase: "Angin malam berbisik lembut di antara dedaunan.", meaning: "Memberi sifat manusia pada benda mati atau alam.", grade: 7 },
    { cat: "Majas", sub: "Hiperbola", phrase: "Tangisannya mampu membanjiri seluruh ruang kelas.", meaning: "Melebih-lebihkan kenyataan untuk efek penekanan.", grade: 8 },
    { cat: "Majas", sub: "Litotes", phrase: "Silakan mampir ke gubuk sederhana kami ini.", meaning: "Merendahkan diri secara sopan.", grade: 8 },
    { cat: "Majas", sub: "Ironi", phrase: "Rapi sekali tulisanmu, semut pun sulit membacanya.", meaning: "Sindiran halus menyatakan kebalikan maksud.", grade: 8 },
    { cat: "Idiom", sub: "Ungkapan", phrase: "Banting tulang", meaning: "Bekerja keras dengan sekuat tenaga.", grade: 7 },
    { cat: "Idiom", sub: "Ungkapan", phrase: "Buah tangan", meaning: "Oleh-oleh setelah bepergian.", grade: 7 },
    { cat: "Idiom", sub: "Ungkapan", phrase: "Kepala dingin", meaning: "Tenang dan sabar menghadapi masalah.", grade: 8 },
    { cat: "Idiom", sub: "Ungkapan", phrase: "Tinggi hati", meaning: "Sombong atau angkuh.", grade: 8 },
    { cat: "Idiom", sub: "Ungkapan", phrase: "Kambing hitam", meaning: "Orang yang dipersalahkan tanpa bukti adil.", grade: 9 },
    { cat: "Peribahasa", sub: "Nasehat", phrase: "Bagai air di daun talas.", meaning: "Orang yang tidak tetap pendirian.", grade: 7 },
    { cat: "Peribahasa", sub: "Nasehat", phrase: "Tong kosong nyaring bunyinya.", meaning: "Sedikit ilmu tetapi banyak bicara.", grade: 8 },
    { cat: "Peribahasa", sub: "Nasehat", phrase: "Air tenang menghanyutkan.", meaning: "Pendiam namun berilmu atau berkemampuan tinggi.", grade: 8 },
    { cat: "Peribahasa", sub: "Nasehat", phrase: "Besar pasak daripada tiang.", meaning: "Pengeluaran lebih besar daripada pendapatan.", grade: 9 },
    { cat: "Peribahasa", sub: "Nasehat", phrase: "Di mana bumi dipijak, di situ langit dijunjung.", meaning: "Menghormati aturan dan adat tempat kita berada.", grade: 9 }
  ];

  const KBBI_PAIRS = [
    ["apotek", "apotik"], ["aktif", "aktip"], ["analisis", "analisa"], ["atlet", "atlit"],
    ["cenderamata", "cinderamata"], ["daftar", "daptar"], ["efektif", "efektip"], ["foto", "photo"],
    ["hakikat", "hakekat"], ["ijazah", "ijasah"], ["izin", "ijin"], ["jadwal", "jadual"],
    ["karier", "karir"], ["kreatif", "kreatip"], ["kualitas", "kwalitas"], ["metode", "metoda"],
    ["nasihat", "nasehat"], ["objek", "obyek"], ["praktik", "praktek"], ["risiko", "resiko"],
    ["sistem", "sistim"], ["subjek", "subyek"], ["teknik", "tehnik"], ["terampil", "trampil"]
  ];

  const THEME_PRESETS = {
    navy: { label: "Executive Navy", theme: "dark", accent: "gold" },
    emerald: { label: "Emerald School", theme: "dark", accent: "emerald" },
    cyber: { label: "Cyber Slate", theme: "dark", accent: "teal" },
    paper: { label: "Warm Paper", theme: "light", accent: "navy" }
  };

  function todayIso() {
    const d = new Date();
    return d.getFullYear() + "-" + String(d.getMonth() + 1).padStart(2, "0") + "-" + String(d.getDate()).padStart(2, "0");
  }
  function offsetIso(days) {
    const d = new Date();
    d.setDate(d.getDate() + days);
    return d.getFullYear() + "-" + String(d.getMonth() + 1).padStart(2, "0") + "-" + String(d.getDate()).padStart(2, "0");
  }
  function nowStampId() {
    const d = new Date();
    const tgl = d.toLocaleDateString("id-ID", { day: "2-digit", month: "short", year: "numeric" });
    const jam = d.toLocaleTimeString("id-ID", { hour: "2-digit", minute: "2-digit" });
    return tgl + ", " + jam + " WIB";
  }
  function todayId() {
    return new Date().toLocaleDateString("id-ID", { day: "numeric", month: "long", year: "numeric" });
  }
  function esc(str) {
    return String(str == null ? "" : str)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }
  function uid(prefix) { return prefix + "_" + Date.now().toString(36) + Math.random().toString(36).slice(2, 6); }
  function getInitials(name) {
    const parts = String(name || "IL").replace(/,.*$/, "").trim().split(/\s+/).filter(Boolean);
    if (!parts.length) return "IL";
    if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase();
    return (parts[0][0] + parts[1][0]).toUpperCase();
  }
  function periodIdOf(year, sem) {
    return `${year || "2026/2027"}|${sem || "Ganjil"}`;
  }

  let isPublicMode = new URLSearchParams(window.location.search).get("mode") === "publik";

  function mergeDeepLearningIntoDevices(existingDevices) {
    const dlDevices = getDeepLearningDevices();
    if (!dlDevices.length) return existingDevices;
    const byId = new Map();
    dlDevices.forEach((d) => byId.set(d.id, d));
    const merged = [];
    const seen = new Set();
    // Preserve any user edits to DL docs or custom devices, while ensuring all 33 DL docs exist
    (existingDevices || []).forEach((d) => {
      if (byId.has(d.id)) {
        const fresh = byId.get(d.id);
        merged.push({ ...fresh, status: d.status || fresh.status, notes: d.notes || fresh.notes, fullText: d.fullText || fresh.fullText });
        seen.add(d.id);
      } else if (!/^d\d+$/.test(String(d.id || ""))) {
        // Keep user-created custom devices, replace old v2.9 placeholder d1..d12
        merged.push(d);
      }
    });
    dlDevices.forEach((d) => {
      if (!seen.has(d.id)) merged.push(d);
    });
    return merged;
  }

  function loadState() {
    const dlInit = getDeepLearningDevices();
    const defaultPeriod = periodIdOf(DEFAULT_PROFILE.academicYear, DEFAULT_PROFILE.semester);
    const base = {
      entered: isPublicMode ? true : false,
      theme: "dark",
      accent: "gold",
      fontScale: "normal",
      activeTab: "home",
      selectedGrade: 7,
      selectedCategory: "SEMUA",
      nilaiSubTab: "rekap",
      attendanceDate: todayIso(),
      attendanceGroup: "VII-A",
      profile: { ...DEFAULT_PROFILE },
      devices: dlInit.length ? dlInit : [],
      journals: [...DEFAULT_JOURNALS],
      students: [...DEFAULT_STUDENTS],
      assessments: [...DEFAULT_ASSESSMENTS],
      attendance: {},
      extras: [],
      peers: [],
      letters: [],
      quizHistory: [],
      calendarEvents: [...DEFAULT_CALENDAR_EVENTS],
      promesChecks: {},
      periods: {},
      calMonth: new Date().getMonth(),
      calYear: new Date().getFullYear(),
      calSelectedDate: todayIso()
    };
    base.periods[defaultPeriod] = {
      journals: base.journals,
      assessments: base.assessments,
      attendance: base.attendance,
      extras: base.extras,
      peers: base.peers,
      letters: base.letters
    };

    try {
      const saved = JSON.parse(localStorage.getItem(STORE_KEY) || "null");
      if (saved && typeof saved === "object") {
        const merged = {
          ...base,
          ...saved,
          entered: isPublicMode ? true : Boolean(saved.entered),
          profile: { ...DEFAULT_PROFILE, ...(saved.profile || {}) },
          devices: mergeDeepLearningIntoDevices(Array.isArray(saved.devices) ? saved.devices : []),
          journals: Array.isArray(saved.journals) ? saved.journals : base.journals,
          students: Array.isArray(saved.students) ? saved.students : base.students,
          assessments: Array.isArray(saved.assessments) ? saved.assessments : base.assessments,
          attendance: saved.attendance && typeof saved.attendance === "object" ? saved.attendance : {},
          extras: Array.isArray(saved.extras) ? saved.extras : [],
          peers: Array.isArray(saved.peers) ? saved.peers : [],
          letters: Array.isArray(saved.letters) ? saved.letters : [],
          quizHistory: Array.isArray(saved.quizHistory) ? saved.quizHistory : [],
          calendarEvents: Array.isArray(saved.calendarEvents) ? saved.calendarEvents : base.calendarEvents,
          promesChecks: saved.promesChecks && typeof saved.promesChecks === "object" ? saved.promesChecks : {},
          periods: saved.periods && typeof saved.periods === "object" ? saved.periods : {}
        };
        const curPid = periodIdOf(merged.profile.academicYear, merged.profile.semester);
        if (!merged.periods[curPid]) {
          merged.periods[curPid] = {
            journals: merged.journals,
            assessments: merged.assessments,
            attendance: merged.attendance,
            extras: merged.extras,
            peers: merged.peers,
            letters: merged.letters
          };
        }
        return merged;
      }
    } catch (e) {}
    return base;
  }

  let state = loadState();
  let quizState = null;
  let timerInterval = null;
  let lastUndoFn = null;
  let kpiAnimatedOnce = false;

  function syncActivePeriodBucket() {
    const pid = periodIdOf(state.profile.academicYear, state.profile.semester);
    state.periods = state.periods || {};
    state.periods[pid] = {
      journals: state.journals,
      assessments: state.assessments,
      attendance: state.attendance,
      extras: state.extras,
      peers: state.peers,
      letters: state.letters,
      promesChecks: state.promesChecks || {}
    };
  }

  function switchPeriod(nextYear, nextSem) {
    syncActivePeriodBucket();
    state.profile.academicYear = nextYear;
    state.profile.semester = nextSem;
    const nextPid = periodIdOf(nextYear, nextSem);
    const bucket = state.periods[nextPid];
    if (bucket) {
      state.journals = Array.isArray(bucket.journals) ? bucket.journals : [];
      state.assessments = Array.isArray(bucket.assessments) ? bucket.assessments : [];
      state.attendance = bucket.attendance && typeof bucket.attendance === "object" ? bucket.attendance : {};
      state.extras = Array.isArray(bucket.extras) ? bucket.extras : [];
      state.peers = Array.isArray(bucket.peers) ? bucket.peers : [];
      state.letters = Array.isArray(bucket.letters) ? bucket.letters : [];
      state.promesChecks = bucket.promesChecks && typeof bucket.promesChecks === "object" ? bucket.promesChecks : {};
    } else {
      state.journals = [];
      state.assessments = [];
      state.attendance = {};
      state.extras = [];
      state.peers = [];
      state.letters = [];
      state.promesChecks = {};
      state.periods[nextPid] = { journals: [], assessments: [], attendance: {}, extras: [], peers: [], letters: [], promesChecks: {} };
    }
    saveState();
    setActiveView();
    showToast(`Periode aktif beralih ke ${nextYear} (${nextSem}). Arsip periode lain tetap aman.`);
  }

  function saveState() {
    syncActivePeriodBucket();
    try { localStorage.setItem(STORE_KEY, JSON.stringify(state)); } catch (e) {}
    updateFooter();
    refreshNotificationBadges();
  }

  function showToast(msg, undoFn) {
    const box = document.getElementById("toast-box");
    const msgEl = document.getElementById("toast-msg");
    const undoBtn = document.getElementById("toast-undo-btn");
    msgEl.textContent = msg;
    lastUndoFn = typeof undoFn === "function" ? undoFn : null;
    undoBtn.classList.toggle("hidden", !lastUndoFn);
    box.classList.remove("hidden");
    clearTimeout(showToast._t);
    showToast._t = setTimeout(() => {
      box.classList.add("hidden");
      lastUndoFn = null;
    }, lastUndoFn ? 5200 : 2800);
  }

  document.getElementById("toast-undo-btn").addEventListener("click", () => {
    if (typeof lastUndoFn === "function") {
      const fn = lastUndoFn;
      lastUndoFn = null;
      document.getElementById("toast-box").classList.add("hidden");
      fn();
      showToast("Perubahan dibatalkan (Undo berhasil).");
    }
  });

  function applyAppearance() {
    document.documentElement.setAttribute("data-theme", state.theme === "light" ? "light" : "dark");
    document.documentElement.setAttribute("data-accent", state.accent || "gold");
    document.documentElement.setAttribute("data-font", state.fontScale || "normal");
    const av = document.getElementById("topbar-avatar");
    if (av) av.textContent = getInitials(state.profile.teacherName);
    const pubBar = document.getElementById("public-mode-bar");
    if (pubBar) pubBar.classList.toggle("hidden", !isPublicMode);
  }

  function updateFooter() {
    const p = state.profile;
    const yr = new Date().getFullYear();
    const fc = document.getElementById("footer-copyright");
    const fs = document.getElementById("footer-school-line");
    const ft = document.getElementById("footer-teacher-line");
    if (fc) fc.textContent = `${APP_NAME} by ${DEVELOPER} @${yr}`;
    if (fs) fs.textContent = `${p.schoolName} • NPSN: ${p.schoolNpsn} • TP ${p.academicYear} (${p.semester})`;
    if (ft) ft.textContent = `Guru: ${p.teacherName} • Kepsek: ${p.principalName}`;
  }

  function getTotalAgendaCount() {
    const calCount = Array.isArray(state.calendarEvents) ? state.calendarEvents.length : 0;
    let extraCount = 0;
    try {
      const raw = JSON.parse(localStorage.getItem("siadmin_web_extra_v20") || "null");
      if (raw && Array.isArray(raw.agenda)) {
        extraCount = raw.agenda.filter((a) => a.status !== "Selesai").length;
      }
    } catch (e) {}
    return calCount + extraCount;
  }

  function refreshNotificationBadges() {
    const total = getTotalAgendaCount();
    ["wa-badge-count", "topbar-bell-badge"].forEach((id) => {
      const el = document.getElementById(id);
      if (!el) return;
      el.textContent = String(total);
      el.classList.toggle("hidden", total <= 0);
    });
    const sumEl = document.getElementById("wa-bubble-summary");
    if (sumEl) {
      sumEl.textContent = total > 0
        ? `Ada ${total} agenda & pengingat aktif. Ketuk untuk kirim ringkasan ke WhatsApp atau lihat kalender.`
        : "Tidak ada tenggat mendesak. Konsultasi & kirim laporan cepat via WhatsApp.";
    }
  }

  function openModal(html, onBind, opts) {
    const backdrop = document.getElementById("app-modal");
    const body = document.getElementById("app-modal-body");
    body.classList.toggle("wide", Boolean(opts && opts.wide));
    body.innerHTML = html;
    backdrop.classList.add("open");
    if (typeof onBind === "function") onBind(body);
  }
  function closeModal() {
    if (timerInterval) { clearInterval(timerInterval); timerInterval = null; }
    document.getElementById("app-modal").classList.remove("open");
  }

  function openReleaseModal() {
    try { localStorage.setItem(DISMISS_KEY, BUILD_NUMBER); } catch (e) {}
    document.getElementById("build-strip").classList.add("hidden");
    if (window.AppUpdateNotifier && typeof window.AppUpdateNotifier.openChangelog === "function") {
      window.AppUpdateNotifier.openChangelog();
      return;
    }
    openModal(`
      <h3>Riwayat Versi &amp; Build</h3>
      <p style="font-size:0.8rem;color:var(--text-muted);">Versi aktif: <strong>v${VERSION} (Build ${BUILD_NUMBER})</strong></p>
      <ul class="modal-list">
        <li><strong>Integrasi 33 Dokumen Deep Learning Nyata (Kelas VII–IX):</strong> CP BSKAP 046/H/KR/2025, ATP, Prota, Promes, KKTP &amp; 18 Modul Ajar lengkap (Mindful, Meaningful, Joyful) siap baca, edit, cetak PDF &amp; ekspor Excel <code>.xlsx</code>.</li>
        <li><strong>Paket 26 Pilar Flagship SaaS:</strong> Linear Magic Border, Hero Typing, Accent Switcher, Editorial 2 Kolom, Kalender 1 Bulan + Badge WA/Lonceng, Command Palette <code>Ctrl+K</code>, Tur Sorot, Toast Undo, Mode Publik (<code>?mode=publik</code>) &amp; Parade Foto Sinar Mitra.</li>
        <li><strong>Arsitektur Lintas Periode:</strong> Pergantian Tahun Pelajaran &amp; Semester aman tanpa menimpa arsip semester lalu.</li>
      </ul>
      <button type="button" class="btn btn-primary" id="modal-close-ok">Mengerti</button>
    `, (box) => box.querySelector("#modal-close-ok").addEventListener("click", closeModal));
  }

  function openGuideModal() {
    openModal(`
      <h3>Petunjuk Penggunaan SiAdmin BI SMP (v${VERSION})</h3>
      <div class="item-list" style="font-size:0.82rem;">
        <div class="item-card">
          <strong>1. Parade Foto Sinar Mitra (Paling Atas), Navigasi Pill-Glass &amp; 33 Perangkat</strong>
          <p>Panggung <strong>Parade Foto &amp; Sinar Mitra</strong> tampil di bagian paling atas Beranda &amp; Halaman Awal. Gunakan bilah navigasi bawah untuk berpindah cepat antara <strong>Beranda</strong>, <strong>Jurnal</strong>, <strong>Nilai</strong>, <strong>Scan LJK</strong>, dan <strong>Lainnya</strong> (pusat <strong>33 Perangkat Deep Learning</strong> &amp; Pengaturan).</p>
        </div>
        <div class="item-card">
          <strong>2. Ekstraktor Bank Soal, Soal HOTS + Rubrik, Timer Proktor &amp; Slide LCD</strong>
          <p>Di <strong>Modul Ajar</strong>, klik <em>Mode Presentasi LCD</em> untuk proyektor kelas. Di <strong>Bank Soal Modul</strong> (72 PG + 33 Esai), buka <em>Uraian HOTS + Rubrik</em>, jalankan kuis ber-<em>Timer Proktor</em>, cetak <em>Paket A/B</em>, unduh <em>Word (.doc)</em>, <em>Kisi-Kisi</em>, <em>Kartu Soal ANBK</em>, atau <em>Kirim Kunci ke LJK</em>.</p>
        </div>
        <div class="item-card">
          <strong>3. Koneksi Bolak-Balik Live, Presensi, Nilai SAS &amp; Paket CBT + PWA Multi-Device</strong>
          <p>Pantau status <em>GAS Terhubung / Mode Lokal</em> di bilah atas. Klik ikon Unduh/Instal App untuk memasang aplikasi di <strong>HP Android, Tablet, iOS iPhone, iPad, Mac, maupun Laptop/PC Windows</strong>. Di <em>Sync 2-Arah</em> &amp; <em>Bank Soal</em>, tersedia tarik/dorong Presensi Harian, Nilai SAS, Jadwal, dan ekspor paket ujian <code>.cbt.json</code>.</p>
        </div>
        <div class="item-card">
          <strong>4. Dikte Suara Universal Bahasa Indonesia (<code>id-ID</code>) &amp; Pengingat JadwalPro</strong>
          <p>Tombol <strong>Dikte Suara</strong> hadir di <em>Isi Jurnal</em> serta otomatis tersedia di seluruh menu input teks &amp; pencarian (Agenda, Surat, Catatan Wali, Pengumuman, Perangkat Ajar, <code>Ctrl+K</code> &amp; KBBI) pada <strong>SiAdmin BI SMP</strong> maupun <strong>SIM Sekolah Pro</strong>.</p>
        </div>
        <div class="item-card">
          <strong>5. Parade Foto Sinar Mitra &amp; Sinkron Cloud Real-Time</strong>
          <p>Unggah foto profil &amp; galeri maks. 6 guru di <em>Atur Foto &amp; Nama</em>, lalu sinkronkan lintas perangkat via <em>Sync Cloud</em> (Firebase Firestore Push &amp; Pull).</p>
        </div>
      </div>
      <div class="card-row">
        <button type="button" class="btn btn-outline" id="guide-tour-btn">Mulai Tur Sorot Interaktif</button>
        <button type="button" class="btn btn-primary" id="guide-close-btn">Mengerti</button>
      </div>
    `, (box) => {
      box.querySelector("#guide-close-btn").addEventListener("click", closeModal);
      box.querySelector("#guide-tour-btn").addEventListener("click", () => {
        closeModal();
        startSpotlightTour();
      });
    }, { wide: true });
  }

  function renderKopHtml() {
    const p = state.profile;
    const leftSrc = p.leftLogoDataUrl || "assets/logo-kab.png";
    const rightSrc = p.rightLogoDataUrl || "assets/logo-sekolah.png";
    return `
      <div class="kop-preview">
        <div><img src="${esc(leftSrc)}" alt="Logo Kabupaten"></div>
        <div>
          <div class="kop-line1">${esc(p.governmentName)} • ${esc(p.departmentName)}</div>
          <div class="kop-line2">${esc(p.schoolName)}</div>
          <div class="kop-addr">${esc(p.schoolAddress)} • NPSN: ${esc(p.schoolNpsn)}</div>
          <div class="kop-addr">Bahasa Indonesia • Semester ${esc(p.semester)} • TP ${esc(p.academicYear)}${p.skNumber ? " • SK: " + esc(p.skNumber) : ""}</div>
        </div>
        <div><img src="${esc(rightSrc)}" alt="Logo Sekolah"></div>
      </div>`;
  }

  function triggerOfficialPrint(title, contentHtml, singlePrincipalOnly) {
    const p = state.profile;
    const yr = new Date().getFullYear();
    const sigHtml = singlePrincipalOnly
      ? `<div class="print-sig"><div></div><div>Gondang, ${esc(todayId())}<br>Kepala Sekolah,<br><br><br><strong>${esc(p.principalName)}</strong><br>NIP. ${esc(p.principalNip)}</div></div>`
      : `<div class="print-sig">
          <div>Mengetahui,<br>Kepala Sekolah<br><br><br><strong>${esc(p.principalName)}</strong><br>NIP. ${esc(p.principalNip)}</div>
          <div>Gondang, ${esc(todayId())}<br>Guru Bahasa Indonesia<br><br><br><strong>${esc(p.teacherName)}</strong><br>NIP. ${esc(p.teacherNip)}</div>
         </div>`;

    document.getElementById("print-area").innerHTML = `
      ${renderKopHtml()}
      <h2 style="text-align:center;color:#1B365D;font-family:'Playfair Display',Georgia,serif;margin:14px 0 8px;font-size:16px;">${esc(title)}</h2>
      ${contentHtml}
      ${sigHtml}
      <div class="print-footer">
        <strong>${APP_NAME} by ${DEVELOPER} @${yr} • Seri Versi v${VERSION} (Build ${BUILD_NUMBER})</strong>
        <span>Waktu Unduh / Cetak: ${esc(nowStampId())}</span>
      </div>`;
    setTimeout(() => window.print(), 140);
  }

  function setActiveView() {
    applyAppearance();
    updateFooter();
    refreshNotificationBadges();
    const auth = document.getElementById("auth-screen");
    const shell = document.getElementById("app-shell");
    const nav = document.getElementById("bottom-nav");
    if (!state.entered) {
      auth.classList.remove("hidden");
      shell.classList.add("hidden");
      nav.classList.add("hidden");
      return;
    }
    auth.classList.add("hidden");
    shell.classList.remove("hidden");
    nav.classList.remove("hidden");
    const ljkOpen = !document.getElementById("ljk-overlay").classList.contains("hidden");
    const navTarget = state.activeTab === "perangkat" ? "lainnya" : state.activeTab;
    document.querySelectorAll(".pill-nav-item").forEach((b) => {
      const isLjkBtn = b.dataset.action === "scan-ljk";
      b.classList.toggle("active", ljkOpen ? isLjkBtn : (!isLjkBtn && b.dataset.tab === navTarget));
    });
    const meta = {
      home: ["SiAdmin BI SMP", `Deep Learning Fase D • TP ${state.profile.academicYear} (${state.profile.semester})`],
      perangkat: ["Perangkat Ajar Deep Learning", `Kelas ${state.selectedGrade} • CP, ATP, Prota, Promes, KKTP & Modul Ajar`],
      jurnal: ["Jurnal Mengajar", `TP ${state.profile.academicYear} (${state.profile.semester}) • Realisasi JP`],
      nilai: ["Nilai & Kehadiran", "Rekap • Siswa • Presensi • Ekskul • Kuis • LJK Presisi"],
      lainnya: ["Lainnya & Pengaturan", "Periode, Tema, Identitas Resmi, Ekspor Excel & Semua Alat"]
    }[state.activeTab] || [APP_NAME, "Deep Learning Fase D"];
    document.getElementById("topbar-heading").textContent = meta[0];
    document.getElementById("topbar-subtitle").textContent = meta[1];
    renderActiveTab();
  }

  function renderActiveTab() {
    const main = document.getElementById("app-main");
    if (state.activeTab === "home") renderHome(main);
    else if (state.activeTab === "perangkat") renderPerangkat(main);
    else if (state.activeTab === "jurnal") renderJurnal(main);
    else if (state.activeTab === "nilai") renderNilai(main);
    else renderLainnya(main);
  }

  /* ==================== TAB: BERANDA (BENTO, KPI, KALENDER, EDITORIAL, MITRA) ==================== */
  function sparkSvg(vals, strokeColor) {
    const max = Math.max(...vals, 1);
    const min = Math.min(...vals, 0);
    const span = Math.max(max - min, 1);
    const pts = vals.map((v, i) => {
      const x = Math.round((i / Math.max(vals.length - 1, 1)) * 54) + 1;
      const y = Math.round(20 - ((v - min) / span) * 17) + 1;
      return `${x},${y}`;
    }).join(" ");
    return `<svg class="kpi-spark" viewBox="0 0 56 22" aria-hidden="true"><polyline fill="none" stroke="${strokeColor}" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" points="${pts}" /></svg>`;
  }

  function animateKpiCounters(container) {
    if (kpiAnimatedOnce || window.matchMedia("(prefers-reduced-motion: reduce)").matches) return;
    kpiAnimatedOnce = true;
    container.querySelectorAll("[data-count-target]").forEach((el) => {
      const raw = el.dataset.countTarget;
      const target = parseFloat(raw);
      if (!isFinite(target)) return;
      const isFloat = raw.includes(".");
      const start = performance.now();
      const dur = 650;
      const step = (now) => {
        const p = Math.min(1, (now - start) / dur);
        const cur = target * (1 - Math.pow(1 - p, 3));
        el.textContent = isFloat ? cur.toFixed(1) : String(Math.round(cur));
        if (p < 1) requestAnimationFrame(step);
        else el.textContent = raw;
      };
      requestAnimationFrame(step);
    });
  }

  function renderCalendarSectionHtml() {
    const year = Number(state.calYear || new Date().getFullYear());
    const month = Number(state.calMonth ?? new Date().getMonth());
    const monthNames = ["Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember"];
    const firstDow = new Date(year, month, 1).getDay();
    const daysInMonth = new Date(year, month + 1, 0).getDate();
    const todayStr = todayIso();
    const selStr = state.calSelectedDate || todayStr;

    const eventsByDate = {};
    (state.calendarEvents || []).forEach((ev) => {
      eventsByDate[ev.dateIso] = eventsByDate[ev.dateIso] || [];
      eventsByDate[ev.dateIso].push(ev);
    });

    let cells = "";
    for (let i = 0; i < firstDow; i++) {
      cells += `<div class="cal-cell is-empty"></div>`;
    }
    for (let d = 1; d <= daysInMonth; d++) {
      const iso = `${year}-${String(month + 1).padStart(2, "0")}-${String(d).padStart(2, "0")}`;
      const evs = eventsByDate[iso] || [];
      const cls = ["cal-cell", iso === todayStr ? "is-today" : "", iso === selStr ? "is-selected" : ""].filter(Boolean).join(" ");
      const dots = evs.slice(0, 3).map((e) => `<span class="cal-dot ${e.category === "Kurikulum" ? "ok" : ""}"></span>`).join("");
      cells += `<button type="button" class="${cls}" data-cal-day="${iso}"><span>${d}</span><span class="cal-dots">${dots}</span></button>`;
    }

    const selEvents = eventsByDate[selStr] || [];
    return `
      <div class="card home-cal-card" id="home-calendar-section">
        <div class="card-row">
          <div>
            <h3>Kalender Agenda &amp; Pengumuman</h3>
            <p style="font-size:0.76rem;color:var(--text-muted);">Klik tanggal untuk melihat atau menambah agenda pembelajaran. Terhubung otomatis ke badge WA &amp; lonceng.</p>
          </div>
          <div style="display:flex;align-items:center;gap:6px;">
            <button type="button" class="btn btn-outline btn-sm" id="cal-prev" data-tip="Bulan Sebelumnya">&lsaquo;</button>
            <strong style="min-width:124px;text-align:center;font-size:0.86rem;">${monthNames[month]} ${year}</strong>
            <button type="button" class="btn btn-outline btn-sm" id="cal-next" data-tip="Bulan Berikutnya">&rsaquo;</button>
          </div>
        </div>
        <div class="cal-grid">
          ${["Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab"].map((w) => `<div class="cal-dow">${w}</div>`).join("")}
          ${cells}
        </div>
        <div class="item-card" style="background:var(--surface-variant);">
          <div class="card-row" style="flex-wrap:wrap;gap:6px;">
            <strong>Agenda Tanggal ${esc(selStr)}</strong>
            ${isPublicMode ? `<span class="badge">Hanya Baca</span>` : `<div style="display:flex;gap:6px;flex-wrap:wrap;"><button type="button" class="btn btn-outline btn-sm" id="cal-import-kaldik" data-tip="Impor 25 tanggal Kaldik Jawa Timur 2026/2027 dari SIM Sekolah Pro">Impor Kaldik Jatim</button><button type="button" class="btn btn-primary btn-sm" id="cal-add-btn">+ Tambah Agenda</button></div>`}
          </div>
          <div class="item-list">
            ${selEvents.length ? selEvents.map((e) => `
              <div class="card-row" style="padding:6px 0;border-top:1px solid var(--border);">
                <div>
                  <span class="badge">${esc(e.category)}</span>
                  <strong style="margin-left:6px;font-size:0.84rem;">${esc(e.title)}</strong>
                  <p style="font-size:0.75rem;color:var(--text-muted);">${esc(e.notes || "-")}</p>
                </div>
                ${isPublicMode ? "" : `<button type="button" class="btn btn-danger btn-sm" data-cal-del="${esc(e.id)}">Hapus</button>`}
              </div>`).join("") : `<p style="font-size:0.78rem;color:var(--text-muted);">Belum ada agenda pada tanggal ${esc(selStr)}.</p>`}
          </div>
        </div>
      </div>`;
  }

  function renderHome(el) {
    const p = state.profile;
    const readyCount = state.devices.filter((d) => d.status === "Siap").length;
    const avgScore = state.assessments.length
      ? (state.assessments.reduce((s, a) => s + Number(a.score || 0), 0) / state.assessments.length).toFixed(1)
      : "0";
    const totalJp = state.journals.reduce((s, j) => s + Number(j.jp || 0), 0);
    const onboardingDone = localStorage.getItem(ONBOARDING_KEY) === "1";

    const schedInfo = (window.SiAdminFeatures && window.SiAdminFeatures.getTodayScheduleSlots)
      ? window.SiAdminFeatures.getTodayScheduleSlots()
      : { dayName: "Hari Ini", slots: [] };
    const todaySchedHtml = `
      <div class="card">
        <div class="card-row">
          <div>
            <h3>Jadwal Mengajar Hari Ini (${esc(schedInfo.dayName)})</h3>
            <p style="font-size:0.75rem;color:var(--text-muted);">${schedInfo.slots.length ? `${schedInfo.slots.length} kelas terjadwal siap isi jurnal` : "Belum ada jam Bahasa Indonesia hari ini (atur atau impor dari JadwalPro)."}</p>
          </div>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-outline btn-sm" id="home-notif-sched">Pengingat Browser</button>
            <button type="button" class="btn btn-outline btn-sm" id="home-sync-sched">Sinkron JadwalPro</button>
          </div>
        </div>
        ${schedInfo.slots.length ? `<div class="item-list">${schedInfo.slots.map((sl, i) => `
          <div class="item-card">
            <div class="card-row">
              <div><strong>${esc(sl.classGroup)} • ${esc(sl.period)}</strong><p style="font-size:0.75rem;">${esc(sl.babHint || "Bahasa Indonesia")}</p></div>
              <div style="display:flex;gap:6px;flex-wrap:wrap;">
                <button type="button" class="btn btn-outline btn-sm" data-sched-rpp="${i}">Buka Modul</button>
                ${isPublicMode ? "" : `<button type="button" class="btn btn-primary btn-sm" data-sched-jr="${i}">+ Isi Jurnal</button>`}
              </div>
            </div>
          </div>`).join("")}</div>` : ""}
      </div>`;

    el.innerHTML = `
      <div class="tab-pane">
        <!-- Pilar 9 & 26: Parade Foto Sinar Memancar & Infinite Logo Slider Mitra (Paling Atas Halaman Utama) -->
        <div id="partner-slider-root"></div>

        <!-- Editorial 2 Kolom + Magic Border (Pilar 1 & 5) -->
        <div class="magic-card">
          <div class="magic-card-inner editorial-grid">
            <div style="display:flex;flex-direction:column;justify-content:center;gap:8px;">
              <span class="live-pill" style="align-self:flex-start;"><span class="live-dot"></span> Aktif • ${esc(p.academicYear)} (${esc(p.semester)})</span>
              <h1 class="editorial-serif gradient-text">Selamat Bertugas, ${esc(p.teacherName)}</h1>
              <p style="font-size:0.82rem;color:#BAC6D6;">${esc(p.schoolName)} — ${state.devices.length} perangkat Deep Learning siap pakai (Kelas VII, VIII, IX) terhubung ke Jurnal, Penilaian &amp; LJK Presisi.</p>
              <div style="display:flex;gap:8px;flex-wrap:wrap;margin-top:4px;">
                <button type="button" class="btn btn-primary btn-sm" id="home-open-dl">Buka 33 Perangkat Deep Learning</button>
                <button type="button" class="btn btn-outline btn-sm" id="home-export-xlsx" style="color:#7FD1AE;border-color:#7FD1AE;">Ekspor Excel (.xlsx)</button>
                <button type="button" class="btn btn-outline btn-sm" id="home-summary-png" style="color:#E0C06E;border-color:#8C7743;">Kartu Ringkasan PNG</button>
              </div>
            </div>
            <div class="mono-panel">
              <div><strong>// TELEMETRI SISTEM SIADMIN</strong></div>
              <div>MODUL_DEEP_LEARNING : ${state.devices.length} DOKUMEN</div>
              <div>PERIODE_AKTIF      : ${esc(p.academicYear)} (${esc(p.semester)})</div>
              <div>REALISASI_JP       : ${totalJp} JP (${state.journals.length} Jurnal)</div>
              <div>RATA_RATA_NILAI    : ${avgScore} (${state.assessments.length} Asesmen)</div>
              <div>KOREKSI_LJK        : TERHUBUNG (PRESISI v2.9+)</div>
              <div>MODE_AKSES         : ${isPublicMode ? "PUBLIK (READ-ONLY)" : "GURU (PENUH)"}</div>
            </div>
          </div>
        </div>

        ${!onboardingDone && !isPublicMode ? `
        <div class="card" id="onboarding-card" style="border-color:var(--secondary);">
          <div class="card-row">
            <h3>Mulai Cepat 3 Langkah</h3>
            <div style="display:flex;gap:6px;">
              <button type="button" class="btn btn-outline btn-sm" id="btn-start-tour">Tur Sorot UI</button>
              <button type="button" class="btn btn-outline btn-sm" id="btn-dismiss-onb">Sembunyikan</button>
            </div>
          </div>
          <div class="auth-features">
            <button type="button" class="item-card" data-onb-act="perangkat" style="text-align:left;cursor:pointer;font-family:inherit;width:100%;">
              <strong>1. Cek Perangkat Deep Learning</strong>
              <p>Buka tab <em>Perangkat</em> untuk mengakses CP, ATP, Prota, Promes, KKTP &amp; 18 Modul Ajar VII–IX.</p>
              <span class="badge badge-ready" style="margin-top:6px;">Buka 33 Perangkat &rarr;</span>
            </button>
            <div class="item-card" data-onb-act="jurnal" style="cursor:pointer;">
              <strong>2. Catat Jurnal &amp; Nilai/LJK</strong>
              <p>Input jurnal mengajar &amp; nilai siswa, atau pindai lewat <em>Koreksi LJK Presisi</em>.</p>
              <div style="display:flex;gap:6px;flex-wrap:wrap;margin-top:6px;">
                <button type="button" class="btn btn-primary btn-sm" data-onb-act="jurnal">Buka Jurnal</button>
                <button type="button" class="btn btn-outline btn-sm" data-onb-act="nilai">Rekap Nilai</button>
                <button type="button" class="btn btn-outline btn-sm" data-onb-act="ljk">Scan LJK</button>
              </div>
            </div>
            <div class="item-card" data-onb-act="xlsx" style="cursor:pointer;">
              <strong>3. Cetak PDF &amp; Ekspor Excel</strong>
              <p>Cetak berkop SMPN 1 Gondang, unduh <code>.xlsx</code> multi-sheet &amp; bagikan Kartu PNG.</p>
              <div style="display:flex;gap:6px;flex-wrap:wrap;margin-top:6px;">
                <button type="button" class="btn btn-primary btn-sm" data-onb-act="supervisi">Bundel PDF</button>
                <button type="button" class="btn btn-outline btn-sm" data-onb-act="xlsx">Ekspor Excel</button>
                <button type="button" class="btn btn-outline btn-sm" data-onb-act="png">Kartu PNG</button>
              </div>
            </div>
          </div>
        </div>` : ""}

        <div class="h-scroll">
          <button type="button" class="chip active" data-tool="ljk" data-tip="Buka Mesin Koreksi LJK Kamera/Foto">LJK Presisi</button>
          <button type="button" class="chip" data-tool="simpro_portal" data-tip="Buka Portal SIM Sekolah Pro Terintegrasi Bolak-Balik">SIM Sekolah Pro</button>
          <button type="button" class="chip" data-tool="simpro_2way" data-tip="Sync 2-Arah Siswa, Jurnal & LJK dengan SIM Sekolah Pro">Sync 2-Arah GAS</button>
          <button type="button" class="chip" data-tool="kaldik_jatim" data-tip="Impor 25 Libur & Kegiatan Kaldik Jatim 2026/2027 ke Kalender">Kaldik Jatim 26/27</button>
          <button type="button" class="chip" data-tool="modul_qbank" data-tip="Ekstrak & Cetak Soal PG/Esai dari 18 Modul Ajar">Bank Soal Modul</button>
          <button type="button" class="chip" data-tool="lkpd_qr" data-tip="Bagikan QR Code & Link LKPD Interaktif Siswa">LKPD QR</button>
          <button type="button" class="chip" data-tool="mojokerto_local" data-tip="Paket Pengayaan Sastra Daerah & Kearifan Lokal Mojokerto">Lokal Mojokerto</button>
          <button type="button" class="chip" data-tool="rombel_raport" data-tip="Rekap Gabungan Nilai, Presensi & P5 Serah Terima Wali Kelas">Raport Rombel</button>
          <button type="button" class="chip" data-tool="ljk_tpl" data-tip="Cetak Template LJK 20/30/40 PG">Template LJK</button>
          <button type="button" class="chip" data-tool="agenda">Agenda Proyek</button>
          <button type="button" class="chip" data-tool="portfolio">Portofolio PDF</button>
          <button type="button" class="chip" data-tool="desk_labels">Label Meja</button>
          <button type="button" class="chip" data-tool="achievements">Prestasi BI</button>
          <button type="button" class="chip" data-tool="kktp_rtl">KKTP &amp; RTL</button>
          <button type="button" class="chip" data-tool="qr_share" data-tip="Tampilkan QR Code & Link Mode Publik">QR &amp; Publik</button>
          <button type="button" class="chip" data-tool="pwa_reminders">PWA &amp; Tenggat</button>
          <button type="button" class="chip" data-tool="cloud_sync">Sync Cloud</button>
          <button type="button" class="chip" data-tool="spinner">Spinner Kelompok</button>
          <button type="button" class="chip" data-tool="seating">Denah Duduk</button>
          <button type="button" class="chip" data-tool="scoreboard">Skor Kuis</button>
          <button type="button" class="chip" data-tool="timer">Timer Kelas</button>
          <button type="button" class="chip" data-tool="kbbi">KBBI / EYD V</button>
          <button type="button" class="chip" data-tool="majas">Majas &amp; Kuis</button>
          <button type="button" class="chip" data-tool="jp">Progres JP (${totalJp} JP)</button>
          <button type="button" class="chip" data-tool="surat">Surat Resmi PDF</button>
          <button type="button" class="chip" data-tool="all_tools">Semua Alat (25+)</button>
        </div>

        <!-- Bento KPI Cards + Animated Counter + SVG Sparklines (Pilar 12 & 17) -->
        <div class="kpi-grid" id="home-kpi-grid">
          <button type="button" class="kpi-card" data-go="perangkat" data-tip="Buka tab Perangkat Ajar Deep Learning">
            <div class="kpi-top">
              <div class="kpi-val" data-count-target="${state.devices.length}">${state.devices.length}</div>
              ${sparkSvg([12, 18, 24, 28, 33, state.devices.length], "#2DD4BF")}
            </div>
            <div class="kpi-label">Perangkat Ajar</div>
            <div class="kpi-sub">${readyCount} dokumen siap pakai</div>
          </button>
          <button type="button" class="kpi-card" data-go="jurnal" data-tip="Buka Jurnal Mengajar">
            <div class="kpi-top">
              <div class="kpi-val" data-count-target="${state.journals.length}">${state.journals.length}</div>
              ${sparkSvg([2, 4, 5, 7, totalJp || 4, Math.max(state.journals.length * 2, 4)], "#E0C06E")}
            </div>
            <div class="kpi-label">Jurnal Mengajar</div>
            <div class="kpi-sub">${totalJp} JP terealisasi</div>
          </button>
          <button type="button" class="kpi-card" data-go="nilai" data-sub="siswa" data-tip="Buka Data Siswa">
            <div class="kpi-top">
              <div class="kpi-val" data-count-target="${state.students.length}">${state.students.length}</div>
              ${sparkSvg([4, 5, 6, 6, state.students.length], "#60A5FA")}
            </div>
            <div class="kpi-label">Siswa Terdaftar</div>
            <div class="kpi-sub">Lintas Kelas 7–9</div>
          </button>
          <button type="button" class="kpi-card" data-go="nilai" data-sub="rekap" data-tip="Buka Rekap Nilai & LJK">
            <div class="kpi-top">
              <div class="kpi-val" data-count-target="${avgScore}">${avgScore}</div>
              ${sparkSvg([74, 78, 82, 85, Number(avgScore) || 80], "#34D399")}
            </div>
            <div class="kpi-label">Rata-rata Nilai</div>
            <div class="kpi-sub">${state.assessments.length} asesmen terekam</div>
          </button>
        </div>

        <!-- Pilar 8: Calendar Grid 1 Bulan Interaktif tepat di bawah kartu statistik -->
        ${renderCalendarSectionHtml()}

        <!-- Jadwal Mengajar Harian Sinkron JadwalPro -->
        ${todaySchedHtml}

        <!-- Jenjang Ringkas Kelas 7, 8, 9 -->
        <div class="card">
          <div class="card-row">
            <h3>Kurikulum Merdeka Deep Learning per Jenjang</h3>
            <span class="badge badge-ready">CP BSKAP 046/H/KR/2025</span>
          </div>
          <div class="item-list">
            ${[7, 8, 9].map((g) => {
              const list = state.devices.filter((d) => Number(d.grade) === g);
              const siap = list.filter((d) => d.status === "Siap").length;
              const moduls = list.filter((d) => d.category === "Modul Ajar");
              const totJp = moduls.reduce((s, m) => s + Number(m.jp || 0), 0);
              return `
                <button type="button" class="item-card" style="text-align:left;cursor:pointer;font-family:inherit;" data-open-grade="${g}">
                  <div class="card-row">
                    <h4>Kelas ${g} (${g === 7 ? "VII" : g === 8 ? "VIII" : "IX"}) — Fase D Deep Learning</h4>
                    <span class="badge badge-ready">${siap}/${list.length} Siap • ${totJp} JP</span>
                  </div>
                  <p>CP, ATP, Prota, Promes, KKTP &amp; ${moduls.length} Modul Ajar Lengkap (${moduls.map((m) => m.code).join(", ") || "Bab 1–6"}).</p>
                </button>`;
            }).join("")}
          </div>
        </div>
      </div>`;

    animateKpiCounters(el);
    if (window.MitraShowcase && typeof window.MitraShowcase.refresh === "function") {
      setTimeout(() => window.MitraShowcase.refresh(), 50);
    }
    if (window.SiAdminFeatures && window.SiAdminFeatures.triggerScheduleBrowserReminder) {
      setTimeout(() => window.SiAdminFeatures.triggerScheduleBrowserReminder(false), 1800);
    }

    el.querySelector("#home-open-dl").addEventListener("click", () => { state.activeTab = "perangkat"; saveState(); setActiveView(); });
    const syncSchedBtn = el.querySelector("#home-sync-sched");
    if (syncSchedBtn) syncSchedBtn.addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openScheduleSyncModal());
    const notifSchedBtn = el.querySelector("#home-notif-sched");
    if (notifSchedBtn) notifSchedBtn.addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.triggerScheduleBrowserReminder(true));
    el.querySelectorAll("[data-sched-rpp]").forEach((b) => b.addEventListener("click", () => {
      const slot = schedInfo.slots[Number(b.dataset.schedRpp)];
      if (!slot) return;
      const g = String(slot.classGroup).toUpperCase().startsWith("IX") ? 9 : String(slot.classGroup).toUpperCase().startsWith("VIII") ? 8 : 7;
      state.selectedGrade = g;
      state.selectedCategory = "Modul Ajar";
      state.activeTab = "perangkat";
      saveState(); setActiveView();
    }));
    el.querySelectorAll("[data-sched-jr]").forEach((b) => b.addEventListener("click", () => {
      const slot = schedInfo.slots[Number(b.dataset.schedJr)];
      if (!slot) return;
      state.activeTab = "jurnal"; saveState(); setActiveView();
      openAddJournalModal(document.getElementById("app-main"), {
        classGroup: slot.classGroup,
        jp: slot.jp || 2,
        topic: slot.babHint || "Bahasa Indonesia",
        activity: `Pembelajaran sesuai jadwal ${slot.dayName} (${slot.period}) kelas ${slot.classGroup}.`
      });
    }));
    el.querySelector("#home-export-xlsx").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.exportAllExcelXlsx());
    el.querySelector("#home-summary-png").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openSummaryCardModal());

    const onbDismiss = el.querySelector("#btn-dismiss-onb");
    if (onbDismiss) onbDismiss.addEventListener("click", () => { localStorage.setItem(ONBOARDING_KEY, "1"); showToast("Kartu Mulai Cepat disembunyikan."); renderHome(el); });
    const onbTour = el.querySelector("#btn-start-tour");
    if (onbTour) onbTour.addEventListener("click", startSpotlightTour);
    el.querySelectorAll("[data-onb-act]").forEach((node) => node.addEventListener("click", (ev) => {
      ev.stopPropagation();
      const act = node.dataset.onbAct;
      const F = window.SiAdminFeatures;
      if (act === "perangkat" || act === "jurnal" || act === "nilai") {
        state.activeTab = act; saveState(); setActiveView();
      } else if (act === "ljk") {
        openLjkOverlay();
      } else if (act === "supervisi" && F && F.openSupervisiBundleModal) {
        F.openSupervisiBundleModal();
      } else if (act === "xlsx" && F && F.exportAllExcelXlsx) {
        F.exportAllExcelXlsx();
      } else if (act === "png" && F && F.openSummaryCardModal) {
        F.openSummaryCardModal();
      }
    }));

    // Calendar events
    el.querySelector("#cal-prev").addEventListener("click", () => {
      let m = Number(state.calMonth) - 1;
      let y = Number(state.calYear);
      if (m < 0) { m = 11; y -= 1; }
      state.calMonth = m; state.calYear = y; saveState(); renderHome(el);
    });
    el.querySelector("#cal-next").addEventListener("click", () => {
      let m = Number(state.calMonth) + 1;
      let y = Number(state.calYear);
      if (m > 11) { m = 0; y += 1; }
      state.calMonth = m; state.calYear = y; saveState(); renderHome(el);
    });
    el.querySelectorAll("[data-cal-day]").forEach((btn) => btn.addEventListener("click", () => {
      state.calSelectedDate = btn.dataset.calDay;
      saveState(); renderHome(el);
    }));
    const calAddBtn = el.querySelector("#cal-add-btn");
    if (calAddBtn) calAddBtn.addEventListener("click", () => openAddCalendarEventModal(el));
    const calKaldikBtn = el.querySelector("#cal-import-kaldik");
    if (calKaldikBtn) calKaldikBtn.addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.importKaldikJatimPreset());
    el.querySelectorAll("[data-cal-del]").forEach((b) => b.addEventListener("click", () => {
      const id = b.dataset.calDel;
      const removed = state.calendarEvents.find((x) => x.id === id);
      state.calendarEvents = state.calendarEvents.filter((x) => x.id !== id);
      saveState(); renderHome(el);
      showToast("Agenda kalender dihapus.", () => {
        if (removed) { state.calendarEvents.unshift(removed); saveState(); renderActiveTab(); }
      });
    }));

    el.querySelectorAll("[data-go]").forEach((btn) => btn.addEventListener("click", () => {
      state.activeTab = btn.dataset.go;
      if (btn.dataset.sub) state.nilaiSubTab = btn.dataset.sub;
      saveState(); setActiveView();
    }));
    el.querySelectorAll("[data-open-grade]").forEach((btn) => btn.addEventListener("click", () => {
      state.selectedGrade = Number(btn.dataset.openGrade);
      state.activeTab = "perangkat";
      saveState(); setActiveView();
    }));
    el.querySelectorAll("[data-tool]").forEach((btn) => btn.addEventListener("click", () => {
      const t = btn.dataset.tool;
      const F = window.SiAdminFeatures;
      if (t === "ljk") openLjkOverlay();
      else if (t === "simpro_portal") openSimProOverlay();
      else if (t === "qr_share") openQrPublicModal();
      else if (t === "spinner") openSpinnerModal();
      else if (t === "timer") openTimerModal();
      else if (t === "kbbi") openKbbiModal();
      else if (t === "majas") { state.activeTab = "nilai"; state.nilaiSubTab = "majas"; saveState(); setActiveView(); }
      else if (t === "jp") openJpProgressModal();
      else if (t === "surat") openLetterModal();
      else if (t === "all_tools" && F) F.openAllToolsModal();
      else if (F) F.runTool(t);
    }));
  }

  function openAddCalendarEventModal(homeEl) {
    const sel = state.calSelectedDate || todayIso();
    openModal(`
      <h3>Tambah Agenda Kalender (${esc(sel)})</h3>
      <form id="f-cal-ev" class="form-grid">
        <label class="field">Tanggal<input type="date" name="dateIso" value="${esc(sel)}" required /></label>
        <label class="field">Judul Agenda / Pengumuman<input name="title" placeholder="Contoh: Pengumpulan Tugas Puisi" required /></label>
        <label class="field">Kategori<select name="category"><option>Tugas</option><option>Ujian</option><option>Kurikulum</option><option>Kegiatan Sekolah</option></select></label>
        <label class="field">Catatan<textarea name="notes" placeholder="Rincian agenda atau kelas terkait..."></textarea></label>
        <div class="card-row">
          <button type="button" class="btn btn-outline" id="c-cal">Batal</button>
          <button type="submit" class="btn btn-primary">Simpan Agenda</button>
        </div>
      </form>`, (box) => {
      box.querySelector("#c-cal").addEventListener("click", closeModal);
      box.querySelector("#f-cal-ev").addEventListener("submit", (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        const dateIso = String(fd.get("dateIso") || sel);
        state.calendarEvents.unshift({
          id: uid("cal"),
          dateIso,
          title: String(fd.get("title") || "").trim(),
          category: String(fd.get("category") || "Tugas"),
          notes: String(fd.get("notes") || "").trim()
        });
        state.calSelectedDate = dateIso;
        saveState(); closeModal(); showToast("Agenda ditambahkan ke kalender & badge notifikasi.");
        if (homeEl) renderHome(homeEl);
      });
    });
  }

  /* ==================== TAB: PERANGKAT (33 REAL DEEP LEARNING DOCS) ==================== */
  function renderPerangkat(el) {
    const cats = ["SEMUA", "CP", "ATP", "Prota", "Promes", "KKTP", "Modul Ajar", "Asesmen"];
    const gradeList = state.devices.filter((d) => Number(d.grade) === Number(state.selectedGrade));
    const list = state.selectedCategory === "SEMUA" ? gradeList : gradeList.filter((d) => d.category === state.selectedCategory);

    const schedInfo = (window.SiAdminFeatures && window.SiAdminFeatures.getTodayScheduleSlots)
      ? window.SiAdminFeatures.getTodayScheduleSlots()
      : { dayName: "Hari Ini", slots: [] };
    const todaySchedHtml = `
      <div class="card">
        <div class="card-row">
          <div>
            <h3>Jadwal Mengajar Hari Ini (${esc(schedInfo.dayName)})</h3>
            <p style="font-size:0.75rem;color:var(--text-muted);">${schedInfo.slots.length ? `${schedInfo.slots.length} kelas terjadwal siap isi jurnal` : "Belum ada jam Bahasa Indonesia hari ini (atur atau impor dari JadwalPro)."}</p>
          </div>
          <button type="button" class="btn btn-outline btn-sm" id="home-sync-sched">Sinkron JadwalPro</button>
        </div>
        ${schedInfo.slots.length ? `<div class="item-list">${schedInfo.slots.map((sl, i) => `
          <div class="item-card">
            <div class="card-row">
              <div><strong>${esc(sl.classGroup)} • ${esc(sl.period)}</strong><p style="font-size:0.75rem;">${esc(sl.babHint || "Bahasa Indonesia")}</p></div>
              ${isPublicMode ? "" : `<button type="button" class="btn btn-primary btn-sm" data-sched-jr="${i}">+ Isi Jurnal</button>`}
            </div>
          </div>`).join("")}</div>` : ""}
      </div>`;

    el.innerHTML = `
      <div class="tab-pane">
        <div class="segmented">
          ${[7, 8, 9].map((g) => `<button type="button" class="seg-btn ${Number(state.selectedGrade) === g ? "active" : ""}" data-grade="${g}">Kelas ${g}</button>`).join("")}
        </div>
        <div class="h-scroll">
          ${cats.map((c) => `<button type="button" class="chip ${state.selectedCategory === c ? "active" : ""}" data-cat="${esc(c)}">${esc(c === "SEMUA" ? "Semua (" + gradeList.length + ")" : c)}</button>`).join("")}
        </div>
        <div class="card-row">
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            ${isPublicMode ? "" : `<button type="button" class="btn btn-primary btn-sm" id="btn-add-device">+ Tambah Perangkat</button>`}
            ${isPublicMode ? "" : `<button type="button" class="btn btn-outline btn-sm" id="btn-sync-dl">Sinkron 33 Dokumen DL</button>`}
            <button type="button" class="btn btn-outline btn-sm" id="btn-mod-progress">Progres 18 Modul</button>
          </div>
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            <button type="button" class="btn btn-outline btn-sm" id="btn-xlsx-devices">Ekspor Excel (.xlsx)</button>
            <button type="button" class="btn btn-outline btn-sm" id="btn-print-devices">Cetak PDF Kelas ${state.selectedGrade}</button>
          </div>
        </div>
        <div class="item-list">
          ${list.length ? list.map((d) => `
            <div class="item-card">
              <div class="card-row">
                <span class="badge">${esc(d.category)} • ${esc(d.code)}</span>
                <div style="display:flex;gap:6px;align-items:center;">
                  ${d.semester ? `<span class="badge">${esc(d.semester)}</span>` : ""}
                  <span class="badge ${d.status === "Siap" ? "badge-ready" : "badge-draft"}">${esc(d.status)}</span>
                </div>
              </div>
              <h4>${esc(d.title)}</h4>
              <p>${esc(d.element || "")} • ${Number(d.jp || 0)} JP${d.meetings ? " (" + d.meetings + " Pertemuan)" : ""}</p>
              <p style="font-size:0.77rem;">${esc((d.notes || "").slice(0, 170))}${(d.notes || "").length > 170 ? "..." : ""}</p>
              <div class="card-row" style="justify-content:flex-start;">
                <button type="button" class="btn btn-primary btn-sm" data-view-dev="${esc(d.id)}">Buka &amp; Cetak Dokumen</button>
                ${isPublicMode ? "" : `<button type="button" class="btn btn-outline btn-sm" data-toggle-dev="${esc(d.id)}">${d.status === "Siap" ? "Tandai Draf" : "Tandai Siap"}</button>`}
                ${isPublicMode ? "" : `<button type="button" class="btn btn-danger btn-sm" data-del-dev="${esc(d.id)}">Hapus</button>`}
              </div>
            </div>`).join("") : `
            <div class="empty-state">
              <strong>Belum ada perangkat pada filter "${esc(state.selectedCategory)}"</strong>
              <p style="font-size:0.8rem;">Klik Tambah Perangkat atau sinkronkan 33 dokumen Deep Learning bawaan.</p>
              ${isPublicMode ? "" : `<button type="button" class="btn btn-primary btn-sm" id="empty-sync-dl">Muat 33 Perangkat Deep Learning</button>`}
            </div>`}
        </div>
      </div>`;

    el.querySelectorAll("[data-grade]").forEach((b) => b.addEventListener("click", () => {
      state.selectedGrade = Number(b.dataset.grade); saveState(); renderPerangkat(el);
    }));
    el.querySelectorAll("[data-cat]").forEach((b) => b.addEventListener("click", () => {
      state.selectedCategory = b.dataset.cat; saveState(); renderPerangkat(el);
    }));
    el.querySelectorAll("[data-view-dev]").forEach((b) => b.addEventListener("click", () => {
      const target = state.devices.find((x) => x.id === b.dataset.viewDev);
      if (target) openDeviceDetailModal(target, el);
    }));
    el.querySelectorAll("[data-toggle-dev]").forEach((b) => b.addEventListener("click", () => {
      const target = state.devices.find((x) => x.id === b.dataset.toggleDev);
      if (target) target.status = target.status === "Siap" ? "Draf" : "Siap";
      saveState();
      if (state.devices.every((x) => x.status === "Siap") && window.SiAdminFeatures) {
        window.SiAdminFeatures.launchConfetti();
      }
      renderPerangkat(el);
    }));
    el.querySelectorAll("[data-del-dev]").forEach((b) => b.addEventListener("click", () => {
      const idx = state.devices.findIndex((x) => x.id === b.dataset.delDev);
      if (idx < 0) return;
      const removed = state.devices[idx];
      state.devices.splice(idx, 1);
      saveState(); renderPerangkat(el);
      showToast(`Perangkat ${removed.code} dihapus.`, () => {
        state.devices.splice(idx, 0, removed);
        saveState(); renderPerangkat(el);
      });
    }));

    const addBtn = el.querySelector("#btn-add-device");
    if (addBtn) addBtn.addEventListener("click", () => openAddDeviceModal(el));
    const syncBtn = el.querySelector("#btn-sync-dl") || el.querySelector("#empty-sync-dl");
    if (syncBtn) syncBtn.addEventListener("click", () => {
      state.devices = mergeDeepLearningIntoDevices(state.devices);
      saveState(); renderPerangkat(el);
      if (window.SiAdminFeatures) window.SiAdminFeatures.launchConfetti();
      showToast("33 Dokumen Deep Learning Kelas VII–IX berhasil disinkronkan!");
    });
    el.querySelector("#btn-xlsx-devices").addEventListener("click", () => {
      if (window.SiAdminFeatures) window.SiAdminFeatures.exportAllExcelXlsx();
    });
    const mpBtn = el.querySelector("#btn-mod-progress");
    if (mpBtn) mpBtn.addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openModuleProgressModal(state.selectedGrade));
    el.querySelector("#btn-print-devices").addEventListener("click", () => {
      const rows = list.map((d, i) => `<tr><td>${i + 1}</td><td>${esc(d.category)}</td><td>${esc(d.code)}</td><td>${esc(d.title)}</td><td>${Number(d.jp || 0)}</td><td>${esc(d.status)}</td></tr>`).join("");
      triggerOfficialPrint(
        `DAFTAR PERANGKAT AJAR DEEP LEARNING BAHASA INDONESIA KELAS ${state.selectedGrade}`,
        `<table class="print-table"><thead><tr><th>No</th><th>Jenis</th><th>Kode</th><th>Judul</th><th>JP</th><th>Status</th></tr></thead><tbody>${rows}</tbody></table>`
      );
    });
  }

  function renderDeviceBodyHtml(d) {
    if (d.dlType === "atp" && Array.isArray(d.rows)) {
      return `
        <div class="dl-table-wrap" style="max-height:48vh;">
          <table class="dl-table">
            <thead><tr><th>No</th><th>Bab</th><th>Alur Tujuan Pembelajaran (ATP)</th><th>Materi Pokok</th></tr></thead>
            <tbody>${d.rows.map((r, i) => `<tr><td>${i + 1}</td><td><strong>${esc(r.bab)}</strong></td><td>${esc(r.tp)}</td><td>${esc(r.materi)}</td></tr>`).join("")}</tbody>
          </table>
        </div>`;
    }
    if (d.dlType === "prota" && Array.isArray(d.babSummary)) {
      const tot = d.babSummary.reduce((s, b) => s + Number(b.jp || 0), 0);
      return `
        <div class="dl-table-wrap" style="margin-bottom:10px;">
          <table class="dl-table">
            <thead><tr><th>Bab / Unit Pembelajaran</th><th>Semester</th><th>Pertemuan</th><th>Alokasi JP</th></tr></thead>
            <tbody>
              ${d.babSummary.map((b) => `<tr><td><strong>${esc(b.bab)}</strong></td><td>${esc(b.semester)}</td><td>${b.meetings} Pertemuan</td><td>${b.jp} JP</td></tr>`).join("")}
              <tr><th colspan="3">TOTAL ALOKASI WAKTU TAHUNAN</th><th>${tot} JP</th></tr>
            </tbody>
          </table>
        </div>
        ${Array.isArray(d.rows) ? `<div class="dl-table-wrap" style="max-height:36vh;"><table class="dl-table"><thead><tr><th>No</th><th>Bab</th><th>Tujuan Pembelajaran</th><th>Materi</th></tr></thead><tbody>${d.rows.map((r, i) => `<tr><td>${i + 1}</td><td>${esc(r.bab)}</td><td>${esc(r.tp)}</td><td>${esc(r.materi)}</td></tr>`).join("")}</tbody></table></div>` : ""}`;
    }
    if (d.dlType === "promes" && d.promes) {
      const checks = (state.promesChecks && state.promesChecks[d.id]) || {};
      const m1 = ["Jul", "Agu", "Sep", "Okt", "Nov", "Des"];
      const m2 = ["Jan", "Feb", "Mar", "Apr", "Mei", "Jun"];
      const mkMatrix = (arr, semKey, months) => {
        const hdrMonths = months.map((mn) => `<th colspan="4" style="text-align:center;">${mn}</th>`).join("");
        const hdrWeeks = months.map(() => [1, 2, 3, 4].map((w) => `<th style="text-align:center;font-size:0.65rem;padding:4px 3px;">${w}</th>`).join("")).join("");
        const rowsHtml = arr.map((r, i) => {
          const rowKey = `${semKey}_${i}`;
          const rowSel = Array.isArray(checks[rowKey]) ? checks[rowKey] : [];
          const cells = Array.from({ length: 24 }, (_, wi) => {
            const on = rowSel.includes(wi);
            return `<td style="text-align:center;padding:3px;cursor:${isPublicMode ? "default" : "pointer"};background:${on ? "var(--ready-bg)" : "transparent"};color:${on ? "var(--ready-fg)" : "var(--text-muted)"};font-weight:800;" data-pm-doc="${esc(d.id)}" data-pm-rk="${rowKey}" data-pm-wi="${wi}">${on ? "✓" : "·"}</td>`;
          }).join("");
          return `<tr><td>${i + 1}</td><td style="min-width:110px;"><strong>${esc(r.bab)}</strong></td><td style="min-width:220px;">${esc(r.tp)}</td>${cells}</tr>`;
        }).join("");
        return `<div class="dl-table-wrap" style="max-height:30vh;margin-bottom:10px;"><table class="dl-table"><thead><tr><th rowspan="2">No</th><th rowspan="2">Bab</th><th rowspan="2">Alur &amp; Tujuan Pembelajaran</th>${hdrMonths}</tr><tr>${hdrWeeks}</tr></thead><tbody>${rowsHtml}</tbody></table></div>`;
      };
      return `
        <div class="card-row" style="margin-bottom:6px;">
          <span style="font-size:0.78rem;color:var(--text-muted);">Ketuk kotak minggu (1–4) untuk menandai jadwal efektif (✓) per TP.</span>
          ${isPublicMode ? "" : `<button type="button" class="btn btn-outline btn-sm" data-pm-auto="${esc(d.id)}">Isi Otomatis Minggu Efektif</button>`}
        </div>
        <h4 style="margin-top:4px;">Semester I (Ganjil — Juli s.d. Desember)</h4>
        ${mkMatrix(d.promes.ganjil || [], "g1", m1)}
        <h4>Semester II (Genap — Januari s.d. Juni)</h4>
        ${mkMatrix(d.promes.genap || [], "g2", m2)}`;
    }
    if (d.dlType === "kktp" && Array.isArray(d.rows)) {
      return `
        <p style="font-size:0.78rem;color:var(--text-muted);">Skala Interval KKTP: <strong>0–40%</strong> (Remedial Menyeluruh) • <strong>41–65%</strong> (Remedial Bagian) • <strong>66–85%</strong> (Tuntas) • <strong>86–100%</strong> (Pengayaan).</p>
        <div class="dl-table-wrap" style="max-height:46vh;">
          <table class="dl-table">
            <thead><tr><th>No</th><th>Bab</th><th>Kriteria / Tujuan Pembelajaran</th><th>Tuntas (&ge;66%)</th></tr></thead>
            <tbody>${d.rows.map((r, i) => `<tr><td>${i + 1}</td><td><strong>${esc(r.bab)}</strong></td><td>${esc(r.tp)}</td><td>&ge; 75 (Tuntas)</td></tr>`).join("")}</tbody>
          </table>
        </div>`;
    }
    return `<div class="dl-pre">${esc(d.fullText || d.notes || "Tidak ada rincian teks.")}</div>`;
  }

  function buildPrintableDeviceHtml(d) {
    if (d.dlType === "atp" && Array.isArray(d.rows)) {
      return `<table class="print-table"><thead><tr><th>No</th><th>Bab</th><th>Alur Tujuan Pembelajaran</th><th>Materi Pokok</th></tr></thead><tbody>${d.rows.map((r, i) => `<tr><td>${i + 1}</td><td>${esc(r.bab)}</td><td>${esc(r.tp)}</td><td>${esc(r.materi)}</td></tr>`).join("")}</tbody></table>`;
    }
    if (d.dlType === "prota" && Array.isArray(d.babSummary)) {
      const sum = `<table class="print-table"><thead><tr><th>Bab</th><th>Semester</th><th>Pertemuan</th><th>JP</th></tr></thead><tbody>${d.babSummary.map((b) => `<tr><td>${esc(b.bab)}</td><td>${esc(b.semester)}</td><td>${b.meetings}</td><td>${b.jp} JP</td></tr>`).join("")}</tbody></table>`;
      const det = Array.isArray(d.rows) ? `<h4 style="margin-top:12px;">Rincian TP Tahunan</h4><table class="print-table"><thead><tr><th>No</th><th>Bab</th><th>Alur Tujuan Pembelajaran</th><th>Materi</th></tr></thead><tbody>${d.rows.map((r, i) => `<tr><td>${i + 1}</td><td>${esc(r.bab)}</td><td>${esc(r.tp)}</td><td>${esc(r.materi)}</td></tr>`).join("")}</tbody></table>` : "";
      return sum + det;
    }
    if (d.dlType === "promes" && d.promes) {
      const checks = (state.promesChecks && state.promesChecks[d.id]) || {};
      const m1 = ["Jul", "Agu", "Sep", "Okt", "Nov", "Des"];
      const m2 = ["Jan", "Feb", "Mar", "Apr", "Mei", "Jun"];
      const mkPrintMatrix = (arr, semKey, months) => {
        const hm = months.map((mn) => `<th colspan="4" style="text-align:center;">${mn}</th>`).join("");
        const hw = months.map(() => [1, 2, 3, 4].map((w) => `<th style="text-align:center;font-size:8px;padding:2px;">${w}</th>`).join("")).join("");
        const rows = arr.map((r, i) => {
          const rowSel = Array.isArray(checks[`${semKey}_${i}`]) ? checks[`${semKey}_${i}`] : [];
          const cells = Array.from({ length: 24 }, (_, wi) => `<td style="text-align:center;padding:2px;font-size:9px;">${rowSel.includes(wi) ? "✓" : ""}</td>`).join("");
          return `<tr><td>${i + 1}</td><td>${esc(r.bab)}</td><td>${esc(r.tp)}</td>${cells}</tr>`;
        }).join("");
        return `<table class="print-table"><thead><tr><th rowspan="2">No</th><th rowspan="2">Bab</th><th rowspan="2">Alur &amp; Tujuan Pembelajaran</th>${hm}</tr><tr>${hw}</tr></thead><tbody>${rows}</tbody></table>`;
      };
      return `<h4>Semester I (Ganjil)</h4>${mkPrintMatrix(d.promes.ganjil || [], "g1", m1)}<h4 style="margin-top:12px;">Semester II (Genap)</h4>${mkPrintMatrix(d.promes.genap || [], "g2", m2)}`;
    }
    if (d.dlType === "kktp" && Array.isArray(d.rows)) {
      return `<table class="print-table"><thead><tr><th>No</th><th>Bab</th><th>Tujuan Pembelajaran</th><th>0–40%</th><th>41–65%</th><th>66–85%</th><th>86–100%</th></tr></thead><tbody>${d.rows.map((r, i) => `<tr><td>${i + 1}</td><td>${esc(r.bab)}</td><td>${esc(r.tp)}</td><td>Remedial All</td><td>Remedial Sebagian</td><td>Tuntas</td><td>Pengayaan</td></tr>`).join("")}</tbody></table>`;
    }
    return `<div style="white-space:pre-line;font-size:11px;line-height:1.55;">${esc(d.fullText || d.notes || "")}</div>`;
  }

  function openDeviceDetailModal(d, containerEl) {
    openModal(`
      <div class="card-row">
        <span class="badge">${esc(d.category)} • ${esc(d.code)} • Kelas ${d.grade}</span>
        <span class="badge ${d.status === "Siap" ? "badge-ready" : "badge-draft"}">${esc(d.status)} • ${Number(d.jp || 0)} JP</span>
      </div>
      <h3>${esc(d.title)}</h3>
      <p style="font-size:0.78rem;color:var(--text-muted);">${esc(d.bab || "")} • ${esc(d.element || "")}</p>
      ${renderDeviceBodyHtml(d)}
      <div class="card-row" style="margin-top:4px;">
        <div style="display:flex;gap:6px;flex-wrap:wrap;">
          <button type="button" class="btn btn-primary btn-sm" id="dev-print-one">Cetak PDF Resmi</button>
          <button type="button" class="btn btn-outline btn-sm" id="dev-word-one">Unduh Word (.doc)</button>
          ${d.category === "Modul Ajar" ? `<button type="button" class="btn btn-outline btn-sm" id="dev-present-one" style="color:#5EEAD4;border-color:#5EEAD4;">Mode Presentasi LCD</button>` : ""}
          ${d.category === "Modul Ajar" ? `<button type="button" class="btn btn-outline btn-sm" id="dev-rpp1-one" style="color:#7FD1AE;border-color:#7FD1AE;">Ringkas RPP 1-Hal &amp; LKPD</button>` : ""}
          ${d.category === "Modul Ajar" ? `<button type="button" class="btn btn-outline btn-sm" id="dev-qbank-one" style="color:var(--secondary);border-color:var(--secondary);">Ambil Soal Modul Ini</button>` : ""}
          ${isPublicMode ? "" : `<button type="button" class="btn btn-outline btn-sm" id="dev-edit-one">Edit Catatan / Isi</button>`}
        </div>
        <button type="button" class="btn btn-outline btn-sm" id="dev-close-one">Tutup</button>
      </div>`, (box) => {
      const bindPromesEvents = () => {
        box.querySelectorAll("[data-pm-wi]").forEach((td) => td.addEventListener("click", () => {
          if (isPublicMode) return;
          const docId = td.dataset.pmDoc;
          const rk = td.dataset.pmRk;
          const wi = Number(td.dataset.pmWi);
          state.promesChecks = state.promesChecks || {};
          state.promesChecks[docId] = state.promesChecks[docId] || {};
          const arr = Array.isArray(state.promesChecks[docId][rk]) ? state.promesChecks[docId][rk] : [];
          const pos = arr.indexOf(wi);
          if (pos >= 0) arr.splice(pos, 1); else arr.push(wi);
          state.promesChecks[docId][rk] = arr;
          saveState();
          openDeviceDetailModal(d, containerEl);
        }));
        const autoBtn = box.querySelector("[data-pm-auto]");
        if (autoBtn) autoBtn.addEventListener("click", () => {
          state.promesChecks = state.promesChecks || {};
          const map = {};
          const fill = (arr, semKey) => {
            const total = Math.max(1, arr.length);
            arr.forEach((_, idx) => {
              const slot = Math.min(18, Math.floor((idx / total) * 18));
              map[`${semKey}_${idx}`] = [slot, Math.min(19, slot + 1)];
            });
          };
          fill(d.promes.ganjil || [], "g1");
          fill(d.promes.genap || [], "g2");
          state.promesChecks[d.id] = map;
          saveState();
          showToast("Matriks minggu efektif Promes terisi otomatis!");
          openDeviceDetailModal(d, containerEl);
        });
      };
      if (d.dlType === "promes") bindPromesEvents();
      const presentBtn = box.querySelector("#dev-present-one");
      if (presentBtn) presentBtn.addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openPresentationModeModal(d));
      const rpp1Btn = box.querySelector("#dev-rpp1-one");
      if (rpp1Btn) rpp1Btn.addEventListener("click", () => openOnePageRppModal(d));
      const qBankBtn = box.querySelector("#dev-qbank-one");
      if (qBankBtn) qBankBtn.addEventListener("click", () => {
        if (window.SiAdminFeatures && window.SiAdminFeatures.openModulQuestionBankModal) {
          window.SiAdminFeatures.openModulQuestionBankModal(d.grade, d.code);
        }
      });
      box.querySelector("#dev-close-one").addEventListener("click", closeModal);
      box.querySelector("#dev-print-one").addEventListener("click", () => {
        closeModal();
        triggerOfficialPrint(d.title.toUpperCase(), buildPrintableDeviceHtml(d));
      });
      box.querySelector("#dev-word-one").addEventListener("click", () => {
        const p = state.profile;
        const yr = new Date().getFullYear();
        const htmlDoc = `<html><head><meta charset="utf-8"><style>body{font-family:Calibri,Arial,sans-serif;font-size:11pt;}table{width:100%;border-collapse:collapse;}th,td{border:1px solid #666;padding:5px;text-align:left;}th{background:#EAEFF6;}</style></head><body><h3 style="text-align:center;">${esc(p.governmentName)} — ${esc(p.departmentName)}<br>${esc(p.schoolName)}</h3><hr><h2 style="text-align:center;">${esc(d.title)}</h2>${buildPrintableDeviceHtml(d)}<p style="margin-top:24px;">Mengetahui Kepala ${esc(p.schoolName)}: <strong>${esc(p.principalName)}</strong> (NIP. ${esc(p.principalNip)}) | Guru: <strong>${esc(p.teacherName)}</strong> (NIP. ${esc(p.teacherNip)})</p><p style="font-size:9pt;color:#555;">${APP_NAME} by ${DEVELOPER} @${yr} • Waktu Unduh: ${esc(nowStampId())}</p></body></html>`;
        downloadText(`${d.code}_Kelas${d.grade}_DeepLearning.doc`, "\uFEFF" + htmlDoc, "application/msword");
        showToast(`Dokumen Word ${d.code} diunduh.`);
      });
      const editBtn = box.querySelector("#dev-edit-one");
      if (editBtn) editBtn.addEventListener("click", () => {
        openModal(`
          <h3>Edit Perangkat: ${esc(d.code)}</h3>
          <form id="f-edit-dev" class="form-grid">
            <label class="field">Judul Dokumen<input name="title" value="${esc(d.title)}" required /></label>
            <div class="form-grid cols-2">
              <label class="field">Alokasi JP<input name="jp" type="number" min="1" value="${Number(d.jp || 0)}" required /></label>
              <label class="field">Status<select name="status"><option value="Siap" ${d.status === "Siap" ? "selected" : ""}>Siap</option><option value="Draf" ${d.status === "Draf" ? "selected" : ""}>Draf</option></select></label>
            </div>
            <label class="field">Ringkasan<textarea name="notes">${esc(d.notes || "")}</textarea></label>
            ${d.fullText !== undefined ? `<label class="field">Isi Lengkap Dokumen<textarea name="fullText" rows="10">${esc(d.fullText || "")}</textarea></label>` : ""}
            <div class="card-row">
              <button type="button" class="btn btn-outline" id="ed-cancel">Batal</button>
              <button type="submit" class="btn btn-primary">Simpan Perubahan</button>
            </div>
          </form>`, (eb) => {
          eb.querySelector("#ed-cancel").addEventListener("click", closeModal);
          eb.querySelector("#f-edit-dev").addEventListener("submit", (ev) => {
            ev.preventDefault();
            const fd = new FormData(ev.target);
            d.title = String(fd.get("title")).trim();
            d.jp = Number(fd.get("jp")) || d.jp;
            d.status = String(fd.get("status"));
            d.notes = String(fd.get("notes")).trim();
            if (fd.has("fullText")) d.fullText = String(fd.get("fullText"));
            saveState(); closeModal(); showToast("Perangkat diperbarui.");
            if (containerEl) renderPerangkat(containerEl);
          });
        }, { wide: true });
      });
    }, { wide: true });
  }

  function openOnePageRppModal(d) {
    const raw = String(d.fullText || d.notes || "");
    const lines = raw.split(/\r?\n/).map((l) => l.trim()).filter(Boolean);
    const extractBlock = (startRx, endRx, maxLines) => {
      const i0 = lines.findIndex((l) => startRx.test(l));
      if (i0 < 0) return [];
      const out = [];
      for (let i = i0 + 1; i < lines.length && out.length < (maxLines || 16); i++) {
        if (endRx && endRx.test(lines[i])) break;
        out.push(lines[i]);
      }
      return out;
    };
    const tpLines = extractBlock(/TUJUAN PEMBELAJARAN/i, /TOPIK PEMBELAJARAN|KERANGKA|LANGKAH/i, 12);
    const stepLines = extractBlock(/LANGKAH-LANGKAH PEMBELAJARAN/i, /ASESMEN PEMBELAJARAN|PENGAYAAN|GLOSARIUM/i, 22);
    const asesLines = extractBlock(/ASESMEN PEMBELAJARAN/i, /PENGAYAAN|GLOSARIUM|Contoh Tes/i, 12);

    openModal(`
      <h3>Ringkas RPP 1-Halaman &amp; LKPD (${esc(d.code)})</h3>
      <p style="font-size:0.76rem;color:var(--text-muted);">Ekstrak otomatis komponen inti Modul Ajar Deep Learning untuk cetak ringkas 1 halaman atau lembar LKPD kelas.</p>
      <div class="form-grid">
        <label class="field">Tujuan Pembelajaran Inti<textarea id="rpp1-tp" rows="4">${esc(tpLines.join("\n") || d.notes || "")}</textarea></label>
        <label class="field">Ringkasan Langkah Mindful • Meaningful • Joyful<textarea id="rpp1-steps" rows="5">${esc(stepLines.join("\n") || "Pendahuluan (Mindful), Kegiatan Inti Berdiferensiasi (Meaningful), Refleksi & Apresiasi (Joyful).")}</textarea></label>
        <label class="field">Asesmen &amp; Instruksi LKPD Siswa<textarea id="rpp1-lkpd" rows="4">${esc(asesLines.join("\n") || "1. Analisis teks sesuai Bab.\n2. Diskusikan dalam kelompok.\n3. Presentasikan hasil karya dan refleksi.")}</textarea></label>
      </div>
      <div class="card-row">
        <button type="button" class="btn btn-outline btn-sm" id="rpp1-close">Tutup</button>
        <div style="display:flex;gap:8px;flex-wrap:wrap;">
          <button type="button" class="btn btn-outline btn-sm" id="rpp1-print-lkpd">Cetak LKPD Siswa (PDF)</button>
          <button type="button" class="btn btn-primary btn-sm" id="rpp1-print-rpp">Cetak RPP 1-Halaman (PDF)</button>
        </div>
      </div>`, (m) => {
      m.querySelector("#rpp1-close").addEventListener("click", closeModal);
      m.querySelector("#rpp1-print-rpp").addEventListener("click", () => {
        const tp = m.querySelector("#rpp1-tp").value;
        const stp = m.querySelector("#rpp1-steps").value;
        const as = m.querySelector("#rpp1-lkpd").value;
        closeModal();
        triggerOfficialPrint(`RPP / MODUL AJAR RINGKAS 1 HALAMAN — ${d.code}`, `
          <table class="print-table" style="margin-bottom:8px;">
            <tbody>
              <tr><td style="width:24%;"><strong>Mata Pelajaran</strong></td><td>Bahasa Indonesia (Kurikulum Merdeka Deep Learning)</td><td style="width:18%;"><strong>Kelas / Sem</strong></td><td>Kelas ${d.grade} / ${esc(d.semester || state.profile.semester)}</td></tr>
              <tr><td><strong>Bab / Materi</strong></td><td>${esc(d.bab || d.title)}</td><td><strong>Alokasi Waktu</strong></td><td>${Number(d.jp || 0)} JP (${d.meetings || 4} Pertemuan)</td></tr>
            </tbody>
          </table>
          <h4 style="margin:6px 0 3px;color:#1B365D;">A. Tujuan Pembelajaran</h4>
          <div style="white-space:pre-line;font-size:10.5px;border:1px solid #bbb;padding:7px;border-radius:5px;">${esc(tp)}</div>
          <h4 style="margin:8px 0 3px;color:#1B365D;">B. Langkah Pembelajaran Berdiferensiasi (Mindful • Meaningful • Joyful)</h4>
          <div style="white-space:pre-line;font-size:10.5px;border:1px solid #bbb;padding:7px;border-radius:5px;">${esc(stp)}</div>
          <h4 style="margin:8px 0 3px;color:#1B365D;">C. Asesmen &amp; Refleksi</h4>
          <div style="white-space:pre-line;font-size:10.5px;border:1px solid #bbb;padding:7px;border-radius:5px;">${esc(as)}</div>`);
      });
      m.querySelector("#rpp1-print-lkpd").addEventListener("click", () => {
        const tp = m.querySelector("#rpp1-tp").value;
        const lkpd = m.querySelector("#rpp1-lkpd").value;
        closeModal();
        triggerOfficialPrint(`LEMBAR KERJA PESERTA DIDIK (LKPD) — ${d.code}`, `
          <div style="border:1px solid #1B365D;padding:8px;font-size:11px;margin-bottom:10px;">
            <div>Nama / Kelompok : ________________________________________ &nbsp;&nbsp; Kelas : __________ &nbsp;&nbsp; Tanggal : ____________</div>
            <div style="margin-top:4px;">Topik : <strong>${esc(d.bab || d.title)}</strong></div>
          </div>
          <h4 style="color:#1B365D;">Tujuan Kegiatan</h4>
          <div style="white-space:pre-line;font-size:11px;margin-bottom:8px;">${esc(tp)}</div>
          <h4 style="color:#1B365D;">Petunjuk &amp; Tugas Siswa</h4>
          <div style="white-space:pre-line;font-size:11px;border:1px solid #999;padding:10px;border-radius:6px;margin-bottom:10px;">${esc(lkpd)}</div>
          <h4 style="color:#1B365D;">Lembar Jawaban / Hasil Diskusi</h4>
          <div style="border:1px solid #999;border-radius:6px;height:180px;padding:8px;"></div>`, true);
      });
    }, { wide: true });
  }

  function openAddDeviceModal(containerEl) {
    openModal(`
      <h3>Tambah Perangkat Kelas ${state.selectedGrade}</h3>
      <form id="f-dev" class="form-grid">
        <label class="field">Jenis Dokumen<select name="category"><option>CP</option><option>ATP</option><option>Prota</option><option>Promes</option><option>KKTP</option><option selected>Modul Ajar</option><option>Asesmen</option></select></label>
        <div class="form-grid cols-2">
          <label class="field">Kode<input name="code" value="MA-${state.selectedGrade}.X" required /></label>
          <label class="field">Alokasi JP<input name="jp" type="number" min="1" value="12" required /></label>
        </div>
        <label class="field">Judul Perangkat<input name="title" placeholder="Contoh: Modul Ajar Teks Puisi" required /></label>
        <label class="field">Elemen CP<input name="element" value="Membaca & Menulis" /></label>
        <label class="field">Isi / Ringkasan<textarea name="notes" rows="5" placeholder="Tujuan pembelajaran, materi pokok, kerangka Deep Learning..."></textarea></label>
        <div class="card-row">
          <button type="button" class="btn btn-outline" id="c-dev">Batal</button>
          <button type="submit" class="btn btn-primary">Simpan Perangkat</button>
        </div>
      </form>`, (box) => {
      box.querySelector("#c-dev").addEventListener("click", closeModal);
      box.querySelector("#f-dev").addEventListener("submit", (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        const notes = String(fd.get("notes")).trim();
        state.devices.unshift({
          id: uid("d"),
          grade: state.selectedGrade,
          category: String(fd.get("category")),
          code: String(fd.get("code")).trim(),
          title: String(fd.get("title")).trim(),
          element: String(fd.get("element")).trim(),
          jp: Number(fd.get("jp")) || 0,
          status: "Siap",
          notes,
          fullText: notes
        });
        saveState(); closeModal(); showToast("Perangkat ajar tersimpan."); renderPerangkat(containerEl);
      });
    });
  }

  /* ==================== TAB: JURNAL ==================== */
  function renderJurnal(el) {
    const totalJp = state.journals.reduce((s, j) => s + Number(j.jp || 0), 0);
    const schedInfo = (window.SiAdminFeatures && window.SiAdminFeatures.getTodayScheduleSlots)
      ? window.SiAdminFeatures.getTodayScheduleSlots()
      : { dayName: "Hari Ini", slots: [] };
    const todaySchedHtml = `
      <div class="card">
        <div class="card-row">
          <div>
            <h3>Jadwal Mengajar Hari Ini (${esc(schedInfo.dayName)})</h3>
            <p style="font-size:0.75rem;color:var(--text-muted);">${schedInfo.slots.length ? `${schedInfo.slots.length} kelas terjadwal siap isi jurnal` : "Belum ada jam Bahasa Indonesia hari ini (atur atau impor dari JadwalPro)."}</p>
          </div>
          <button type="button" class="btn btn-outline btn-sm" id="home-sync-sched">Sinkron JadwalPro</button>
        </div>
        ${schedInfo.slots.length ? `<div class="item-list">${schedInfo.slots.map((sl, i) => `
          <div class="item-card">
            <div class="card-row">
              <div><strong>${esc(sl.classGroup)} • ${esc(sl.period)}</strong><p style="font-size:0.75rem;">${esc(sl.babHint || "Bahasa Indonesia")}</p></div>
              ${isPublicMode ? "" : `<button type="button" class="btn btn-primary btn-sm" data-sched-jr="${i}">+ Isi Jurnal</button>`}
            </div>
          </div>`).join("")}</div>` : ""}
      </div>`;

    el.innerHTML = `
      <div class="tab-pane">
        <div class="card">
          <div class="card-row">
            <div>
              <h3>Jurnal Mengajar Harian (${esc(state.profile.academicYear)} • ${esc(state.profile.semester)})</h3>
              <p style="font-size:0.78rem;color:var(--text-muted);">${state.journals.length} pertemuan • Total realisasi ${totalJp} JP</p>
            </div>
            <div style="display:flex;gap:8px;flex-wrap:wrap;">
              ${isPublicMode ? "" : `<button type="button" class="btn btn-primary btn-sm" id="btn-add-journal">+ Isi Jurnal</button>`}
              <button type="button" class="btn btn-outline btn-sm" id="btn-print-journal">Cetak PDF</button>
            </div>
          </div>
        </div>
        <div class="item-list">
          ${state.journals.length ? state.journals.map((j) => `
            <div class="item-card">
              <div class="card-row">
                <span class="badge">${esc(j.classGroup)} • ${esc(j.period)}</span>
                <span style="font-size:0.74rem;color:var(--text-muted);">${esc(j.date)}</span>
              </div>
              <h4>${esc(j.topic)}</h4>
              <p>${esc(j.activity)}</p>
              <p><strong>Absensi:</strong> ${esc(j.absent || "Nihil")} • <strong>Refleksi:</strong> ${esc(j.reflection || "-")}</p>
              ${isPublicMode ? "" : `<div><button type="button" class="btn btn-danger btn-sm" data-del-jr="${esc(j.id)}">Hapus</button></div>`}
            </div>`).join("") : `
            <div class="empty-state">
              <strong>Belum ada jurnal mengajar pada periode ini</strong>
              <p style="font-size:0.8rem;">Catat pertemuan harian Anda untuk memantau realisasi JP terhadap Prota/Promes.</p>
              ${isPublicMode ? "" : `<button type="button" class="btn btn-primary btn-sm" id="empty-add-jr">+ Isi Jurnal Pertama</button>`}
            </div>`}
        </div>
      </div>`;

    el.querySelectorAll("[data-del-jr]").forEach((b) => b.addEventListener("click", () => {
      const idx = state.journals.findIndex((x) => x.id === b.dataset.delJr);
      if (idx < 0) return;
      const removed = state.journals[idx];
      state.journals.splice(idx, 1);
      saveState(); renderJurnal(el);
      showToast("Jurnal dihapus.", () => {
        state.journals.splice(idx, 0, removed);
        saveState(); renderJurnal(el);
      });
    }));
    const addBtn = el.querySelector("#btn-add-journal") || el.querySelector("#empty-add-jr");
    if (addBtn) addBtn.addEventListener("click", () => openAddJournalModal(el));
    el.querySelector("#btn-print-journal").addEventListener("click", () => {
      const rows = state.journals.map((j, i) => `<tr><td>${i + 1}</td><td>${esc(j.date)}</td><td>${esc(j.classGroup)}</td><td>${esc(j.period)}</td><td>${esc(j.topic)}</td><td>${esc(j.activity)}</td><td>${esc(j.absent)}</td></tr>`).join("");
      triggerOfficialPrint("JURNAL MENGAJAR GURU BAHASA INDONESIA", `<table class="print-table"><thead><tr><th>No</th><th>Tanggal</th><th>Kelas</th><th>Jam</th><th>Materi</th><th>Kegiatan</th><th>Absen</th></tr></thead><tbody>${rows}</tbody></table>`);
    });
  }

  const MIC_SVG = `<svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 2a3 3 0 0 0-3 3v7a3 3 0 0 0 6 0V5a3 3 0 0 0-3-3Z"/><path d="M19 10v2a7 7 0 0 1-14 0v-2"/><line x1="12" y1="19" x2="12" y2="22"/></svg>`;

  function startVoiceDictation(btn, targetInput) {
    if (!targetInput || !btn) return;
    if (btn._activeRec) {
      try { btn._activeRec.stop(); } catch (e) {}
      return;
    }
    const SpeechRec = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SpeechRec) {
      showToast("Browser ini belum mendukung Web Speech API (gunakan Chrome, Edge, atau Safari terbaru).");
      return;
    }
    const rec = new SpeechRec();
    rec.lang = "id-ID";
    rec.interimResults = true;
    rec.maxAlternatives = 1;
    btn._activeRec = rec;
    const origHtml = btn.innerHTML;
    const baseVal = String(targetInput.value || "").trim();
    let finalCaptured = "";
    btn.classList.add("is-listening");
    btn.innerHTML = `${MIC_SVG}<span>Mendengarkan...</span>`;

    rec.onresult = (ev) => {
      let interim = "";
      for (let i = ev.resultIndex; i < ev.results.length; i++) {
        const tr = (ev.results[i][0] && ev.results[i][0].transcript) || "";
        if (ev.results[i].isFinal) finalCaptured = (finalCaptured ? (finalCaptured + " ") : "") + tr.trim();
        else interim += tr;
      }
      const spoken = [finalCaptured, interim.trim()].filter(Boolean).join(" ").trim();
      if (spoken) {
        targetInput.value = baseVal ? `${baseVal} ${spoken}` : spoken;
        try {
          targetInput.dispatchEvent(new Event("input", { bubbles: true }));
          targetInput.dispatchEvent(new Event("change", { bubbles: true }));
        } catch (e) {}
      }
    };
    rec.onerror = (ev) => {
      if (ev && ev.error === "aborted") return;
      showToast("Tidak ada suara terdeteksi atau izin mikrofon ditolak.");
    };
    rec.onend = () => {
      btn._activeRec = null;
      btn.classList.remove("is-listening");
      btn.innerHTML = origHtml;
      if (finalCaptured) showToast("Dikte suara Bahasa Indonesia ditambahkan.");
    };
    try { rec.start(); } catch (e) { btn._activeRec = null; btn.classList.remove("is-listening"); btn.innerHTML = origHtml; }
  }

  function initUniversalVoiceDictation() {
    const isEligibleField = (el) => {
      if (!el || el.disabled || el.readOnly) return false;
      if (el.dataset && (el.dataset.voiceReady === "1" || el.dataset.micBound === "1")) return false;
      if (el.closest && el.closest("#auth-screen, .skip-voice")) return false;
      if (el.tagName === "TEXTAREA") return true;
      if (el.tagName !== "INPUT") return false;
      const tp = String(el.type || "text").toLowerCase();
      if (tp !== "text" && tp !== "search") return false;
      const meta = `${el.id || ""} ${el.name || ""} ${el.placeholder || ""}`.toLowerCase();
      if (/\b(pin|token|password|sandi|nis|nisn|nip|npsn|url|http|gas|synckey|apikey|projectid|appid|authdomain|json)\b/.test(meta)) return false;
      if (/^(gs-input|kbbi-q)$/i.test(el.id || "")) return true;
      return meta.length > 0 && !/\b(tanggal|date|jam|waktu|kode|nomor|wa|whatsapp|telepon|hp|email|periode)\b/.test(meta);
    };

    const enhance = (scope) => {
      const root = scope || document;
      root.querySelectorAll("[data-mic-for]").forEach((btn) => {
        btn.classList.add("voice-mic-btn");
        if (!btn.querySelector("svg")) btn.innerHTML = `${MIC_SVG}<span>${btn.textContent}</span>`;
        const form = btn.closest("form") || root;
        const inp = form.querySelector(`[name="${btn.dataset.micFor}"]`);
        if (inp) inp.dataset.voiceReady = "1";
      });

      root.querySelectorAll("textarea, input[type='text'], input[type='search']").forEach((el) => {
        if (!isEligibleField(el)) return;
        el.dataset.voiceReady = "1";
        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "btn btn-outline btn-sm voice-mic-btn";
        btn.title = "Dikte Suara Bahasa Indonesia (id-ID)";
        btn.innerHTML = `${MIC_SVG}<span>Dikte Suara</span>`;
        btn.addEventListener("click", (ev) => {
          ev.preventDefault();
          ev.stopPropagation();
          startVoiceDictation(btn, el);
        });

        const fieldLbl = el.closest("label.field");
        if (fieldLbl && !fieldLbl.querySelector(".voice-mic-btn")) {
          const head = document.createElement("span");
          head.style.cssText = "display:flex;justify-content:space-between;align-items:center;gap:6px;flex-wrap:wrap;";
          const firstChild = fieldLbl.firstChild;
          if (firstChild && firstChild.nodeType === 3 && firstChild.textContent.trim()) {
            const lblSpan = document.createElement("span");
            lblSpan.textContent = firstChild.textContent.trim();
            fieldLbl.replaceChild(head, firstChild);
            head.appendChild(lblSpan);
            head.appendChild(btn);
          } else {
            fieldLbl.insertBefore(head, el);
            head.appendChild(btn);
          }
        } else if (el.parentNode && !el.parentNode.querySelector(":scope > .voice-bar-auto")) {
          const wrap = document.createElement("div");
          wrap.className = "voice-bar-auto";
          wrap.style.cssText = "display:flex;justify-content:flex-end;margin-bottom:4px;";
          wrap.appendChild(btn);
          el.parentNode.insertBefore(wrap, el);
        }
      });
    };

    enhance(document);
    let pending = false;
    const obs = new MutationObserver(() => {
      if (pending) return;
      pending = true;
      requestAnimationFrame(() => { pending = false; enhance(document); });
    });
    if (document.body) obs.observe(document.body, { childList: true, subtree: true });
  }

  function openAddJournalModal(containerEl, prefill) {
    const pf = prefill || {};
    const defaultCls = pf.classGroup || (pf.grade === 9 ? "IX-A" : pf.grade === 8 ? "VIII-A" : "VII-A");
    const defaultJp = Number(pf.jp || 2);
    const defaultTopic = pf.topic ? esc(pf.topic) : "";
    const defaultAct = pf.activity ? esc(pf.activity) : "";
    openModal(`
      <h3>Isi Jurnal Mengajar${pf.code ? ` (${esc(pf.code)})` : ""}</h3>
      <p style="font-size:0.75rem;color:var(--text-muted);">Ketik manual atau tekan tombol <strong>Dikte Suara</strong> untuk mendiktekan materi &amp; refleksi dalam Bahasa Indonesia.</p>
      <form id="f-jr" class="form-grid">
        <div class="form-grid cols-2">
          <label class="field">Tanggal<input name="date" type="date" value="${todayIso()}" required /></label>
          <label class="field">Kelas / Rombel<input name="classGroup" value="${esc(defaultCls)}" required /></label>
        </div>
        <div class="form-grid cols-2">
          <label class="field">Jam Ke-<input name="period" value="1–${defaultJp} (${defaultJp} JP)" required /></label>
          <label class="field">Jumlah JP<input name="jp" type="number" min="1" value="${defaultJp}" required /></label>
        </div>
        <label class="field">
          <span style="display:flex;justify-content:space-between;align-items:center;">Materi / TP <button type="button" class="btn btn-outline btn-sm" data-mic-for="topic" style="min-height:26px;padding:2px 8px;">Dikte Suara</button></span>
          <input name="topic" value="${defaultTopic}" placeholder="Contoh: Unsur Intrinsik Cerita Fantasi" required />
        </label>
        <label class="field">
          <span style="display:flex;justify-content:space-between;align-items:center;">Kegiatan Pembelajaran <button type="button" class="btn btn-outline btn-sm" data-mic-for="activity" style="min-height:26px;padding:2px 8px;">Dikte Suara</button></span>
          <textarea name="activity" required placeholder="Ringkasan aktivitas Deep Learning (Mindful/Meaningful/Joyful)...">${defaultAct}</textarea>
        </label>
        <div class="form-grid cols-2">
          <label class="field">Ketidakhadiran<input name="absent" value="Nihil" /></label>
          <label class="field">
            <span style="display:flex;justify-content:space-between;align-items:center;">Refleksi <button type="button" class="btn btn-outline btn-sm" data-mic-for="reflection" style="min-height:26px;padding:2px 8px;">Dikte Suara</button></span>
            <input name="reflection" value="Berjalan lancar" />
          </label>
        </div>
        <label style="display:flex;align-items:center;gap:8px;font-size:0.78rem;cursor:pointer;">
          <input type="checkbox" name="syncPromes" checked style="width:16px;height:16px;" />
          <span>Sinkronkan otomatis centang (✓) minggu berjalan di <strong>Promes Interaktif</strong></span>
        </label>
        <div class="card-row">
          <button type="button" class="btn btn-outline" id="c-jr">Batal</button>
          <button type="submit" class="btn btn-primary">Simpan Jurnal</button>
        </div>
      </form>`, (box) => {
      box.querySelectorAll("[data-mic-for]").forEach((btn) => btn.addEventListener("click", () => {
        const inp = box.querySelector(`[name="${btn.dataset.micFor}"]`);
        startVoiceDictation(btn, inp);
      }));
      box.querySelector("#c-jr").addEventListener("click", closeModal);
      box.querySelector("#f-jr").addEventListener("submit", (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        const cg = String(fd.get("classGroup")).trim();
        const gr = cg.startsWith("9") || cg.toUpperCase().startsWith("IX") ? 9 : cg.startsWith("8") || cg.toUpperCase().startsWith("VIII") ? 8 : 7;
        const jDate = String(fd.get("date"));
        const jTopic = String(fd.get("topic")).trim();
        state.journals.unshift({
          id: uid("j"),
          date: jDate,
          grade: gr,
          classGroup: cg,
          period: String(fd.get("period")).trim(),
          jp: Number(fd.get("jp")) || 2,
          topic: jTopic,
          activity: String(fd.get("activity")).trim(),
          absent: String(fd.get("absent")).trim(),
          reflection: String(fd.get("reflection")).trim()
        });
        let promesSyncedLabel = "";
        if (fd.get("syncPromes")) {
          const promesDoc = state.devices.find((d) => d.category === "Promes" && Number(d.grade) === gr && d.promes);
          if (promesDoc) {
            const dt = new Date(jDate + "T00:00:00");
            const mo = isNaN(dt.getTime()) ? new Date().getMonth() : dt.getMonth();
            const dy = isNaN(dt.getTime()) ? new Date().getDate() : dt.getDate();
            const semKey = mo >= 6 ? "g1" : "g2";
            const arr = semKey === "g1" ? (promesDoc.promes.ganjil || []) : (promesDoc.promes.genap || []);
            const mIdx = mo >= 6 ? mo - 6 : mo;
            const wIdx = Math.min(3, Math.floor((dy - 1) / 7));
            const cellWi = mIdx * 4 + wIdx;
            const lowTop = jTopic.toLowerCase();
            let rIdx = arr.findIndex((r) => {
              const babTag = String(r.bab || "").split(":")[0].trim().toLowerCase();
              return babTag && lowTop.includes(babTag);
            });
            if (rIdx < 0) rIdx = 0;
            if (arr.length) {
              state.promesChecks = state.promesChecks || {};
              state.promesChecks[promesDoc.id] = state.promesChecks[promesDoc.id] || {};
              const rk = `${semKey}_${rIdx}`;
              const prev = Array.isArray(state.promesChecks[promesDoc.id][rk]) ? state.promesChecks[promesDoc.id][rk] : [];
              if (!prev.includes(cellWi)) prev.push(cellWi);
              state.promesChecks[promesDoc.id][rk] = prev;
              promesSyncedLabel = ` & minggu Promes ${promesDoc.code} tercentang ✓`;
            }
          }
        }
        saveState(); closeModal(); showToast(`Jurnal mengajar tersimpan${promesSyncedLabel}.`); renderJurnal(containerEl);
      });
    });
  }

  /* ==================== TAB: NILAI ==================== */
  function renderNilai(el) {
    const subs = [
      ["rekap", "Rekap Nilai"],
      ["siswa", "Siswa"],
      ["presensi", "Presensi"],
      ["ekskul", "Ekskul & Peer"],
      ["majas", "Kuis Majas"]
    ];
    el.innerHTML = `
      <div class="tab-pane">
        <div class="h-scroll">
          ${subs.map(([k, lbl]) => `<button type="button" class="chip ${state.nilaiSubTab === k ? "active" : ""}" data-sub="${k}">${lbl}</button>`).join("")}
        </div>
        <div class="magic-card">
          <div class="magic-card-inner card-row">
            <div>
              <strong style="color:#FAF6EE;">Koreksi LJK Presisi (by Ilyas)</strong>
              <p style="font-size:0.76rem;color:#F6EBD0;">Pindai optik kamera/foto, impor skor langsung ke Rekap Nilai &amp; cetak Template LJK BI.</p>
            </div>
            <div style="display:flex;gap:6px;flex-wrap:wrap;">
              <button type="button" class="btn btn-primary btn-sm" id="btn-nilai-open-ljk">Buka LJK</button>
              ${isPublicMode ? "" : `<button type="button" class="btn btn-outline btn-sm" id="btn-nilai-import-ljk" style="color:#7FD1AE;border-color:#7FD1AE;">Impor→Nilai</button>`}
              <button type="button" class="btn btn-outline btn-sm" id="btn-nilai-item-analysis" style="color:#5EEAD4;border-color:#5EEAD4;">Analisis Butir</button>
              <button type="button" class="btn btn-outline btn-sm" id="btn-nilai-remedial" style="color:#FCA5A5;border-color:#FCA5A5;">Remedial LJK</button>
              <button type="button" class="btn btn-outline btn-sm" id="btn-nilai-p5-narasi" style="color:#93C5FD;border-color:#93C5FD;">Narasi P5</button>
              <button type="button" class="btn btn-outline btn-sm" id="btn-nilai-rubric" style="color:#FDE68A;border-color:#F59E0B;">Rubrik Keterampilan</button>
              <button type="button" class="btn btn-outline btn-sm" id="btn-nilai-dapodik-csv" style="color:#C4B5FD;border-color:#8B5CF6;">CSV Dapodik/e-Rapor</button>
              <button type="button" class="btn btn-outline btn-sm" id="btn-nilai-raport-xlsx" style="color:#6EE7B7;border-color:#10B981;">Raport Kelas .xlsx</button>
              <button type="button" class="btn btn-outline btn-sm" id="btn-nilai-all-tools" style="color:#E0C06E;border-color:#8C7743;">Semua Alat</button>
            </div>
          </div>
        </div>
        <div id="nilai-sub-body"></div>
      </div>`;
    el.querySelector("#btn-nilai-open-ljk").addEventListener("click", openLjkOverlay);
    const impBtn = el.querySelector("#btn-nilai-import-ljk");
    if (impBtn) impBtn.addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.importLjkResultsToWeb());
    el.querySelector("#btn-nilai-item-analysis").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openItemAnalysisModal());
    el.querySelector("#btn-nilai-remedial").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openRemedialEnrichmentModal());
    el.querySelector("#btn-nilai-p5-narasi").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openP5NarrativeModal());
    el.querySelector("#btn-nilai-rubric").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openWritingSpeakingRubricModal());
    el.querySelector("#btn-nilai-dapodik-csv").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openDapodikEraporCsvModal());
    el.querySelector("#btn-nilai-raport-xlsx").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openSemesterRombelReportModal());
    el.querySelector("#btn-nilai-all-tools").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openAllToolsModal());
    el.querySelectorAll("[data-sub]").forEach((b) => b.addEventListener("click", () => {
      state.nilaiSubTab = b.dataset.sub; saveState(); renderNilai(el);
    }));
    const body = el.querySelector("#nilai-sub-body");
    if (state.nilaiSubTab === "rekap") renderNilaiRekap(body);
    else if (state.nilaiSubTab === "siswa") renderNilaiSiswa(body);
    else if (state.nilaiSubTab === "presensi") renderNilaiPresensi(body);
    else if (state.nilaiSubTab === "ekskul") renderNilaiEkskul(body);
    else renderNilaiMajasQuiz(body);
  }

  function buildGradeTrendSvgHtml() {
    if (!state.assessments.length) return "";
    const byClass = new Map();
    state.assessments.forEach((a) => {
      const grp = a.classGroup || "Umum";
      if (!byClass.has(grp)) byClass.set(grp, []);
      byClass.get(grp).push(Number(a.score || 0));
    });
    const rows = [...byClass.entries()].map(([grp, sc]) => {
      const avg = Math.round(sc.reduce((s, v) => s + v, 0) / sc.length);
      const passPct = Math.round((sc.filter((v) => v >= 75).length / sc.length) * 100);
      return { grp, avg, passPct, n: sc.length };
    });
    const svgRows = rows.map((r, idx) => {
      const y = idx * 34 + 6;
      const wAvg = Math.max(4, Math.round((r.avg / 100) * 180));
      const wPass = Math.max(4, Math.round((r.passPct / 100) * 180));
      return `
        <text x="0" y="${y + 11}" fill="currentColor" font-size="10.5" font-weight="700">${esc(r.grp)} (${r.n})</text>
        <rect x="76" y="${y}" width="180" height="8" rx="4" fill="rgba(148,163,184,0.18)" />
        <rect x="76" y="${y}" width="${wAvg}" height="8" rx="4" fill="#38BDF8" />
        <text x="262" y="${y + 8}" fill="currentColor" font-size="9.5">Avg ${r.avg}</text>
        <rect x="76" y="${y + 12}" width="180" height="8" rx="4" fill="rgba(148,163,184,0.18)" />
        <rect x="76" y="${y + 12}" width="${wPass}" height="8" rx="4" fill="${r.passPct >= 75 ? "#34D399" : "#F59E0B"}" />
        <text x="262" y="${y + 20}" fill="currentColor" font-size="9.5">${r.passPct}% Tuntas</text>`;
    }).join("");
    const h = rows.length * 34 + 10;
    return `
      <div class="card" style="padding:12px 14px;">
        <div class="card-row" style="margin-bottom:6px;">
          <strong style="font-size:0.84rem;">Tren Rerata &amp; Ketuntasan Per Rombel</strong>
          <span style="font-size:0.7rem;color:var(--text-muted);">Biru: Rerata • Hijau/Kuning: % &ge;75</span>
        </div>
        <svg viewBox="0 0 330 ${h}" style="width:100%;height:auto;max-height:175px;color:var(--text);">${svgRows}</svg>
      </div>`;
  }

  function renderNilaiRekap(body) {
    body.innerHTML = `
      <div class="tab-pane">
        ${buildGradeTrendSvgHtml()}
        <div class="card-row">
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            ${isPublicMode ? "" : `<button type="button" class="btn btn-primary btn-sm" id="btn-add-score">+ Input Nilai</button>`}
            ${isPublicMode ? "" : `<button type="button" class="btn btn-outline btn-sm" id="btn-import-xlsx-scores">Impor Excel (.xlsx)</button>`}
          </div>
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            <button type="button" class="btn btn-outline btn-sm" id="btn-export-xlsx">Ekspor Excel (.xlsx)</button>
            <button type="button" class="btn btn-outline btn-sm" id="btn-export-csv">Ekspor CSV</button>
            <button type="button" class="btn btn-outline btn-sm" id="btn-print-scores">Cetak PDF</button>
          </div>
        </div>
        <div class="item-list">
          ${state.assessments.length ? state.assessments.map((a) => {
            const ok = Number(a.score) >= 75;
            return `<div class="item-card">
              <div class="card-row">
                <strong>${esc(a.studentName)} (${esc(a.classGroup)})</strong>
                <span class="badge ${ok ? "badge-ready" : "badge-danger"}">${Number(a.score)} • ${ok ? "Tuntas" : "Remedial"}</span>
              </div>
              <p>${esc(a.type)} — ${esc(a.title)} • ${esc(a.date)}</p>
              ${isPublicMode ? "" : `<div><button type="button" class="btn btn-danger btn-sm" data-del-sc="${esc(a.id)}">Hapus</button></div>`}
            </div>`;
          }).join("") : `<div class="empty-state"><strong>Belum ada data nilai pada periode ini</strong><p style="font-size:0.8rem;">Tambahkan nilai atau impor langsung dari Koreksi LJK Presisi.</p></div>`}
        </div>
      </div>`;
    body.querySelectorAll("[data-del-sc]").forEach((b) => b.addEventListener("click", () => {
      const idx = state.assessments.findIndex((x) => x.id === b.dataset.delSc);
      if (idx < 0) return;
      const removed = state.assessments[idx];
      state.assessments.splice(idx, 1);
      saveState(); renderNilaiRekap(body);
      showToast("Nilai dihapus.", () => {
        state.assessments.splice(idx, 0, removed);
        saveState(); renderNilaiRekap(body);
      });
    }));
    const addScoreBtn = body.querySelector("#btn-add-score");
    if (addScoreBtn) addScoreBtn.addEventListener("click", () => {
      const opts = state.students.map((s) => `<option value="${esc(s.name)}">${esc(s.name)} (${esc(s.classGroup)})</option>`).join("");
      openModal(`
        <h3>Input Nilai Siswa</h3>
        <form id="f-sc" class="form-grid">
          <label class="field">Siswa<input list="dl-st" name="studentName" required /><datalist id="dl-st">${opts}</datalist></label>
          <div class="form-grid cols-2">
            <label class="field">Kelas<input name="classGroup" value="VII-A" required /></label>
            <label class="field">Jenis<select name="type"><option>Formatif</option><option>Sumatif LM</option><option>STS</option><option>SAS/SAT</option></select></label>
          </div>
          <div class="form-grid cols-2">
            <label class="field">Materi / Tugas<input name="title" value="Teks Deskripsi" required /></label>
            <label class="field">Nilai (0–100)<input name="score" type="number" min="0" max="100" value="85" required /></label>
          </div>
          <div class="card-row"><button type="button" class="btn btn-outline" id="c-sc">Batal</button><button type="submit" class="btn btn-primary">Simpan</button></div>
        </form>`, (m) => {
        m.querySelector("#c-sc").addEventListener("click", closeModal);
        m.querySelector("#f-sc").addEventListener("submit", (ev) => {
          ev.preventDefault();
          const fd = new FormData(ev.target);
          const sc = Math.max(0, Math.min(100, Number(fd.get("score")) || 0));
          state.assessments.unshift({
            id: uid("a"), date: todayIso(),
            studentName: String(fd.get("studentName")).trim(),
            grade: String(fd.get("classGroup")).toUpperCase().startsWith("IX") ? 9 : String(fd.get("classGroup")).toUpperCase().startsWith("VIII") ? 8 : 7,
            classGroup: String(fd.get("classGroup")).trim(),
            type: String(fd.get("type")), title: String(fd.get("title")).trim(),
            score: sc
          });
          saveState(); closeModal();
          if (sc >= 90 && window.SiAdminFeatures) window.SiAdminFeatures.launchConfetti();
          showToast("Nilai tersimpan."); renderNilaiRekap(body);
        });
      });
    });
    const impXlsxScore = body.querySelector("#btn-import-xlsx-scores");
    if (impXlsxScore) impXlsxScore.addEventListener("click", () => {
      if (window.SiAdminFeatures && window.SiAdminFeatures.openImportExcelModal) {
        window.SiAdminFeatures.openImportExcelModal("scores");
      }
    });
    body.querySelector("#btn-export-xlsx").addEventListener("click", () => {
      if (window.SiAdminFeatures) window.SiAdminFeatures.exportAllExcelXlsx();
    });
    body.querySelector("#btn-export-csv").addEventListener("click", () => {
      const header = "Nama;Kelas;Jenis;Materi;Nilai;Status\n";
      const lines = state.assessments.map((a) => `${a.studentName};${a.classGroup};${a.type};${a.title};${a.score};${Number(a.score) >= 75 ? "Tuntas" : "Remedial"}`).join("\n");
      downloadText("Rekap_Nilai_SiAdmin_BI_SMP.csv", "\uFEFF" + header + lines, "text/csv;charset=utf-8");
      showToast("CSV e-Rapor berhasil diunduh.");
    });
    body.querySelector("#btn-print-scores").addEventListener("click", () => {
      const rows = state.assessments.map((a, i) => `<tr><td>${i + 1}</td><td>${esc(a.studentName)}</td><td>${esc(a.classGroup)}</td><td>${esc(a.type)}</td><td>${esc(a.title)}</td><td>${Number(a.score)}</td><td>${Number(a.score) >= 75 ? "Tuntas" : "Remedial"}</td></tr>`).join("");
      triggerOfficialPrint("REKAP NILAI SISWA BAHASA INDONESIA", `<table class="print-table"><thead><tr><th>No</th><th>Nama</th><th>Kelas</th><th>Jenis</th><th>Materi</th><th>Nilai</th><th>Status</th></tr></thead><tbody>${rows}</tbody></table>`);
    });
  }

  function renderNilaiSiswa(body) {
    body.innerHTML = `
      <div class="tab-pane">
        ${isPublicMode ? "" : `<div class="card-row">
          <button type="button" class="btn btn-primary btn-sm" id="btn-add-st">+ Tambah Siswa</button>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-outline btn-sm" id="btn-tpl-xlsx-st">Template Excel Dapodik</button>
            <button type="button" class="btn btn-outline btn-sm" id="btn-import-xlsx-st">Impor Excel (.xlsx)</button>
            <label class="btn btn-outline btn-sm" style="cursor:pointer;">Impor CSV<input type="file" accept=".csv,text/csv" id="in-csv-st" class="hidden" /></label>
          </div>
        </div>`}
        <div class="item-list">
          ${state.students.map((s) => `
            <div class="item-card">
              <div class="card-row">
                <div style="display:flex;align-items:center;gap:10px;">
                  <div class="avatar-initials" style="width:36px;height:36px;font-size:0.76rem;">${esc(getInitials(s.name))}</div>
                  <div><h4>${esc(s.name)}</h4><p>${esc(s.classGroup)} • ${esc(s.gender)} • NISN: ${esc(s.nisn || "-")}</p></div>
                </div>
                ${isPublicMode ? "" : `<button type="button" class="btn btn-danger btn-sm" data-del-st="${esc(s.id)}">Hapus</button>`}
              </div>
            </div>`).join("")}
        </div>
      </div>`;
    body.querySelectorAll("[data-del-st]").forEach((b) => b.addEventListener("click", () => {
      const idx = state.students.findIndex((x) => x.id === b.dataset.delSt);
      if (idx < 0) return;
      const removed = state.students[idx];
      state.students.splice(idx, 1);
      saveState(); renderNilaiSiswa(body);
      showToast(`Siswa ${removed.name} dihapus.`, () => {
        state.students.splice(idx, 0, removed);
        saveState(); renderNilaiSiswa(body);
      });
    }));
    const addStBtn = body.querySelector("#btn-add-st");
    if (addStBtn) addStBtn.addEventListener("click", () => {
      openModal(`<h3>Tambah Siswa</h3>
        <form id="f-st" class="form-grid">
          <label class="field">Nama Lengkap<input name="name" required /></label>
          <div class="form-grid cols-2">
            <label class="field">NISN<input name="nisn" /></label>
            <label class="field">JK<select name="gender"><option value="L">L</option><option value="P">P</option></select></label>
          </div>
          <label class="field">Kelas / Rombel<input name="classGroup" value="VII-A" required /></label>
          <div class="card-row"><button type="button" class="btn btn-outline" id="c-st">Batal</button><button type="submit" class="btn btn-primary">Simpan</button></div>
        </form>`, (m) => {
        m.querySelector("#c-st").addEventListener("click", closeModal);
        m.querySelector("#f-st").addEventListener("submit", (ev) => {
          ev.preventDefault();
          const fd = new FormData(ev.target);
          const cg = String(fd.get("classGroup")).trim();
          state.students.push({
            id: uid("s"), name: String(fd.get("name")).trim(), nisn: String(fd.get("nisn")).trim(),
            gender: String(fd.get("gender")), classGroup: cg,
            grade: cg.toUpperCase().startsWith("IX") ? 9 : cg.toUpperCase().startsWith("VIII") ? 8 : 7
          });
          saveState(); closeModal(); showToast("Siswa ditambahkan."); renderNilaiSiswa(body);
        });
      });
    });
    const tplXlsxSt = body.querySelector("#btn-tpl-xlsx-st");
    if (tplXlsxSt) tplXlsxSt.addEventListener("click", () => {
      if (window.SiAdminFeatures && window.SiAdminFeatures.downloadExcelImportTemplate) {
        window.SiAdminFeatures.downloadExcelImportTemplate("students");
      }
    });
    const impXlsxSt = body.querySelector("#btn-import-xlsx-st");
    if (impXlsxSt) impXlsxSt.addEventListener("click", () => {
      if (window.SiAdminFeatures && window.SiAdminFeatures.openImportExcelModal) {
        window.SiAdminFeatures.openImportExcelModal("students");
      }
    });
    const csvIn = body.querySelector("#in-csv-st");
    if (csvIn) csvIn.addEventListener("change", (ev) => {
      const f = ev.target.files[0]; if (!f) return;
      const r = new FileReader();
      r.onload = () => {
        const lines = String(r.result || "").split(/\r?\n/).filter((l) => l.trim());
        let added = 0;
        lines.forEach((line, idx) => {
          if (idx === 0 && line.toLowerCase().includes("nama")) return;
          const cols = line.split(/[;,]/).map((x) => x.trim());
          if (!cols[0]) return;
          const cg = cols[3] || "VII-A";
          state.students.push({ id: uid("s"), name: cols[0], nisn: cols[1] || "", gender: (cols[2] || "L").toUpperCase().startsWith("P") ? "P" : "L", classGroup: cg, grade: cg.toUpperCase().startsWith("IX") ? 9 : cg.toUpperCase().startsWith("VIII") ? 8 : 7 });
          added++;
        });
        saveState(); showToast(`${added} siswa berhasil diimpor.`); renderNilaiSiswa(body);
      };
      r.readAsText(f);
    });
  }

  function buildAttendanceChartHtml(key, dayMap) {
    const byClass = new Map();
    const dates = Object.keys(state.attendance || {});
    const useDates = dates.length ? dates : [key];
    state.students.forEach((s) => {
      const grp = s.classGroup || "Umum";
      if (!byClass.has(grp)) byClass.set(grp, { H: 0, S: 0, I: 0, A: 0 });
      const bucket = byClass.get(grp);
      useDates.forEach((dKey) => {
        const map = dKey === key ? dayMap : (state.attendance[dKey] || {});
        const st = map[s.id] || (dKey === key ? "H" : "");
        if (st && bucket[st] !== undefined) bucket[st]++;
      });
    });
    const rows = [...byClass.entries()];
    const svgBars = rows.map(([grp, c], idx) => {
      const tot = Math.max(1, c.H + c.S + c.I + c.A);
      const pctH = Math.round((c.H / tot) * 100);
      const wH = Math.round((c.H / tot) * 190);
      const wI = Math.round(((c.S + c.I) / tot) * 190);
      const y = idx * 26 + 6;
      return `
        <text x="0" y="${y + 11}" fill="currentColor" font-size="10.5" font-weight="700">${esc(grp)}</text>
        <rect x="66" y="${y + 2}" width="190" height="10" rx="5" fill="rgba(239,68,68,0.35)" />
        <rect x="66" y="${y + 2}" width="${wH}" height="10" rx="5" fill="#10B981" />
        <rect x="${66 + wH}" y="${y + 2}" width="${wI}" height="10" rx="2" fill="#F59E0B" />
        <text x="262" y="${y + 11}" fill="currentColor" font-size="10">${pctH}% Hadir</text>`;
    }).join("");
    const h = Math.max(36, rows.length * 26 + 8);
    return `
      <div class="card" style="padding:12px 14px;">
        <div class="card-row" style="margin-bottom:6px;">
          <strong style="font-size:0.84rem;">Grafik Kehadiran Per Rombel (${useDates.length} Hari Tercatat)</strong>
          <span style="font-size:0.7rem;color:var(--text-muted);">Hijau: H • Kuning: S/I • Merah: A</span>
        </div>
        <svg viewBox="0 0 330 ${h}" style="width:100%;height:auto;max-height:150px;color:var(--text);">${svgBars}</svg>
      </div>`;
  }

  function renderNilaiPresensi(body) {
    const key = state.attendanceDate;
    const dayMap = state.attendance[key] || {};
    body.innerHTML = `
      <div class="tab-pane">
        ${buildAttendanceChartHtml(key, dayMap)}
        <div class="card">
          <div class="form-grid cols-2">
            <label class="field">Tanggal Presensi<input type="date" id="att-date" value="${esc(key)}" /></label>
            <div style="display:flex;align-items:flex-end;gap:8px;flex-wrap:wrap;">
              ${isPublicMode ? "" : `<button type="button" class="btn btn-primary btn-sm" id="btn-all-h">Semua Hadir</button>`}
              <button type="button" class="btn btn-outline btn-sm" id="btn-att-monthly">Absensi 1–31 (PDF/Excel)</button>
              <button type="button" class="btn btn-outline btn-sm" id="btn-print-att">Cetak Harian</button>
            </div>
          </div>
        </div>
        <div class="item-list">
          ${state.students.map((s) => {
            const st = dayMap[s.id] || "H";
            return `<div class="item-card"><div class="card-row">
              <div><strong>${esc(s.name)}</strong><p>${esc(s.classGroup)}</p></div>
              <div style="display:flex;gap:4px;">
                ${["H", "S", "I", "A"].map((code) => `<button type="button" class="att-btn ${st === code ? "active-" + code : ""}" data-att-st="${esc(s.id)}" data-att-code="${code}" ${isPublicMode ? "disabled" : ""}>${code}</button>`).join("")}
              </div>
            </div></div>`;
          }).join("")}
        </div>
      </div>`;
    body.querySelector("#att-date").addEventListener("change", (ev) => { state.attendanceDate = ev.target.value; saveState(); renderNilaiPresensi(body); });
    const allHBtn = body.querySelector("#btn-all-h");
    if (allHBtn) allHBtn.addEventListener("click", () => {
      state.attendance[key] = {};
      state.students.forEach((s) => { state.attendance[key][s.id] = "H"; });
      saveState(); showToast("Semua siswa ditandai Hadir (H)."); renderNilaiPresensi(body);
    });
    if (!isPublicMode) {
      body.querySelectorAll("[data-att-st]").forEach((b) => b.addEventListener("click", () => {
        if (!state.attendance[key]) state.attendance[key] = {};
        state.attendance[key][b.dataset.attSt] = b.dataset.attCode;
        saveState(); renderNilaiPresensi(body);
      }));
    }
    body.querySelector("#btn-att-monthly").addEventListener("click", () => {
      if (window.SiAdminFeatures && window.SiAdminFeatures.openMonthlyAttendanceSheetModal) {
        window.SiAdminFeatures.openMonthlyAttendanceSheetModal();
      }
    });
    body.querySelector("#btn-print-att").addEventListener("click", () => {
      const dm = state.attendance[key] || {};
      const rows = state.students.map((s, i) => `<tr><td>${i + 1}</td><td>${esc(s.name)}</td><td>${esc(s.classGroup)}</td><td>${esc(dm[s.id] || "H")}</td></tr>`).join("");
      triggerOfficialPrint(`DAFTAR HADIR SISWA (${key})`, `<table class="print-table"><thead><tr><th>No</th><th>Nama Siswa</th><th>Kelas</th><th>Status</th></tr></thead><tbody>${rows}</tbody></table>`);
    });
  }

  function renderNilaiEkskul(body) {
    body.innerHTML = `
      <div class="tab-pane">
        ${isPublicMode ? "" : `
        <div class="card">
          <h3>Nilai Ekstrakurikuler</h3>
          <form id="f-ex" class="form-grid">
            <div class="form-grid cols-2">
              <label class="field">Nama Siswa<input name="student" required /></label>
              <label class="field">Ekstrakurikuler<select name="activity"><option>Literasi & Mading</option><option>Teater & Drama</option><option>Jurnalistik</option><option>Debat Bahasa</option><option>Pramuka</option></select></label>
            </div>
            <div class="form-grid cols-2">
              <label class="field">Predikat<select name="predicate"><option>Sangat Baik</option><option>Baik</option><option>Cukup</option></select></label>
              <label class="field">Deskripsi<input name="note" value="Aktif dan disiplin" /></label>
            </div>
            <button type="submit" class="btn btn-primary btn-sm">Simpan Nilai Ekskul</button>
          </form>
        </div>
        <div class="card">
          <h3>Penilaian Antar-Teman (Skala 1–4)</h3>
          <form id="f-peer" class="form-grid">
            <div class="form-grid cols-2">
              <label class="field">Siswa Dinilai<input name="target" required /></label>
              <label class="field">Penilai<input name="evaluator" value="Teman Kelompok" /></label>
            </div>
            <div class="form-grid cols-2">
              <label class="field">Kerjasama (1-4)<input name="c1" type="number" min="1" max="4" value="4" /></label>
              <label class="field">Komunikasi (1-4)<input name="c2" type="number" min="1" max="4" value="3" /></label>
            </div>
            <label class="field">Kontribusi (1-4)<input name="c3" type="number" min="1" max="4" value="4" /></label>
            <button type="submit" class="btn btn-outline btn-sm">Simpan Peer Assessment</button>
          </form>
        </div>`}
        <button type="button" class="btn btn-outline" id="btn-print-ekskul">Cetak PDF Ekskul &amp; Peer</button>
        <div class="item-list">
          ${state.extras.map((e) => `<div class="item-card"><div class="card-row"><strong>${esc(e.student)} — ${esc(e.activity)}</strong><span class="badge badge-ready">${esc(e.predicate)}</span></div><p>${esc(e.note)}</p></div>`).join("")}
          ${state.peers.map((p) => `<div class="item-card"><div class="card-row"><strong>Peer: ${esc(p.target)}</strong><span class="badge">${p.score}/100</span></div><p>Penilai: ${esc(p.evaluator)}</p></div>`).join("")}
        </div>
      </div>`;
    const fEx = body.querySelector("#f-ex");
    if (fEx) fEx.addEventListener("submit", (ev) => {
      ev.preventDefault(); const fd = new FormData(ev.target);
      state.extras.unshift({ id: uid("ex"), student: String(fd.get("student")).trim(), activity: String(fd.get("activity")), predicate: String(fd.get("predicate")), note: String(fd.get("note")).trim() });
      saveState(); showToast("Nilai ekskul tersimpan."); renderNilaiEkskul(body);
    });
    const fPeer = body.querySelector("#f-peer");
    if (fPeer) fPeer.addEventListener("submit", (ev) => {
      ev.preventDefault(); const fd = new FormData(ev.target);
      const sum = (Number(fd.get("c1")) || 3) + (Number(fd.get("c2")) || 3) + (Number(fd.get("c3")) || 3);
      state.peers.unshift({ id: uid("pr"), target: String(fd.get("target")).trim(), evaluator: String(fd.get("evaluator")).trim(), score: Math.round((sum / 12) * 100) });
      saveState(); showToast("Penilaian antar-teman tersimpan."); renderNilaiEkskul(body);
    });
    body.querySelector("#btn-print-ekskul").addEventListener("click", () => {
      const r1 = state.extras.map((e, i) => `<tr><td>${i + 1}</td><td>${esc(e.student)}</td><td>${esc(e.activity)}</td><td>${esc(e.predicate)}</td><td>${esc(e.note)}</td></tr>`).join("");
      const r2 = state.peers.map((p, i) => `<tr><td>${i + 1}</td><td>${esc(p.target)}</td><td>${esc(p.evaluator)}</td><td>${p.score}/100</td></tr>`).join("");
      triggerOfficialPrint("REKAP EKSTRAKURIKULER & PENILAIAN ANTAR-TEMAN",
        `<h4 style="margin-top:8px;">A. Ekstrakurikuler</h4><table class="print-table"><thead><tr><th>No</th><th>Siswa</th><th>Kegiatan</th><th>Predikat</th><th>Deskripsi</th></tr></thead><tbody>${r1 || "<tr><td colspan='5'>-</td></tr>"}</tbody></table>
         <h4 style="margin-top:14px;">B. Penilaian Antar-Teman</h4><table class="print-table"><thead><tr><th>No</th><th>Dinilai</th><th>Penilai</th><th>Skor</th></tr></thead><tbody>${r2 || "<tr><td colspan='4'>-</td></tr>"}</tbody></table>`);
    });
  }

  function renderNilaiMajasQuiz(body) {
    if (!quizState) {
      const pool = [...LITERARY_BANK].sort(() => Math.random() - 0.5).slice(0, 5);
      quizState = { pool, idx: 0, score: 0, chosen: null, done: false };
    }
    const q = quizState.pool[quizState.idx];
    if (quizState.done || !q) {
      const nilai = Math.round((quizState.score / quizState.pool.length) * 100);
      if (nilai >= 80 && window.SiAdminFeatures) window.SiAdminFeatures.launchConfetti();
      body.innerHTML = `<div class="card" style="text-align:center;">
        <h3>Kuis Majas, Idiom &amp; Peribahasa Selesai!</h3>
        <div class="kpi-val">${quizState.score}/${quizState.pool.length} (${nilai})</div>
        <div class="card-row" style="justify-content:center;flex-wrap:wrap;">
          <button type="button" class="btn btn-primary" id="btn-retry-quiz">Kuis Baru</button>
          <button type="button" class="btn btn-outline" id="btn-flashcard-majas">Kartu Saku A4</button>
          <button type="button" class="btn btn-outline" id="btn-print-majas">Cetak Bank Majas PDF</button>
        </div>
      </div>`;
      body.querySelector("#btn-retry-quiz").addEventListener("click", () => { quizState = null; renderNilaiMajasQuiz(body); });
      body.querySelector("#btn-flashcard-majas").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openLiteraryFlashcardsModal("majas"));
      body.querySelector("#btn-print-majas").addEventListener("click", () => {
        const rows = LITERARY_BANK.map((m, i) => `<tr><td>${i + 1}</td><td>${esc(m.cat)}</td><td>${esc(m.phrase)}</td><td>${esc(m.meaning)}</td></tr>`).join("");
        triggerOfficialPrint("BANK MAJAS, IDIOM & PERIBAHASA SMP", `<table class="print-table"><thead><tr><th>No</th><th>Jenis</th><th>Ungkapan</th><th>Makna</th></tr></thead><tbody>${rows}</tbody></table>`);
      });
      return;
    }
    if (!q._opts) {
      const wrong = LITERARY_BANK.filter((x) => x.phrase !== q.phrase).sort(() => Math.random() - 0.5).slice(0, 3).map((x) => x.meaning);
      q._opts = [q.meaning, ...wrong].sort(() => Math.random() - 0.5);
    }
    body.innerHTML = `
      <div class="tab-pane">
        <div class="card">
          <div class="card-row"><span class="badge">${esc(q.cat)} • Soal ${quizState.idx + 1}/${quizState.pool.length}</span><span class="badge badge-ready">Benar: ${quizState.score}</span></div>
          <h3>"${esc(q.phrase)}"</h3>
          <p style="font-size:0.82rem;color:var(--text-muted);">Apa makna ungkapan di atas?</p>
          <div class="item-list">
            ${q._opts.map((opt) => {
              let cls = "btn-outline";
              if (quizState.chosen !== null) {
                if (opt === q.meaning) cls = "btn-primary";
                else if (opt === quizState.chosen) cls = "btn-danger";
              }
              return `<button type="button" class="btn ${cls}" style="justify-content:flex-start;text-align:left;" data-opt="${esc(opt)}" ${quizState.chosen !== null ? "disabled" : ""}>${esc(opt)}</button>`;
            }).join("")}
          </div>
          ${quizState.chosen !== null ? `<button type="button" class="btn btn-primary" id="btn-next-q">${quizState.idx + 1 < quizState.pool.length ? "Soal Berikutnya" : "Lihat Skor Akhir"}</button>` : ""}
        </div>
        <button type="button" class="btn btn-outline" id="btn-print-majas-2">Cetak Seluruh Bank Majas PDF</button>
      </div>`;
    body.querySelectorAll("[data-opt]").forEach((b) => b.addEventListener("click", () => {
      quizState.chosen = b.dataset.opt;
      if (quizState.chosen === q.meaning) quizState.score += 1;
      renderNilaiMajasQuiz(body);
    }));
    const nx = body.querySelector("#btn-next-q");
    if (nx) nx.addEventListener("click", () => {
      if (quizState.idx + 1 < quizState.pool.length) { quizState.idx += 1; quizState.chosen = null; }
      else { quizState.done = true; state.quizHistory.unshift({ date: todayIso(), score: quizState.score, total: quizState.pool.length }); saveState(); }
      renderNilaiMajasQuiz(body);
    });
    body.querySelector("#btn-print-majas-2").addEventListener("click", () => {
      const rows = LITERARY_BANK.map((m, i) => `<tr><td>${i + 1}</td><td>${esc(m.cat)}</td><td>${esc(m.phrase)}</td><td>${esc(m.meaning)}</td></tr>`).join("");
      triggerOfficialPrint("BANK MAJAS, IDIOM & PERIBAHASA SMP", `<table class="print-table"><thead><tr><th>No</th><th>Jenis</th><th>Ungkapan</th><th>Makna</th></tr></thead><tbody>${rows}</tbody></table>`);
    });
  }

  /* ==================== TAB: LAINNYA (PERIODE, TEMA, IDENTITAS, TOOLS) ==================== */
  function renderLainnya(el) {
    const p = state.profile;
    const tooltipsOn = localStorage.getItem(TOOLTIP_PREF_KEY) !== "0";
    const years = ["2025/2026", "2026/2027", "2027/2028"];
    const periodKeys = Object.keys(state.periods || {});

    const schedInfo = (window.SiAdminFeatures && window.SiAdminFeatures.getTodayScheduleSlots)
      ? window.SiAdminFeatures.getTodayScheduleSlots()
      : { dayName: "Hari Ini", slots: [] };
    const todaySchedHtml = `
      <div class="card">
        <div class="card-row">
          <div>
            <h3>Jadwal Mengajar Hari Ini (${esc(schedInfo.dayName)})</h3>
            <p style="font-size:0.75rem;color:var(--text-muted);">${schedInfo.slots.length ? `${schedInfo.slots.length} kelas terjadwal siap isi jurnal` : "Belum ada jam Bahasa Indonesia hari ini (atur atau impor dari JadwalPro)."}</p>
          </div>
          <button type="button" class="btn btn-outline btn-sm" id="home-sync-sched">Sinkron JadwalPro</button>
        </div>
        ${schedInfo.slots.length ? `<div class="item-list">${schedInfo.slots.map((sl, i) => `
          <div class="item-card">
            <div class="card-row">
              <div><strong>${esc(sl.classGroup)} • ${esc(sl.period)}</strong><p style="font-size:0.75rem;">${esc(sl.babHint || "Bahasa Indonesia")}</p></div>
              ${isPublicMode ? "" : `<button type="button" class="btn btn-primary btn-sm" data-sched-jr="${i}">+ Isi Jurnal</button>`}
            </div>
          </div>`).join("")}</div>` : ""}
      </div>`;

    el.innerHTML = `
      <div class="tab-pane">
        <!-- Akses Cepat 33 Perangkat Deep Learning dari Lainnya -->
        <div class="magic-card">
          <div class="magic-card-inner card-row">
            <div>
              <strong>Perangkat Ajar Deep Learning (${state.devices.length} Dokumen)</strong>
              <p style="font-size:0.76rem;color:#BAC6D6;">CP, ATP, Prota, Promes Interaktif, KKTP &amp; 18 Modul Ajar Bab 1–6 (Kelas VII, VIII, IX).</p>
            </div>
            <div style="display:flex;gap:6px;flex-wrap:wrap;">
              <button type="button" class="btn btn-primary btn-sm" data-go-perangkat="7">Kelas 7</button>
              <button type="button" class="btn btn-primary btn-sm" data-go-perangkat="8">Kelas 8</button>
              <button type="button" class="btn btn-primary btn-sm" data-go-perangkat="9">Kelas 9</button>
              <button type="button" class="btn btn-outline btn-sm" id="btn-supervisi-kepsek" style="color:#E0C06E;border-color:#8C7743;">Bundel Supervisi PDF</button>
            </div>
          </div>
        </div>

        <!-- Arsitektur Lintas Periode (Pilar 25) -->
        <div class="card">
          <div class="card-row">
            <div>
              <h3>Manajer Lintas Periode (Semester &amp; Tahun Pelajaran)</h3>
              <p style="font-size:0.78rem;color:var(--text-muted);">Data Jurnal, Nilai, Presensi &amp; Ekskul terarsip terpisah per periode (${periodKeys.length} periode tersimpan).</p>
            </div>
            <span class="badge badge-ready">${esc(p.academicYear)} • ${esc(p.semester)}</span>
          </div>
          <div class="form-grid cols-2">
            <label class="field">Tahun Pelajaran
              <select id="sel-period-year" ${isPublicMode ? "disabled" : ""}>
                ${years.map((y) => `<option value="${y}" ${p.academicYear === y ? "selected" : ""}>${y}</option>`).join("")}
              </select>
            </label>
            <label class="field">Semester
              <select id="sel-period-sem" ${isPublicMode ? "disabled" : ""}>
                <option value="Ganjil" ${p.semester === "Ganjil" ? "selected" : ""}>Ganjil</option>
                <option value="Genap" ${p.semester === "Genap" ? "selected" : ""}>Genap</option>
              </select>
            </label>
          </div>
          ${isPublicMode ? "" : `<button type="button" class="btn btn-primary btn-sm" id="btn-apply-period">Terapkan / Beralih Periode</button>`}
        </div>

        <!-- Tampilan, Preset Tema, Aksen & Tooltip Engine (Pilar 4, 10, 25) -->
        <div class="card">
          <h3>Tema, Warna Aksen, Preset &amp; Tooltip</h3>
          <div class="h-scroll">
            <button type="button" class="chip ${state.theme === "dark" ? "active" : ""}" data-theme-set="dark">Gelap</button>
            <button type="button" class="chip ${state.theme === "light" ? "active" : ""}" data-theme-set="light">Terang</button>
            <button type="button" class="chip ${state.fontScale === "normal" ? "active" : ""}" data-font-set="normal">Teks Normal</button>
            <button type="button" class="chip ${state.fontScale === "large" ? "active" : ""}" data-font-set="large">Besar</button>
            <button type="button" class="chip ${state.fontScale === "extra" ? "active" : ""}" data-font-set="extra">Ekstra</button>
          </div>
          <p style="font-size:0.76rem;color:var(--text-muted);font-weight:700;">Warna Aksen Modern:</p>
          <div class="h-scroll">
            ${[["gold", "Biru & Emas"], ["teal", "Teal"], ["emerald", "Emerald"], ["indigo", "Indigo"], ["rose", "Rose"]].map(([k, lbl]) => `<button type="button" class="chip ${(state.accent || "gold") === k ? "active" : ""}" data-accent-set="${k}">${lbl}</button>`).join("")}
          </div>
          <p style="font-size:0.76rem;color:var(--text-muted);font-weight:700;">Preset Tema Instan:</p>
          <div class="h-scroll">
            ${Object.entries(THEME_PRESETS).map(([k, v]) => `<button type="button" class="chip" data-preset="${k}">${v.label}</button>`).join("")}
          </div>
          <div class="card-row" style="padding-top:4px;">
            <span style="font-size:0.8rem;">Tooltip Melayang Hover (<code>Alt+H</code>)</span>
            <button type="button" class="btn btn-outline btn-sm" id="btn-toggle-tips">${tooltipsOn ? "Aktif" : "Nonaktif"}</button>
          </div>
        </div>

        <!-- Identitas Sekolah & Kop Surat 2 Baris + Nomor SK + WA -->
        <div class="card">
          <div class="card-row">
            <h3>Identitas Sekolah, Kop Surat &amp; WhatsApp</h3>
            ${isPublicMode ? "" : `<button type="button" class="btn btn-outline btn-sm" id="btn-reset-id">Default</button>`}
          </div>
          ${renderKopHtml()}
          ${isPublicMode ? "" : `
          <div class="form-grid cols-2">
            <label class="btn btn-outline btn-sm" style="cursor:pointer;">Logo Kabupaten (Kiri)<input type="file" accept="image/*" id="in-logo-left" class="hidden" /></label>
            <label class="btn btn-outline btn-sm" style="cursor:pointer;">Logo Sekolah (Kanan)<input type="file" accept="image/*" id="in-logo-right" class="hidden" /></label>
          </div>
          <form id="f-profile" class="form-grid">
            <label class="field">Pemerintah Daerah (Baris 1 Kop)<input name="governmentName" value="${esc(p.governmentName)}" /></label>
            <label class="field">Dinas / Naungan (Baris 1 Kop)<input name="departmentName" value="${esc(p.departmentName)}" /></label>
            <label class="field">Nama Sekolah (Baris 2 Kop)<input name="schoolName" value="${esc(p.schoolName)}" /></label>
            <label class="field">Alamat Sekolah<input name="schoolAddress" value="${esc(p.schoolAddress)}" /></label>
            <div class="form-grid cols-2">
              <label class="field">NPSN<input name="schoolNpsn" value="${esc(p.schoolNpsn)}" /></label>
              <label class="field">Nomor SK (Opsional di Kop/Cetak)<input name="skNumber" value="${esc(p.skNumber || "")}" placeholder="cth. 800/123/416-101/2026" /></label>
            </div>
            <label class="field">Nomor WhatsApp CTA (Format +628XXXXXX)<input name="whatsappNumber" value="${esc(p.whatsappNumber || "+628XXXXXX")}" /></label>
            <div class="form-grid cols-2">
              <label class="field">Kepala Sekolah<input name="principalName" value="${esc(p.principalName)}" /></label>
              <label class="field">NIP Kepsek<input name="principalNip" value="${esc(p.principalNip)}" /></label>
            </div>
            <div class="form-grid cols-2">
              <label class="field">Nama Guru<input name="teacherName" value="${esc(p.teacherName)}" /></label>
              <label class="field">NIP Guru<input name="teacherNip" value="${esc(p.teacherNip)}" /></label>
            </div>
            <button type="submit" class="btn btn-primary">Simpan Identitas Sekolah</button>
          </form>`}
        </div>

        <!-- Administrasi, Parade Foto Mitra, Ekspor Excel, Mode Publik & Cadangan -->
        <div class="card">
          <h3>Alat Lengkap, Parade Foto Sinar Mitra &amp; Cadangan</h3>
          <button type="button" class="btn btn-primary" id="btn-lainnya-open-simpro">Buka SIM Sekolah Pro (Akses Bolak-Balik)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-simpro-2way">Sync 2-Arah SIM Sekolah Pro (Siswa, Jurnal &amp; LJK)</button>
          <button type="button" class="btn btn-primary" id="btn-lainnya-open-ljk">Mesin Koreksi LJK Presisi (by Ilyas)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-mitra">Atur Parade Foto &amp; Galeri Sinar Mitra (Pilar 26)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-xlsx">Ekspor Excel Multi-Sheet (.xlsx) Lengkap</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-qr">QR Code &amp; Tautan Mode Baca Publik (?mode=publik)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-summary-png">Buat Kartu Ringkasan Visual (PNG Share WA)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-ljk-tpl">Template LJK BI 20/30/40 PG + Esai (A4/F4)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-agenda">Kalender Agenda Proyek &amp; Tenggat Tugas (PDF)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-portfolio">Bundel Portofolio Digital Siswa (1-Klik PDF)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-desk-labels">Label Nama Meja &amp; Denah Ruang Ujian (PDF)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-achievements">Rekap Prestasi &amp; Piagam Batch BI (PDF)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-kktp-rtl">Analisis KKTP &amp; Rencana Tindak Lanjut (PDF)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-pwa">Mode PWA Offline &amp; Pengingat Tenggat</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-cloud-sync">Sinkronisasi Cloud Firebase / Bridge JSON</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-monthly">Laporan Bulanan Kepala Sekolah (1-Klik PDF)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-schedule">Sinkron JadwalPro → Jadwal Mengajar Harian</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-zip">Arsip Snapshot &amp; Restore 1-Klik (.zip)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-all-tools">Semua Alat SiAdmin BI SMP (25+ Modul)</button>
          <button type="button" class="btn btn-outline" id="btn-open-letter">Generator Surat Aktif, Lomba &amp; Dispensasi (PDF)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-guide">Petunjuk Penggunaan (Guide) &amp; Tur Sorot</button>
          <div class="form-grid cols-2">
            <button type="button" class="btn btn-outline" id="btn-export-json">Ekspor Cadangan JSON</button>
            ${isPublicMode ? `<span></span>` : `<label class="btn btn-outline" style="cursor:pointer;">Pulihkan JSON<input type="file" accept=".json,application/json" id="in-json-restore" class="hidden" /></label>`}
          </div>
          <button type="button" class="btn btn-danger" id="btn-logout-web">Kembali ke Layar Awal</button>
        </div>
      </div>`;

    el.querySelectorAll("[data-go-perangkat]").forEach((b) => b.addEventListener("click", () => {
      state.selectedGrade = Number(b.dataset.goPerangkat);
      state.activeTab = "perangkat";
      saveState(); setActiveView();
    }));
    const supBtn = el.querySelector("#btn-supervisi-kepsek");
    if (supBtn) supBtn.addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openSupervisiBundleModal());

    const applyPerBtn = el.querySelector("#btn-apply-period");
    if (applyPerBtn) applyPerBtn.addEventListener("click", () => {
      const y = el.querySelector("#sel-period-year").value;
      const s = el.querySelector("#sel-period-sem").value;
      switchPeriod(y, s);
    });

    el.querySelectorAll("[data-theme-set]").forEach((b) => b.addEventListener("click", () => {
      state.theme = b.dataset.themeSet; saveState(); applyAppearance(); renderLainnya(el); showToast("Tema diperbarui.");
    }));
    el.querySelectorAll("[data-font-set]").forEach((b) => b.addEventListener("click", () => {
      state.fontScale = b.dataset.fontSet; saveState(); applyAppearance(); renderLainnya(el); showToast("Ukuran teks diperbarui.");
    }));
    el.querySelectorAll("[data-accent-set]").forEach((b) => b.addEventListener("click", () => {
      state.accent = b.dataset.accentSet; saveState(); applyAppearance(); renderLainnya(el); showToast("Warna aksen diperbarui.");
    }));
    el.querySelectorAll("[data-preset]").forEach((b) => b.addEventListener("click", () => {
      const pr = THEME_PRESETS[b.dataset.preset];
      if (!pr) return;
      state.theme = pr.theme;
      state.accent = pr.accent === "navy" ? "gold" : pr.accent;
      saveState(); applyAppearance(); renderLainnya(el); showToast(`Preset ${pr.label} diterapkan.`);
    }));
    el.querySelector("#btn-toggle-tips").addEventListener("click", () => {
      toggleTooltipEngine();
      renderLainnya(el);
    });

    const resetBtn = el.querySelector("#btn-reset-id");
    if (resetBtn) resetBtn.addEventListener("click", () => {
      state.profile = { ...DEFAULT_PROFILE, leftLogoDataUrl: state.profile.leftLogoDataUrl, rightLogoDataUrl: state.profile.rightLogoDataUrl };
      saveState(); showToast("Identitas dikembalikan ke SMPN 1 Gondang."); renderLainnya(el);
    });

    const bindLogo = (id, key, label) => {
      const inp = el.querySelector(id);
      if (!inp) return;
      inp.addEventListener("change", (ev) => {
        const f = ev.target.files[0]; if (!f) return;
        const r = new FileReader();
        r.onload = () => { state.profile[key] = String(r.result || ""); saveState(); showToast(`${label} diperbarui.`); renderLainnya(el); };
        r.readAsDataURL(f);
      });
    };
    bindLogo("#in-logo-left", "leftLogoDataUrl", "Logo Kabupaten (kiri)");
    bindLogo("#in-logo-right", "rightLogoDataUrl", "Logo Sekolah (kanan)");

    const fProf = el.querySelector("#f-profile");
    if (fProf) fProf.addEventListener("submit", (ev) => {
      ev.preventDefault(); const fd = new FormData(ev.target);
      ["governmentName", "departmentName", "schoolName", "schoolAddress", "schoolNpsn", "skNumber", "whatsappNumber", "principalName", "principalNip", "teacherName", "teacherNip"].forEach((k) => {
        state.profile[k] = String(fd.get(k) || "").trim();
      });
      saveState(); applyAppearance(); showToast("Identitas sekolah tersimpan."); renderLainnya(el);
    });

    el.querySelector("#btn-lainnya-open-simpro").addEventListener("click", openSimProOverlay);
    el.querySelector("#btn-lainnya-simpro-2way").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openSimProTwoWaySyncModal());
    el.querySelector("#btn-lainnya-open-ljk").addEventListener("click", openLjkOverlay);
    el.querySelector("#btn-lainnya-mitra").addEventListener("click", () => {
      if (window.MitraShowcase && typeof window.MitraShowcase.openModal === "function") window.MitraShowcase.openModal();
      else showToast("Modul Parade Foto Mitra belum siap.");
    });
    el.querySelector("#btn-lainnya-xlsx").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.exportAllExcelXlsx());
    el.querySelector("#btn-lainnya-qr").addEventListener("click", openQrPublicModal);
    el.querySelector("#btn-lainnya-summary-png").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openSummaryCardModal());
    el.querySelector("#btn-lainnya-ljk-tpl").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openLjkTemplateModal());
    el.querySelector("#btn-lainnya-agenda").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openProjectAgendaModal());
    el.querySelector("#btn-lainnya-portfolio").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openPortfolioModal());
    el.querySelector("#btn-lainnya-desk-labels").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openDeskLabelsModal());
    el.querySelector("#btn-lainnya-achievements").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openAchievementsModal());
    el.querySelector("#btn-lainnya-kktp-rtl").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openKktpRtlModal());
    el.querySelector("#btn-lainnya-pwa").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openPwaRemindersModal());
    el.querySelector("#btn-lainnya-cloud-sync").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openCloudSyncModal());
    el.querySelector("#btn-lainnya-monthly").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.runTool("monthly"));
    el.querySelector("#btn-lainnya-schedule").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openScheduleSyncModal());
    el.querySelector("#btn-lainnya-zip").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openPeriodZipBackupModal());
    el.querySelector("#btn-lainnya-all-tools").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openAllToolsModal());
    el.querySelector("#btn-open-letter").addEventListener("click", openLetterModal);
    el.querySelector("#btn-lainnya-guide").addEventListener("click", openGuideModal);

    el.querySelector("#btn-export-json").addEventListener("click", () => {
      const mitraData = (window.MitraShowcase && window.MitraShowcase.exportData) ? window.MitraShowcase.exportData() : null;
      const payload = { ...state, mitraShowcase: mitraData };
      downloadText(`Cadangan_SiAdmin_BI_SMP_${todayIso()}.json`, JSON.stringify(payload, null, 2), "application/json");
      showToast("Cadangan JSON lengkap berhasil diunduh.");
    });
    const jsonIn = el.querySelector("#in-json-restore");
    if (jsonIn) jsonIn.addEventListener("change", (ev) => {
      const f = ev.target.files[0]; if (!f) return;
      const r = new FileReader();
      r.onload = () => {
        try {
          const parsed = JSON.parse(String(r.result || "{}"));
          if (parsed && typeof parsed === "object" && parsed.profile) {
            if (parsed.mitraShowcase && window.MitraShowcase && window.MitraShowcase.importData) {
              window.MitraShowcase.importData(parsed.mitraShowcase);
            }
            state = { ...loadState(), ...parsed, entered: true };
            saveState(); setActiveView(); showToast("Cadangan JSON berhasil dipulihkan.");
          } else showToast("Format berkas JSON tidak valid.");
        } catch (e) { showToast("Gagal membaca file JSON."); }
      };
      r.readAsText(f);
    });
    el.querySelector("#btn-logout-web").addEventListener("click", () => {
      isPublicMode = false;
      state.entered = false; saveState(); setActiveView();
    });
  }

  /* ==================== QR CODE & MODE BACA PUBLIK ==================== */
  function loadScriptOnce(src) {
    return new Promise((resolve, reject) => {
      if (document.querySelector(`script[src="${src}"]`)) { resolve(); return; }
      const s = document.createElement("script");
      s.src = src; s.async = true;
      s.onload = () => resolve();
      s.onerror = () => reject(new Error("Gagal memuat " + src));
      document.head.appendChild(s);
    });
  }

  function openQrPublicModal() {
    const baseUrl = window.location.href.split("?")[0];
    const pubUrl = baseUrl + "?mode=publik";
    openModal(`
      <h3>QR Code &amp; Mode Baca Publik</h3>
      <p style="font-size:0.78rem;color:var(--text-muted);">Bagikan tautan atau pindai QR Code di bawah untuk membuka <strong>SiAdmin BI SMP</strong> dalam mode hanya-baca (aman untuk Kepala Sekolah, Pengawas &amp; Guru Tamu).</p>
      <div id="qr-canvas-box" style="display:flex;justify-content:center;padding:14px;background:#FFFFFF;border-radius:14px;">
        <div class="skeleton-shimmer" style="width:180px;height:180px;"></div>
      </div>
      <input readonly value="${esc(pubUrl)}" id="qr-pub-input" />
      <div class="card-row">
        <button type="button" class="btn btn-outline btn-sm" id="qr-copy-btn">Salin Tautan</button>
        <button type="button" class="btn btn-primary btn-sm" id="qr-preview-btn">Pratinjau Mode Publik</button>
        <button type="button" class="btn btn-outline btn-sm" id="qr-close-btn">Tutup</button>
      </div>`, async (box) => {
      box.querySelector("#qr-close-btn").addEventListener("click", closeModal);
      box.querySelector("#qr-copy-btn").addEventListener("click", () => {
        navigator.clipboard?.writeText(pubUrl).catch(() => {});
        showToast("Tautan Mode Publik disalin!");
      });
      box.querySelector("#qr-preview-btn").addEventListener("click", () => {
        isPublicMode = true;
        state.entered = true;
        closeModal();
        setActiveView();
        showToast("Mode Baca Publik aktif.");
      });
      try {
        await loadScriptOnce("lib/qrcode.min.js");
        const holder = box.querySelector("#qr-canvas-box");
        holder.innerHTML = "";
        if (window.QRCode) {
          new window.QRCode(holder, { text: pubUrl, width: 180, height: 180, colorDark: "#0E1B2E", colorLight: "#FFFFFF" });
        } else {
          holder.innerHTML = `<span style="color:#0E1B2E;font-size:0.8rem;">QR siap melalui tautan di bawah.</span>`;
        }
      } catch (e) {
        box.querySelector("#qr-canvas-box").innerHTML = `<span style="color:#0E1B2E;font-size:0.8rem;">Gunakan tautan Mode Publik di bawah.</span>`;
      }
    });
  }

  /* ==================== QUICK TOOL MODALS ==================== */
  function openSpinnerModal() {
    const names = state.students.map((s) => s.name);
    openModal(`
      <h3>Spinner Pengacak Nama &amp; Kelompok</h3>
      <div class="card" style="text-align:center;"><div id="spin-result" style="font-size:1.2rem;font-weight:700;color:var(--secondary);padding:12px;">Siap Memutar!</div></div>
      <div class="form-grid cols-2">
        <button type="button" class="btn btn-primary" id="btn-spin-one">Acak 1 Siswa</button>
        <button type="button" class="btn btn-outline" id="btn-split-grp">Bagi 2 Kelompok</button>
      </div>
      <div id="grp-out" style="font-size:0.84rem;color:var(--text-muted);"></div>
      <button type="button" class="btn btn-outline" id="c-sp">Tutup</button>`, (m) => {
      m.querySelector("#c-sp").addEventListener("click", closeModal);
      m.querySelector("#btn-spin-one").addEventListener("click", () => {
        const out = m.querySelector("#spin-result");
        if (!names.length) { out.textContent = "Tambahkan siswa terlebih dahulu."; return; }
        let step = 0;
        const t = setInterval(() => {
          out.textContent = names[Math.floor(Math.random() * names.length)];
          if (++step > 12) clearInterval(t);
        }, 70);
      });
      m.querySelector("#btn-split-grp").addEventListener("click", () => {
        const shuf = [...names].sort(() => Math.random() - 0.5);
        const half = Math.ceil(shuf.length / 2);
        m.querySelector("#grp-out").innerHTML = `<strong>Kelompok 1:</strong> ${esc(shuf.slice(0, half).join(", ") || "-")}<br><strong>Kelompok 2:</strong> ${esc(shuf.slice(half).join(", ") || "-")}`;
      });
    });
  }

  function openTimerModal() {
    let sec = 300;
    const fmt = (s) => `${String(Math.floor(s / 60)).padStart(2, "0")}:${String(s % 60).padStart(2, "0")}`;
    openModal(`
      <h3>Timer Diskusi / Kuis Kelas</h3>
      <div id="tm-display" style="text-align:center;font-size:2.8rem;font-family:'JetBrains Mono',monospace;color:var(--secondary);padding:12px 0;">05:00</div>
      <div class="h-scroll" style="justify-content:center;">
        ${[2, 5, 10, 15, 30].map((min) => `<button type="button" class="chip" data-min="${min}">${min} Menit</button>`).join("")}
      </div>
      <div class="form-grid cols-2">
        <button type="button" class="btn btn-primary" id="tm-start">Mulai</button>
        <button type="button" class="btn btn-outline" id="tm-stop">Jeda / Tutup</button>
      </div>`, (m) => {
      const disp = m.querySelector("#tm-display");
      m.querySelectorAll("[data-min]").forEach((b) => b.addEventListener("click", () => {
        clearInterval(timerInterval); timerInterval = null;
        sec = Number(b.dataset.min) * 60; disp.textContent = fmt(sec);
      }));
      m.querySelector("#tm-start").addEventListener("click", () => {
        if (timerInterval) return;
        timerInterval = setInterval(() => {
          if (sec <= 0) { clearInterval(timerInterval); timerInterval = null; disp.textContent = "SELESAI!"; return; }
          sec -= 1; disp.textContent = fmt(sec);
        }, 1000);
      });
      m.querySelector("#tm-stop").addEventListener("click", closeModal);
    });
  }

  function openKbbiModal() {
    openModal(`
      <h3>Kamus KBBI Baku vs Tidak Baku</h3>
      <input id="kbbi-q" placeholder="Cari kata..." />
      <table style="width:100%;font-size:0.82rem;border-collapse:collapse;">
        <thead><tr><th style="text-align:left;padding:6px;border-bottom:1px solid var(--border);color:var(--secondary);">Baku (KBBI)</th><th style="text-align:left;padding:6px;border-bottom:1px solid var(--border);">Tidak Baku</th></tr></thead>
        <tbody id="kbbi-body"></tbody>
      </table>
      <div class="card-row">
        <button type="button" class="btn btn-outline" id="c-kb">Tutup</button>
        <button type="button" class="btn btn-primary btn-sm" id="kb-fc">Kartu Saku EYD V (A4)</button>
      </div>`, (m) => {
      const tbody = m.querySelector("#kbbi-body");
      const draw = (q) => {
        tbody.innerHTML = KBBI_PAIRS.filter(([a, b]) => !q || a.includes(q) || b.includes(q))
          .map(([a, b]) => `<tr><td style="padding:6px;border-bottom:1px solid var(--border);font-weight:700;color:var(--primary);">${esc(a)}</td><td style="padding:6px;border-bottom:1px solid var(--border);color:var(--text-muted);">${esc(b)}</td></tr>`).join("");
      };
      draw("");
      m.querySelector("#kbbi-q").addEventListener("input", (ev) => draw(ev.target.value.trim().toLowerCase()));
      m.querySelector("#c-kb").addEventListener("click", closeModal);
      m.querySelector("#kb-fc").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openLiteraryFlashcardsModal("eyd"));
    });
  }

  function openJpProgressModal() {
    let effWeeks = 18;
    let jpPerWeek = 5;
    const render = (m) => {
      const byGroup = {};
      state.journals.forEach((j) => {
        const k = j.classGroup || "VII-A";
        byGroup[k] = (byGroup[k] || 0) + Number(j.jp || 0);
      });
      const calHolidays = (state.calendarEvents || []).filter((e) => /libur|cuti|ujian|asesmen/i.test(String(e.category || "") + " " + String(e.title || ""))).length;
      const target = Math.max(10, effWeeks * jpPerWeek);
      const effDays = Math.max(0, effWeeks * 5 - calHolidays);

      m.innerHTML = `
        <h3>Kalkulator Target JP Semester &amp; Kalender Efektif</h3>
        <p style="font-size:0.78rem;color:var(--text-muted);">Hitung target JP Prota/Promes terhadap realisasi Jurnal serta potongan hari libur/ujian kalender (${calHolidays} agenda non-KBM tercatat • Preset Kaldik Jatim: Ganjil 23 pekan / Genap 25 pekan).</p>
        <div style="display:flex;gap:6px;flex-wrap:wrap;margin-bottom:8px;">
          <button type="button" class="btn btn-outline btn-sm" id="jp-kaldik-sync">Gunakan Kaldik Jatim 2026/2027</button>
        </div>
        <div class="form-grid cols-2">
          <label class="field">Pekan Efektif Semester<input type="number" id="jp-weeks" min="10" max="26" value="${effWeeks}" /></label>
          <label class="field">JP BI / Pekan<input type="number" id="jp-perwk" min="2" max="8" value="${jpPerWeek}" /></label>
        </div>
        <div class="kpi-grid">
          <div class="kpi-card"><div class="kpi-val">${target} JP</div><div class="kpi-label">Target Semester</div></div>
          <div class="kpi-card"><div class="kpi-val">${effDays} Hr</div><div class="kpi-label">Estimasi Hari Efektif</div></div>
        </div>
        <div class="item-list" style="max-height:36vh;">
          ${Object.keys(byGroup).length ? Object.entries(byGroup).map(([g, jp]) => {
            const pct = Math.min(100, Math.round((jp / target) * 100));
            const remJp = Math.max(0, target - jp);
            return `<div class="item-card"><div class="card-row"><strong>${esc(g)}</strong><span class="badge ${pct < 50 ? "badge-draft" : "badge-ready"}">${jp}/${target} JP (${pct}%) • Sisa ${remJp} JP</span></div>
              <div style="height:8px;background:var(--surface-variant);border-radius:999px;overflow:hidden;"><div style="height:100%;width:${pct}%;background:${pct < 50 ? "#E0C06E" : "#7FD1AE"};"></div></div></div>`;
          }).join("") : "<p>Belum ada jurnal mengajar pada periode ini.</p>"}
        </div>
        <div class="card-row">
          <button type="button" class="btn btn-outline btn-sm" id="c-jp">Tutup</button>
          <button type="button" class="btn btn-primary btn-sm" id="p-jp">Cetak Analisis Target JP PDF</button>
        </div>`;

      m.querySelector("#jp-weeks").addEventListener("change", (ev) => { effWeeks = Math.max(10, Math.min(26, Number(ev.target.value || 18))); render(m); });
      const jpKaldikBtn = m.querySelector("#jp-kaldik-sync");
      if (jpKaldikBtn) jpKaldikBtn.addEventListener("click", async () => {
        if (window.SiAdminFeatures && window.SiAdminFeatures.importKaldikJatimPreset) {
          await window.SiAdminFeatures.importKaldikJatimPreset({ quiet: true });
        }
        effWeeks = String(state.profile.semester || "").toLowerCase() === "genap" ? 25 : 23;
        render(m);
        showToast(`Kaldik Jatim diterapkan (${effWeeks} pekan efektif ${state.profile.semester}).`);
      });
      m.querySelector("#jp-perwk").addEventListener("change", (ev) => { jpPerWeek = Math.max(2, Math.min(8, Number(ev.target.value || 5))); render(m); });
      m.querySelector("#c-jp").addEventListener("click", closeModal);
      m.querySelector("#p-jp").addEventListener("click", () => {
        const trs = Object.entries(byGroup).map(([g, jp], i) => {
          const pct = Math.min(100, Math.round((jp / target) * 100));
          return `<tr><td>${i + 1}</td><td>${esc(g)}</td><td>${jp} JP</td><td>${target} JP</td><td>${Math.max(0, target - jp)} JP</td><td>${pct}%</td></tr>`;
        }).join("") || `<tr><td colspan="6">Belum ada jurnal tercatat.</td></tr>`;
        triggerOfficialPrint(
          `ANALISIS KALENDER EFEKTIF & TARGET JP SEMESTER (${state.profile.academicYear} ${state.profile.semester})`,
          `<p style="font-size:11px;"><strong>Parameter:</strong> ${effWeeks} Pekan Efektif × ${jpPerWeek} JP/minggu = <strong>${target} JP/rombel</strong> • Estimasi Hari Efektif: <strong>${effDays} Hari</strong> (potongan ${calHolidays} agenda libur/asesmen kalender).</p>
           <table class="print-table"><thead><tr><th>No</th><th>Rombel</th><th>Realisasi JP</th><th>Target JP</th><th>Sisa Kekurangan</th><th>Capaian</th></tr></thead><tbody>${trs}</tbody></table>`
        );
      });
    };
    openModal(`<div></div>`, render, { wide: true });
  }

  function openLetterModal() {
    const first = state.students[0] || { name: "", nisn: "", classGroup: "VIII-A" };
    openModal(`
      <h3>Generator Surat Resmi Siswa PDF</h3>
      <form id="f-lt" class="form-grid">
        <label class="field">Jenis Surat<select name="type"><option value="Aktif">Surat Keterangan Siswa Aktif</option><option value="Lomba">Surat Tugas / Pengantar Lomba</option><option value="Dispensasi">Surat Keterangan Dispensasi</option></select></label>
        <label class="field">Nomor Surat<input name="num" value="00${state.letters.length + 1}/421.3/SKA/${new Date().getFullYear()}" /></label>
        <label class="field">Nama Siswa<input name="name" value="${esc(first.name)}" required /></label>
        <div class="form-grid cols-2">
          <label class="field">NISN<input name="nisn" value="${esc(first.nisn || "")}" /></label>
          <label class="field">Kelas<input name="classGroup" value="${esc(first.classGroup || "VIII-A")}" /></label>
        </div>
        <label class="field">Keperluan / Nama Kegiatan<input name="purpose" value="administrasi beasiswa / kegiatan sekolah" /></label>
        <div class="card-row"><button type="button" class="btn btn-outline" id="c-lt">Batal</button><button type="submit" class="btn btn-primary">Cetak Surat PDF</button></div>
      </form>`, (m) => {
      m.querySelector("#c-lt").addEventListener("click", closeModal);
      m.querySelector("#f-lt").addEventListener("submit", (ev) => {
        ev.preventDefault(); const fd = new FormData(ev.target);
        const type = String(fd.get("type"));
        const rec = {
          id: uid("lt"), type, num: String(fd.get("num")), name: String(fd.get("name")),
          nisn: String(fd.get("nisn")) || "-", classGroup: String(fd.get("classGroup")), purpose: String(fd.get("purpose"))
        };
        state.letters.unshift(rec); saveState(); closeModal();
        const title = type === "Lomba" ? "SURAT TUGAS / PENGANTAR LOMBA SISWA" : type === "Dispensasi" ? "SURAT KETERANGAN DISPENSASI SISWA" : "SURAT KETERANGAN SISWA AKTIF";
        triggerOfficialPrint(title, `
          <p style="text-align:center;font-size:12px;margin-bottom:14px;">Nomor: ${esc(rec.num)}</p>
          <p style="font-size:12.5px;line-height:1.7;">Yang bertanda tangan di bawah ini, Kepala <strong>${esc(state.profile.schoolName)}</strong>, menerangkan dengan sesungguhnya bahwa:</p>
          <table style="margin:12px 24px;font-size:12.5px;line-height:1.9;">
            <tr><td style="width:140px;">Nama Lengkap</td><td>: <strong>${esc(rec.name)}</strong></td></tr>
            <tr><td>NISN</td><td>: ${esc(rec.nisn)}</td></tr>
            <tr><td>Kelas / Rombel</td><td>: ${esc(rec.classGroup)}</td></tr>
            <tr><td>Tahun Pelajaran</td><td>: ${esc(state.profile.academicYear)} (Semester ${esc(state.profile.semester)})</td></tr>
          </table>
          <p style="font-size:12.5px;line-height:1.7;margin-top:10px;">Adalah benar peserta didik aktif pada ${esc(state.profile.schoolName)}. Surat ini diterbitkan untuk keperluan <strong>${esc(rec.purpose)}</strong>. Demikian untuk dipergunakan sebagaimana mestinya.</p>
        `, true);
      });
    });
  }

  function downloadText(filename, content, mime) {
    const blob = new Blob([content], { type: mime });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url; a.download = filename;
    document.body.appendChild(a); a.click(); a.remove();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
  }

  /* ==================== SMART FLOATING TOOLTIP ENGINE (PILAR 10) ==================== */
  let tipEl = null;
  let tipTimer = null;
  function isTooltipsEnabled() { return localStorage.getItem(TOOLTIP_PREF_KEY) !== "0"; }
  function toggleTooltipEngine() {
    const next = isTooltipsEnabled() ? "0" : "1";
    localStorage.setItem(TOOLTIP_PREF_KEY, next);
    if (next === "0" && tipEl) tipEl.classList.remove("is-visible");
    showToast(next === "1" ? "Tooltip hover aktif (Alt+H)." : "Tooltip hover dinonaktifkan (Alt+H).");
  }
  function initTooltipEngine() {
    if (window.matchMedia("(pointer: coarse)").matches) return;
    tipEl = document.createElement("div");
    tipEl.className = "sim-hover-tip";
    tipEl.setAttribute("role", "tooltip");
    document.body.appendChild(tipEl);

    const getTip = (node) => {
      const target = node && node.closest ? node.closest("[data-tip], [title]") : null;
      if (!target) return null;
      if (target.hasAttribute("title")) {
        const t = target.getAttribute("title");
        if (t && !target.getAttribute("data-tip")) target.setAttribute("data-tip", t);
        target.removeAttribute("title");
      }
      const text = target.getAttribute("data-tip");
      return text ? { target, text } : null;
    };

    const showFor = (target, text) => {
      if (!isTooltipsEnabled()) return;
      tipEl.textContent = text;
      tipEl.classList.add("is-visible");
      const r = target.getBoundingClientRect();
      const tw = tipEl.offsetWidth || 180;
      const th = tipEl.offsetHeight || 34;
      let left = r.left + r.width / 2 - tw / 2;
      left = Math.max(8, Math.min(window.innerWidth - tw - 8, left));
      let top = r.top - th - 8;
      if (top < 8) top = r.bottom + 8;
      tipEl.style.left = left + "px";
      tipEl.style.top = top + "px";
    };

    const hideTip = () => {
      clearTimeout(tipTimer);
      if (tipEl) tipEl.classList.remove("is-visible");
    };

    document.addEventListener("pointerover", (ev) => {
      const found = getTip(ev.target);
      clearTimeout(tipTimer);
      if (!found) { hideTip(); return; }
      tipTimer = setTimeout(() => showFor(found.target, found.text), 170);
    });
    document.addEventListener("pointerout", (ev) => {
      if (!ev.relatedTarget || !getTip(ev.relatedTarget)) hideTip();
    });
    document.addEventListener("focusin", (ev) => {
      const found = getTip(ev.target);
      if (found) showFor(found.target, found.text);
    });
    document.addEventListener("focusout", hideTip);
    document.addEventListener("keydown", (ev) => { if (ev.key === "Escape") hideTip(); });
  }

  /* ==================== SPOTLIGHT ONBOARDING TOUR (PILAR 23) ==================== */
  function startSpotlightTour() {
    const steps = [
      { sel: "#home-kpi-grid", title: "Statistik Live & Sparklines", text: "Pantau jumlah Perangkat Deep Learning, Jurnal & JP, Siswa, serta Rata-rata Nilai secara real-time." },
      { sel: "#home-calendar-section", title: "Kalender 1 Bulan Interaktif", text: "Klik tanggal mana saja untuk menambah agenda/pengumuman. Badge merah otomatis muncul di WA & lonceng." },
      { sel: "#bottom-nav", title: "Navigasi 5-Slot Multi-Device", text: "Berpindah cepat antara Beranda, 33 Perangkat Deep Learning, Jurnal, Nilai/LJK, dan Lainnya." },
      { sel: "#btn-topbar-search", title: "Command Palette (Ctrl+K)", text: "Cari dokumen, siswa, atau jalankan perintah AI cepat seperti 'kelas 8', 'mode terang', atau 'ekspor excel'." }
    ];
    const overlay = document.getElementById("spotlight-overlay");
    let idx = 0;
    let prevEl = null;

    const cleanup = () => {
      if (prevEl) prevEl.classList.remove("spotlight-ring");
      overlay.classList.add("hidden");
      overlay.innerHTML = "";
    };

    const showStep = () => {
      if (prevEl) prevEl.classList.remove("spotlight-ring");
      if (idx >= steps.length) {
        localStorage.setItem(ONBOARDING_KEY, "1");
        cleanup();
        showToast("Tur interaktif selesai! Selamat berkarya.");
        return;
      }
      const st = steps[idx];
      const target = document.querySelector(st.sel);
      if (target) {
        target.scrollIntoView({ behavior: "smooth", block: "center" });
        target.classList.add("spotlight-ring");
        prevEl = target;
      }
      overlay.classList.remove("hidden");
      overlay.innerHTML = `
        <div class="spotlight-card">
          <div class="card-row"><span class="badge badge-ready">Langkah ${idx + 1} / ${steps.length}</span><button type="button" class="btn btn-outline btn-sm" id="sp-skip">Lewati</button></div>
          <h4>${esc(st.title)}</h4>
          <p style="font-size:0.82rem;color:var(--text-muted);">${esc(st.text)}</p>
          <div class="card-row">
            <button type="button" class="btn btn-outline btn-sm" id="sp-prev" ${idx === 0 ? "disabled" : ""}>Sebelumnya</button>
            <button type="button" class="btn btn-primary btn-sm" id="sp-next">${idx === steps.length - 1 ? "Selesai" : "Lanjut"}</button>
          </div>
        </div>`;
      overlay.querySelector("#sp-skip").addEventListener("click", cleanup);
      overlay.querySelector("#sp-prev").addEventListener("click", () => { idx = Math.max(0, idx - 1); showStep(); });
      overlay.querySelector("#sp-next").addEventListener("click", () => { idx += 1; showStep(); });
    };
    showStep();
  }

  /* ==================== HERO TYPING TEXT (PILAR 3) ==================== */
  function startHeroTyping() {
    const el = document.getElementById("hero-typing-text");
    if (!el) return;
    const phrases = [
      "Kurikulum Merdeka Deep Learning Fase D",
      "33 Perangkat Ajar Nyata Kelas VII, VIII & IX",
      "Mindful • Meaningful • Joyful Learning",
      "Koreksi LJK Presisi, Ekspor Excel & PDF Resmi"
    ];
    if (window.matchMedia("(prefers-reduced-motion: reduce)").matches) {
      el.textContent = phrases[0];
      return;
    }
    let pi = 0, ci = phrases[0].length, dir = -1;
    setInterval(() => {
      const cur = phrases[pi];
      ci += dir;
      if (ci <= 0) { dir = 1; pi = (pi + 1) % phrases.length; ci = 0; }
      else if (ci >= cur.length + 12) { dir = -1; }
      el.textContent = phrases[pi].slice(0, Math.min(ci, phrases[pi].length));
    }, 68);
  }

  /* ==================== FLOATING WHATSAPP CTA (PILAR 7) ==================== */
  const waBtn = document.getElementById("wa-fab-btn");
  const waBubble = document.getElementById("wa-bubble");
  if (waBtn && waBubble) {
    waBtn.addEventListener("click", () => waBubble.classList.toggle("hidden"));
    document.getElementById("wa-bubble-close").addEventListener("click", () => waBubble.classList.add("hidden"));
    document.getElementById("wa-agenda-jump").addEventListener("click", () => {
      waBubble.classList.add("hidden");
      state.entered = true; state.activeTab = "home"; saveState(); setActiveView();
      setTimeout(() => document.getElementById("home-calendar-section")?.scrollIntoView({ behavior: "smooth" }), 120);
    });
    document.getElementById("wa-send-btn").addEventListener("click", () => {
      const num = String(state.profile.whatsappNumber || "+628XXXXXX").replace(/[^\d]/g, "");
      const target = num.startsWith("0") ? "62" + num.slice(1) : (num || "628XXXXXX");
      const msg = encodeURIComponent(`Halo, rekap ${APP_NAME} (${state.profile.schoolName} • TP ${state.profile.academicYear}): ${state.devices.length} perangkat Deep Learning, ${state.journals.length} jurnal, ${getTotalAgendaCount()} agenda aktif.`);
      window.open(`https://wa.me/${target}?text=${msg}`, "_blank", "noopener");
    });
  }

  /* ==================== INIT & GLOBAL EVENTS ==================== */
  document.getElementById("btn-enter-app").addEventListener("click", () => {
    isPublicMode = false;
    state.entered = true; saveState(); setActiveView(); showToast("Selamat datang di ruang kerja SiAdmin BI SMP.");
  });
  document.getElementById("btn-enter-public").addEventListener("click", () => {
    isPublicMode = true;
    state.entered = true; setActiveView(); showToast("Mode Baca Publik aktif (hanya-baca).");
  });
  document.getElementById("btn-exit-public").addEventListener("click", () => {
    isPublicMode = false;
    applyAppearance(); renderActiveTab(); showToast("Mode Edit Guru aktif.");
  });

  document.querySelectorAll(".pill-nav-item").forEach((btn) => btn.addEventListener("click", () => {
    if (btn.dataset.action === "scan-ljk") {
      openLjkOverlay();
      return;
    }
    closeLjkOverlay();
    state.activeTab = btn.dataset.tab;
    saveState(); setActiveView();
  }));
  document.getElementById("btn-topbar-theme").addEventListener("click", () => {
    state.theme = state.theme === "dark" ? "light" : "dark";
    saveState(); applyAppearance(); showToast(state.theme === "dark" ? "Mode Gelap aktif." : "Mode Terang aktif.");
  });
  document.getElementById("btn-topbar-guide").addEventListener("click", openGuideModal);
  document.getElementById("btn-topbar-bell").addEventListener("click", () => {
    state.activeTab = "home"; saveState(); setActiveView();
    setTimeout(() => document.getElementById("home-calendar-section")?.scrollIntoView({ behavior: "smooth" }), 120);
  });
  document.getElementById("btn-topbar-release").addEventListener("click", openReleaseModal);
  document.getElementById("btn-check-update").addEventListener("click", openReleaseModal);
  document.getElementById("build-strip").addEventListener("click", openReleaseModal);
  document.getElementById("app-modal").addEventListener("click", (ev) => {
    if (ev.target.id === "app-modal") closeModal();
  });

  // Global Keyboard Shortcuts: Ctrl+K (Command Palette) & Alt+H (Tooltip Engine)
  document.addEventListener("keydown", (ev) => {
    if ((ev.ctrlKey || ev.metaKey) && ev.key.toLowerCase() === "k") {
      ev.preventDefault();
      if (window.SiAdminFeatures && typeof window.SiAdminFeatures.openGlobalSearchModal === "function") {
        window.SiAdminFeatures.openGlobalSearchModal();
      }
    } else if (ev.altKey && ev.key.toLowerCase() === "h") {
      ev.preventDefault();
      toggleTooltipEngine();
    }
  });

  function openLjkOverlay() {
    const overlay = document.getElementById("ljk-overlay");
    const iframe = document.getElementById("ljk-iframe");
    if (!iframe.src || !iframe.src.includes("koreksi-ljk")) {
      iframe.src = "koreksi-ljk.html";
    }
    overlay.classList.remove("hidden");
    document.querySelectorAll(".pill-nav-item").forEach((b) => {
      b.classList.toggle("active", b.dataset.action === "scan-ljk");
    });
  }

  function closeLjkOverlay() {
    document.getElementById("ljk-overlay").classList.add("hidden");
    const navTarget = state.activeTab === "perangkat" ? "lainnya" : state.activeTab;
    document.querySelectorAll(".pill-nav-item").forEach((b) => {
      b.classList.toggle("active", b.dataset.action !== "scan-ljk" && b.dataset.tab === navTarget);
    });
  }

  function syncLjkIdentity() {
    try {
      const p = state.profile;
      const raw = localStorage.getItem("ljk1");
      const s = raw ? JSON.parse(raw) : {};
      s.cfg = s.cfg || {};
      s.cfg.sekolah = p.schoolName;
      s.cfg.tp = p.academicYear;
      s.cfg.sem = p.semester;
      s.cfg.guru = p.teacherName;
      s.cfg.nipG = p.teacherNip;
      s.cfg.kepsek = p.principalName;
      s.cfg.nipK = p.principalNip;
      localStorage.setItem("ljk1", JSON.stringify(s));
      const iframe = document.getElementById("ljk-iframe");
      if (iframe && iframe.contentWindow) iframe.contentWindow.location.reload();
      showToast(`Identitas ${p.schoolName} disinkronkan ke Koreksi LJK.`);
    } catch (e) {
      showToast("Gagal menyinkronkan identitas ke Koreksi LJK.");
    }
  }

  document.getElementById("btn-close-ljk").addEventListener("click", closeLjkOverlay);
  document.getElementById("btn-sync-ljk-id").addEventListener("click", syncLjkIdentity);

  function buildSimProTargetUrl() {
    let base = "https://sim-sekolah-pro.vercel.app/";
    try {
      const gas = (localStorage.getItem("se26_gas_url") || "").trim();
      const syncKey = (localStorage.getItem("se26_sync_key") || "").trim();
      const qs = new URLSearchParams();
      if (gas) qs.set("gas", gas);
      if (syncKey) qs.set("sync", syncKey);
      const qStr = qs.toString();
      if (qStr) base += "?" + qStr;
    } catch (e) {}
    return base;
  }

  function absorbGasParamsFromUrl() {
    try {
      const qs = new URLSearchParams(window.location.search || "");
      const gas = (qs.get("gas") || "").trim();
      const sync = (qs.get("sync") || qs.get("synckey") || "").trim();
      let changed = false;
      if (gas) { localStorage.setItem("se26_gas_url", gas); changed = true; }
      if (sync) { localStorage.setItem("se26_sync_key", sync); changed = true; }
      if (changed && window.history && typeof window.history.replaceState === "function" && /^https?:/i.test(window.location.protocol || "")) {
        qs.delete("gas"); qs.delete("sync"); qs.delete("synckey");
        const qRest = qs.toString();
        const nextUrl = window.location.pathname + (qRest ? ("?" + qRest) : "") + (window.location.hash || "");
        window.history.replaceState(null, "", nextUrl);
      }
      if (changed) {
        setTimeout(() => showToast("Endpoint Cloud GAS SIM Sekolah Pro terhubung otomatis!"), 250);
      }
    } catch (e) {}
  }

  function openSimProOverlay() {
    const overlay = document.getElementById("simpro-overlay");
    const iframe = document.getElementById("simpro-iframe");
    const newTab = document.getElementById("btn-simpro-newtab");
    const url = buildSimProTargetUrl();
    if (newTab) newTab.href = url;
    if (iframe && (!iframe.src || !iframe.src.includes("sim-sekolah-pro.vercel.app"))) {
      iframe.src = url;
    }
    if (overlay) overlay.classList.remove("hidden");
  }

  function closeSimProOverlay() {
    const overlay = document.getElementById("simpro-overlay");
    if (overlay) overlay.classList.add("hidden");
  }

  const topSimProBtn = document.getElementById("btn-topbar-simpro");
  if (topSimProBtn) topSimProBtn.addEventListener("click", openSimProOverlay);
  const topInstallBtn = document.getElementById("btn-topbar-install");
  if (topInstallBtn) topInstallBtn.addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openPwaRemindersModal && window.SiAdminFeatures.openPwaRemindersModal());
  const enterInstallBtn = document.getElementById("btn-enter-install");
  if (enterInstallBtn) enterInstallBtn.addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openPwaRemindersModal && window.SiAdminFeatures.openPwaRemindersModal());

  function refreshTopbarConnPill() {
    const dot = document.getElementById("topbar-conn-dot");
    const lbl = document.getElementById("topbar-conn-label");
    const btn = document.getElementById("btn-topbar-conn");
    if (!dot || !lbl || !btn) return;
    let hasGas = false;
    try { hasGas = !!(localStorage.getItem("se26_gas_url") || "").trim(); } catch (e) {}
    dot.style.background = hasGas ? "#10B981" : "#94A3B8";
    lbl.textContent = hasGas ? "GAS Terhubung" : "Mode Lokal";
    btn.style.borderColor = hasGas ? "rgba(16,185,129,0.55)" : "var(--border)";
    btn.style.color = hasGas ? "#7FD1AE" : "var(--text-muted)";
  }
  const topConnBtn = document.getElementById("btn-topbar-conn");
  if (topConnBtn) topConnBtn.addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openSimProTwoWaySyncModal && window.SiAdminFeatures.openSimProTwoWaySyncModal());
  refreshTopbarConnPill();
  window.addEventListener("storage", refreshTopbarConnPill);
  const closeSimProBtn = document.getElementById("btn-close-simpro");
  if (closeSimProBtn) closeSimProBtn.addEventListener("click", closeSimProOverlay);
  const twoWaySimProBtn = document.getElementById("btn-simpro-2way");
  if (twoWaySimProBtn) twoWaySimProBtn.addEventListener("click", () => {
    closeSimProOverlay();
    if (window.SiAdminFeatures && window.SiAdminFeatures.openSimProTwoWaySyncModal) {
      window.SiAdminFeatures.openSimProTwoWaySyncModal();
    }
  });
  const kaldikSimProBtn = document.getElementById("btn-simpro-kaldik");
  if (kaldikSimProBtn) kaldikSimProBtn.addEventListener("click", () => {
    closeSimProOverlay();
    if (window.SiAdminFeatures && window.SiAdminFeatures.importKaldikJatimPreset) {
      window.SiAdminFeatures.importKaldikJatimPreset();
    }
  });

  window.SiAdminBridge = {
    appName: APP_NAME,
    developer: DEVELOPER,
    version: VERSION,
    buildNumber: BUILD_NUMBER,
    getState: () => state,
    isPublicMode: () => isPublicMode,
    saveAndRefresh: () => { saveState(); renderActiveTab(); },
    esc,
    toast: showToast,
    openModal,
    closeModal,
    print: triggerOfficialPrint,
    openLjk: openLjkOverlay,
    openSimPro: openSimProOverlay,
    getSimProUrl: buildSimProTargetUrl,
    refreshConnPill: refreshTopbarConnPill,
    openGuide: openGuideModal,
    openQrPublic: openQrPublicModal,
    openDevice: (d) => openDeviceDetailModal(d),
    openQuickJournal: (prefill) => {
      state.activeTab = "jurnal";
      saveState();
      setActiveView();
      const target = document.getElementById("app-main");
      openAddJournalModal(target, prefill);
    },
    restoreFullState: (nextState) => {
      if (!nextState || typeof nextState !== "object" || !nextState.profile) return;
      state = { ...loadState(), ...nextState, entered: true };
      saveState();
      setActiveView();
    },
    switchPeriod,
    loadScriptOnce,
    nowStampId,
    setTheme: (t) => { state.theme = t; saveState(); applyAppearance(); },
    gotoTab: (tab, grade, sub) => {
      state.activeTab = tab;
      if (grade) state.selectedGrade = grade;
      if (sub) state.nilaiSubTab = sub;
      saveState(); setActiveView();
    }
  };

  try {
    if (localStorage.getItem(DISMISS_KEY) === BUILD_NUMBER) {
      document.getElementById("build-strip").classList.add("hidden");
    }
  } catch (e) {}

  initTooltipEngine();
  initUniversalVoiceDictation();
  absorbGasParamsFromUrl();
  startHeroTyping();
  setActiveView();
  try {
    const qsInit = new URLSearchParams(window.location.search);
    if (qsInit.get("mode") === "lkpd") {
      setTimeout(() => {
        if (window.SiAdminFeatures && window.SiAdminFeatures.openInteractiveLkpdStudentPortal) {
          window.SiAdminFeatures.openInteractiveLkpdStudentPortal(qsInit.get("mod") || "");
        }
      }, 150);
    }
  } catch (e) {}
})();
