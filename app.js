/* SiAdmin BI SMP — Interactive Web App (GitHub Pages & Vercel Ready)
 * Standar PAKETAPLIKASI.MD milik Ilyas Auliya Alqarany
 * Seluruh data disimpan lokal di browser (localStorage) + Ekspor/Impor JSON & CSV + Cetak PDF Resmi.
 */
(function () {
  "use strict";

  const APP_NAME = "SiAdmin BI SMP";
  const DEVELOPER = "Ilyas Auliya Alqarany";
  const VERSION = "2.9.0";
  const BUILD_NUMBER = "22";
  const STORE_KEY = "siadmin_bi_smp_web_state_v18";
  const DISMISS_KEY = "siadmin_dismissed_build";

  const DEFAULT_PROFILE = {
    governmentName: "PEMERINTAH KABUPATEN MOJOKERTO",
    departmentName: "DINAS PENDIDIKAN",
    schoolName: "SMPN 1 GONDANG",
    schoolAddress: "Jalan Raya Karangkuten, Kecamatan Gondang, Kabupaten Mojokerto 61372",
    schoolNpsn: "20502646",
    cityName: "Kabupaten Mojokerto",
    academicYear: "2026/2027",
    semester: "Ganjil",
    principalName: "SUBAI, S.Pd.",
    principalNip: "196812071997031003",
    teacherName: "ILYAS, S.Pd.",
    teacherNip: "196908052007011026",
    leftLogoDataUrl: "",
    rightLogoDataUrl: ""
  };

  const DEFAULT_DEVICES = [
    { id: "d1", grade: 7, category: "CP/ATP", code: "ATP-7.0", title: "CP & ATP Bahasa Indonesia Kelas VII", element: "Menyimak • Membaca • Berbicara • Menulis", jp: 180, status: "Siap", notes: "Teks deskripsi, puisi rakyat, cerita fantasi, prosedur, berita, fiksi/nonfiksi & surat." },
    { id: "d2", grade: 7, category: "Prota", code: "PROTA-7", title: "Program Tahunan Kelas VII", element: "Lintas Elemen", jp: 180, status: "Siap", notes: "Alokasi 180 JP per tahun ajaran (36 minggu efektif)." },
    { id: "d3", grade: 7, category: "Modul Ajar", code: "MA-7.1", title: "Modul Ajar: Jelajah Nusantara", element: "Menulis", jp: 18, status: "Siap", notes: "Teks deskripsi, kata konkret, pancaindra & kaidah EYD V." },
    { id: "d4", grade: 7, category: "Asesmen", code: "ASM-7.1", title: "Rubrik Menulis Teks Deskripsi", element: "Menulis", jp: 4, status: "Siap", notes: "Struktur, diksi, ejaan & kerapian (KKTP 75)." },
    { id: "d5", grade: 8, category: "CP/ATP", code: "ATP-8.0", title: "CP & ATP Bahasa Indonesia Kelas VIII", element: "Lintas Elemen", jp: 180, status: "Siap", notes: "LHO, iklan/slogan/poster, artikel ilmiah populer, fiksi, puisi & pidato." },
    { id: "d6", grade: 8, category: "Prota", code: "PROTA-8", title: "Program Tahunan Kelas VIII", element: "Lintas Elemen", jp: 180, status: "Siap", notes: "Distribusi 180 JP sepanjang tahun ajaran." },
    { id: "d7", grade: 8, category: "Modul Ajar", code: "MA-8.1", title: "Modul Ajar: Laporan Hasil Observasi", element: "Membaca & Menulis", jp: 16, status: "Siap", notes: "Data vs fakta, pengamatan lingkungan sekolah & presentasi." },
    { id: "d8", grade: 8, category: "Asesmen", code: "ASM-8.2", title: "Instrumen Praktik Berpidato", element: "Berbicara", jp: 4, status: "Draf", notes: "Penilaian struktur, argumen, vokal, intonasi & ekspresi." },
    { id: "d9", grade: 9, category: "CP/ATP", code: "ATP-9.0", title: "CP & ATP Bahasa Indonesia Kelas IX", element: "Lintas Elemen", jp: 180, status: "Siap", notes: "Deskripsi reflektif, prosedur kompleks, rekon, eksplanasi & argumentasi." },
    { id: "d10", grade: 9, category: "Promes", code: "PROMES-9.1", title: "Program Semester Ganjil Kelas IX", element: "Lintas Elemen", jp: 90, status: "Siap", notes: "Pemetaan mingguan Bab 1–3, STS & SAS." },
    { id: "d11", grade: 9, category: "Modul Ajar", code: "MA-9.3", title: "Modul Ajar: Fakta, Opini & Asumsi", element: "Membaca Kritis", jp: 16, status: "Siap", notes: "Analisis kritis teks rekon digital & verifikasi informasi." },
    { id: "d12", grade: 9, category: "Asesmen", code: "ASM-9.6", title: "Asesmen Sumatif Akhir Fase D", element: "Menulis", jp: 4, status: "Draf", notes: "Rubrik esai argumentasi & bukti pendukung (KKTP 78)." }
  ];

  const DEFAULT_JOURNALS = [
    { id: "j1", date: todayIso(), grade: 7, classGroup: "VII-A", period: "1–2 (2 JP)", jp: 2, topic: "Teks Deskripsi Lingkungan Sekolah", activity: "Observasi taman sekolah dan identifikasi pancaindra.", absent: "Nihil", reflection: "Siswa antusias membuat daftar kata konkret." },
    { id: "j2", date: todayIso(), grade: 8, classGroup: "VIII-A", period: "3–4 (2 JP)", jp: 2, topic: "Menyusun Laporan Hasil Observasi", activity: "Diskusi kelompok membedakan fakta dan opini.", absent: "1 Izin", reflection: "Perlu penguatan kalimat efektif EYD V." }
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
    { id: "a1", date: todayIso(), studentName: "Ahmad Fajar Ramadhan", grade: 7, classGroup: "VII-A", type: "Formatif", title: "Teks Deskripsi", score: 86 },
    { id: "a2", date: todayIso(), studentName: "Aulia Rahmawati", grade: 7, classGroup: "VII-A", type: "Formatif", title: "Teks Deskripsi", score: 92 },
    { id: "a3", date: todayIso(), studentName: "Dimas Pratama Putra", grade: 8, classGroup: "VIII-A", type: "Sumatif LM", title: "Laporan Observasi", score: 74 },
    { id: "a4", date: todayIso(), studentName: "Nadia Safira Putri", grade: 8, classGroup: "VIII-A", type: "Sumatif LM", title: "Laporan Observasi", score: 89 }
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

  function todayIso() {
    const d = new Date();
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

  function loadState() {
    const base = {
      entered: false,
      theme: "dark",
      fontScale: "normal",
      activeTab: "home",
      selectedGrade: 7,
      selectedCategory: "SEMUA",
      nilaiSubTab: "rekap",
      attendanceDate: todayIso(),
      attendanceGroup: "VII-A",
      profile: { ...DEFAULT_PROFILE },
      devices: [...DEFAULT_DEVICES],
      journals: [...DEFAULT_JOURNALS],
      students: [...DEFAULT_STUDENTS],
      assessments: [...DEFAULT_ASSESSMENTS],
      attendance: {},
      extras: [],
      peers: [],
      letters: [],
      quizHistory: []
    };
    try {
      const saved = JSON.parse(localStorage.getItem(STORE_KEY) || "null");
      if (saved && typeof saved === "object") {
        return {
          ...base,
          ...saved,
          profile: { ...DEFAULT_PROFILE, ...(saved.profile || {}) },
          devices: Array.isArray(saved.devices) ? saved.devices : base.devices,
          journals: Array.isArray(saved.journals) ? saved.journals : base.journals,
          students: Array.isArray(saved.students) ? saved.students : base.students,
          assessments: Array.isArray(saved.assessments) ? saved.assessments : base.assessments,
          attendance: saved.attendance && typeof saved.attendance === "object" ? saved.attendance : {},
          extras: Array.isArray(saved.extras) ? saved.extras : [],
          peers: Array.isArray(saved.peers) ? saved.peers : [],
          letters: Array.isArray(saved.letters) ? saved.letters : [],
          quizHistory: Array.isArray(saved.quizHistory) ? saved.quizHistory : []
        };
      }
    } catch (e) {}
    return base;
  }

  let state = loadState();
  let quizState = null;
  let timerInterval = null;

  function saveState() {
    try { localStorage.setItem(STORE_KEY, JSON.stringify(state)); } catch (e) {}
    updateFooter();
  }

  function showToast(msg) {
    const el = document.getElementById("toast-box");
    el.textContent = msg;
    el.classList.remove("hidden");
    clearTimeout(showToast._t);
    showToast._t = setTimeout(() => el.classList.add("hidden"), 2800);
  }

  function applyAppearance() {
    document.documentElement.setAttribute("data-theme", state.theme === "light" ? "light" : "dark");
    document.documentElement.setAttribute("data-font", state.fontScale || "normal");
  }

  function updateFooter() {
    const p = state.profile;
    const yr = new Date().getFullYear();
    document.getElementById("footer-copyright").textContent = `${APP_NAME} by ${DEVELOPER} @${yr}`;
    document.getElementById("footer-school-line").textContent = `${p.schoolName} • NPSN: ${p.schoolNpsn} • ${p.cityName}`;
    document.getElementById("footer-teacher-line").textContent = `Guru: ${p.teacherName} • Kepsek: ${p.principalName}`;
  }

  function openModal(html, onBind) {
    const backdrop = document.getElementById("app-modal");
    const body = document.getElementById("app-modal-body");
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
    openModal(`
      <h3>Riwayat Versi &amp; Build</h3>
      <p style="font-size:0.8rem;color:var(--text-muted);">Anda menggunakan versi terbaru <strong>v${VERSION} (Build ${BUILD_NUMBER})</strong></p>
      <ul class="modal-list">
        <li><strong>Cetak Piagam Juara Batch (Landscape A4):</strong> Hasilkan piagam berbingkai navy-emas bernomor urut otomatis dari seluruh daftar Rekap Prestasi BI.</li>
        <li><strong>Daftar Hadir &amp; Berita Acara Ruang Ujian:</strong> Otomatis tersinkron dengan urutan nomor bangku dari Label Meja &amp; Denah Ruang Ujian (2 halaman A4 resmi).</li>
        <li><strong>Analisis Ketercapaian KKTP &amp; Rencana Tindak Lanjut (RTL):</strong> Peta tuntas/remedial/pengayaan dengan batas KKTP fleksibel (70/75/78/80) &amp; draf RTL siap cetak PDF.</li>
        <li><strong>Mode PWA Offline &amp; Pengingat Tenggat di GitHub Pages:</strong> Pasang ke layar utama ponsel/laptop, tetap berjalan tanpa internet, plus notifikasi tenggat proyek.</li>
      </ul>
      <button type="button" class="btn btn-primary" id="modal-close-ok">Mengerti</button>
    `, (box) => box.querySelector("#modal-close-ok").addEventListener("click", closeModal));
  }

  function renderKopHtml() {
    const p = state.profile;
    const left = p.leftLogoDataUrl ? `<img src="${esc(p.leftLogoDataUrl)}" alt="Logo Kabupaten">` : `<div class="kop-placeholder">Logo<br>Kab.</div>`;
    const right = p.rightLogoDataUrl ? `<img src="${esc(p.rightLogoDataUrl)}" alt="Logo Sekolah">` : `<div class="kop-placeholder">Logo<br>Sekolah</div>`;
    return `
      <div class="kop-preview">
        <div>${left}</div>
        <div>
          <div class="kop-gov">${esc(p.governmentName)}</div>
          <div class="kop-dept">${esc(p.departmentName)}</div>
          <div class="kop-school">${esc(p.schoolName)}</div>
          <div class="kop-addr">${esc(p.schoolAddress)} • NPSN: ${esc(p.schoolNpsn)}</div>
          <div class="kop-addr">Bahasa Indonesia • Semester ${esc(p.semester)} • TP ${esc(p.academicYear)}</div>
        </div>
        <div>${right}</div>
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
      <h2 style="text-align:center;color:#1B365D;font-family:'Playfair Display',Georgia,serif;margin:14px 0 8px;font-size:17px;">${esc(title)}</h2>
      ${contentHtml}
      ${sigHtml}
      <div class="print-footer">
        <strong>${APP_NAME} by ${DEVELOPER} @${yr}</strong>
        <span>${esc(nowStampId())}</span>
      </div>`;
    setTimeout(() => window.print(), 120);
  }

  function setActiveView() {
    applyAppearance();
    updateFooter();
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
    document.querySelectorAll(".pill-nav-item").forEach((b) => {
      b.classList.toggle("active", b.dataset.tab === state.activeTab);
    });
    const meta = {
      home: ["SiAdmin BI SMP", "Bahasa Indonesia • Kurikulum Merdeka"],
      perangkat: ["Perangkat Ajar SMP", "Dikelompokkan per Kelas 7, 8 & 9"],
      jurnal: ["Jurnal Mengajar", "Catatan Harian & Realisasi JP"],
      nilai: ["Nilai & Kehadiran", "Rekap • Siswa • Presensi • Ekskul • Kuis"],
      lainnya: ["Lainnya", "Tampilan, Identitas Resmi & Surat PDF"]
    }[state.activeTab] || [APP_NAME, "Kurikulum Merdeka"];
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

  /* ==================== TAB: BERANDA ==================== */
  function renderHome(el) {
    const p = state.profile;
    const readyCount = state.devices.filter((d) => d.status === "Siap").length;
    const avgScore = state.assessments.length
      ? (state.assessments.reduce((s, a) => s + Number(a.score || 0), 0) / state.assessments.length).toFixed(1)
      : "-";
    const totalJp = state.journals.reduce((s, j) => s + Number(j.jp || 0), 0);

    el.innerHTML = `
      <div class="tab-pane">
        <div class="hero-banner" style="aspect-ratio:16/7.6;">
          <img class="hero-bg" src="web-assets/img_hero_academic.jpg" alt="Banner Akademik" />
          <div class="hero-overlay"></div>
          <div class="hero-content">
            <span style="font-size:0.7rem;color:#E0C06E;font-weight:700;">SiAdmin Web Aktif • ${esc(p.academicYear)}</span>
            <h1 style="font-size:1.35rem;">Selamat Bertugas,<br>${esc(p.teacherName)}</h1>
            <p>${esc(p.schoolName)} • Semester ${esc(p.semester)}</p>
          </div>
        </div>

        <div class="h-scroll">
          <button type="button" class="chip active" data-tool="ljk">LJK Presisi</button>
          <button type="button" class="chip" data-tool="ljk_tpl">Template LJK</button>
          <button type="button" class="chip" data-tool="agenda">Agenda Proyek</button>
          <button type="button" class="chip" data-tool="portfolio">Portofolio PDF</button>
          <button type="button" class="chip" data-tool="desk_labels">Label Meja</button>
          <button type="button" class="chip" data-tool="achievements">Prestasi BI</button>
          <button type="button" class="chip" data-tool="kktp_rtl">KKTP &amp; RTL</button>
          <button type="button" class="chip" data-tool="pwa_reminders">PWA &amp; Tenggat</button>
          <button type="button" class="chip" data-tool="cloud_sync">Sync Cloud</button>
          <button type="button" class="chip" data-tool="spinner">Spinner Kelompok</button>
          <button type="button" class="chip" data-tool="seating">Denah Duduk</button>
          <button type="button" class="chip" data-tool="scoreboard">Skor Kuis</button>
          <button type="button" class="chip" data-tool="timer">Timer Kelas</button>
          <button type="button" class="chip" data-tool="gls">GLS Literasi</button>
          <button type="button" class="chip" data-tool="mading">Mading</button>
          <button type="button" class="chip" data-tool="kbbi">KBBI / EYD V</button>
          <button type="button" class="chip" data-tool="majas">Majas &amp; Kuis</button>
          <button type="button" class="chip" data-tool="jp">Progres JP (${totalJp} JP)</button>
          <button type="button" class="chip" data-tool="surat">Surat Resmi PDF</button>
          <button type="button" class="chip" data-tool="all_tools">Semua Alat</button>
        </div>

        <div class="kpi-grid">
          <button type="button" class="kpi-card" data-go="perangkat">
            <div class="kpi-val">${state.devices.length}</div>
            <div class="kpi-label">Perangkat Ajar</div>
            <div class="kpi-sub">${readyCount} dokumen siap</div>
          </button>
          <button type="button" class="kpi-card" data-go="jurnal">
            <div class="kpi-val">${state.journals.length}</div>
            <div class="kpi-label">Jurnal Mengajar</div>
            <div class="kpi-sub">${totalJp} JP terealisasi</div>
          </button>
          <button type="button" class="kpi-card" data-go="nilai" data-sub="siswa">
            <div class="kpi-val">${state.students.length}</div>
            <div class="kpi-label">Siswa Terdaftar</div>
            <div class="kpi-sub">Lintas Kelas 7–9</div>
          </button>
          <button type="button" class="kpi-card" data-go="nilai" data-sub="rekap">
            <div class="kpi-val">${avgScore}</div>
            <div class="kpi-label">Rata-rata Nilai</div>
            <div class="kpi-sub">${state.assessments.length} asesmen</div>
          </button>
        </div>

        <div class="card">
          <h3>Perangkat Ajar per Jenjang Kelas</h3>
          <div class="item-list">
            ${[7, 8, 9].map((g) => {
              const list = state.devices.filter((d) => Number(d.grade) === g);
              const siap = list.filter((d) => d.status === "Siap").length;
              return `
                <button type="button" class="item-card" style="text-align:left;cursor:pointer;font-family:inherit;" data-open-grade="${g}">
                  <div class="card-row">
                    <h4>Kelas ${g} (${g === 7 ? "VII" : g === 8 ? "VIII" : "IX"}) — Fase D</h4>
                    <span class="badge badge-ready">${siap}/${list.length} Siap</span>
                  </div>
                  <p>Ketuk untuk membuka CP/ATP, Prota, Promes, Modul Ajar &amp; Asesmen Kelas ${g}.</p>
                </button>`;
            }).join("")}
          </div>
        </div>
      </div>`;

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

  /* ==================== TAB: PERANGKAT ==================== */
  function renderPerangkat(el) {
    const cats = ["SEMUA", "CP/ATP", "Prota", "Promes", "Modul Ajar", "Asesmen"];
    const gradeList = state.devices.filter((d) => Number(d.grade) === Number(state.selectedGrade));
    const list = state.selectedCategory === "SEMUA" ? gradeList : gradeList.filter((d) => d.category === state.selectedCategory);

    el.innerHTML = `
      <div class="tab-pane">
        <div class="segmented">
          ${[7, 8, 9].map((g) => `<button type="button" class="seg-btn ${Number(state.selectedGrade) === g ? "active" : ""}" data-grade="${g}">Kelas ${g}</button>`).join("")}
        </div>
        <div class="h-scroll">
          ${cats.map((c) => `<button type="button" class="chip ${state.selectedCategory === c ? "active" : ""}" data-cat="${esc(c)}">${esc(c === "SEMUA" ? "Semua" : c)}</button>`).join("")}
        </div>
        <div class="card-row">
          <button type="button" class="btn btn-primary" id="btn-add-device">+ Tambah Perangkat</button>
          <button type="button" class="btn btn-outline" id="btn-print-devices">Cetak PDF Kelas ${state.selectedGrade}</button>
        </div>
        <div class="item-list">
          ${list.length ? list.map((d) => `
            <div class="item-card">
              <div class="card-row">
                <span class="badge">${esc(d.category)} • ${esc(d.code)}</span>
                <span class="badge ${d.status === "Siap" ? "badge-ready" : "badge-draft"}">${esc(d.status)}</span>
              </div>
              <h4>${esc(d.title)}</h4>
              <p>${esc(d.element)} • ${Number(d.jp || 0)} JP — ${esc(d.notes)}</p>
              <div class="card-row" style="justify-content:flex-start;">
                <button type="button" class="btn btn-outline btn-sm" data-toggle-dev="${esc(d.id)}">${d.status === "Siap" ? "Tandai Draf" : "Tandai Siap"}</button>
                <button type="button" class="btn btn-danger btn-sm" data-del-dev="${esc(d.id)}">Hapus</button>
              </div>
            </div>`).join("") : `<div class="card"><p style="color:var(--text-muted);">Belum ada perangkat pada filter ini. Klik "+ Tambah Perangkat".</p></div>`}
        </div>
      </div>`;

    el.querySelectorAll("[data-grade]").forEach((b) => b.addEventListener("click", () => {
      state.selectedGrade = Number(b.dataset.grade); saveState(); renderPerangkat(el);
    }));
    el.querySelectorAll("[data-cat]").forEach((b) => b.addEventListener("click", () => {
      state.selectedCategory = b.dataset.cat; saveState(); renderPerangkat(el);
    }));
    el.querySelectorAll("[data-toggle-dev]").forEach((b) => b.addEventListener("click", () => {
      const target = state.devices.find((x) => x.id === b.dataset.toggleDev);
      if (target) target.status = target.status === "Siap" ? "Draf" : "Siap";
      saveState(); renderPerangkat(el);
    }));
    el.querySelectorAll("[data-del-dev]").forEach((b) => b.addEventListener("click", () => {
      state.devices = state.devices.filter((x) => x.id !== b.dataset.delDev);
      saveState(); showToast("Perangkat dihapus."); renderPerangkat(el);
    }));
    el.querySelector("#btn-add-device").addEventListener("click", () => openAddDeviceModal(el));
    el.querySelector("#btn-print-devices").addEventListener("click", () => {
      const rows = list.map((d, i) => `<tr><td>${i + 1}</td><td>${esc(d.category)}</td><td>${esc(d.code)}</td><td>${esc(d.title)}</td><td>${Number(d.jp || 0)}</td><td>${esc(d.status)}</td></tr>`).join("");
      triggerOfficialPrint(
        `DAFTAR PERANGKAT AJAR BAHASA INDONESIA KELAS ${state.selectedGrade}`,
        `<table class="print-table"><thead><tr><th>No</th><th>Jenis</th><th>Kode</th><th>Judul</th><th>JP</th><th>Status</th></tr></thead><tbody>${rows}</tbody></table>`
      );
    });
  }

  function openAddDeviceModal(containerEl) {
    openModal(`
      <h3>Tambah Perangkat Kelas ${state.selectedGrade}</h3>
      <form id="f-dev" class="form-grid">
        <label class="field">Jenis Dokumen<select name="category"><option>CP/ATP</option><option>Prota</option><option>Promes</option><option selected>Modul Ajar</option><option>Asesmen</option></select></label>
        <div class="form-grid cols-2">
          <label class="field">Kode<input name="code" value="MA-${state.selectedGrade}.X" required /></label>
          <label class="field">Alokasi JP<input name="jp" type="number" min="1" value="12" required /></label>
        </div>
        <label class="field">Judul Perangkat<input name="title" placeholder="Contoh: Modul Ajar Teks Puisi" required /></label>
        <label class="field">Elemen CP<input name="element" value="Membaca & Menulis" /></label>
        <label class="field">Ringkasan / Catatan<textarea name="notes" placeholder="Tujuan pembelajaran, materi pokok, KKTP..."></textarea></label>
        <div class="card-row">
          <button type="button" class="btn btn-outline" id="c-dev">Batal</button>
          <button type="submit" class="btn btn-primary">Simpan Perangkat</button>
        </div>
      </form>`, (box) => {
      box.querySelector("#c-dev").addEventListener("click", closeModal);
      box.querySelector("#f-dev").addEventListener("submit", (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        state.devices.unshift({
          id: uid("d"),
          grade: state.selectedGrade,
          category: String(fd.get("category")),
          code: String(fd.get("code")).trim(),
          title: String(fd.get("title")).trim(),
          element: String(fd.get("element")).trim(),
          jp: Number(fd.get("jp")) || 0,
          status: "Siap",
          notes: String(fd.get("notes")).trim()
        });
        saveState(); closeModal(); showToast("Perangkat ajar tersimpan."); renderPerangkat(containerEl);
      });
    });
  }

  /* ==================== TAB: JURNAL ==================== */
  function renderJurnal(el) {
    const totalJp = state.journals.reduce((s, j) => s + Number(j.jp || 0), 0);
    el.innerHTML = `
      <div class="tab-pane">
        <div class="card">
          <div class="card-row">
            <div>
              <h3>Jurnal Mengajar Harian</h3>
              <p style="font-size:0.78rem;color:var(--text-muted);">${state.journals.length} pertemuan • Total realisasi ${totalJp} JP</p>
            </div>
            <div style="display:flex;gap:8px;flex-wrap:wrap;">
              <button type="button" class="btn btn-primary btn-sm" id="btn-add-journal">+ Isi Jurnal</button>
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
              <div><button type="button" class="btn btn-danger btn-sm" data-del-jr="${esc(j.id)}">Hapus</button></div>
            </div>`).join("") : `<div class="card"><p style="color:var(--text-muted);">Belum ada jurnal mengajar.</p></div>`}
        </div>
      </div>`;

    el.querySelectorAll("[data-del-jr]").forEach((b) => b.addEventListener("click", () => {
      state.journals = state.journals.filter((x) => x.id !== b.dataset.delJr);
      saveState(); showToast("Jurnal dihapus."); renderJurnal(el);
    }));
    el.querySelector("#btn-add-journal").addEventListener("click", () => openAddJournalModal(el));
    el.querySelector("#btn-print-journal").addEventListener("click", () => {
      const rows = state.journals.map((j, i) => `<tr><td>${i + 1}</td><td>${esc(j.date)}</td><td>${esc(j.classGroup)}</td><td>${esc(j.period)}</td><td>${esc(j.topic)}</td><td>${esc(j.activity)}</td><td>${esc(j.absent)}</td></tr>`).join("");
      triggerOfficialPrint("JURNAL MENGAJAR GURU BAHASA INDONESIA", `<table class="print-table"><thead><tr><th>No</th><th>Tanggal</th><th>Kelas</th><th>Jam</th><th>Materi</th><th>Kegiatan</th><th>Absen</th></tr></thead><tbody>${rows}</tbody></table>`);
    });
  }

  function openAddJournalModal(containerEl) {
    openModal(`
      <h3>Isi Jurnal Mengajar</h3>
      <form id="f-jr" class="form-grid">
        <div class="form-grid cols-2">
          <label class="field">Tanggal<input name="date" type="date" value="${todayIso()}" required /></label>
          <label class="field">Kelas / Rombel<input name="classGroup" value="VII-A" required /></label>
        </div>
        <div class="form-grid cols-2">
          <label class="field">Jam Ke-<input name="period" value="1–2 (2 JP)" required /></label>
          <label class="field">Jumlah JP<input name="jp" type="number" min="1" value="2" required /></label>
        </div>
        <label class="field">Materi / TP<input name="topic" placeholder="Contoh: Unsur Intrinsik Cerita Fantasi" required /></label>
        <label class="field">Kegiatan Pembelajaran<textarea name="activity" required placeholder="Ringkasan aktivitas kelas..."></textarea></label>
        <div class="form-grid cols-2">
          <label class="field">Ketidakhadiran<input name="absent" value="Nihil" /></label>
          <label class="field">Refleksi<input name="reflection" value="Berjalan lancar" /></label>
        </div>
        <div class="card-row">
          <button type="button" class="btn btn-outline" id="c-jr">Batal</button>
          <button type="submit" class="btn btn-primary">Simpan Jurnal</button>
        </div>
      </form>`, (box) => {
      box.querySelector("#c-jr").addEventListener("click", closeModal);
      box.querySelector("#f-jr").addEventListener("submit", (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        const cg = String(fd.get("classGroup")).trim();
        state.journals.unshift({
          id: uid("j"),
          date: String(fd.get("date")),
          grade: cg.startsWith("9") || cg.toUpperCase().startsWith("IX") ? 9 : cg.startsWith("8") || cg.toUpperCase().startsWith("VIII") ? 8 : 7,
          classGroup: cg,
          period: String(fd.get("period")).trim(),
          jp: Number(fd.get("jp")) || 2,
          topic: String(fd.get("topic")).trim(),
          activity: String(fd.get("activity")).trim(),
          absent: String(fd.get("absent")).trim(),
          reflection: String(fd.get("reflection")).trim()
        });
        saveState(); closeModal(); showToast("Jurnal mengajar tersimpan."); renderJurnal(containerEl);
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
        <div class="card" style="background:#12243F;border-color:#8C7743;">
          <div class="card-row">
            <div>
              <strong style="color:#FAF6EE;">Koreksi LJK Presisi (by Ilyas)</strong>
              <p style="font-size:0.76rem;color:#F6EBD0;">Pindai optik kamera/foto, impor skor langsung ke Rekap Nilai &amp; cetak Template LJK BI.</p>
            </div>
            <div style="display:flex;gap:6px;flex-wrap:wrap;">
              <button type="button" class="btn btn-primary btn-sm" id="btn-nilai-open-ljk">Buka LJK</button>
              <button type="button" class="btn btn-outline btn-sm" id="btn-nilai-import-ljk" style="color:#7FD1AE;border-color:#7FD1AE;">Impor→Nilai</button>
              <button type="button" class="btn btn-outline btn-sm" id="btn-nilai-all-tools" style="color:#E0C06E;border-color:#8C7743;">Semua Alat</button>
            </div>
          </div>
        </div>
        <div id="nilai-sub-body"></div>
      </div>`;
    el.querySelector("#btn-nilai-open-ljk").addEventListener("click", openLjkOverlay);
    el.querySelector("#btn-nilai-import-ljk").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.importLjkResultsToWeb());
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

  function renderNilaiRekap(body) {
    body.innerHTML = `
      <div class="tab-pane">
        <div class="card-row">
          <button type="button" class="btn btn-primary btn-sm" id="btn-add-score">+ Input Nilai</button>
          <div style="display:flex;gap:8px;">
            <button type="button" class="btn btn-outline btn-sm" id="btn-export-csv">Ekspor CSV</button>
            <button type="button" class="btn btn-outline btn-sm" id="btn-print-scores">Cetak PDF</button>
          </div>
        </div>
        <div class="item-list">
          ${state.assessments.map((a) => {
            const ok = Number(a.score) >= 75;
            return `<div class="item-card">
              <div class="card-row">
                <strong>${esc(a.studentName)} (${esc(a.classGroup)})</strong>
                <span class="badge ${ok ? "badge-ready" : "badge-danger"}">${Number(a.score)} • ${ok ? "Tuntas" : "Remedial"}</span>
              </div>
              <p>${esc(a.type)} — ${esc(a.title)} • ${esc(a.date)}</p>
              <div><button type="button" class="btn btn-danger btn-sm" data-del-sc="${esc(a.id)}">Hapus</button></div>
            </div>`;
          }).join("")}
        </div>
      </div>`;
    body.querySelectorAll("[data-del-sc]").forEach((b) => b.addEventListener("click", () => {
      state.assessments = state.assessments.filter((x) => x.id !== b.dataset.delSc);
      saveState(); renderNilaiRekap(body);
    }));
    body.querySelector("#btn-add-score").addEventListener("click", () => {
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
          state.assessments.unshift({
            id: uid("a"), date: todayIso(),
            studentName: String(fd.get("studentName")).trim(),
            grade: String(fd.get("classGroup")).toUpperCase().startsWith("IX") ? 9 : String(fd.get("classGroup")).toUpperCase().startsWith("VIII") ? 8 : 7,
            classGroup: String(fd.get("classGroup")).trim(),
            type: String(fd.get("type")), title: String(fd.get("title")).trim(),
            score: Math.max(0, Math.min(100, Number(fd.get("score")) || 0))
          });
          saveState(); closeModal(); showToast("Nilai tersimpan."); renderNilaiRekap(body);
        });
      });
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
        <div class="card-row">
          <button type="button" class="btn btn-primary btn-sm" id="btn-add-st">+ Tambah Siswa</button>
          <label class="btn btn-outline btn-sm" style="cursor:pointer;">Impor CSV<input type="file" accept=".csv,text/csv" id="in-csv-st" class="hidden" /></label>
        </div>
        <div class="item-list">
          ${state.students.map((s) => `
            <div class="item-card">
              <div class="card-row">
                <div><h4>${esc(s.name)}</h4><p>${esc(s.classGroup)} • ${esc(s.gender)} • NISN: ${esc(s.nisn || "-")}</p></div>
                <button type="button" class="btn btn-danger btn-sm" data-del-st="${esc(s.id)}">Hapus</button>
              </div>
            </div>`).join("")}
        </div>
      </div>`;
    body.querySelectorAll("[data-del-st]").forEach((b) => b.addEventListener("click", () => {
      state.students = state.students.filter((x) => x.id !== b.dataset.delSt);
      saveState(); renderNilaiSiswa(body);
    }));
    body.querySelector("#btn-add-st").addEventListener("click", () => {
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
    body.querySelector("#in-csv-st").addEventListener("change", (ev) => {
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

  function renderNilaiPresensi(body) {
    const key = state.attendanceDate;
    const dayMap = state.attendance[key] || {};
    body.innerHTML = `
      <div class="tab-pane">
        <div class="card">
          <div class="form-grid cols-2">
            <label class="field">Tanggal Presensi<input type="date" id="att-date" value="${esc(key)}" /></label>
            <div style="display:flex;align-items:flex-end;gap:8px;">
              <button type="button" class="btn btn-primary btn-sm" id="btn-all-h">Semua Hadir</button>
              <button type="button" class="btn btn-outline btn-sm" id="btn-print-att">Cetak PDF</button>
            </div>
          </div>
        </div>
        <div class="item-list">
          ${state.students.map((s) => {
            const st = dayMap[s.id] || "H";
            return `<div class="item-card"><div class="card-row">
              <div><strong>${esc(s.name)}</strong><p>${esc(s.classGroup)}</p></div>
              <div style="display:flex;gap:4px;">
                ${["H", "S", "I", "A"].map((code) => `<button type="button" class="att-btn ${st === code ? "active-" + code : ""}" data-att-st="${esc(s.id)}" data-att-code="${code}">${code}</button>`).join("")}
              </div>
            </div></div>`;
          }).join("")}
        </div>
      </div>`;
    body.querySelector("#att-date").addEventListener("change", (ev) => { state.attendanceDate = ev.target.value; saveState(); renderNilaiPresensi(body); });
    body.querySelector("#btn-all-h").addEventListener("click", () => {
      state.attendance[key] = {};
      state.students.forEach((s) => { state.attendance[key][s.id] = "H"; });
      saveState(); showToast("Semua siswa ditandai Hadir (H)."); renderNilaiPresensi(body);
    });
    body.querySelectorAll("[data-att-st]").forEach((b) => b.addEventListener("click", () => {
      if (!state.attendance[key]) state.attendance[key] = {};
      state.attendance[key][b.dataset.attSt] = b.dataset.attCode;
      saveState(); renderNilaiPresensi(body);
    }));
    body.querySelector("#btn-print-att").addEventListener("click", () => {
      const dm = state.attendance[key] || {};
      const rows = state.students.map((s, i) => `<tr><td>${i + 1}</td><td>${esc(s.name)}</td><td>${esc(s.classGroup)}</td><td>${esc(dm[s.id] || "H")}</td></tr>`).join("");
      triggerOfficialPrint(`DAFTAR HADIR SISWA (${key})`, `<table class="print-table"><thead><tr><th>No</th><th>Nama Siswa</th><th>Kelas</th><th>Status</th></tr></thead><tbody>${rows}</tbody></table>`);
    });
  }

  function renderNilaiEkskul(body) {
    body.innerHTML = `
      <div class="tab-pane">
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
        </div>
        <button type="button" class="btn btn-outline" id="btn-print-ekskul">Cetak PDF Ekskul &amp; Peer</button>
        <div class="item-list">
          ${state.extras.map((e) => `<div class="item-card"><div class="card-row"><strong>${esc(e.student)} — ${esc(e.activity)}</strong><span class="badge badge-ready">${esc(e.predicate)}</span></div><p>${esc(e.note)}</p></div>`).join("")}
          ${state.peers.map((p) => `<div class="item-card"><div class="card-row"><strong>Peer: ${esc(p.target)}</strong><span class="badge">${p.score}/100</span></div><p>Penilai: ${esc(p.evaluator)}</p></div>`).join("")}
        </div>
      </div>`;
    body.querySelector("#f-ex").addEventListener("submit", (ev) => {
      ev.preventDefault(); const fd = new FormData(ev.target);
      state.extras.unshift({ id: uid("ex"), student: String(fd.get("student")).trim(), activity: String(fd.get("activity")), predicate: String(fd.get("predicate")), note: String(fd.get("note")).trim() });
      saveState(); showToast("Nilai ekskul tersimpan."); renderNilaiEkskul(body);
    });
    body.querySelector("#f-peer").addEventListener("submit", (ev) => {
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
      body.innerHTML = `<div class="card" style="text-align:center;">
        <h3>Kuis Majas, Idiom &amp; Peribahasa Selesai!</h3>
        <div class="kpi-val">${quizState.score}/${quizState.pool.length} (${nilai})</div>
        <div class="card-row" style="justify-content:center;">
          <button type="button" class="btn btn-primary" id="btn-retry-quiz">Kuis Baru</button>
          <button type="button" class="btn btn-outline" id="btn-print-majas">Cetak Bank Majas PDF</button>
        </div>
      </div>`;
      body.querySelector("#btn-retry-quiz").addEventListener("click", () => { quizState = null; renderNilaiMajasQuiz(body); });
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

  /* ==================== TAB: LAINNYA ==================== */
  function renderLainnya(el) {
    const p = state.profile;
    el.innerHTML = `
      <div class="tab-pane">
        <div class="card">
          <h3>Tampilan &amp; Ukuran Teks</h3>
          <p style="font-size:0.78rem;color:var(--text-muted);">Standar baku Gelap (Biru Tinta) agar seragam di semua ponsel, tablet &amp; GitHub Pages.</p>
          <div class="h-scroll">
            <button type="button" class="chip ${state.theme === "dark" ? "active" : ""}" data-theme-set="dark">Gelap (Baku)</button>
            <button type="button" class="chip ${state.theme === "light" ? "active" : ""}" data-theme-set="light">Terang</button>
          </div>
          <div class="h-scroll">
            <button type="button" class="chip ${state.fontScale === "normal" ? "active" : ""}" data-font-set="normal">Teks Normal</button>
            <button type="button" class="chip ${state.fontScale === "large" ? "active" : ""}" data-font-set="large">Teks Besar</button>
            <button type="button" class="chip ${state.fontScale === "extra" ? "active" : ""}" data-font-set="extra">Ekstra Besar</button>
          </div>
        </div>

        <div class="card">
          <div class="card-row">
            <h3>Identitas Sekolah &amp; Kop Surat Resmi</h3>
            <button type="button" class="btn btn-outline btn-sm" id="btn-reset-id">Default</button>
          </div>
          ${renderKopHtml()}
          <div class="form-grid cols-2">
            <label class="btn btn-outline btn-sm" style="cursor:pointer;">Logo Kabupaten (Kiri)<input type="file" accept="image/*" id="in-logo-left" class="hidden" /></label>
            <label class="btn btn-outline btn-sm" style="cursor:pointer;">Logo Sekolah (Kanan)<input type="file" accept="image/*" id="in-logo-right" class="hidden" /></label>
          </div>
          <form id="f-profile" class="form-grid">
            <label class="field">Pemerintah Daerah<input name="governmentName" value="${esc(p.governmentName)}" /></label>
            <label class="field">Dinas<input name="departmentName" value="${esc(p.departmentName)}" /></label>
            <label class="field">Nama Sekolah<input name="schoolName" value="${esc(p.schoolName)}" /></label>
            <label class="field">Alamat Sekolah<input name="schoolAddress" value="${esc(p.schoolAddress)}" /></label>
            <div class="form-grid cols-2">
              <label class="field">NPSN<input name="schoolNpsn" value="${esc(p.schoolNpsn)}" /></label>
              <label class="field">Tahun Pelajaran<input name="academicYear" value="${esc(p.academicYear)}" /></label>
            </div>
            <label class="field">Semester
              <select name="semester">
                <option value="Ganjil" ${p.semester === "Ganjil" ? "selected" : ""}>Ganjil</option>
                <option value="Genap" ${p.semester === "Genap" ? "selected" : ""}>Genap</option>
              </select>
            </label>
            <div class="form-grid cols-2">
              <label class="field">Kepala Sekolah<input name="principalName" value="${esc(p.principalName)}" /></label>
              <label class="field">NIP Kepsek<input name="principalNip" value="${esc(p.principalNip)}" /></label>
            </div>
            <div class="form-grid cols-2">
              <label class="field">Nama Guru<input name="teacherName" value="${esc(p.teacherName)}" /></label>
              <label class="field">NIP Guru<input name="teacherNip" value="${esc(p.teacherNip)}" /></label>
            </div>
            <button type="submit" class="btn btn-primary">Simpan Identitas Sekolah</button>
          </form>
        </div>

        <div class="card">
          <h3>Administrasi &amp; Cadangan Data</h3>
          <button type="button" class="btn btn-primary" id="btn-lainnya-open-ljk">Mesin Koreksi LJK Presisi (by Ilyas)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-ljk-tpl">Template LJK BI 20/30/40 PG + Esai (A4/F4)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-agenda">Kalender Agenda Proyek &amp; Tenggat Tugas (PDF)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-portfolio">Bundel Portofolio Digital Siswa (1-Klik PDF)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-desk-labels">Label Nama Meja &amp; Denah Ruang Ujian (PDF)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-achievements">Rekap Prestasi &amp; Piagam Batch BI (PDF)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-kktp-rtl">Analisis KKTP &amp; Rencana Tindak Lanjut (PDF)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-pwa">Mode PWA Offline &amp; Pengingat Tenggat</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-cloud-sync">Sinkronisasi Cloud Firebase / Bridge JSON</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-monthly">Laporan Bulanan Kepala Sekolah (1-Klik PDF)</button>
          <button type="button" class="btn btn-outline" id="btn-lainnya-all-tools">Semua Alat SiAdmin BI SMP (22 Modul)</button>
          <button type="button" class="btn btn-outline" id="btn-open-letter">Generator Surat Aktif, Lomba &amp; Dispensasi (PDF)</button>
          <div class="form-grid cols-2">
            <button type="button" class="btn btn-outline" id="btn-export-json">Ekspor Cadangan JSON</button>
            <label class="btn btn-outline" style="cursor:pointer;">Pulihkan JSON<input type="file" accept=".json,application/json" id="in-json-restore" class="hidden" /></label>
          </div>
          <button type="button" class="btn btn-danger" id="btn-logout-web">Kembali ke Layar Awal</button>
        </div>
      </div>`;

    el.querySelectorAll("[data-theme-set]").forEach((b) => b.addEventListener("click", () => {
      state.theme = b.dataset.themeSet; saveState(); applyAppearance(); renderLainnya(el); showToast("Tema diperbarui.");
    }));
    el.querySelectorAll("[data-font-set]").forEach((b) => b.addEventListener("click", () => {
      state.fontScale = b.dataset.fontSet; saveState(); applyAppearance(); renderLainnya(el); showToast("Ukuran teks diperbarui.");
    }));
    el.querySelector("#btn-reset-id").addEventListener("click", () => {
      state.profile = { ...DEFAULT_PROFILE, leftLogoDataUrl: state.profile.leftLogoDataUrl, rightLogoDataUrl: state.profile.rightLogoDataUrl };
      saveState(); showToast("Identitas dikembalikan ke SMPN 1 Gondang."); renderLainnya(el);
    });
    const bindLogo = (id, key, label) => {
      el.querySelector(id).addEventListener("change", (ev) => {
        const f = ev.target.files[0]; if (!f) return;
        const r = new FileReader();
        r.onload = () => { state.profile[key] = String(r.result || ""); saveState(); showToast(`${label} diperbarui.`); renderLainnya(el); };
        r.readAsDataURL(f);
      });
    };
    bindLogo("#in-logo-left", "leftLogoDataUrl", "Logo Kabupaten (kiri)");
    bindLogo("#in-logo-right", "rightLogoDataUrl", "Logo Sekolah (kanan)");
    el.querySelector("#f-profile").addEventListener("submit", (ev) => {
      ev.preventDefault(); const fd = new FormData(ev.target);
      ["governmentName", "departmentName", "schoolName", "schoolAddress", "schoolNpsn", "academicYear", "semester", "principalName", "principalNip", "teacherName", "teacherNip"].forEach((k) => {
        state.profile[k] = String(fd.get(k) || "").trim();
      });
      saveState(); showToast("Identitas sekolah tersimpan."); renderLainnya(el);
    });
    el.querySelector("#btn-lainnya-open-ljk").addEventListener("click", openLjkOverlay);
    el.querySelector("#btn-lainnya-ljk-tpl").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openLjkTemplateModal());
    el.querySelector("#btn-lainnya-agenda").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openProjectAgendaModal());
    el.querySelector("#btn-lainnya-portfolio").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openPortfolioModal());
    el.querySelector("#btn-lainnya-desk-labels").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openDeskLabelsModal());
    el.querySelector("#btn-lainnya-achievements").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openAchievementsModal());
    el.querySelector("#btn-lainnya-kktp-rtl").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openKktpRtlModal());
    el.querySelector("#btn-lainnya-pwa").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openPwaRemindersModal());
    el.querySelector("#btn-lainnya-cloud-sync").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openCloudSyncModal());
    el.querySelector("#btn-lainnya-monthly").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.runTool("monthly"));
    el.querySelector("#btn-lainnya-all-tools").addEventListener("click", () => window.SiAdminFeatures && window.SiAdminFeatures.openAllToolsModal());
    el.querySelector("#btn-open-letter").addEventListener("click", openLetterModal);
    el.querySelector("#btn-export-json").addEventListener("click", () => {
      downloadText(`Cadangan_SiAdmin_BI_SMP_${todayIso()}.json`, JSON.stringify(state, null, 2), "application/json");
      showToast("Cadangan JSON berhasil diunduh.");
    });
    el.querySelector("#in-json-restore").addEventListener("change", (ev) => {
      const f = ev.target.files[0]; if (!f) return;
      const r = new FileReader();
      r.onload = () => {
        try {
          const parsed = JSON.parse(String(r.result || "{}"));
          if (parsed && typeof parsed === "object" && parsed.profile) {
            state = { ...loadState(), ...parsed, entered: true };
            saveState(); setActiveView(); showToast("Cadangan JSON berhasil dipulihkan.");
          } else showToast("Format berkas JSON tidak valid.");
        } catch (e) { showToast("Gagal membaca file JSON."); }
      };
      r.readAsText(f);
    });
    el.querySelector("#btn-logout-web").addEventListener("click", () => {
      state.entered = false; saveState(); setActiveView();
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
      <button type="button" class="btn btn-outline" id="c-kb">Tutup</button>`, (m) => {
      const tbody = m.querySelector("#kbbi-body");
      const draw = (q) => {
        tbody.innerHTML = KBBI_PAIRS.filter(([a, b]) => !q || a.includes(q) || b.includes(q))
          .map(([a, b]) => `<tr><td style="padding:6px;border-bottom:1px solid var(--border);font-weight:700;color:var(--primary);">${esc(a)}</td><td style="padding:6px;border-bottom:1px solid var(--border);color:var(--text-muted);">${esc(b)}</td></tr>`).join("");
      };
      draw("");
      m.querySelector("#kbbi-q").addEventListener("input", (ev) => draw(ev.target.value.trim().toLowerCase()));
      m.querySelector("#c-kb").addEventListener("click", closeModal);
    });
  }

  function openJpProgressModal() {
    const byGroup = {};
    state.journals.forEach((j) => {
      const k = j.classGroup || "VII-A";
      byGroup[k] = (byGroup[k] || 0) + Number(j.jp || 0);
    });
    const target = 90;
    openModal(`
      <h3>Progres Target Prota/Promes vs JP</h3>
      <p style="font-size:0.78rem;color:var(--text-muted);">Perbandingan realisasi JP jurnal terhadap target semester (${target} JP/rombel).</p>
      <div class="item-list">
        ${Object.keys(byGroup).length ? Object.entries(byGroup).map(([g, jp]) => {
          const pct = Math.min(100, Math.round((jp / target) * 100));
          return `<div class="item-card"><div class="card-row"><strong>${esc(g)}</strong><span class="badge ${pct < 50 ? "badge-draft" : "badge-ready"}">${jp}/${target} JP (${pct}%)</span></div>
            <div style="height:8px;background:var(--surface-variant);border-radius:999px;overflow:hidden;"><div style="height:100%;width:${pct}%;background:${pct < 50 ? "#E0C06E" : "#7FD1AE"};"></div></div></div>`;
        }).join("") : "<p>Belum ada jurnal mengajar.</p>"}
      </div>
      <button type="button" class="btn btn-primary" id="c-jp">Tutup</button>`, (m) => m.querySelector("#c-jp").addEventListener("click", closeModal));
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

  /* ==================== INIT & GLOBAL EVENTS ==================== */
  document.getElementById("btn-enter-app").addEventListener("click", () => {
    state.entered = true; saveState(); setActiveView(); showToast("Selamat datang di ruang kerja SiAdmin BI SMP.");
  });
  document.querySelectorAll(".pill-nav-item").forEach((btn) => btn.addEventListener("click", () => {
    state.activeTab = btn.dataset.tab; saveState(); setActiveView();
  }));
  document.getElementById("btn-topbar-theme").addEventListener("click", () => {
    state.theme = state.theme === "dark" ? "light" : "dark";
    saveState(); applyAppearance(); showToast(state.theme === "dark" ? "Mode Gelap aktif." : "Mode Terang aktif.");
  });
  document.getElementById("btn-topbar-release").addEventListener("click", openReleaseModal);
  document.getElementById("btn-check-update").addEventListener("click", openReleaseModal);
  document.getElementById("build-strip").addEventListener("click", openReleaseModal);
  document.getElementById("app-modal").addEventListener("click", (ev) => {
    if (ev.target.id === "app-modal") closeModal();
  });

  function openLjkOverlay() {
    const overlay = document.getElementById("ljk-overlay");
    const iframe = document.getElementById("ljk-iframe");
    if (!iframe.src || !iframe.src.includes("koreksi-ljk.html")) {
      iframe.src = "koreksi-ljk.html";
    }
    overlay.classList.remove("hidden");
  }

  function closeLjkOverlay() {
    document.getElementById("ljk-overlay").classList.add("hidden");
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

  window.SiAdminBridge = {
    getState: () => state,
    saveAndRefresh: () => { saveState(); renderActiveTab(); },
    esc,
    toast: showToast,
    openModal,
    closeModal,
    print: triggerOfficialPrint,
    openLjk: openLjkOverlay,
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

  setActiveView();
})();
