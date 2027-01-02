/* SiAdmin BI SMP — Web Feature Parity Module (Build 21 / v2.8.0)
 * Memberikan paritas penuh fitur emulator Android di GitHub Pages:
 * Impor LJK Presisi, Template LJK BI, Agenda Proyek, Portofolio Siswa PDF,
 * Label Meja & Denah Ruang Ujian, Rekap Prestasi BI, Bank Soal ANBK Kelas 7–9,
 * Sinkronisasi Cloud Firebase / Bridge JSON, Denah Duduk, Papan Skor Kuis, Cek Tugas,
 * GLS, Mading, 8 Dimensi, Wali Murid, Kartu Ujian, Heatmap TP, Laporan Bulanan Kepsek,
 * Pencarian Global & Semua Alat.
 */
(function () {
  "use strict";

  const EXTRA_KEY = "siadmin_web_extra_v20";
  const FB_CFG_KEY = "siadmin_web_firebase_cfg_v21";
  const DEFAULT_EXTRA = {
    agenda: [
      { id: "ag-7", title: "Antologi Puisi Rakyat & Deklamasi", category: "Puisi", grade: 7, classGroup: "VII-A", dueDateIso: addDaysIso(7), notes: "Minimal 2 bait pantun atau syair bertema lingkungan sekolah.", status: "Aktif" },
      { id: "ag-8", title: "Proyek Menulis Cerpen Remaja", category: "Cerpen", grade: 8, classGroup: "VIII-A", dueDateIso: addDaysIso(14), notes: "Panjang 2–3 halaman, perhatikan kaidah EYD V.", status: "Aktif" },
      { id: "ag-9", title: "Laporan Hasil Observasi & Presentasi", category: "Observasi", grade: 9, classGroup: "IX-A", dueDateIso: addDaysIso(21), notes: "Kerjakan berkelompok (4 siswa) di sekitar SMPN 1 Gondang.", status: "Aktif" }
    ],
    achievements: [],
    seating: { rows: 3, cols: 4, seats: [] },
    scoreboard: [
      { id: "g1", name: "Kelompok Garuda", score: 10 },
      { id: "g2", name: "Kelompok Nusantara", score: 15 },
      { id: "g3", name: "Kelompok Pustaka", score: 8 }
    ],
    tasks: [],
    gls: [],
    mading: [],
    graduate: [],
    meetings: [],
    moduleProgress: {},
    teachingSchedule: [
      { id: "js1", dayIdx: 1, dayName: "Senin", period: "1–2 (2 JP)", classGroup: "VII-A", jp: 2, babHint: "Teks Deskripsi (Bab 1)" },
      { id: "js2", dayIdx: 1, dayName: "Senin", period: "5–6 (2 JP)", classGroup: "VIII-A", jp: 2, babHint: "Laporan Hasil Observasi (Bab 1)" },
      { id: "js3", dayIdx: 2, dayName: "Selasa", period: "3–4 (2 JP)", classGroup: "VII-B", jp: 2, babHint: "Puisi Rakyat & Cerita Fantasi (Bab 2)" },
      { id: "js4", dayIdx: 3, dayName: "Rabu", period: "1–2 (2 JP)", classGroup: "IX-A", jp: 2, babHint: "Demi Keluarga / Teks Deskripsi Lanjutan (Bab 1)" },
      { id: "js5", dayIdx: 4, dayName: "Kamis", period: "3–4 (2 JP)", classGroup: "VIII-B", jp: 2, babHint: "Membuat Iklan, Slogan & Poster (Bab 2)" },
      { id: "js6", dayIdx: 5, dayName: "Jumat", period: "1–2 (2 JP)", classGroup: "VII-A", jp: 2, babHint: "Teks Prosedur (Bab 3)" },
      { id: "js7", dayIdx: 6, dayName: "Sabtu", period: "2–3 (2 JP)", classGroup: "IX-B", jp: 2, babHint: "Buku-Buku Berbicara / Teks Prosedur (Bab 2)" }
    ]
  };

  function addDaysIso(days) {
    const d = new Date();
    d.setDate(d.getDate() + days);
    return d.toISOString().slice(0, 10);
  }

  function loadExtra() {
    try {
      const raw = localStorage.getItem(EXTRA_KEY);
      if (raw) return { ...DEFAULT_EXTRA, ...JSON.parse(raw) };
    } catch (e) {}
    return JSON.parse(JSON.stringify(DEFAULT_EXTRA));
  }

  function saveExtra(x) {
    try { localStorage.setItem(EXTRA_KEY, JSON.stringify(x)); } catch (e) {}
  }

  let extra = loadExtra();
  let anbkTimer = null;

  function B() { return window.SiAdminBridge; }
  function esc(s) { return B() ? B().esc(s) : String(s ?? ""); }
  function uid(p) { return p + "_" + Math.random().toString(36).slice(2, 8) + "_" + Date.now().toString(36); }
  function daysLeft(iso) {
    const t = new Date(iso + "T00:00:00").getTime();
    const n = new Date(new Date().toISOString().slice(0, 10) + "T00:00:00").getTime();
    return Math.round((t - n) / 86400000);
  }
  function badgeAgenda(item) {
    if (item.status === "Selesai") return "Selesai";
    const d = daysLeft(item.dueDateIso);
    if (d < 0) return `Lewat ${-d} hr`;
    if (d === 0) return "Hari Ini";
    return `H-${d}`;
  }

  /* ==================== 1. IMPOR HASIL KOREKSI LJK PRESISI (v2.16) ==================== */
  function importLjkResultsToWeb() {
    const bridge = B();
    if (!bridge) return;
    try {
      const raw = localStorage.getItem("ljk1");
      if (!raw) { bridge.toast("Belum ada data di Koreksi LJK Presisi."); return; }
      const parsed = JSON.parse(raw);
      const list = Array.isArray(parsed.hasil) ? parsed.hasil : [];
      if (!list.length) { bridge.toast("Belum ada hasil koreksi tersimpan di LJK Presisi."); return; }

      const st = bridge.getState();
      const existingMarkers = new Set(
        st.assessments
          .map((a) => {
            const m = String(a.notes || "").match(/\[LJK:([^\]]+)\]/);
            return m ? m[1] : null;
          })
          .filter(Boolean)
      );

      let imported = 0;
      let skipped = 0;
      list.forEach((o, i) => {
        const ljkId = String(o.id || `${o.nama || ""}_${o.mapel || ""}_${o.tgl || i}`);
        if (existingMarkers.has(ljkId)) { skipped += 1; return; }
        const score = o.fin !== undefined ? Number(o.fin) : (o.n && o.n.tot !== undefined ? Number(o.n.tot) : 0);
        const cls = String(o.kelas || "VII-A").trim();
        const grade = cls.toUpperCase().startsWith("IX") || cls.startsWith("9") ? 9 : cls.toUpperCase().startsWith("VIII") || cls.startsWith("8") ? 8 : 7;
        st.assessments.unshift({
          id: uid("ljk"),
          studentName: String(o.nama || `Siswa ${i + 1}`).trim(),
          classGroup: cls,
          grade,
          type: "Sumatif",
          title: `${o.as || "ASAS"} ${o.mapel || "Bahasa Indonesia"} (LJK Presisi)`,
          score: Math.max(0, Math.min(100, Math.round(score || 0))),
          date: o.tgl || new Date().toISOString().slice(0, 10),
          notes: `Diimpor dari Koreksi LJK Presisi [LJK:${ljkId}]`
        });
        imported += 1;
      });
      bridge.saveAndRefresh();
      if (imported > 0 && skipped > 0) bridge.toast(`Berhasil impor ${imported} hasil LJK (${skipped} duplikat dilewati).`);
      else if (imported > 0) bridge.toast(`Berhasil mengimpor ${imported} hasil LJK ke Rekap Nilai!`);
      else bridge.toast(`Semua (${skipped}) hasil LJK sudah ada di Rekap Nilai.`);
    } catch (e) {
      bridge.toast("Gagal membaca hasil Koreksi LJK Presisi.");
    }
  }

  /* ==================== 2. TEMPLATE LJK BI (v2.17) ==================== */
  function openLjkTemplateModal() {
    const bridge = B();
    bridge.openModal(`
      <h3>Template Lembar LJK Bahasa Indonesia</h3>
      <p style="font-size:0.78rem;color:var(--text-muted);">Cetak LJK khusus Bahasa Indonesia lengkap kop resmi, 4 penanda sudut optik, bulatan PG A–D, dan kotak skor uraian.</p>
      <form id="f-ljk-tpl" class="form-grid">
        <label class="field">Judul Asesmen<input name="title" value="SUMATIF AKHIR SEMESTER BAHASA INDONESIA" required /></label>
        <label class="field">Label Kelas / Rombel<input name="cls" value="KELAS VII / VIII / IX" required /></label>
        <div class="form-grid cols-2">
          <label class="field">Jumlah PG<select name="pg"><option value="20">20 PG</option><option value="30" selected>30 PG</option><option value="40">40 PG</option></select></label>
          <label class="field">Jumlah Esai<select name="essay"><option value="0">Tanpa Esai</option><option value="3">3 Esai</option><option value="5" selected>5 Esai</option></select></label>
        </div>
        <label class="field">Ukuran Kertas<select name="paper"><option value="A4" selected>A4</option><option value="F4">F4 (Folio)</option></select></label>
        <div class="card-row"><button type="button" class="btn btn-outline" id="c-ltp">Tutup</button><button type="submit" class="btn btn-primary">Cetak Template PDF</button></div>
      </form>`, (m) => {
      m.querySelector("#c-ltp").addEventListener("click", bridge.closeModal);
      m.querySelector("#f-ljk-tpl").addEventListener("submit", (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        const pg = Number(fd.get("pg"));
        const essay = Number(fd.get("essay"));
        const cols = pg <= 20 ? 2 : 4;
        const rows = Math.ceil(pg / cols);
        let grid = `<div style="display:grid;grid-template-columns:repeat(${cols},1fr);gap:10px;margin:10px 0;">`;
        for (let c = 0; c < cols; c++) {
          grid += `<div style="border:1px solid #999;padding:6px;border-radius:4px;">`;
          for (let r = 0; r < rows; r++) {
            const num = c * rows + r + 1;
            if (num > pg) break;
            grid += `<div style="display:flex;align-items:center;gap:6px;font-size:10px;margin:3px 0;"><strong style="width:18px;text-align:right;">${num}.</strong>${["A", "B", "C", "D"].map((ch) => `<span style="display:inline-grid;place-items:center;width:15px;height:15px;border:1px solid #1B365D;border-radius:50%;font-size:8px;">${ch}</span>`).join("")}</div>`;
          }
          grid += `</div>`;
        }
        grid += `</div>`;
        let esHtml = "";
        if (essay > 0) {
          esHtml = `<h4 style="margin:10px 0 4px;font-size:11px;color:#1B365D;">II. URAIAN / ESAI (${essay} BUTIR)</h4><table class="print-table"><thead><tr><th style="width:32px;">No</th><th>Jawaban Uraian</th><th style="width:52px;">Skor</th></tr></thead><tbody>`;
          for (let i = 1; i <= essay; i++) esHtml += `<tr><td>${i}.</td><td style="height:36px;"></td><td></td></tr>`;
          esHtml += `</tbody></table>`;
        }
        const marks = `<div style="display:flex;justify-content:space-between;margin-bottom:4px;"><span style="display:inline-block;width:14px;height:14px;background:#000;"></span><span style="font-size:9px;color:#555;">Kertas ${esc(fd.get("paper"))} • Penanda Optik</span><span style="display:inline-block;width:14px;height:14px;background:#000;"></span></div>`;
        bridge.closeModal();
        bridge.print(
          String(fd.get("title")),
          `${marks}
          <div style="border:1px solid #1B365D;padding:8px;font-size:10.5px;margin-bottom:8px;">
            <div>Nama Siswa : ________________________________________ &nbsp;&nbsp; NISN : ___________________</div>
            <div style="margin-top:4px;">Kelas / Rombel : <strong>${esc(fd.get("cls"))}</strong> &nbsp;&nbsp; Tanggal : ___________________</div>
          </div>
          <h4 style="margin:6px 0 4px;font-size:11px;color:#1B365D;">I. PILIHAN GANDA (${pg} BUTIR)</h4>
          ${grid}
          ${esHtml}
          <div style="border:1px solid #1B365D;padding:6px 10px;font-size:10px;display:flex;justify-content:space-between;margin-top:10px;">
            <span>Benar PG: ____ / ${pg}</span><span>Skor Uraian: ____</span><strong>NILAI AKHIR: ____</strong><span>Paraf Guru: _______</span>
          </div>`,
          true
        );
      });
    });
  }

  /* ==================== 3. AGENDA PROYEK & TENGGAT TUGAS (v2.18) ==================== */
  function openProjectAgendaModal() {
    const bridge = B();
    const render = () => {
      bridge.openModal(`
        <h3>Agenda Proyek &amp; Tenggat Tugas</h3>
        <div class="card-row">
          <button type="button" class="btn btn-primary btn-sm" id="ag-toggle">+ Tambah Proyek</button>
          <button type="button" class="btn btn-outline btn-sm" id="ag-print">Cetak Papan PDF</button>
        </div>
        <form id="ag-form" class="form-grid hidden" style="padding:10px;border:1px solid var(--border);border-radius:12px;">
          <label class="field">Judul Proyek<input name="title" required /></label>
          <div class="form-grid cols-2">
            <label class="field">Jenis<select name="category"><option>Puisi</option><option>Cerpen</option><option>Debat</option><option>Observasi</option><option>Drama</option><option>Resensi</option><option>Berita</option></select></label>
            <label class="field">Rombel<input name="classGroup" value="VII-A" /></label>
          </div>
          <label class="field">Tenggat<input type="date" name="dueDateIso" value="${addDaysIso(7)}" /></label>
          <label class="field">Catatan<input name="notes" placeholder="Instruksi singkat..." /></label>
          <button type="submit" class="btn btn-primary btn-sm">Simpan</button>
        </form>
        <div class="item-list">
          ${extra.agenda.map((it) => `
            <div class="item-card">
              <div class="card-row">
                <strong style="${it.status === "Selesai" ? "text-decoration:line-through;opacity:.7;" : ""}">${esc(it.title)}</strong>
                <span class="badge ${it.status === "Selesai" ? "badge-ready" : "badge-draft"}">${esc(badgeAgenda(it))}</span>
              </div>
              <p>${esc(it.category)} • ${esc(it.classGroup)} • Tenggat ${esc(it.dueDateIso)}<br>${esc(it.notes || "-")}</p>
              <div class="card-row">
                <button type="button" class="btn btn-outline btn-sm" data-ag-tog="${esc(it.id)}">${it.status === "Selesai" ? "Aktifkan" : "Tandai Selesai"}</button>
                <button type="button" class="btn btn-danger btn-sm" data-ag-del="${esc(it.id)}">Hapus</button>
              </div>
            </div>`).join("") || "<p>Belum ada agenda proyek.</p>"}
        </div>
        <button type="button" class="btn btn-outline" id="c-ag">Tutup</button>`, (m) => {
        m.querySelector("#c-ag").addEventListener("click", bridge.closeModal);
        m.querySelector("#ag-toggle").addEventListener("click", () => m.querySelector("#ag-form").classList.toggle("hidden"));
        m.querySelector("#ag-form").addEventListener("submit", (ev) => {
          ev.preventDefault();
          const fd = new FormData(ev.target);
          extra.agenda.unshift({
            id: uid("ag"), title: String(fd.get("title")), category: String(fd.get("category")),
            classGroup: String(fd.get("classGroup") || "VII-A"), dueDateIso: String(fd.get("dueDateIso")),
            notes: String(fd.get("notes") || ""), status: "Aktif"
          });
          saveExtra(extra); bridge.toast("Agenda proyek tersimpan."); render();
        });
        m.querySelectorAll("[data-ag-tog]").forEach((b) => b.addEventListener("click", () => {
          const item = extra.agenda.find((x) => x.id === b.dataset.agTog);
          if (item) item.status = item.status === "Selesai" ? "Aktif" : "Selesai";
          saveExtra(extra); render();
        }));
        m.querySelectorAll("[data-ag-del]").forEach((b) => b.addEventListener("click", () => {
          extra.agenda = extra.agenda.filter((x) => x.id !== b.dataset.agDel);
          saveExtra(extra); render();
        }));
        m.querySelector("#ag-print").addEventListener("click", () => {
          const rows = extra.agenda.map((it, i) => `<tr><td>${i + 1}</td><td><strong>[${esc(it.category)}] ${esc(it.title)}</strong><br><small>${esc(it.notes || "-")}</small></td><td>${esc(it.classGroup)}</td><td>${esc(it.dueDateIso)}</td><td>${esc(badgeAgenda(it))}</td></tr>`).join("");
          bridge.print("PAPAN PENGUMUMAN AGENDA PROYEK & TENGGAT TUGAS", `<table class="print-table"><thead><tr><th>No</th><th>Judul Proyek &amp; Catatan</th><th>Rombel</th><th>Tenggat</th><th>Status</th></tr></thead><tbody>${rows}</tbody></table>`);
        });
      });
    };
    render();
  }

  /* ==================== 4. PORTOFOLIO DIGITAL SISWA 1-KLIK PDF (v2.19) ==================== */
  function openPortfolioModal() {
    const bridge = B();
    const st = bridge.getState();
    if (!st.students.length) {
      bridge.toast("Tambahkan siswa terlebih dahulu di tab Nilai → Siswa.");
      return;
    }
    bridge.openModal(`
      <h3>Bundel Portofolio Digital Siswa</h3>
      <p style="font-size:0.78rem;color:var(--text-muted);">1 klik menggabungkan nilai akademik, presensi, GLS, mading, ekskul, peer assessment, 8 Dimensi Lulusan &amp; wali murid.</p>
      <label class="field">Pilih Siswa
        <select id="pf-student">${st.students.map((s) => `<option value="${esc(s.id)}">${esc(s.name)} (${esc(s.classGroup)})</option>`).join("")}</select>
      </label>
      <div id="pf-summary" class="item-card" style="font-size:0.82rem;"></div>
      <div class="card-row">
        <button type="button" class="btn btn-outline" id="c-pf">Tutup</button>
        <button type="button" class="btn btn-primary" id="pf-print">Cetak Bundel PDF</button>
      </div>`, (m) => {
      const sel = m.querySelector("#pf-student");
      const getBundle = () => {
        const s = st.students.find((x) => x.id === sel.value) || st.students[0];
        const eq = (n) => String(n || "").trim().toLowerCase() === String(s.name || "").trim().toLowerCase();
        const scores = st.assessments.filter((a) => eq(a.studentName));
        const att = Object.values(st.attendance || {}).filter((rec) => rec && rec[s.id]).map((rec) => rec[s.id]);
        const gls = extra.gls.filter((g) => eq(g.studentName));
        const mad = extra.mading.filter((x) => eq(x.author));
        const ex = (st.extras || []).filter((e) => eq(e.student || e.studentName));
        const pr = (st.peers || []).filter((p) => eq(p.target || p.targetName));
        const grad = extra.graduate.filter((g) => eq(g.studentName));
        const mt = extra.meetings.filter((x) => eq(x.studentName));
        const ach = (extra.achievements || []).filter((a) => eq(a.studentName));
        return { s, scores, att, gls, mad, ex, pr, grad, mt, ach };
      };
      const draw = () => {
        const b = getBundle();
        m.querySelector("#pf-summary").innerHTML = `
          <strong>${esc(b.s.name)}</strong> (${esc(b.s.classGroup)}) • NISN: ${esc(b.s.nisn || "-")}<br>
          Nilai: ${b.scores.length} • Presensi: ${b.att.length} hr • GLS: ${b.gls.length} buku • Mading: ${b.mad.length} karya<br>
          Prestasi BI: ${b.ach.length} • Ekskul: ${b.ex.length} • Peer: ${b.pr.length} • 8 Dimensi: ${b.grad.length} • Wali Murid: ${b.mt.length}`;
      };
      draw();
      sel.addEventListener("change", draw);
      m.querySelector("#c-pf").addEventListener("click", bridge.closeModal);
      m.querySelector("#pf-print").addEventListener("click", () => {
        const b = getBundle();
        const avg = b.scores.length ? (b.scores.reduce((t, a) => t + Number(a.score || 0), 0) / b.scores.length).toFixed(1) : "-";
        const h = b.att.filter((c) => c === "H").length;
        const scRows = b.scores.map((a, i) => `<tr><td>${i + 1}</td><td>${esc(a.type)}</td><td>${esc(a.title)}</td><td>${a.score}</td></tr>`).join("") || `<tr><td colspan="4">Belum ada nilai.</td></tr>`;
        const kokurikulerRows = [
          ...b.gls.map((g) => `<tr><td>GLS Membaca</td><td>${esc(g.bookTitle || g.title || "Buku Bacaan")} (${esc(g.pages || 0)} hlm)</td><td>Aktif Membaca</td></tr>`),
          ...b.mad.map((x) => `<tr><td>Mading Literasi</td><td>${esc(x.title || "Karya")} (${esc(x.category || "Sastra")})</td><td>Terbit / Dinilai</td></tr>`),
          ...b.ex.map((e) => `<tr><td>Ekskul</td><td>${esc(e.activity || "Literasi")}</td><td>${esc(e.predicate || "Baik")}</td></tr>`),
          ...b.ach.map((a) => `<tr><td>Prestasi BI</td><td>${esc(a.competitionName)}</td><td><strong>${esc(a.rank)}</strong></td></tr>`)
        ].join("") || `<tr><td colspan="3">Belum ada catatan kokurikuler, GLS, mading, atau prestasi pada periode ini.</td></tr>`;
        bridge.print("PORTOFOLIO DIGITAL & KOKURIKULER SISWA PER SEMESTER", `
          <div style="border:1px solid #8C7743;padding:8px;margin-bottom:8px;">
            <strong>${esc(b.s.name)}</strong> • NISN: ${esc(b.s.nisn || "-")} • Kelas: ${esc(b.s.classGroup)}
          </div>
          <h4>1. Nilai Akademik (Rata-rata: ${avg})</h4>
          <table class="print-table"><thead><tr><th>No</th><th>Jenis</th><th>Judul</th><th>Skor</th></tr></thead><tbody>${scRows}</tbody></table>
          <h4 style="margin-top:10px;">2. Kokurikuler Literasi, GLS, Mading, Ekskul &amp; Prestasi BI</h4>
          <table class="print-table"><thead><tr><th>Ranah</th><th>Kegiatan / Karya / Kejuaraan</th><th>Capaian / Predikat</th></tr></thead><tbody>${kokurikulerRows}</tbody></table>
          <h4 style="margin-top:8px;">3. Presensi &amp; Karakter</h4>
          <p style="font-size:11px;">Kehadiran Hadir: ${h}/${b.att.length} hari • Peer Assessment: ${b.pr.length} catatan • 8 Dimensi Lulusan: ${b.grad.length} observasi • Konsultasi Wali Murid: ${b.mt.length} pertemuan.</p>`);
      });
    });
  }

  /* ==================== 5. DENAH DUDUK, SKOR KUIS, TUGAS, GLS, MADING, 8 DIMENSI, WALI, KARTU, ANBK, HEATMAP, LAPORAN ==================== */
  function openSeatingModal() {
    const bridge = B();
    const names = bridge.getState().students.map((s) => s.name);
    if (!extra.seating.seats.length) extra.seating.seats = names.slice();
    const render = () => {
      const { rows, cols, seats } = extra.seating;
      const total = rows * cols;
      let grid = `<div style="display:grid;grid-template-columns:repeat(${cols},1fr);gap:6px;">`;
      for (let i = 0; i < total; i++) {
        grid += `<div class="item-card" style="padding:8px;text-align:center;font-size:0.74rem;"><strong>Meja ${i + 1}</strong><br>${esc(seats[i] || "Kosong")}</div>`;
      }
      grid += `</div>`;
      bridge.openModal(`
        <h3>Denah Tempat Duduk Kelas</h3>
        <div style="text-align:center;padding:6px;background:var(--primary-container);border-radius:8px;font-size:0.75rem;font-weight:700;">PAPAN TULIS / MEJA GURU</div>
        ${grid}
        <div class="card-row">
          <button type="button" class="btn btn-primary btn-sm" id="st-shuf">Acak Kursi</button>
          <button type="button" class="btn btn-outline btn-sm" id="st-print">Cetak PDF</button>
          <button type="button" class="btn btn-outline btn-sm" id="c-st">Tutup</button>
        </div>`, (m) => {
        m.querySelector("#c-st").addEventListener("click", bridge.closeModal);
        m.querySelector("#st-shuf").addEventListener("click", () => {
          extra.seating.seats = [...names].sort(() => Math.random() - 0.5);
          saveExtra(extra); render();
        });
        m.querySelector("#st-print").addEventListener("click", () => {
          let html = `<div style="text-align:center;border:1px solid #1B365D;padding:6px;font-weight:700;margin-bottom:10px;">PAPAN TULIS / MEJA GURU</div><table class="print-table"><tbody>`;
          for (let r = 0; r < rows; r++) {
            html += "<tr>";
            for (let c = 0; c < cols; c++) {
              const i = r * cols + c;
              html += `<td style="text-align:center;padding:14px;"><strong>Meja ${i + 1}</strong><br>${esc(extra.seating.seats[i] || "Kosong")}</td>`;
            }
            html += "</tr>";
          }
          bridge.print("DENAH TEMPAT DUDUK SISWA", html + "</tbody></table>");
        });
      });
    };
    render();
  }

  function openScoreboardModal() {
    const bridge = B();
    const render = () => {
      const sorted = [...extra.scoreboard].sort((a, b) => b.score - a.score);
      bridge.openModal(`
        <h3>Papan Skor Kuis Kelompok</h3>
        <div class="item-list">
          ${sorted.map((g, i) => `
            <div class="item-card">
              <div class="card-row"><strong>#${i + 1} ${esc(g.name)}</strong><span class="badge badge-ready" style="font-size:0.95rem;">${g.score} Poin</span></div>
              <div style="display:flex;gap:6px;flex-wrap:wrap;">
                ${[1, 5, 10, -1].map((d) => `<button type="button" class="btn btn-outline btn-sm" data-sb-id="${esc(g.id)}" data-sb-d="${d}">${d > 0 ? "+" + d : d}</button>`).join("")}
              </div>
            </div>`).join("")}
        </div>
        <div class="card-row">
          <button type="button" class="btn btn-outline btn-sm" id="sb-reset">Reset 0</button>
          <button type="button" class="btn btn-outline btn-sm" id="sb-print">Cetak PDF</button>
          <button type="button" class="btn btn-primary btn-sm" id="c-sb">Tutup</button>
        </div>`, (m) => {
        m.querySelector("#c-sb").addEventListener("click", bridge.closeModal);
        m.querySelector("#sb-reset").addEventListener("click", () => { extra.scoreboard.forEach((g) => (g.score = 0)); saveExtra(extra); render(); });
        m.querySelectorAll("[data-sb-id]").forEach((b) => b.addEventListener("click", () => {
          const g = extra.scoreboard.find((x) => x.id === b.dataset.sbId);
          if (g) g.score += Number(b.dataset.sbD);
          saveExtra(extra); render();
        }));
        m.querySelector("#sb-print").addEventListener("click", () => {
          const rows = sorted.map((g, i) => `<tr><td>${i + 1}</td><td>${esc(g.name)}</td><td>${g.score}</td></tr>`).join("");
          bridge.print("REKAP PAPAN SKOR KUIS KELOMPOK", `<table class="print-table"><thead><tr><th>Peringkat</th><th>Kelompok</th><th>Skor</th></tr></thead><tbody>${rows}</tbody></table>`);
        });
      });
    };
    render();
  }

  function openSimpleListModal(cfg) {
    const bridge = B();
    const render = () => {
      const list = extra[cfg.key] || [];
      bridge.openModal(`
        <h3>${esc(cfg.title)}</h3>
        <form id="sl-form" class="form-grid">
          ${cfg.fields.map((f) => `<label class="field">${esc(f.label)}<input name="${f.name}" placeholder="${esc(f.ph || "")}" ${f.req ? "required" : ""} /></label>`).join("")}
          <div class="card-row">
            <button type="submit" class="btn btn-primary btn-sm">+ Simpan</button>
            <button type="button" class="btn btn-outline btn-sm" id="sl-print">Cetak PDF</button>
          </div>
        </form>
        <div class="item-list">
          ${list.map((it) => `
            <div class="item-card">
              <div class="card-row"><strong>${esc(cfg.rowTitle(it))}</strong><button type="button" class="btn btn-danger btn-sm" data-sl-del="${esc(it.id)}">Hapus</button></div>
              <p>${esc(cfg.rowSub(it))}</p>
            </div>`).join("") || "<p>Belum ada catatan.</p>"}
        </div>
        <div style="display:flex;gap:6px;flex-wrap:wrap;">
          <button type="button" class="btn btn-outline" id="c-sl">Tutup</button>
          ${(cfg.key === "gls" || cfg.key === "mading") ? `<button type="button" class="btn btn-primary btn-sm" id="sl-cert">Piagam Literasi A4</button>` : ""}
        </div>`, (m) => {
        m.querySelector("#c-sl").addEventListener("click", bridge.closeModal);
        const certBtn = m.querySelector("#sl-cert");
        if (certBtn) certBtn.addEventListener("click", openLiteracyCertBatchModal);
        m.querySelector("#sl-form").addEventListener("submit", (ev) => {
          ev.preventDefault();
          const fd = new FormData(ev.target);
          const item = { id: uid(cfg.key), date: new Date().toISOString().slice(0, 10) };
          cfg.fields.forEach((f) => { item[f.name] = String(fd.get(f.name) || "").trim(); });
          extra[cfg.key].unshift(item);
          saveExtra(extra); bridge.toast("Catatan tersimpan."); render();
        });
        m.querySelectorAll("[data-sl-del]").forEach((b) => b.addEventListener("click", () => {
          extra[cfg.key] = extra[cfg.key].filter((x) => x.id !== b.dataset.slDel);
          saveExtra(extra); render();
        }));
        m.querySelector("#sl-print").addEventListener("click", () => {
          const rows = list.map((it, i) => `<tr><td>${i + 1}</td><td>${esc(cfg.rowTitle(it))}</td><td>${esc(cfg.rowSub(it))}</td></tr>`).join("") || `<tr><td colspan="3">Kosong</td></tr>`;
          bridge.print(cfg.title.toUpperCase(), `<table class="print-table"><thead><tr><th>No</th><th>Judul / Siswa</th><th>Keterangan</th></tr></thead><tbody>${rows}</tbody></table>`);
        });
      });
    };
    render();
  }

  function openGlsModal() {
    openSimpleListModal({
      key: "gls",
      title: "Jurnal Literasi Sekolah (GLS)",
      fields: [
        { name: "studentName", label: "Nama Siswa", req: true },
        { name: "bookTitle", label: "Judul Buku", req: true },
        { name: "pages", label: "Halaman & Bintang (mis. 40 hlm • 5★)", ph: "30 hlm • 5★" }
      ],
      rowTitle: (x) => `${x.studentName} — ${x.bookTitle}`,
      rowSub: (x) => `${x.pages || "-"} • ${x.date}`
    });
  }

  function openMadingModal() {
    openSimpleListModal({
      key: "mading",
      title: "Portofolio Mading & Literasi",
      fields: [
        { name: "title", label: "Judul Karya", req: true },
        { name: "author", label: "Penulis / Kelas", req: true },
        { name: "category", label: "Kategori (Puisi/Cerpen/Opini/Resensi)", ph: "Puisi" }
      ],
      rowTitle: (x) => `[${x.category || "Karya"}] ${x.title}`,
      rowSub: (x) => `Oleh ${x.author} • ${x.date}`
    });
  }

  function openGraduateModal() {
    openSimpleListModal({
      key: "graduate",
      title: "8 Dimensi Profil Lulusan (Kemendikdasmen)",
      fields: [
        { name: "studentName", label: "Nama Siswa", req: true },
        { name: "dimension", label: "Dimensi (Penalaran Kritis/Komunikasi/Kolaborasi/dll.)", req: true },
        { name: "level", label: "Capaian (BB / MB / BSH / SB)", ph: "BSH" }
      ],
      rowTitle: (x) => `${x.studentName} — ${x.dimension}`,
      rowSub: (x) => `Capaian: ${x.level || "BSH"} • ${x.date}`
    });
  }

  function openMeetingsModal() {
    openSimpleListModal({
      key: "meetings",
      title: "Catatan Pertemuan Wali Murid",
      fields: [
        { name: "studentName", label: "Nama Siswa", req: true },
        { name: "parentName", label: "Nama Orang Tua / Wali", req: true },
        { name: "topic", label: "Topik & Tindak Lanjut", req: true }
      ],
      rowTitle: (x) => `${x.studentName} (Wali: ${x.parentName})`,
      rowSub: (x) => `${x.topic} • ${x.date}`
    });
  }

  function openTasksModal() {
    const bridge = B();
    const st = bridge.getState();
    let filterStatus = "SEMUA"; // SEMUA | BELUM | TUNTAS

    const render = (m) => {
      const list = Array.isArray(extra.tasks) ? extra.tasks : [];
      const isIncomplete = (x) => /belum|remedi|kurang|pending/i.test(String(x.status || ""));
      const filtered = list.filter((x) => filterStatus === "SEMUA" || (filterStatus === "BELUM" ? isIncomplete(x) : !isIncomplete(x)));
      const belumCount = list.filter(isIncomplete).length;
      const rombels = [...new Set((st.students || []).map((s) => s.classGroup).filter(Boolean)).values()];
      const modNames = (st.devices || []).filter((d) => d.category === "Modul Ajar").map((d) => `LKPD ${d.code} — ${d.bab || d.title}`);

      m.innerHTML = `
        <h3>Papan Rekap Tugas &amp; Tagihan LKPD</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Pantau status tugas/LKPD siswa, bangkitkan tagihan massal per rombel, filter belum tuntas (${belumCount}), &amp; kirim WA pengingat.</p>
        <div class="item-card" style="margin-bottom:8px;border-color:rgba(94,234,212,0.35);">
          <strong style="font-size:0.78rem;">Bangkitkan Tagihan Otomatis dari Siswa Terdaftar</strong>
          <div class="form-grid cols-3" style="margin-top:4px;">
            <label class="field">Rombel<select id="tk-auto-grp"><option value="SEMUA">Semua Rombel</option>${rombels.map((g) => `<option value="${esc(g)}">${esc(g)}</option>`).join("")}</select></label>
            <label class="field">Nama LKPD / Bab<input id="tk-auto-bab" list="tk-bab-dl" value="${esc(modNames[0] || "LKPD Bab 1")}" /><datalist id="tk-bab-dl">${modNames.map((n) => `<option value="${esc(n)}"></option>`).join("")}</datalist></label>
            <div style="display:flex;align-items:flex-end;"><button type="button" class="btn btn-primary btn-sm" id="tk-auto-gen" style="width:100%;">Buat Tagihan Rombel</button></div>
          </div>
        </div>
        <form id="tk-form" class="form-grid" style="margin-bottom:8px;">
          <div class="form-grid cols-2">
            <label class="field">Nama Tugas / LKPD<input name="taskTitle" required placeholder="cth. LKPD Bab 1 Teks Deskripsi" /></label>
            <label class="field">Siswa &amp; Rombel<input name="studentName" required placeholder="cth. Ahmad Fajar (VII-A)" /></label>
          </div>
          <div class="form-grid cols-2">
            <label class="field">Status
              <select name="status">
                <option value="Belum Tuntas">Belum Tuntas</option>
                <option value="Remedi">Perlu Remedi</option>
                <option value="Tuntas">Tuntas</option>
              </select>
            </label>
            <div style="display:flex;align-items:flex-end;"><button type="submit" class="btn btn-primary btn-sm" style="width:100%;">+ Catat Tugas</button></div>
          </div>
        </form>
        <div class="h-scroll" style="margin-bottom:8px;">
          <button type="button" class="chip ${filterStatus === "SEMUA" ? "active" : ""}" data-tk-f="SEMUA">Semua (${list.length})</button>
          <button type="button" class="chip ${filterStatus === "BELUM" ? "active" : ""}" data-tk-f="BELUM">Belum Tuntas / Remedi (${belumCount})</button>
          <button type="button" class="chip ${filterStatus === "TUNTAS" ? "active" : ""}" data-tk-f="TUNTAS">Tuntas (${list.length - belumCount})</button>
        </div>
        <div class="item-list" style="max-height:36vh;overflow-y:auto;">
          ${filtered.map((it) => {
            const inc = isIncomplete(it);
            return `<div class="item-card">
              <div class="card-row">
                <strong>${esc(it.studentName)} — ${esc(it.taskTitle)}</strong>
                <span class="badge ${inc ? "badge-danger" : "badge-ready"}">${esc(it.status || "Tuntas")}</span>
              </div>
              <p style="font-size:0.74rem;color:var(--text-muted);">Dicatat: ${esc(it.date || "-")}</p>
              <div style="display:flex;gap:6px;flex-wrap:wrap;margin-top:4px;">
                <button type="button" class="btn btn-outline btn-sm" data-tk-tog="${esc(it.id)}">${inc ? "✓ Tandai Tuntas" : "Tandai Belum"}</button>
                ${inc ? `<button type="button" class="btn btn-primary btn-sm" data-tk-wa="${esc(it.id)}" style="background:#16a34a;border-color:#16a34a;color:#fff;">Kirim WA Pengingat</button>` : ""}
                <button type="button" class="btn btn-danger btn-sm" data-tk-del="${esc(it.id)}">Hapus</button>
              </div>
            </div>`;
          }).join("") || `<div class="empty-state"><p>Tidak ada catatan tugas pada filter ini.</p></div>`}
        </div>
        <div class="card-row">
          <button type="button" class="btn btn-outline btn-sm" id="tk-close">Tutup</button>
          <button type="button" class="btn btn-primary btn-sm" id="tk-print">Cetak Tagihan Tugas PDF</button>
        </div>`;

      m.querySelector("#tk-close").addEventListener("click", bridge.closeModal);
      m.querySelectorAll("[data-tk-f]").forEach((b) => b.addEventListener("click", () => { filterStatus = b.dataset.tkF; render(m); }));
      const autoGenBtn = m.querySelector("#tk-auto-gen");
      if (autoGenBtn) autoGenBtn.addEventListener("click", () => {
        const grp = m.querySelector("#tk-auto-grp").value;
        const babTitle = String(m.querySelector("#tk-auto-bab").value || "LKPD Bahasa Indonesia").trim();
        const targets = (st.students || []).filter((s) => grp === "SEMUA" || s.classGroup === grp);
        let added = 0;
        const existingKeys = new Set((extra.tasks || []).map((t) => `${t.studentName}|${t.taskTitle}`.toLowerCase()));
        targets.forEach((s) => {
          const sn = `${s.name} (${s.classGroup})`;
          const k = `${sn}|${babTitle}`.toLowerCase();
          if (existingKeys.has(k)) return;
          existingKeys.add(k);
          extra.tasks.unshift({ id: uid("tasks"), date: new Date().toISOString().slice(0, 10), taskTitle: babTitle, studentName: sn, status: "Belum Tuntas" });
          added++;
        });
        saveExtra(extra);
        bridge.toast(added ? `${added} tagihan LKPD dibangkitkan untuk ${grp}!` : `Semua siswa ${grp} sudah memiliki tagihan ini.`);
        render(m);
      });
      m.querySelector("#tk-form").addEventListener("submit", (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        extra.tasks.unshift({
          id: uid("tasks"),
          date: new Date().toISOString().slice(0, 10),
          taskTitle: String(fd.get("taskTitle") || "").trim(),
          studentName: String(fd.get("studentName") || "").trim(),
          status: String(fd.get("status") || "Belum Tuntas")
        });
        saveExtra(extra); bridge.toast("Catatan tugas disimpan."); render(m);
      });
      m.querySelectorAll("[data-tk-tog]").forEach((b) => b.addEventListener("click", () => {
        const it = extra.tasks.find((x) => x.id === b.dataset.tkTog);
        if (it) it.status = isIncomplete(it) ? "Tuntas" : "Belum Tuntas";
        saveExtra(extra); render(m);
      }));
      m.querySelectorAll("[data-tk-del]").forEach((b) => b.addEventListener("click", () => {
        extra.tasks = extra.tasks.filter((x) => x.id !== b.dataset.tkDel);
        saveExtra(extra); render(m);
      }));
      m.querySelectorAll("[data-tk-wa]").forEach((b) => b.addEventListener("click", () => {
        const it = extra.tasks.find((x) => x.id === b.dataset.tkWa);
        if (!it) return;
        const p = st.profile;
        const raw = window.prompt(`Nomor WA Siswa / Wali (${it.studentName}) format +628... (kosongkan untuk pilih di WA):`, "");
        if (raw === null) return;
        const digits = String(raw || "").replace(/[^0-9]/g, "");
        const waNum = digits.startsWith("0") ? "62" + digits.slice(1) : digits;
        const msg = `Assalamualaikum Wr. Wb.\nPengingat tugas Bahasa Indonesia (${p.schoolName}):\n\n• Siswa: *${it.studentName}*\n• Tugas/LKPD: *${it.taskTitle}*\n• Status: *${it.status}*\n\nMohon segera menyelesaikan & mengumpulkan pada pertemuan berikutnya. Terima kasih.\n— ${p.teacherName}`;
        window.open(waNum ? `https://wa.me/${waNum}?text=${encodeURIComponent(msg)}` : `https://wa.me/?text=${encodeURIComponent(msg)}`, "_blank", "noopener");
      }));
      m.querySelector("#tk-print").addEventListener("click", () => {
        const trs = filtered.map((it, i) => `<tr><td>${i + 1}</td><td>${esc(it.studentName)}</td><td>${esc(it.taskTitle)}</td><td><strong>${esc(it.status)}</strong></td><td>${esc(it.date)}</td></tr>`).join("") || `<tr><td colspan="5">Kosong</td></tr>`;
        bridge.print(
          `REKAP TUGAS & TAGIHAN LKPD (${filterStatus})`,
          `<table class="print-table"><thead><tr><th>No</th><th>Siswa &amp; Rombel</th><th>Nama Tugas / LKPD</th><th>Status</th><th>Tanggal</th></tr></thead><tbody>${trs}</tbody></table>`
        );
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  function openExamCardsModal() {
    const bridge = B();
    const students = bridge.getState().students;
    if (!students.length) { bridge.toast("Tambahkan siswa terlebih dahulu."); return; }
    const cards = students.map((s, i) => `
      <div style="border:1.5px solid #1B365D;padding:8px;border-radius:6px;page-break-inside:avoid;">
        <div style="font-weight:700;color:#1B365D;font-size:10px;border-bottom:1px solid #8C7743;padding-bottom:3px;">KARTU PESERTA UJIAN STS/SAS</div>
        <div style="font-size:10.5px;margin-top:5px;"><strong>${esc(s.name)}</strong><br>NISN: ${esc(s.nisn || "-")}<br>Kelas: ${esc(s.classGroup)}<br>No. Peserta: ${String(i + 1).padStart(3, "0")}/BI/${new Date().getFullYear()}</div>
      </div>`).join("");
    bridge.print("KARTU PESERTA UJIAN & VALIDASI (A4)", `<div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">${cards}</div>`, true);
  }

  const ANBK_PACKETS = [
    {
      id: "k7",
      grade: 7,
      title: "Paket Kelas 7 — Teks Deskripsi & Multigenre Wisata Lokal",
      stimulus: "Desa Wisata Padusan di kaki Gunung Welirang menyajikan panorama hutan pinus yang sejuk. Di sisi kiri jalur masuk, papan informasi menampilkan peta jalur trekking ramah keluarga. Aromanya khas: perpaduan embun pagi, tanah basah, dan seduhan kopi robusta warga setempat.",
      questions: [
        { q: "Citraan dominan pada kalimat terakhir teks deskripsi di atas adalah...", opts: ["Penglihatan", "Penciuman dan pengecapan", "Pendengaran", "Perabaan semata"], ans: 1 },
        { q: "Fungsi papan informasi di jalur masuk wisata adalah...", opts: ["Mengganti peran pemandu seluruhnya", "Memudahkan pengunjung memahami arah dan aturan", "Menutupi pemandangan hutan pinus", "Menjual tiket parkir otomatis"], ans: 1 },
        { q: "Kalimat yang paling tepat melengkapi teks deskripsi tersebut agar konkret adalah...", opts: ["Tempatnya lumayan bagus sekali.", "Deretan bangku kayu jati berjajar rapi menghadap lembah hijau.", "Banyak orang merasa senang di sana.", "Menurut saya semua wisatawan wajib datang."], ans: 1 }
      ]
    },
    {
      id: "k8",
      grade: 8,
      title: "Paket Kelas 8 — Teks Eksposisi & Poster Bebas Perundungan",
      stimulus: "Poster OSIS bertuliskan: \"Hentikan Perundungan, Bangun Sahabat!\". Survei internal sekolah menunjukkan 68% siswa merasa lebih nyaman berdiskusi ketika teman kelas menghargai pendapat tanpa mengejek. Oleh sebab itu, budaya empati perlu dilatih setiap hari.",
      questions: [
        { q: "Tujuan utama poster yang dikutip dalam stimulus adalah...", opts: ["Mempromosikan lomba menggambar", "Mengajak siswa menghentikan perundungan dan menumbuhkan empati", "Menambah jumlah pengurus OSIS", "Melaporkan jadwal piket harian"], ans: 1 },
        { q: "Data '68% siswa merasa lebih nyaman' berfungsi sebagai...", opts: ["Slogan kosong tanpa makna", "Bukti faktual pendukung argumen eksposisi", "Kalimat penutup cerita fantasi", "Sindiran halus terhadap guru"], ans: 1 },
        { q: "Tindakan paling sesuai dengan pesan teks tersebut di kelas adalah...", opts: ["Menertawakan teman yang salah membaca", "Mendengarkan pendapat teman hingga selesai lalu menanggapi santun", "Mengabaikan teman baru saat kerja kelompok", "Menyebarkan foto teman tanpa izin"], ans: 1 }
      ]
    },
    {
      id: "k9",
      grade: 9,
      title: "Paket Kelas 9 — Literasi Digital & Bank Sampah Sekolah",
      stimulus: "Di era digital, literasi bukan sekadar membaca huruf, melainkan kemampuan memilah kebenaran informasi, mengevaluasi sumber, serta merumuskan simpulan berbasis bukti. Program Bank Sampah sekolah mencatat penurunan sampah plastik sekali pakai sebesar 42% selama satu semester.",
      questions: [
        { q: "Gagasan utama teks literasi di atas menekankan pentingnya...", opts: ["Membaca cepat tanpa mencatat", "Mengevaluasi informasi berbasis bukti serta aksi nyata", "Menghafal seluruh tanggal peristiwa", "Mengabaikan data infografik"], ans: 1 },
        { q: "Sikap kritis pembaca saat menemukan dua berita berbeda di internet adalah...", opts: ["Memilih yang paling pendek", "Memverifikasi fakta dan sudut pandang kedua sumber", "Menyebarkan keduanya tanpa cek", "Menolak semua bacaan digital"], ans: 1 },
        { q: "Simpulan yang tepat berdasarkan data Bank Sampah adalah...", opts: ["Program gagal karena sampah tetap ada", "Pemilahan terkelola terbukti menekan sampah plastik 42%", "Siswa tidak perlu membawa botol minum sendiri", "Data tidak berkaitan dengan lingkungan sekolah"], ans: 1 }
      ]
    }
  ];

  function openAnbkModal() {
    const bridge = B();
    if (anbkTimer) { clearInterval(anbkTimer); anbkTimer = null; }
    let activeIdx = 0;

    function renderPacket(m) {
      if (anbkTimer) { clearInterval(anbkTimer); anbkTimer = null; }
      const pkt = ANBK_PACKETS[activeIdx];
      let sec = 600;
      m.innerHTML = `
        <h3>Tryout AKM / ANBK Multigenre (Kelas 7–9)</h3>
        <div class="h-scroll" style="margin-bottom:8px;">
          ${ANBK_PACKETS.map((p, i) => `<button type="button" class="chip ${i === activeIdx ? "active" : ""}" data-pkt="${i}">Kelas ${p.grade}</button>`).join("")}
        </div>
        <div style="display:flex;justify-content:space-between;align-items:center;"><span class="badge">Stimulus Kelas ${pkt.grade}</span><strong id="anbk-t" style="color:var(--secondary);font-family:'JetBrains Mono',monospace;">10:00</strong></div>
        <div style="font-weight:700;font-size:0.84rem;margin:6px 0 4px;">${esc(pkt.title)}</div>
        <div class="item-card" style="font-size:0.8rem;"><em>"${esc(pkt.stimulus)}"</em></div>
        <form id="f-anbk" class="form-grid">
          ${pkt.questions.map((x, i) => `<div class="item-card"><strong style="font-size:0.82rem;">${i + 1}. ${esc(x.q)}</strong>${x.opts.map((o, j) => `<label style="display:flex;gap:6px;font-size:0.78rem;margin-top:4px;"><input type="radio" name="q${i}" value="${j}" required /> ${esc(o)}</label>`).join("")}</div>`).join("")}
          <div id="anbk-out"></div>
          <div class="card-row">
            <button type="button" class="btn btn-outline" id="p-an">Cetak Soal &amp; Kunci</button>
            <button type="button" class="btn btn-outline" id="c-an">Tutup</button>
            <button type="submit" class="btn btn-primary">Periksa Skor</button>
          </div>
        </form>`;

      anbkTimer = setInterval(() => {
        if (--sec <= 0) { clearInterval(anbkTimer); anbkTimer = null; return; }
        const el = m.querySelector("#anbk-t");
        if (el) el.textContent = `${String(Math.floor(sec / 60)).padStart(2, "0")}:${String(sec % 60).padStart(2, "0")}`;
      }, 1000);

      m.querySelectorAll("[data-pkt]").forEach((b) => b.addEventListener("click", () => {
        activeIdx = Number(b.dataset.pkt);
        renderPacket(m);
      }));
      m.querySelector("#c-an").addEventListener("click", () => { clearInterval(anbkTimer); anbkTimer = null; bridge.closeModal(); });
      m.querySelector("#p-an").addEventListener("click", () => {
        const html = `
          <p><strong>${esc(pkt.title)}</strong></p>
          <div style="border:1px solid #999;padding:10px;border-radius:6px;margin:8px 0;font-style:italic;">"${esc(pkt.stimulus)}"</div>
          ${pkt.questions.map((x, i) => `<p style="margin-top:8px;"><strong>${i + 1}. ${esc(x.q)}</strong><br>${x.opts.map((o, j) => `${String.fromCharCode(65 + j)}. ${esc(o)}`).join("<br>")}</p>`).join("")}
          <hr style="margin:12px 0;" />
          <p><strong>Kunci Jawaban:</strong> ${pkt.questions.map((x, i) => `${i + 1}. ${String.fromCharCode(65 + x.ans)}`).join(" • ")}</p>`;
        bridge.print(`BANK SOAL & KUNCI AKM — KELAS ${pkt.grade}`, html);
      });
      m.querySelector("#f-anbk").addEventListener("submit", (ev) => {
        ev.preventDefault();
        clearInterval(anbkTimer); anbkTimer = null;
        const fd = new FormData(ev.target);
        const ok = pkt.questions.filter((x, i) => Number(fd.get("q" + i)) === x.ans).length;
        const score = Math.round((ok / pkt.questions.length) * 100);
        m.querySelector("#anbk-out").innerHTML = `<div class="badge badge-ready" style="font-size:0.9rem;padding:8px 12px;">Skor Kelas ${pkt.grade}: ${score} (${ok}/${pkt.questions.length} benar)</div>`;
      });
    }

    bridge.openModal(`<div></div>`, renderPacket);
  }

  /* ==================== 6. LABEL NAMA MEJA & DENAH RUANG UJIAN (v2.21) ==================== */
  function openDeskLabelsModal() {
    const bridge = B();
    const st = bridge.getState();
    const groups = [...new Set(st.students.map((s) => s.classGroup).filter(Boolean))].sort();
    bridge.openModal(`
      <h3>Label Nama Meja &amp; Denah Ruang Ujian</h3>
      <p style="font-size:0.78rem;color:var(--text-muted);">Cetak 12 kartu label nama meja siap gunting per halaman A4 lengkap opsi denah pengawas ruang ujian berkop resmi.</p>
      <form id="f-dlbl" class="form-grid">
        <label class="field">Nama Ujian / Asesmen<input name="exam" value="Sumatif Akhir Semester Bahasa Indonesia" required /></label>
        <div class="form-grid cols-2">
          <label class="field">Nama Ruang<input name="room" value="Ruang Ujian 01" required /></label>
          <label class="field">Kolom Denah<select name="cols"><option value="2">2 Kolom</option><option value="3">3 Kolom</option><option value="4" selected>4 Kolom</option><option value="5">5 Kolom</option></select></label>
        </div>
        <label class="field">Filter Rombel
          <select name="grp">
            <option value="SEMUA">Semua Siswa (${st.students.length})</option>
            ${groups.map((g) => `<option value="${esc(g)}">${esc(g)}</option>`).join("")}
          </select>
        </label>
        <label style="display:flex;align-items:center;gap:8px;font-size:0.82rem;"><input type="checkbox" name="map" checked /> Sertakan Halaman Denah Pengawas Ruang</label>
        <div class="card-row"><button type="button" class="btn btn-outline" id="c-dlbl">Tutup</button><button type="submit" class="btn btn-primary">Cetak Label &amp; Denah PDF</button></div>
        <button type="button" class="btn btn-outline" id="btn-dlbl-ba">Cetak Daftar Hadir &amp; Berita Acara (2 Hal. A4)</button>
      </form>`, (m) => {
      m.querySelector("#c-dlbl").addEventListener("click", bridge.closeModal);
      m.querySelector("#btn-dlbl-ba").addEventListener("click", () => {
        const fd = new FormData(m.querySelector("#f-dlbl"));
        const exam = String(fd.get("exam") || "Sumatif Akhir Semester Bahasa Indonesia").trim();
        const room = String(fd.get("room") || "Ruang Ujian 01").trim();
        const grp = String(fd.get("grp") || "SEMUA");
        const target = (grp === "SEMUA" ? st.students : st.students.filter((s) => s.classGroup === grp))
          .slice()
          .sort((a, b) => (a.classGroup || "").localeCompare(b.classGroup || "") || (a.name || "").localeCompare(b.name || ""));
        if (!target.length) { bridge.toast("Belum ada siswa pada filter ini."); return; }
        printExamAttendanceAndMinutesWeb(bridge, target, exam, room);
      });
      m.querySelector("#f-dlbl").addEventListener("submit", (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        const exam = String(fd.get("exam") || "").trim();
        const room = String(fd.get("room") || "Ruang Ujian 01").trim();
        const cols = Number(fd.get("cols") || 4);
        const grp = String(fd.get("grp") || "SEMUA");
        const includeMap = fd.get("map") === "on";
        const target = (grp === "SEMUA" ? st.students : st.students.filter((s) => s.classGroup === grp))
          .slice()
          .sort((a, b) => (a.classGroup || "").localeCompare(b.classGroup || "") || (a.name || "").localeCompare(b.name || ""));
        if (!target.length) { bridge.toast("Belum ada siswa pada filter ini."); return; }

        const yr = new Date().getFullYear();
        const labelPages = [];
        for (let i = 0; i < target.length; i += 12) {
          const chunk = target.slice(i, i + 12);
          const cards = chunk.map((s, idx) => {
            const no = i + idx + 1;
            return `
              <div style="border:1.5px solid #1B365D;border-radius:6px;padding:8px;display:flex;align-items:center;gap:10px;page-break-inside:avoid;">
                <div style="width:46px;height:52px;background:#1B365D;color:#fff;border-radius:5px;display:flex;flex-direction:column;align-items:center;justify-content:center;flex-shrink:0;">
                  <span style="font-size:7px;letter-spacing:.5px;">BANGKU</span>
                  <strong style="font-size:18px;line-height:1;">${String(no).padStart(2, "0")}</strong>
                </div>
                <div style="font-size:10px;line-height:1.35;">
                  <div style="font-size:8px;font-weight:700;color:#9C7A2C;">${esc(room.toUpperCase())}</div>
                  <strong style="font-size:11px;color:#1E2430;">${esc(s.name)}</strong><br>
                  NISN: ${esc(s.nisn || "-")} • Kelas: ${esc(s.classGroup)}<br>
                  No. Peserta: ${String(no).padStart(3, "0")}/BI/${yr}
                </div>
              </div>`;
          }).join("");
          labelPages.push(`<div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-bottom:14px;">${cards}</div>`);
        }

        let mapHtml = "";
        if (includeMap) {
          const cells = target.map((s, idx) => `
            <div style="border:1px solid #9aa6b5;border-radius:4px;padding:6px;text-align:center;font-size:9px;page-break-inside:avoid;">
              <strong style="color:#1B365D;">Bangku ${String(idx + 1).padStart(2, "0")}</strong><br>
              ${esc(s.name.slice(0, 18))}<br>
              <span style="color:#5b6472;">${esc(s.classGroup)}</span>
            </div>`).join("");
          mapHtml = `
            <div style="page-break-before:always;">
              <h4 style="text-align:center;color:#1B365D;margin:8px 0;">DENAH PENGAWAS — ${esc(room.toUpperCase())} (${esc(exam)})</h4>
              <div style="width:240px;margin:0 auto 12px;border:1.5px solid #1B365D;background:#ebf1fa;text-align:center;padding:5px;font-size:9px;font-weight:700;color:#1B365D;">MEJA PENGAWAS / PAPAN TULIS</div>
              <div style="display:grid;grid-template-columns:repeat(${cols},1fr);gap:8px;">${cells}</div>
            </div>`;
        }
        bridge.print(`LABEL NAMA MEJA & DENAH RUANG — ${room}`, labelPages.join(`<div style="page-break-before:always;"></div>`) + mapHtml);
      });
    });
  }

  /* ==================== 7. REKAP PRESTASI & KEJUARAAN BI (v2.22) ==================== */
  function openAchievementsModal() {
    const bridge = B();
    if (!Array.isArray(extra.achievements)) extra.achievements = [];
    const syncKeysToLjk = (pgList, paketLabel) => {
      try {
        const raw = localStorage.getItem("ljk1");
        const S = raw ? JSON.parse(raw) : { cfg: { sekolah: "SMPN 1 GONDANG", tp: "2026/2027", sem: "Ganjil", kelas: "", tgl: "", guru: "ILYAS, S.Pd.", nipG: "196908052007011026", kepsek: "SUBAI, S.Pd.", nipK: "196812071997031003", mapel: "Bahasa Indonesia", kkm: 75 }, keys: {}, hasil: [], thr: 0.3, tv: 140, fm: "all" };
        S.cfg = S.cfg || {};
        S.cfg.mapel = "Bahasa Indonesia";
        S.keys = S.keys || {};
        const letters = ["A", "B", "C", "D", "E"];
        const pgArr = Array(60).fill("");
        pgList.slice(0, 60).forEach((q, idx) => {
          const ansIdx = Number(q.ans || 0);
          pgArr[idx] = letters[Math.min(3, Math.max(0, ansIdx))] || "A";
        });
        const suffix = paketLabel === "B" ? "|B" : "";
        const ids = [`Bahasa Indonesia#${grade}${suffix}`, `Bahasa Indonesia${suffix}`];
        ids.forEach((kid) => {
          const existing = S.keys[kid] || { nIS: 5, isk: Array(20).fill(""), iss: Array(20).fill(2), bl: Array(5).fill("BS"), pg: Array(60).fill(""), kk: [[], [], [], [], []], bs: Array(5).fill().map(() => Array(5).fill("")), nPG: 30, nKK: 5, nBS: 5, mu: 20, w: { pg: 50, kk: 15, bs: 15, ur: 20 } };
          existing.pg = pgArr.slice();
          existing.nPG = Math.min(60, Math.max(1, pgList.length));
          existing.on = true;
          S.keys[kid] = existing;
        });
        localStorage.setItem("ljk1", JSON.stringify(S));
        const iframe = document.getElementById("ljk-iframe");
        if (iframe && iframe.contentWindow) iframe.contentWindow.location.reload();
        bridge.toast(`Kunci ${pgList.length} PG (${modCode} • Kelas ${grade} • Paket ${paketLabel}) dikirim ke Scan LJK!`);
      } catch (e) {
        bridge.toast("Gagal mengirim kunci ke Scan LJK.");
      }
    };

    const render = (m) => {
      const list = extra.achievements;
      m.innerHTML = `
        <h3>Rekap Prestasi &amp; Kejuaraan BI</h3>
        <p style="font-size:0.78rem;color:var(--text-muted);">Arsip juara FLS2N, puisi, cerpen, debat, pidato &amp; literasi lengkap cetak laporan PDF resmi Kepala Sekolah.</p>
        <form id="f-ach" class="form-grid">
          <div class="form-grid cols-2">
            <label class="field">Nama Siswa<input name="studentName" required placeholder="cth. Aulia Rahmawati" /></label>
            <label class="field">Kelas<input name="classGroup" value="VIII-A" required /></label>
          </div>
          <label class="field">Nama Lomba / Kejuaraan<input name="competitionName" required placeholder="cth. Baca Puisi FLS2N" /></label>
          <div class="form-grid cols-2">
            <label class="field">Kategori<select name="category"><option>FLS2N</option><option>Puisi</option><option>Cerpen</option><option>Debat</option><option>Pidato</option><option>Cipta Pantun</option><option>Jurnalistik</option><option>Literasi</option></select></label>
            <label class="field">Peringkat<select name="rank"><option>Juara 1</option><option>Juara 2</option><option>Juara 3</option><option>Juara Harapan</option><option>Finalis</option><option>Peserta Terbaik</option></select></label>
          </div>
          <div class="form-grid cols-2">
            <label class="field">Tingkat<select name="level"><option>Sekolah</option><option>Kecamatan</option><option selected>Kabupaten</option><option>Provinsi</option><option>Nasional</option></select></label>
            <label class="field">Tanggal<input type="date" name="dateIso" value="${new Date().toISOString().slice(0, 10)}" /></label>
          </div>
          <label class="field">Penyelenggara (Opsional)<input name="organizer" placeholder="cth. Dinas Pendidikan Kab. Mojokerto" /></label>
          <button type="submit" class="btn btn-primary">Simpan Prestasi</button>
        </form>
        <div class="item-list" style="margin-top:10px;max-height:36vh;overflow-y:auto;">
          ${list.map((a) => `
            <div class="item-card card-row">
              <div>
                <strong>${esc(a.studentName)} (${esc(a.classGroup)})</strong>
                <p style="font-size:0.78rem;color:var(--secondary);">${esc(a.rank)} — ${esc(a.competitionName)}</p>
                <p style="font-size:0.73rem;color:var(--text-muted);">${esc(a.category)} • Tingkat ${esc(a.level)} • ${esc(a.dateIso)}${a.organizer ? " • " + esc(a.organizer) : ""}</p>
              </div>
              <button type="button" class="btn btn-danger" style="min-height:36px;padding:6px 10px;" data-del-ach="${esc(a.id)}">Hapus</button>
            </div>`).join("") || `<p style="font-size:0.8rem;color:var(--text-muted);">Belum ada prestasi tercatat.</p>`}
        </div>
        <div class="card-row" style="margin-top:10px;">
          <button type="button" class="btn btn-outline" id="p-ach">Cetak PDF</button>
          <button type="button" class="btn btn-primary" id="p-ach-cert">Piagam Batch (${list.length})</button>
          <button type="button" class="btn btn-outline" id="c-ach">Tutup</button>
        </div>`;

      m.querySelector("#f-ach").addEventListener("submit", (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        extra.achievements.unshift({
          id: uid("ach"),
          studentName: String(fd.get("studentName") || "").trim(),
          classGroup: String(fd.get("classGroup") || "VIII-A").trim(),
          competitionName: String(fd.get("competitionName") || "").trim(),
          category: String(fd.get("category") || "FLS2N"),
          rank: String(fd.get("rank") || "Juara 1"),
          level: String(fd.get("level") || "Kabupaten"),
          dateIso: String(fd.get("dateIso") || new Date().toISOString().slice(0, 10)),
          organizer: String(fd.get("organizer") || "").trim()
        });
        saveExtra(extra);
        bridge.toast("Catatan prestasi tersimpan.");
        render(m);
      });
      m.querySelectorAll("[data-del-ach]").forEach((b) => b.addEventListener("click", () => {
        extra.achievements = extra.achievements.filter((a) => a.id !== b.dataset.delAch);
        saveExtra(extra);
        render(m);
      }));
      m.querySelector("#p-ach").addEventListener("click", () => {
        if (!extra.achievements.length) { bridge.toast("Belum ada prestasi untuk dicetak."); return; }
        const trs = extra.achievements.map((a, i) => `
          <tr><td>${i + 1}</td><td><strong>${esc(a.studentName)}</strong><br>${esc(a.classGroup)}</td><td><strong>${esc(a.competitionName)}</strong><br>${esc(a.category)}${a.organizer ? " • " + esc(a.organizer) : ""}</td><td>${esc(a.rank)}</td><td>${esc(a.level)}<br>${esc(a.dateIso)}</td></tr>`).join("");
        bridge.print("REKAP PRESTASI & KEJUARAAN BAHASA INDONESIA", `<table class="print-table"><thead><tr><th>No</th><th>Siswa / Kelas</th><th>Lomba / Kategori</th><th>Peringkat</th><th>Tingkat &amp; Tgl</th></tr></thead><tbody>${trs}</tbody></table>`);
      });
      m.querySelector("#p-ach-cert").addEventListener("click", () => {
        printCertificateBatchWeb(bridge, extra.achievements);
      });
      m.querySelector("#c-ach").addEventListener("click", bridge.closeModal);
    };
    bridge.openModal(`<div></div>`, render);
  }

  /* ==================== 7B. BATCH PIAGAM JUARA (v2.24) & BERITA ACARA UJIAN (v2.25) ==================== */
  function printCertificateBatchWeb(bridge, items) {
    if (!items || !items.length) { bridge.toast("Belum ada catatan prestasi untuk dibuat piagam."); return; }
    const p = bridge.getState().profile;
    const yr = new Date().getFullYear();
    const pages = items.map((a, idx) => `
      <div style="border:6px solid #1B365D;padding:8px;background:#fdfbf5;page-break-after:always;">
        <div style="border:2px solid #9C7A2C;padding:28px 36px;text-align:center;">
          <div style="font-size:11px;font-weight:700;color:#12243F;">${esc(p.governmentName)} • ${esc(p.departmentName)}</div>
          <div style="font-size:14px;font-weight:700;color:#1B365D;margin-bottom:14px;">${esc(p.schoolName)}</div>
          <div style="font-family:'Playfair Display',Georgia,serif;font-size:32px;font-weight:700;color:#1B365D;letter-spacing:1px;">PIAGAM PENGHARGAAN</div>
          <div style="display:inline-block;background:#F6EBD0;border:1px solid #9C7A2C;border-radius:14px;padding:4px 16px;font-size:11px;font-weight:700;margin:8px 0 18px;">Nomor: 421.3/${String(idx + 1).padStart(3, "0")}/PIAGAM-BI/${yr}</div>
          <div style="font-size:12px;color:#5B6472;">Diberikan dengan bangga kepada:</div>
          <div style="font-family:'Playfair Display',Georgia,serif;font-size:28px;font-weight:700;font-style:italic;color:#1B365D;border-bottom:2px solid #9C7A2C;display:inline-block;padding:0 24px 4px;margin:8px 0;">${esc(a.studentName)}</div>
          <div style="font-size:13px;font-weight:700;margin-bottom:12px;">Kelas ${esc(a.classGroup)}</div>
          <div style="font-size:12px;color:#5B6472;">Atas prestasi gemilang sebagai:</div>
          <div style="font-size:17px;font-weight:700;color:#9C7A2C;margin:6px 0;">${esc(String(a.rank || "").toUpperCase())} — ${esc(String(a.competitionName || "").toUpperCase())}</div>
          <div style="font-size:11px;color:#5B6472;margin-bottom:26px;">Kategori ${esc(a.category)} • Tingkat ${esc(a.level)} • ${esc(a.dateIso)}${a.organizer ? " • " + esc(a.organizer) : ""}</div>
          <div style="display:flex;justify-content:space-between;text-align:left;font-size:11px;margin-top:18px;">
            <div>Mengetahui,<br>Kepala ${esc(p.schoolName)}<br><br><br><strong>${esc(p.principalName)}</strong><br>NIP. ${esc(p.principalNip)}</div>
            <div>Gondang, ${new Date().toLocaleDateString("id-ID", { day: "numeric", month: "long", year: "numeric" })}<br>Guru Pembina Bahasa Indonesia<br><br><br><strong>${esc(p.teacherName)}</strong><br>NIP. ${esc(p.teacherNip)}</div>
          </div>
        </div>
      </div>`).join("");
    bridge.print("PIAGAM PENGHARGAAN BATCH (LANDSCAPE A4)", pages, true);
  }

  function openLiteracyCertBatchModal() {
    const bridge = B();
    const glsItems = (extra.gls || []).map((g) => ({
      studentName: g.studentName || "Siswa Literasi",
      classGroup: g.classGroup || "VII-A",
      rank: "PEMBACA TELADAN BULAN INI",
      competitionName: `Gerakan Literasi Sekolah — Buku "${g.bookTitle || "Literasi"}"`,
      category: "GLS",
      level: "Sekolah",
      dateIso: g.date || new Date().toISOString().slice(0, 10),
      organizer: g.pages || "Perpustakaan SMPN 1 Gondang"
    }));
    const madItems = (extra.mading || []).map((m) => ({
      studentName: String(m.author || "Penulis").split(/[•(]/)[0].trim(),
      classGroup: "Tim Literasi",
      rank: "KARYA MADING TERBAIK",
      competitionName: `[${m.category || "Sastra"}] ${m.title || "Karya Literasi"}`,
      category: "Mading Literasi",
      level: "Sekolah",
      dateIso: m.date || new Date().toISOString().slice(0, 10),
      organizer: "Tim Redaksi Mading Sekolah"
    }));
    const combined = [...glsItems, ...madItems];
    if (!combined.length) {
      const st = bridge.getState();
      const topStu = (st.students || []).slice(0, 3).map((s, idx) => ({
        studentName: s.name,
        classGroup: s.classGroup,
        rank: idx === 0 ? "PEMBACA TELADAN LITERASI" : "PENULIS KARYA MADING TERBAIK",
        competitionName: "Apresiasi Gerakan Literasi Sekolah & Mading Bahasa Indonesia",
        category: "GLS & Mading",
        level: "Sekolah",
        dateIso: new Date().toISOString().slice(0, 10),
        organizer: st.profile.schoolName
      }));
      bridge.openModal(`
        <h3>Piagam Literasi GLS &amp; Mading Terbaik (A4 Landscape)</h3>
        <p style="font-size:0.78rem;color:var(--text-muted);">Belum ada entri manual di Jurnal GLS/Mading. Gunakan 3 kandidat contoh dari daftar siswa atau isi dulu di menu <strong>Jurnal GLS / Mading</strong>.</p>
        <div class="card-row">
          <button type="button" class="btn btn-outline btn-sm" id="lc-gls">Isi Jurnal GLS</button>
          <button type="button" class="btn btn-outline btn-sm" id="lc-mad">Isi Mading</button>
          <button type="button" class="btn btn-primary btn-sm" id="lc-print-demo">Cetak 3 Piagam Kandidat PDF</button>
        </div>
        <button type="button" class="btn btn-outline btn-sm" id="lc-close">Tutup</button>`, (m) => {
        m.querySelector("#lc-gls").addEventListener("click", openGlsModal);
        m.querySelector("#lc-mad").addEventListener("click", openMadingModal);
        m.querySelector("#lc-print-demo").addEventListener("click", () => printCertificateBatchWeb(bridge, topStu));
        m.querySelector("#lc-close").addEventListener("click", bridge.closeModal);
      });
      return;
    }
    printCertificateBatchWeb(bridge, combined);
  }

  function printExamAttendanceAndMinutesWeb(bridge, target, exam, room) {
    const yr = new Date().getFullYear();
    const trs = target.map((s, idx) => {
      const no = idx + 1;
      const sigCell = no % 2 === 1 ? `${no}. ..........` : `&nbsp;&nbsp;&nbsp;&nbsp;${no}. ..........`;
      return `<tr><td style="text-align:center;"><strong>${String(no).padStart(2, "0")}</strong></td><td>${String(no).padStart(3, "0")}/BI/${yr}</td><td>${esc(s.name)}</td><td>${esc(s.classGroup)}</td><td>${sigCell}</td><td></td></tr>`;
    }).join("");
    const baHtml = `
      <div style="page-break-before:always;font-size:11.5px;line-height:1.75;">
        <h4 style="text-align:center;color:#1B365D;margin:10px 0 14px;">BERITA ACARA PELAKSANAAN ASESMEN — ${esc(room.toUpperCase())}</h4>
        <p>Pada hari ini, .........................., telah diselenggarakan:</p>
        <table class="print-table" style="margin:8px 0;">
          <tbody>
            <tr><td style="width:42%;">Nama Ujian / Asesmen</td><td><strong>${esc(exam)}</strong></td></tr>
            <tr><td>Mata Pelajaran</td><td>Bahasa Indonesia (Kurikulum Merdeka Fase D)</td></tr>
            <tr><td>Ruang Ujian</td><td>${esc(room)}</td></tr>
            <tr><td>Waktu Pelaksanaan</td><td>Pukul .......... WIB s.d. .......... WIB</td></tr>
            <tr><td>Jumlah Peserta Seharusnya</td><td>${target.length} orang</td></tr>
            <tr><td>Hadir / Tidak Hadir</td><td>.......... Hadir &nbsp;/&nbsp; .......... Tidak Hadir (No. Bangku: ................)</td></tr>
          </tbody>
        </table>
        <p><strong>Catatan kejadian khusus selama ujian:</strong></p>
        <div style="border:1px solid #999;border-radius:6px;height:110px;margin:6px 0 14px;padding:8px;"></div>
        <p>Demikian berita acara ini dibuat dengan sebenarnya untuk dipergunakan sebagaimana mestinya.</p>
      </div>`;
    bridge.print(
      `DAFTAR HADIR & BERITA ACARA — ${room}`,
      `<p style="text-align:center;font-size:11px;margin-bottom:8px;"><strong>${esc(exam)}</strong> • Ruang: ${esc(room)} • ${target.length} Peserta</p>
       <table class="print-table"><thead><tr><th>Bangku</th><th>No. Peserta</th><th>Nama Lengkap</th><th>Kelas</th><th>Tanda Tangan</th><th>Ket.</th></tr></thead><tbody>${trs}</tbody></table>` + baHtml
    );
  }

  /* ==================== 7C. ANALISIS KKTP & RTL (v2.26) ==================== */
  function openKktpRtlModal() {
    const bridge = B();
    const st = bridge.getState();
    const groups = [...new Set(st.assessments.map((a) => a.classGroup).filter(Boolean))].sort();
    let selGrp = "SEMUA";
    let kktp = 75;
    let draft = "";

    const render = (m) => {
      const filtered = selGrp === "SEMUA" ? st.assessments : st.assessments.filter((a) => a.classGroup === selGrp);
      const map = new Map();
      filtered.forEach((a) => {
        const key = a.title || a.type || "Asesmen";
        if (!map.has(key)) map.set(key, []);
        map.get(key).push(Number(a.score || 0));
      });
      const topics = [...map.entries()].map(([title, scores]) => {
        const avg = Math.round(scores.reduce((t, v) => t + v, 0) / scores.length);
        return {
          title,
          total: scores.length,
          passed: scores.filter((v) => v >= kktp).length,
          remedial: scores.filter((v) => v < kktp).length,
          enrichment: scores.filter((v) => v >= Math.min(95, kktp + 13)).length,
          avg
        };
      }).sort((a, b) => a.avg - b.avg);

      const stuMap = new Map();
      filtered.forEach((a) => {
        const n = a.studentName || "Siswa";
        if (!stuMap.has(n)) stuMap.set(n, []);
        stuMap.get(n).push(Number(a.score || 0));
      });
      const stuAvgs = [...stuMap.entries()].map(([n, sc]) => [n, sc.reduce((t, v) => t + v, 0) / sc.length]);
      const rem = stuAvgs.filter(([, v]) => v < kktp).map(([n]) => n);
      const enr = stuAvgs.filter(([, v]) => v >= Math.min(95, kktp + 13)).map(([n]) => n);
      const avgAll = filtered.length ? Math.round(filtered.reduce((t, a) => t + Number(a.score || 0), 0) / filtered.length) : 0;

      const buildDraft = () =>
        `1. Analisis Singkat Ketercapaian KKTP (${kktp}):\nRata-rata rombel ${selGrp === "SEMUA" ? "Semua Rombel" : selGrp} adalah ${avgAll}. Terdapat ${rem.length} siswa perlu remedial (${rem.join(", ") || "Nihil"}) dan ${enr.length} siswa siap pengayaan (${enr.join(", ") || "Nihil"}).\n\n2. Strategi Remedial Terarah:\nPendampingan kelompok kecil 1–2 JP fokus pada materi ber-rata2 terendah disertai tes perbaikan (nilai akhir sesuai ketuntasan/MAX).\n\n3. Strategi Pengayaan:\nTantangan literasi kritis, penulisan multigenre, atau tutor sebaya.\n\n4. Target Jadwal Evaluasi Ulang:\nDilaksanakan 1 pekan setelah pendampingan dan dilaporkan pada rekap bulanan Kepala Sekolah.`;

      m.innerHTML = `
        <h3>Analisis KKTP &amp; Rencana Tindak Lanjut (RTL)</h3>
        <p style="font-size:0.78rem;color:var(--text-muted);">Pemetaan ketuntasan materi &amp; penyusunan draf RTL otomatis di browser (offline siap pakai; versi Android juga terhubung ke Firebase AI Logic).</p>
        <div class="form-grid cols-2">
          <label class="field">Filter Rombel
            <select id="kktp-grp">
              <option value="SEMUA" ${selGrp === "SEMUA" ? "selected" : ""}>Semua Rombel</option>
              ${groups.map((g) => `<option value="${esc(g)}" ${selGrp === g ? "selected" : ""}>${esc(g)}</option>`).join("")}
            </select>
          </label>
          <label class="field">Batas KKTP
            <select id="kktp-val">
              ${[70, 75, 78, 80].map((v) => `<option value="${v}" ${kktp === v ? "selected" : ""}>${v}</option>`).join("")}
            </select>
          </label>
        </div>
        <div class="item-card" style="margin:8px 0;">
          <strong>${topics.length} Materi • ${rem.length} Remedial • ${enr.length} Pengayaan (Rata2: ${avgAll})</strong>
          <div style="margin-top:6px;display:grid;gap:4px;">
            ${topics.map((t) => `<div style="display:flex;justify-content:space-between;font-size:0.78rem;"><span>${esc(t.title)}</span><strong style="color:${t.avg >= kktp ? "var(--ready-fg)" : "var(--danger-fg)"};">${t.avg} (${t.passed}/${t.total} tuntas)</strong></div>`).join("") || `<p style="font-size:0.78rem;color:var(--text-muted);">Belum ada data nilai.</p>`}
          </div>
        </div>
        <button type="button" class="btn btn-outline" id="btn-kktp-draft">Buat Draf RTL Otomatis</button>
        <label class="field" style="margin-top:8px;">Isi Rencana Tindak Lanjut (Editabel)<textarea id="kktp-rtl" rows="6">${esc(draft || buildDraft())}</textarea></label>
        <div class="card-row" style="margin-top:8px;">
          <button type="button" class="btn btn-outline" id="c-kktp">Tutup</button>
          <button type="button" class="btn btn-primary" id="p-kktp">Cetak Laporan KKTP &amp; RTL PDF</button>
        </div>`;

      m.querySelector("#kktp-grp").addEventListener("change", (ev) => { selGrp = ev.target.value; draft = ""; render(m); });
      m.querySelector("#kktp-val").addEventListener("change", (ev) => { kktp = Number(ev.target.value); draft = ""; render(m); });
      m.querySelector("#btn-kktp-draft").addEventListener("click", () => { draft = buildDraft(); m.querySelector("#kktp-rtl").value = draft; bridge.toast("Draf RTL otomatis diperbarui."); });
      m.querySelector("#c-kktp").addEventListener("click", bridge.closeModal);
      m.querySelector("#p-kktp").addEventListener("click", () => {
        if (!topics.length) { bridge.toast("Belum ada data nilai untuk dicetak."); return; }
        const text = m.querySelector("#kktp-rtl").value;
        const trs = topics.map((t) => `<tr><td>${esc(t.title)}</td><td>${t.total}</td><td><strong>${t.avg}</strong></td><td>${t.passed}</td><td>${t.remedial}</td><td>${t.enrichment}</td></tr>`).join("");
        bridge.print(
          `ANALISIS KKTP (${kktp}) & RTL — ${selGrp === "SEMUA" ? "SEMUA ROMBEL" : selGrp}`,
          `<table class="print-table"><thead><tr><th>Materi</th><th>Siswa</th><th>Rata2</th><th>Tuntas</th><th>Remedial</th><th>Pengayaan</th></tr></thead><tbody>${trs}</tbody></table>
           <p style="margin-top:10px;"><strong>Remedial:</strong> ${esc(rem.join(", ") || "Nihil")}<br><strong>Pengayaan:</strong> ${esc(enr.join(", ") || "Nihil")}</p>
           <h4 style="margin-top:12px;color:#1B365D;">RENCANA TINDAK LANJUT (RTL)</h4>
           <div style="white-space:pre-line;font-size:10.5px;border:1px solid #bbb;padding:10px;border-radius:6px;">${esc(text)}</div>`
        );
      });
    };
    bridge.openModal(`<div></div>`, render);
  }

  /* ==================== 7D. PWA OFFLINE MULTI-DEVICE & PENGINGAT TENGGAT (v3.17) ==================== */
  window.addEventListener("beforeinstallprompt", (ev) => {
    ev.preventDefault();
    window.__deferredInstallPrompt = ev;
  });

  function detectDeviceInstallSteps() {
    const ua = String(navigator.userAgent || "").toLowerCase();
    const isIos = /iphone|ipad|ipod/.test(ua) || (navigator.platform === "MacIntel" && navigator.maxTouchPoints > 1);
    const isMac = /macintosh|mac os x/.test(ua) && !isIos;
    const isAndroid = /android/.test(ua);
    const isStandalone = (window.matchMedia && window.matchMedia("(display-mode: standalone)").matches) || window.navigator.standalone === true;
    return {
      isStandalone,
      osLabel: isIos ? "iPhone / iPad (iOS / iPadOS)" : (isMac ? "Mac (macOS)" : (isAndroid ? "HP / Tablet Android" : "PC / Laptop Windows & Linux")),
      steps: [
        "HP / Tablet Android (Chrome / Edge / Samsung Internet): Klik tombol 'Pasang Aplikasi Web' di atas atau menu (⋮) → Instal aplikasi.",
        "iPhone & iPad (Safari): Ketuk ikon Bagikan (Share / kotak panah atas) → gulir ke bawah → pilih 'Tambahkan ke Layar Utama (Add to Home Screen)'.",
        "Mac (Chrome / Edge / Safari macOS Sonoma+): Klik ikon Instal (+) di ujung kanan bilah alamat Chrome/Edge, atau menu File → Add to Dock di Safari.",
        "PC / Laptop Windows & Linux (Chrome / Edge): Klik ikon Instal App (monitor+panah) di kanan atas bilah alamat browser agar terbuka di jendela terpisah."
      ]
    };
  }

  function openPwaRemindersModal() {
    const bridge = B();
    const upcoming = (extra.agenda || []).filter((a) => a.status !== "Selesai" && daysLeft(a.dueDateIso) <= 7);
    const swReady = "serviceWorker" in navigator;
    const notifPerm = ("Notification" in window) ? Notification.permission : "unsupported";
    const devInfo = detectDeviceInstallSteps();
    const promptReady = !!window.__deferredInstallPrompt;
    bridge.openModal(`
      <h3>Instal Multi-Device (PWA) &amp; Pengingat</h3>
      <p style="font-size:0.78rem;color:var(--text-muted);">Perangkat terdeteksi: <strong>${esc(devInfo.osLabel)}</strong> ${devInfo.isStandalone ? `<span class="badge badge-ready">Sudah Terinstal</span>` : ""} — mendukung penuh HP, Tablet, iOS, iPad, Mac &amp; PC/Laptop.</p>
      <div class="item-card" style="margin-bottom:8px;">
        <strong>Status Mode Offline &amp; Instalasi (${swReady ? "PWA Aktif" : "Terbatas"})</strong>
        <p style="font-size:0.75rem;color:var(--text-muted);margin:4px 0 6px;">${promptReady ? "Browser siap memasang aplikasi secara instan dengan 1 klik." : "Ikuti langkah singkat sesuai perangkat Anda di bawah ini bila tombol cepat belum muncul:"}</p>
        <ul style="font-size:0.74rem;padding-left:18px;margin:4px 0 8px;color:var(--text-muted);line-height:1.5;">
          ${devInfo.steps.map((s) => `<li>${esc(s)}</li>`).join("")}
        </ul>
        <div class="card-row" style="margin-top:6px;">
          <button type="button" class="btn btn-primary" id="btn-pwa-install">${promptReady ? "Pasang Aplikasi Sekarang (1-Klik)" : "Coba Trigger Instal / Panduan"}</button>
        </div>
      </div>
      <div class="item-card" style="margin-bottom:8px;">
        <strong>Pengingat Tenggat Proyek (${upcoming.length} Agenda H-7 s.d. Lewat)</strong>
        <div class="item-list" style="margin-top:6px;">
          ${upcoming.map((a) => `<div style="display:flex;justify-content:space-between;font-size:0.78rem;"><span>${esc(a.title)} (${esc(a.classGroup)})</span><span class="badge">${esc(badgeAgenda(a))}</span></div>`).join("") || `<p style="font-size:0.76rem;color:var(--text-muted);">Tidak ada tenggat mendesak dalam 7 hari ke depan.</p>`}
        </div>
        <button type="button" class="btn btn-outline" id="btn-notif-enable" style="margin-top:8px;">${notifPerm === "granted" ? "Kirim Notifikasi Tes Tenggat" : "Aktifkan Notifikasi Browser"}</button>
      </div>
      <button type="button" class="btn btn-outline" id="c-pwa">Tutup</button>`, (m) => {
      m.querySelector("#c-pwa").addEventListener("click", bridge.closeModal);
      m.querySelector("#btn-pwa-install").addEventListener("click", async () => {
        const dp = window.__deferredInstallPrompt;
        if (dp) {
          dp.prompt();
          try { await dp.userChoice; } catch (e) {}
          window.__deferredInstallPrompt = null;
          bridge.toast("Proses pemasangan aplikasi web dimulai.");
        } else {
          bridge.toast(`Untuk ${devInfo.osLabel}, ikuti langkah di atas (menu Share/Bagikan di iOS/iPad atau ikon + di Chrome/Edge).`);
        }
      });
      m.querySelector("#btn-notif-enable").addEventListener("click", async () => {
        if (!("Notification" in window)) { bridge.toast("Browser ini tidak mendukung notifikasi."); return; }
        let perm = Notification.permission;
        if (perm !== "granted") perm = await Notification.requestPermission();
        if (perm === "granted") {
          const msg = upcoming.length
            ? `${upcoming.length} agenda proyek mendekati tenggat: ${upcoming[0].title} (${badgeAgenda(upcoming[0])}).`
            : "Pengingat SiAdmin BI SMP aktif. Tidak ada tenggat mendesak hari ini.";
          try { new Notification("SiAdmin BI SMP — Pengingat", { body: msg, icon: "web-assets/ic_siadmin_mark.jpg" }); } catch (e) {}
          bridge.toast("Notifikasi pengingat aktif!");
        } else {
          bridge.toast("Izin notifikasi ditolak di browser.");
        }
      });
    });
  }

  /* ==================== 8. SINKRONISASI CLOUD FIREBASE / BRIDGE JSON (v2.20) ==================== */
  function loadFbCfg() {
    try { return JSON.parse(localStorage.getItem(FB_CFG_KEY) || "null"); } catch (e) { return null; }
  }
  function saveFbCfg(cfg) {
    try { localStorage.setItem(FB_CFG_KEY, JSON.stringify(cfg)); } catch (e) {}
  }

  /* ==================== BUILD 38: SIM SEKOLAH PRO 2-WAY GAS SYNC & KALDIK JATIM ==================== */
  const KALDIK_JATIM_2026_2027 = {
    source: "Kaldik Dinas Pendidikan Provinsi Jawa Timur TP 2026/2027 + SKB 3 Menteri",
    ganjilEffectiveWeeks: 23,
    genapEffectiveWeeks: 25,
    holidays: [
      { date: "2026-07-01", title: "Libur Kenaikan Kelas (1–12 Jul 2026)", category: "Libur Kaldik Jatim" },
      { date: "2026-07-13", title: "Hari Pertama Masuk Sekolah & MPLS TP 2026/2027", category: "Kaldik Jatim" },
      { date: "2026-08-17", title: "Libur Nasional HUT RI ke-81", category: "Libur Nasional" },
      { date: "2026-08-25", title: "Libur Maulid Nabi Muhammad SAW 1448 H", category: "Libur Nasional" },
      { date: "2026-10-01", title: "Kegiatan Tengah Semester (KTS) / STS Ganjil (1–3 Okt)", category: "Kaldik Jatim" },
      { date: "2026-12-21", title: "Libur Semester Ganjil (21–31 Des 2026)", category: "Libur Kaldik Jatim" },
      { date: "2026-12-25", title: "Libur Hari Raya Natal", category: "Libur Nasional" },
      { date: "2027-01-01", title: "Libur Tahun Baru 2027 Masehi", category: "Libur Nasional" },
      { date: "2027-01-04", title: "Hari Pertama Masuk Sekolah Semester Genap", category: "Kaldik Jatim" },
      { date: "2027-01-05", title: "Libur Isra Mikraj Nabi Muhammad SAW 1448 H", category: "Libur Nasional" },
      { date: "2027-02-05", title: "Cuti Bersama Tahun Baru Imlek 2578", category: "Cuti Bersama" },
      { date: "2027-02-06", title: "Libur Tahun Baru Imlek 2578 Kongzili", category: "Libur Nasional" },
      { date: "2027-03-08", title: "Libur Hari Suci Nyepi 1949", category: "Libur Nasional" },
      { date: "2027-03-09", title: "Cuti Bersama Idulfitri 1448 H", category: "Cuti Bersama" },
      { date: "2027-03-10", title: "Libur Hari Raya Idulfitri 1448 H (Hari 1)", category: "Libur Nasional" },
      { date: "2027-03-11", title: "Libur Hari Raya Idulfitri 1448 H (Hari 2)", category: "Libur Nasional" },
      { date: "2027-03-12", title: "Cuti Bersama Idulfitri 1448 H", category: "Cuti Bersama" },
      { date: "2027-03-15", title: "Cuti Bersama Idulfitri 1448 H", category: "Cuti Bersama" },
      { date: "2027-03-26", title: "Libur Wafat Yesus Kristus (Jumat Agung)", category: "Libur Nasional" },
      { date: "2027-05-01", title: "Libur Hari Buruh Internasional", category: "Libur Nasional" },
      { date: "2027-05-06", title: "Libur Kenaikan Yesus Kristus", category: "Libur Nasional" },
      { date: "2027-05-17", title: "Libur Hari Raya Iduladha 1448 H", category: "Libur Nasional" },
      { date: "2027-05-20", title: "Libur Hari Raya Waisak 2571 BE", category: "Libur Nasional" },
      { date: "2027-06-01", title: "Libur Hari Lahir Pancasila", category: "Libur Nasional" },
      { date: "2027-06-21", title: "Perkiraan Awal Libur Akhir Tahun Ajaran 2026/2027", category: "Libur Kaldik Jatim" }
    ]
  };

  async function importKaldikJatimPreset(opts) {
    const bridge = B();
    const st = bridge.getState();
    let list = KALDIK_JATIM_2026_2027.holidays;
    let sourceLabel = KALDIK_JATIM_2026_2027.source;
    try {
      const r = await fetch("https://sim-sekolah-pro.vercel.app/kaldik-jatim.json?t=" + Date.now(), { cache: "no-store" });
      if (r.ok) {
        const remote = await r.json();
        const yr = remote && remote.years && (remote.years[st.profile.academicYear] || remote.years["2026/2027"]);
        if (yr && Array.isArray(yr.holidays) && yr.holidays.length) {
          list = yr.holidays;
          sourceLabel = (yr.source || sourceLabel) + " (Live SIM Sekolah Pro)";
        }
      }
    } catch (e) {}

    st.calendarEvents = st.calendarEvents || [];
    const existKey = new Set(st.calendarEvents.map((e) => `${e.dateIso}::${String(e.title || "").trim().toLowerCase()}`));
    let added = 0;
    list.forEach((h, idx) => {
      const dateIso = String(h.date || "").slice(0, 10);
      const title = String(h.title || "").trim();
      const key = `${dateIso}::${title.toLowerCase()}`;
      if (!dateIso || !title || existKey.has(key)) return;
      existKey.add(key);
      st.calendarEvents.push({
        id: `kaldik_${dateIso}_${idx}`,
        dateIso,
        title,
        category: h.category || "Kaldik Jatim",
        notes: `Impor Kaldik Jawa Timur 2026/2027 (${h.type || "Kaldik"}) — sinkron SIM Sekolah Pro.`
      });
      added++;
    });
    if (!opts || !opts.quiet) {
      bridge.saveAndRefresh();
      bridge.toast(added ? `${added} tanggal Kaldik Jatim 2026/2027 ditambahkan ke Kalender!` : `Seluruh ${list.length} tanggal Kaldik Jatim sudah ada di Kalender.`);
    } else {
      bridge.saveAndRefresh();
    }
    return { total: list.length, added, sourceLabel };
  }

  async function callSimProGas(gasUrl, action, payload, token) {
    const r = await fetch(gasUrl, {
      method: "POST",
      headers: { "Content-Type": "text/plain" },
      body: JSON.stringify({ action, token: token || "", payload: payload || {} })
    });
    const txt = await r.text();
    let parsed = null;
    try { parsed = JSON.parse(txt); } catch (e) {}
    if (!r.ok || !parsed || parsed.ok === false) {
      throw new Error((parsed && (parsed.error || parsed.message)) || `HTTP ${r.status}: ${txt.slice(0, 100)}`);
    }
    return parsed.data !== undefined ? parsed.data : parsed;
  }

  function buildSiAdminToSimProUrl() {
    const b = B();
    if (b && typeof b.getSimProUrl === "function") return b.getSimProUrl();
    let base = "https://sim-sekolah-pro.vercel.app/";
    try {
      const gas = (localStorage.getItem("se26_gas_url") || "").trim();
      const syncKey = (localStorage.getItem("se26_sync_key") || "").trim();
      const qs = new URLSearchParams();
      if (gas) qs.set("gas", gas);
      if (syncKey) qs.set("sync", syncKey);
      const s = qs.toString();
      if (s) base += "?" + s;
    } catch (e) {}
    return base;
  }

  async function pullScheduleFromSimProGas(gasUrl, syncKey, token) {
    const bridge = B();
    const st = bridge.getState();
    let entries = [];
    if (token) {
      const sch = await callSimProGas(gasUrl, "scheduleGet", { mode: "teacher", academic_year: st.profile.academicYear, semester: st.profile.semester }, token);
      entries = (sch && Array.isArray(sch.entries)) ? sch.entries : [];
    } else if (syncKey) {
      const snap = await callSimProGas(gasUrl, "simSnapshotGet", { scope: "simpro_default", syncKey });
      const parsed = snap && snap.snapshotJson ? JSON.parse(snap.snapshotJson) : null;
      const d = (parsed && parsed.data) || {};
      const clsMap = {};
      const subMap = {};
      (d.classes || []).forEach((c) => { clsMap[c.id] = c.name || c.className || c.id; });
      (d.subjects || []).forEach((s) => { subMap[s.id] = s.name || s.subjectName || s.id; });
      entries = (d.scheduleEntries || d.schedules || []).map((e) => ({
        day_of_week: e.day_of_week || e.dayIdx || e.day || 1,
        jp_no: e.jp_no || e.slot_no || e.jam || 1,
        class_name: e.class_name || clsMap[e.class_id] || e.classGroup || "VII-A",
        subject_name: e.subject_name || subMap[e.subject_id] || e.subject || "Bahasa Indonesia",
        note: e.note || ""
      }));
    } else {
      throw new Error("Login PIN/Akun GAS atau isi Kunci Sinkron untuk menarik jadwal.");
    }

    const dayToIdx = (v) => {
      if (typeof v === "number" && v >= 1 && v <= 6) return v;
      const s = String(v || "").toLowerCase();
      if (s.includes("sen")) return 1;
      if (s.includes("sel")) return 2;
      if (s.includes("rab")) return 3;
      if (s.includes("kam")) return 4;
      if (s.includes("jum")) return 5;
      if (s.includes("sab")) return 6;
      const n = Number(v);
      return (!isNaN(n) && n >= 1 && n <= 6) ? n : 1;
    };

    extra.teachingSchedule = Array.isArray(extra.teachingSchedule) ? extra.teachingSchedule : [];
    const seen = new Set(extra.teachingSchedule.map((x) => `${x.dayIdx}::${x.classGroup}::${x.period}`));
    let added = 0;
    entries.forEach((e) => {
      const sub = String(e.subject_name || "Bahasa Indonesia").trim();
      if (entries.length > 8 && !/indonesia/i.test(sub)) return;
      const dayIdx = dayToIdx(e.day_of_week || e.day);
      const classGroup = String(e.class_name || "VII-A").trim();
      const jpNo = Number(e.jp_no || 1);
      const period = `Jam ${jpNo} (${e.jp_count || 1} JP)`;
      const key = `${dayIdx}::${classGroup}::${period}`;
      if (seen.has(key)) return;
      seen.add(key);
      extra.teachingSchedule.push({
        id: uid("js"),
        dayIdx,
        dayName: DAY_NAMES_ID[dayIdx] || "Senin",
        period,
        classGroup,
        jp: Number(e.jp_count || 1) || 1,
        babHint: e.note || sub || "Bahasa Indonesia"
      });
      added++;
    });
    saveExtra(extra);
    bridge.saveAndRefresh();
    return { total: entries.length, added };
  }

  function openSimProTwoWaySyncModal() {
    const bridge = B();
    const st = bridge.getState();
    let gasUrl = "";
    let syncKey = "";
    let token = "";
    let userLabel = "";
    try {
      gasUrl = localStorage.getItem("se26_gas_url") || "";
      syncKey = localStorage.getItem("se26_sync_key") || "";
      token = localStorage.getItem("se26_api_token") || "";
      userLabel = localStorage.getItem("se26_api_user_label") || "";
    } catch (e) {}

    let pinUsers = [];
    let gasClasses = [];
    let gasSubjects = [];
    let statusMsg = token ? `Sesi aktif: ${userLabel || "Guru GAS"} (siap tarik siswa & dorong jurnal/LJK).` : "Tempel URL Web App GAS SIM Sekolah Pro (/exec), lalu cek koneksi atau login PIN.";

    const render = (m) => {
      const targetClassOpts = gasClasses.map((c) => `<option value="${esc(c.id)}">${esc(c.name || c.class_name || c.id)}</option>`).join("");
      const targetSubjectOpts = gasSubjects.map((s) => `<option value="${esc(s.id)}">${esc(s.name || s.subject_name || s.id)}</option>`).join("");
      const latestJournal = st.journals[0] || { date: new Date().toISOString().slice(0, 10), topic: "Pembelajaran Bahasa Indonesia", jp: 2, reflection: "", notes: "" };

      m.innerHTML = `
        <div class="card-row">
          <div>
            <h3>Integrasi 2-Arah SIM Sekolah Pro</h3>
            <p style="font-size:0.78rem;color:var(--text-muted);">Akses bolak-balik, tarik daftar siswa resmi (<code>crudList</code> / <code>simSnapshotGet</code>), kirim Jurnal Mengajar &amp; Kunci LJK ke GAS, dan sinkron Kaldik Jatim.</p>
          </div>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-primary btn-sm" id="sp2-open-overlay">Buka Portal Di Sini</button>
            <button type="button" class="btn btn-outline btn-sm" id="sp2-copy-link">Salin Auto-Connect</button>
            <a href="${esc(buildSiAdminToSimProUrl())}" id="sp2-newtab" target="_blank" rel="noopener" class="btn btn-outline btn-sm" style="text-decoration:none;">Tab Baru ↗</a>
          </div>
        </div>

        <div class="item-card" style="margin:8px 0;">
          <strong>1. Endpoint Cloud GAS &amp; Otentikasi SIM Sekolah Pro</strong>
          <div class="form-grid cols-2" style="margin-top:6px;">
            <label class="field">URL Web App GAS (/exec)
              <input id="sp2-gas" value="${esc(gasUrl)}" placeholder="https://script.google.com/macros/s/.../exec" />
            </label>
            <label class="field">Kunci Sinkron (Opsional untuk simSnapshotGet)
              <input id="sp2-synckey" value="${esc(syncKey)}" placeholder="Kosongkan jika pakai Login PIN/Akun" />
            </label>
          </div>
          <div style="display:flex;gap:6px;flex-wrap:wrap;margin-top:6px;">
            <button type="button" class="btn btn-primary btn-sm" id="sp2-save-test">Simpan &amp; Muat Daftar PIN Guru</button>
            <button type="button" class="btn btn-outline btn-sm" id="sp2-logout">${token ? "Keluar Sesi Token" : "Belum Login Token"}</button>
          </div>
          ${pinUsers.length ? `
          <div class="form-grid cols-3" style="margin-top:8px;">
            <label class="field">Pilih Guru<select id="sp2-pin-uid">${pinUsers.map((u) => `<option value="${esc(u.id)}">${esc(u.name || u.username || u.id)}</option>`).join("")}</select></label>
            <label class="field">PIN Guru<input type="password" id="sp2-pin-val" placeholder="Masukkan PIN LJK/Guru" /></label>
            <div style="display:flex;align-items:flex-end;"><button type="button" class="btn btn-primary btn-sm" id="sp2-pin-login">Masuk dengan PIN</button></div>
          </div>` : `
          <div class="form-grid cols-3" style="margin-top:8px;">
            <label class="field">Username GAS (Opsional)<input id="sp2-usr" placeholder="username SIM Sekolah Pro" /></label>
            <label class="field">Password<input type="password" id="sp2-pwd" placeholder="password" /></label>
            <div style="display:flex;align-items:flex-end;"><button type="button" class="btn btn-outline btn-sm" id="sp2-acc-login">Login Akun GAS</button></div>
          </div>`}
        </div>

        <div class="item-card" style="margin-bottom:8px;">
          <strong>2. Tarik Data Sekolah → SiAdmin BI SMP</strong>
          <p style="font-size:0.75rem;color:var(--text-muted);margin:4px 0 8px;">Tarik daftar siswa resmi, jadwal mengajar Bahasa Indonesia (<code>scheduleGet</code>), nilai kolektif LJK/SAS, rekap presensi bulanan, atau Kaldik Jatim 2026/2027.</p>
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            <button type="button" class="btn btn-primary btn-sm" id="sp2-pull-students">Tarik Daftar Siswa (${st.students.length})</button>
            <button type="button" class="btn btn-outline btn-sm" id="sp2-pull-schedule">Tarik Jadwal (${(extra.teachingSchedule || []).length})</button>
            <button type="button" class="btn btn-outline btn-sm" id="sp2-pull-grades">Tarik Nilai LJK/SAS (${st.assessments.length})</button>
            <button type="button" class="btn btn-outline btn-sm" id="sp2-pull-attendance">Tarik Presensi Bulanan</button>
            <button type="button" class="btn btn-outline btn-sm" id="sp2-import-kaldik">Impor Kaldik Jatim 2026/2027</button>
          </div>
        </div>

        <div class="item-card" style="margin-bottom:8px;">
          <strong>3. Dorong Jurnal, Presensi, Nilai, Soal CBT &amp; LJK → SIM Sekolah Pro</strong>
          <p style="font-size:0.75rem;color:var(--text-muted);margin:4px 0 8px;">Jurnal terbaru: <strong>${esc(latestJournal.date)}</strong> — ${esc(latestJournal.topic)} (${latestJournal.jp || 2} JP) + presensi hari terkait otomatis ikut terkirim.</p>
          ${gasClasses.length && gasSubjects.length ? `
          <div class="form-grid cols-2" style="margin-bottom:8px;">
            <label class="field">Kelas Tujuan di SIM Sekolah Pro<select id="sp2-cls">${targetClassOpts}</select></label>
            <label class="field">Mapel Tujuan (Bahasa Indonesia)<select id="sp2-subj">${targetSubjectOpts}</select></label>
          </div>` : `<p style="font-size:0.74rem;color:var(--secondary);margin-bottom:6px;">Klik "Tarik Daftar Siswa" atau "Muat Kelas &amp; Mapel" setelah login untuk memilih ID Kelas/Mapel GAS.</p>`}
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-outline btn-sm" id="sp2-load-meta">Muat Kelas &amp; Mapel GAS</button>
            <button type="button" class="btn btn-primary btn-sm" id="sp2-push-journal">Dorong Jurnal + Presensi</button>
            <button type="button" class="btn btn-primary btn-sm" id="sp2-push-grades">Dorong Nilai → gradeSave</button>
            <button type="button" class="btn btn-outline btn-sm" id="sp2-push-ljk">Sinkron Kunci &amp; LJK</button>
            <button type="button" class="btn btn-outline btn-sm" id="sp2-push-cbt">Ekspor Soal → .cbt.json</button>
          </div>
        </div>

        <div id="sp2-log" style="font-size:0.76rem;padding:8px 10px;border-radius:10px;background:var(--surface-variant);color:var(--secondary);margin-bottom:8px;">${esc(statusMsg)}</div>
        <button type="button" class="btn btn-outline" id="sp2-close">Tutup</button>
      `;

      const setLog = (msg) => {
        statusMsg = msg;
        const elLog = m.querySelector("#sp2-log");
        if (elLog) elLog.textContent = msg;
      };
      const saveCredInputs = () => {
        gasUrl = String(m.querySelector("#sp2-gas").value || "").trim();
        syncKey = String(m.querySelector("#sp2-synckey").value || "").trim();
        try {
          if (gasUrl) localStorage.setItem("se26_gas_url", gasUrl);
          else localStorage.removeItem("se26_gas_url");
          if (syncKey) localStorage.setItem("se26_sync_key", syncKey);
        } catch (e) {}
        if (bridge && typeof bridge.refreshConnPill === "function") bridge.refreshConnPill();
      };

      m.querySelector("#sp2-close").addEventListener("click", bridge.closeModal);
      m.querySelector("#sp2-copy-link").addEventListener("click", async () => {
        saveCredInputs();
        const url = buildSiAdminToSimProUrl();
        try {
          if (navigator.clipboard && navigator.clipboard.writeText) {
            await navigator.clipboard.writeText(url);
            bridge.toast("Link Auto-Connect SIM Sekolah Pro disalin!");
            setLog("Link Auto-Connect (?gas=&sync=) disalin: " + url);
          } else {
            setLog("Salin manual tautan Auto-Connect: " + url);
          }
        } catch (e) { setLog("Tautan Auto-Connect: " + url); }
      });
      m.querySelector("#sp2-open-overlay").addEventListener("click", () => {
        saveCredInputs();
        bridge.closeModal();
        bridge.openSimPro && bridge.openSimPro();
      });
      m.querySelector("#sp2-logout").addEventListener("click", () => {
        token = ""; userLabel = "";
        try { localStorage.removeItem("se26_api_token"); localStorage.removeItem("se26_api_user_label"); } catch (e) {}
        setLog("Token sesi dibersihkan."); render(m);
      });

      m.querySelector("#sp2-save-test").addEventListener("click", async () => {
        saveCredInputs();
        if (!gasUrl) return setLog("Masukkan URL Web App GAS (/exec) terlebih dahulu.");
        setLog("Menghubungi publicInfo & daftar PIN guru...");
        try {
          const info = await callSimProGas(gasUrl, "publicInfo", {});
          const pinRes = await callSimProGas(gasUrl, "ljkPinUsers", {});
          pinUsers = Array.isArray(pinRes) ? pinRes : (pinRes && Array.isArray(pinRes.users) ? pinRes.users : []);
          statusMsg = `Terhubung ke ${info.school_name || "SIM Sekolah Pro"}! Ditemukan ${pinUsers.length} akun PIN guru.`;
          render(m);
        } catch (err) {
          setLog("Gagal koneksi: " + err.message);
        }
      });

      const pinLoginBtn = m.querySelector("#sp2-pin-login");
      if (pinLoginBtn) pinLoginBtn.addEventListener("click", async () => {
        saveCredInputs();
        const userId = m.querySelector("#sp2-pin-uid").value;
        const pin = m.querySelector("#sp2-pin-val").value;
        if (!gasUrl || !pin) return setLog("Isi URL GAS dan PIN terlebih dahulu.");
        setLog("Memverifikasi PIN guru...");
        try {
          const res = await callSimProGas(gasUrl, "ljkPinLogin", { userId, pin });
          token = res.token || "";
          userLabel = (res.user && res.user.name) || "Guru SIM Pro";
          localStorage.setItem("se26_api_token", token);
          localStorage.setItem("se26_api_user_label", userLabel);
          statusMsg = `Login berhasil sebagai ${userLabel}!`;
          render(m);
        } catch (err) { setLog("Login PIN gagal: " + err.message); }
      });

      const accLoginBtn = m.querySelector("#sp2-acc-login");
      if (accLoginBtn) accLoginBtn.addEventListener("click", async () => {
        saveCredInputs();
        const username = m.querySelector("#sp2-usr").value.trim();
        const password = m.querySelector("#sp2-pwd").value;
        if (!gasUrl || !username || !password) return setLog("Isi URL GAS, username, dan password.");
        setLog("Login ke SIM Sekolah Pro...");
        try {
          const res = await callSimProGas(gasUrl, "login", { username, password });
          token = res.token || "";
          userLabel = (res.user && res.user.name) || username;
          localStorage.setItem("se26_api_token", token);
          localStorage.setItem("se26_api_user_label", userLabel);
          statusMsg = `Login akun berhasil: ${userLabel}!`;
          render(m);
        } catch (err) { setLog("Login gagal: " + err.message); }
      });

      m.querySelector("#sp2-import-kaldik").addEventListener("click", async () => {
        const res = await importKaldikJatimPreset();
        setLog(`Kaldik Jatim (${res.sourceLabel}): ${res.added} tanggal baru ditambahkan (${res.total} total preset).`);
      });

      m.querySelector("#sp2-pull-schedule").addEventListener("click", async () => {
        saveCredInputs();
        if (!gasUrl) return setLog("Masukkan URL GAS terlebih dahulu.");
        setLog("Menarik jadwal mengajar guru dari SIM Sekolah Pro...");
        try {
          const res = await pullScheduleFromSimProGas(gasUrl, syncKey, token);
          statusMsg = `Tarik Jadwal selesai: ${res.total} entri diperiksa, ${res.added} slot jadwal baru ditambahkan ke Beranda!`;
          bridge.toast(`${res.added} jadwal mengajar ditarik dari SIM Sekolah Pro!`);
          render(m);
        } catch (err) { setLog("Gagal tarik jadwal: " + err.message); }
      });

      m.querySelector("#sp2-pull-grades").addEventListener("click", async () => {
        saveCredInputs();
        if (!gasUrl) return setLog("Masukkan URL GAS terlebih dahulu.");
        setLog("Menarik nilai LJK / SAS dari SIM Sekolah Pro...");
        try {
          let pulledRows = [];
          let clsLabel = "VII-A";
          if (token) {
            if (!gasClasses.length || !gasSubjects.length) await loadClassesSubjects();
            const clsSel = m.querySelector("#sp2-cls");
            const subjSel = m.querySelector("#sp2-subj");
            const clsId = clsSel ? clsSel.value : (gasClasses[0] && gasClasses[0].id);
            const subId = subjSel ? subjSel.value : ((gasSubjects.find((x) => /indonesia/i.test(x.name || "")) || gasSubjects[0] || {}).id);
            if (!clsId || !subId) throw new Error("Kelas & Mapel GAS tidak ditemukan.");
            const foundCls = gasClasses.find((x) => x.id === clsId);
            clsLabel = (foundCls && (foundCls.name || foundCls.class_name)) || clsLabel;
            const sheetData = await callSimProGas(gasUrl, "gradeSheet", { class_id: clsId, subject_id: subId, academic_year: st.profile.academicYear, semester: st.profile.semester }, token);
            pulledRows = (sheetData && Array.isArray(sheetData.students)) ? sheetData.students : [];
          } else if (syncKey) {
            const snap = await callSimProGas(gasUrl, "simSnapshotGet", { scope: "simpro_default", syncKey });
            const parsed = snap && snap.snapshotJson ? JSON.parse(snap.snapshotJson) : null;
            const d = (parsed && parsed.data) || {};
            pulledRows = Array.isArray(d.grades) ? d.grades.map((g) => ({
              name: g.name,
              classGroup: g.className || g.class_name || "VII-A",
              scores: { SAS: g.curved != null ? g.curved : (g.sas != null ? g.sas : (g.s1 != null ? g.s1 : g.f1)) }
            })) : [];
          } else {
            return setLog("Login PIN/Akun GAS atau isi Kunci Sinkron untuk menarik nilai.");
          }

          let added = 0;
          let updated = 0;
          const today = new Date().toISOString().slice(0, 10);
          pulledRows.forEach((stu) => {
            const name = String(stu.name || "").trim();
            const scObj = stu.scores || {};
            const candidate = scObj.SAS != null ? scObj.SAS : (scObj.S1 != null ? scObj.S1 : scObj.F1);
            const vals = Object.values(scObj).map(Number).filter((n) => !isNaN(n) && n > 0);
            const score = (candidate !== undefined && candidate !== null && candidate !== "") ? Number(candidate) : (vals.length ? Math.round(vals.reduce((a, b) => a + b, 0) / vals.length) : null);
            if (!name || score === null || isNaN(score)) return;
            const classGroup = String(stu.classGroup || clsLabel).trim();
            const exist = st.assessments.find((a) => a.studentName.trim().toLowerCase() === name.toLowerCase() && a.classGroup === classGroup && a.title === "SAS / Sync SIM Pro");
            if (exist) {
              exist.score = Math.round(score);
              exist.date = today;
              updated++;
            } else {
              st.assessments.unshift({
                id: uid("sc"),
                studentName: name,
                classGroup,
                type: "SAS",
                title: "SAS / Sync SIM Pro",
                score: Math.round(score),
                date: today
              });
              added++;
            }
          });
          bridge.saveAndRefresh();
          statusMsg = `Tarik Nilai selesai: ${added} nilai baru ditambahkan, ${updated} diperbarui!`;
          bridge.toast(`Nilai SIM Sekolah Pro tersinkron (${added} baru, ${updated} diperbarui)!`);
          render(m);
        } catch (err) { setLog("Gagal tarik nilai: " + err.message); }
      });

      const loadClassesSubjects = async () => {
        saveCredInputs();
        if (!gasUrl || !token) throw new Error("Silakan login dengan PIN atau Akun GAS terlebih dahulu.");
        const per = { academic_year: st.profile.academicYear, semester: st.profile.semester };
        const [cRes, sRes] = await Promise.all([
          callSimProGas(gasUrl, "crudList", { table: "classes", ...per }, token),
          callSimProGas(gasUrl, "crudList", { table: "subjects", ...per }, token)
        ]);
        gasClasses = Array.isArray(cRes) ? cRes : (cRes && Array.isArray(cRes.rows) ? cRes.rows : []);
        gasSubjects = Array.isArray(sRes) ? sRes : (sRes && Array.isArray(sRes.rows) ? sRes.rows : []);
      };

      m.querySelector("#sp2-load-meta").addEventListener("click", async () => {
        try {
          setLog("Memuat daftar Kelas & Mapel dari GAS...");
          await loadClassesSubjects();
          statusMsg = `Termuat ${gasClasses.length} kelas dan ${gasSubjects.length} mapel dari SIM Sekolah Pro.`;
          render(m);
        } catch (err) { setLog("Gagal memuat kelas/mapel: " + err.message); }
      });

      m.querySelector("#sp2-pull-students").addEventListener("click", async () => {
        saveCredInputs();
        if (!gasUrl) return setLog("Masukkan URL GAS terlebih dahulu.");
        setLog("Menarik daftar siswa dari SIM Sekolah Pro...");
        try {
          let rows = [];
          let clsMap = {};
          if (token) {
            await loadClassesSubjects();
            gasClasses.forEach((c) => { clsMap[c.id] = c.name || c.class_name || c.id; });
            const sData = await callSimProGas(gasUrl, "crudList", { table: "students", academic_year: st.profile.academicYear, semester: st.profile.semester }, token);
            rows = Array.isArray(sData) ? sData : (sData && Array.isArray(sData.rows) ? sData.rows : []);
          } else if (syncKey) {
            const snap = await callSimProGas(gasUrl, "simSnapshotGet", { scope: "simpro_default", syncKey });
            const parsedSnap = snap && snap.snapshotJson ? JSON.parse(snap.snapshotJson) : null;
            const d = (parsedSnap && parsedSnap.data) || {};
            (d.classes || []).forEach((c) => { clsMap[c.id] = c.name || c.className || c.id; });
            rows = Array.isArray(d.students) ? d.students : [];
          } else {
            return setLog("Login PIN/Akun GAS atau isi Kunci Sinkron untuk menarik daftar siswa.");
          }

          const existKeys = new Set(st.students.map((s) => `${String(s.name || "").trim().toLowerCase()}::${String(s.classGroup || "").trim().toUpperCase()}`));
          let added = 0;
          rows.forEach((row, idx) => {
            const name = String(row.name || row.full_name || "").trim();
            const clsName = String(clsMap[row.class_id] || row.class_name || row.classGroup || "VII-A").trim();
            const k = `${name.toLowerCase()}::${clsName.toUpperCase()}`;
            if (!name || existKeys.has(k)) return;
            existKeys.add(k);
            st.students.push({
              id: row.id || `sp_stu_${idx}_${Date.now()}`,
              name,
              nisn: String(row.nisn || row.nis || "").trim(),
              classGroup: clsName,
              gender: String(row.gender || "L").toUpperCase().startsWith("P") ? "P" : "L"
            });
            added++;
          });
          bridge.saveAndRefresh();
          statusMsg = `Tarik Siswa selesai: ${rows.length} dibaca dari SIM Sekolah Pro, ${added} siswa baru ditambahkan!`;
          bridge.toast(`${added} siswa baru ditarik dari SIM Sekolah Pro!`);
          render(m);
        } catch (err) { setLog("Gagal tarik siswa: " + err.message); }
      });

      m.querySelector("#sp2-pull-attendance").addEventListener("click", async () => {
        saveCredInputs();
        if (!gasUrl) return setLog("Masukkan URL GAS terlebih dahulu.");
        setLog("Menarik rekap presensi bulanan dari SIM Sekolah Pro...");
        try {
          const curMonth = new Date().toISOString().slice(0, 7);
          let stuDays = [];
          if (token) {
            if (!gasClasses.length || !gasSubjects.length) await loadClassesSubjects();
            const clsSel = m.querySelector("#sp2-cls");
            const subjSel = m.querySelector("#sp2-subj");
            const clsId = clsSel ? clsSel.value : (gasClasses[0] && gasClasses[0].id);
            const subId = subjSel ? subjSel.value : ((gasSubjects.find((x) => /indonesia/i.test(x.name || "")) || gasSubjects[0] || {}).id);
            if (!clsId) throw new Error("Pilih/muat kelas terlebih dahulu.");
            const pm = await callSimProGas(gasUrl, "presenceMonthly", { month: curMonth, class_id: clsId, subject_id: subId || "", academic_year: st.profile.academicYear, semester: st.profile.semester }, token);
            stuDays = (pm && Array.isArray(pm.students)) ? pm.students : [];
          } else if (syncKey) {
            const snap = await callSimProGas(gasUrl, "simSnapshotGet", { scope: "simpro_default", syncKey });
            const parsed = snap && snap.snapshotJson ? JSON.parse(snap.snapshotJson) : null;
            const d = (parsed && parsed.data) || {};
            if (d.attendance && typeof d.attendance === "object") {
              st.attendance = st.attendance || {};
              let mergedDays = 0;
              Object.keys(d.attendance).forEach((dt) => {
                st.attendance[dt] = Object.assign({}, d.attendance[dt], st.attendance[dt] || {});
                mergedDays++;
              });
              bridge.saveAndRefresh();
              statusMsg = `Presensi snapshot disinkron (${mergedDays} tanggal).`;
              bridge.toast(`${mergedDays} tanggal presensi ditarik dari SIM Sekolah Pro!`);
              return render(m);
            }
          } else {
            return setLog("Login PIN/Akun GAS atau isi Kunci Sinkron untuk menarik presensi.");
          }

          st.attendance = st.attendance || {};
          const localByName = {};
          st.students.forEach((s) => { localByName[String(s.name || "").trim().toLowerCase()] = s.id; });
          let syncedMarks = 0;
          stuDays.forEach((s) => {
            const localId = localByName[String(s.name || "").trim().toLowerCase()];
            if (!localId || !s.days) return;
            Object.entries(s.days).forEach(([dd, code]) => {
              const iso = `${curMonth}-${String(dd).padStart(2, "0")}`;
              st.attendance[iso] = st.attendance[iso] || {};
              st.attendance[iso][localId] = code;
              syncedMarks++;
            });
          });
          bridge.saveAndRefresh();
          statusMsg = `Tarik Presensi (${curMonth}): ${syncedMarks} entri kehadiran siswa disinkronkan!`;
          bridge.toast(`${syncedMarks} status kehadiran ditarik ke Presensi!`);
          render(m);
        } catch (err) { setLog("Gagal tarik presensi: " + err.message); }
      });

      m.querySelector("#sp2-push-journal").addEventListener("click", async () => {
        saveCredInputs();
        const clsEl = m.querySelector("#sp2-cls");
        const subjEl = m.querySelector("#sp2-subj");
        if (!token || !clsEl || !subjEl) return setLog("Login & klik 'Muat Kelas & Mapel GAS' terlebih dahulu.");
        setLog("Mengirim jurnal + presensi tanggal terkait ke SIM Sekolah Pro...");
        try {
          const dayMap = (st.attendance && st.attendance[latestJournal.date]) || {};
          let attPayload = [];
          if (Object.keys(dayMap).length) {
            const sData = await callSimProGas(gasUrl, "crudList", { table: "students", academic_year: st.profile.academicYear, semester: st.profile.semester }, token);
            const remoteStudents = Array.isArray(sData) ? sData : (sData && Array.isArray(sData.rows) ? sData.rows : []);
            const remoteByName = {};
            remoteStudents.forEach((rs) => { remoteByName[String(rs.name || rs.full_name || "").trim().toLowerCase()] = rs.id; });
            st.students.forEach((ls) => {
              const rid = remoteByName[String(ls.name || "").trim().toLowerCase()];
              if (rid && dayMap[ls.id]) attPayload.push({ student_id: rid, status: dayMap[ls.id], note: "" });
            });
          }
          await callSimProGas(gasUrl, "journalSave", {
            academic_year: st.profile.academicYear,
            semester: st.profile.semester,
            journal: {
              date: latestJournal.date,
              class_id: clsEl.value,
              subject_id: subjEl.value,
              lesson_hour: String(latestJournal.jp || 2),
              topic: latestJournal.topic,
              reflection: latestJournal.reflection || "",
              incident_note: latestJournal.notes || ""
            },
            attendances: attPayload
          }, token);
          setLog(`Jurnal "${latestJournal.topic}" (+ ${attPayload.length} presensi siswa) berhasil didorong ke GAS!`);
          bridge.toast("Jurnal & Presensi tersinkron ke SIM Sekolah Pro!");
        } catch (err) { setLog("Gagal kirim jurnal: " + err.message); }
      });

      m.querySelector("#sp2-push-cbt").addEventListener("click", () => {
        bridge.closeModal();
        openModulQuestionBankModal(7, "SEMUA");
      });

      m.querySelector("#sp2-push-ljk").addEventListener("click", async () => {
        saveCredInputs();
        if (!token) return setLog("Silakan login PIN/Akun GAS terlebih dahulu.");
        try {
          const ljkRaw = localStorage.getItem("ljk1");
          const ljkObj = ljkRaw ? JSON.parse(ljkRaw) : null;
          if (!ljkObj) return setLog("Belum ada data Kunci / Hasil LJK lokal (ljk1).");
          setLog("Menyinkronkan data LJK (ljk1) ke SIM Sekolah Pro...");
          await callSimProGas(gasUrl, "ljkSync", {
            academic_year: st.profile.academicYear,
            semester: st.profile.semester,
            keys: ljkObj.keys || [],
            hasil: ljkObj.hasil || []
          }, token);
          setLog("Kunci & hasil koreksi LJK berhasil disinkronkan ke GAS SIM Sekolah Pro!");
          bridge.toast("Sync LJK → SIM Sekolah Pro berhasil!");
        } catch (err) { setLog("Gagal sync LJK: " + err.message); }
      });

      m.querySelector("#sp2-push-grades").addEventListener("click", async () => {
        saveCredInputs();
        const clsEl = m.querySelector("#sp2-cls");
        const subjEl = m.querySelector("#sp2-subj");
        if (!token || !clsEl || !subjEl) return setLog("Login & klik 'Muat Kelas & Mapel GAS' terlebih dahulu.");
        setLog("Mencocokkan siswa & mendorong Rekap Nilai ke gradeSave SIM Sekolah Pro...");
        try {
          const sheetData = await callSimProGas(gasUrl, "gradeSheet", { class_id: clsEl.value, subject_id: subjEl.value, academic_year: st.profile.academicYear, semester: st.profile.semester }, token);
          const sheetId = sheetData && sheetData.sheet && sheetData.sheet.id;
          if (!sheetId) throw new Error("Lembar nilai GAS belum tersedia atau periode terkunci.");
          const byStu = {};
          (st.assessments || []).forEach((a) => {
            const key = String(a.studentName || "").trim().toLowerCase();
            if (!key) return;
            byStu[key] = byStu[key] || [];
            byStu[key].push(Number(a.score || 0));
          });
          const payloadStudents = [];
          (sheetData.students || []).forEach((s) => {
            const scoresArr = byStu[String(s.name || "").trim().toLowerCase()];
            if (!scoresArr || !scoresArr.length) return;
            const avg = Math.round(scoresArr.reduce((acc, v) => acc + v, 0) / scoresArr.length);
            payloadStudents.push({ student_id: s.id, scores: Object.assign({}, s.scores || {}, { SAS: avg }) });
          });
          if (!payloadStudents.length) throw new Error("Tidak ada nama siswa Rekap Nilai yang cocok dengan kelas GAS tersebut.");
          await callSimProGas(gasUrl, "gradeSave", { sheet_id: sheetId, students: payloadStudents }, token);
          setLog(`${payloadStudents.length} nilai siswa berhasil didorong ke gradeSave SIM Sekolah Pro!`);
          bridge.toast(`${payloadStudents.length} nilai siswa tersimpan di SIM Sekolah Pro!`);
        } catch (err) { setLog("Gagal dorong nilai: " + err.message); }
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  function openCloudSyncModal() {
    const bridge = B();
    const cfg = loadFbCfg() || { apiKey: "", authDomain: "", projectId: "", appId: "" };
    const savedGasUrl = (function () { try { return localStorage.getItem("se26_gas_url") || ""; } catch (e) { return ""; } })();
    bridge.openModal(`
      <h3>Sinkronisasi Cloud, SIM Sekolah Pro &amp; Bridge JSON</h3>
      <p style="font-size:0.78rem;color:var(--text-muted);">Terhubung ke ekosistem <strong>SIM Sekolah Pro</strong> (<code>sim-sekolah-pro.vercel.app</code>), Firebase pribadi (tanpa kunci rahasia tertanam), maupun berkas JSON Android ↔ Web.</p>
      <div class="item-card" style="margin-bottom:8px;border-color:rgba(94,234,212,0.42);">
        <div class="card-row">
          <div>
            <strong>Jembatan Ekosistem SIM Sekolah Pro</strong>
            <p style="font-size:0.74rem;color:var(--text-muted);">Kompatibel 100% via URL Server GAS (<code>se26_gas_url</code>), <code>localStorage.ljk1</code> &amp; <code>MITRA_SHOWCASE_V1</code>.</p>
          </div>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-primary btn-sm" id="simpro-open-2way">Sync 2-Arah</button>
            <button type="button" class="btn btn-outline btn-sm" id="simpro-open-overlay">Buka Overlay</button>
            <a href="https://sim-sekolah-pro.vercel.app/" target="_blank" rel="noopener" class="btn btn-outline btn-sm" style="text-decoration:none;">Tab Baru ↗</a>
          </div>
        </div>
        <div class="form-grid cols-2" style="margin-top:6px;">
          <label class="field">URL Web App GAS SIM Sekolah Pro (/exec)
            <input id="simpro-gas-url" value="${esc(savedGasUrl)}" placeholder="https://script.google.com/macros/s/.../exec" />
          </label>
          <div style="display:flex;align-items:flex-end;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-primary btn-sm" id="simpro-save-ping">Simpan &amp; Uji Koneksi</button>
            <button type="button" class="btn btn-outline btn-sm" id="simpro-check-live">Cek Status Web SIM Pro</button>
          </div>
        </div>
        <div id="simpro-status" style="font-size:0.74rem;color:var(--secondary);margin-top:4px;"></div>
      </div>
      <div class="item-card" style="margin-bottom:8px;">
        <strong>Jembatan Cepat Android ↔ GitHub Pages (JSON)</strong>
        <p style="font-size:0.75rem;color:var(--text-muted);margin:4px 0 8px;">Ekspor cadangan JSON dari aplikasi Android (tab Lainnya → Cadangan JSON) lalu pulihkan di sini, atau sebaliknya.</p>
        <div class="form-grid cols-2">
          <button type="button" class="btn btn-primary" id="sync-exp-json">Ekspor JSON Web</button>
          <label class="btn btn-outline" style="cursor:pointer;text-align:center;">Pulihkan JSON<input type="file" accept=".json,application/json" id="sync-imp-json" class="hidden" /></label>
        </div>
      </div>
      <form id="f-fb-sync" class="form-grid">
        <strong style="font-size:0.82rem;">Opsional: Konfigurasi Firebase Web (Google Sign-In + Firestore)</strong>
        <label class="field">apiKey<input name="apiKey" value="${esc(cfg.apiKey)}" placeholder="AIza..." /></label>
        <label class="field">authDomain<input name="authDomain" value="${esc(cfg.authDomain)}" placeholder="nama-proyek.firebaseapp.com" /></label>
        <div class="form-grid cols-2">
          <label class="field">projectId<input name="projectId" value="${esc(cfg.projectId)}" placeholder="nama-proyek" /></label>
          <label class="field">appId<input name="appId" value="${esc(cfg.appId)}" placeholder="1:...:web:..." /></label>
        </div>
        <div id="fb-sync-status" style="font-size:0.76rem;color:var(--text-muted);"></div>
        <div class="card-row">
          <button type="submit" class="btn btn-outline btn-sm">Simpan Konfigurasi</button>
          <button type="button" class="btn btn-primary btn-sm" id="btn-fb-push">Unggah ke Cloud (Sync)</button>
          <button type="button" class="btn btn-outline btn-sm" id="btn-fb-pull">Tarik dari Cloud</button>
        </div>
      </form>
      <div class="card-row" style="margin-top:8px;">
        <button type="button" class="btn btn-outline" id="btn-fb-clear">Hapus Konfigurasi</button>
        <button type="button" class="btn btn-outline" id="c-sync">Tutup</button>
      </div>`, (m) => {
      const statusEl = m.querySelector("#fb-sync-status");
      const simStatus = m.querySelector("#simpro-status");
      const twoWayBtn = m.querySelector("#simpro-open-2way");
      if (twoWayBtn) twoWayBtn.addEventListener("click", () => { bridge.closeModal(); openSimProTwoWaySyncModal(); });
      const overlayBtn = m.querySelector("#simpro-open-overlay");
      if (overlayBtn) overlayBtn.addEventListener("click", () => { bridge.closeModal(); bridge.openSimPro && bridge.openSimPro(); });
      m.querySelector("#simpro-check-live").addEventListener("click", async () => {
        simStatus.textContent = "Memeriksa https://sim-sekolah-pro.vercel.app/version.json ...";
        try {
          const r = await fetch("https://sim-sekolah-pro.vercel.app/version.json?t=" + Date.now(), { cache: "no-store" });
          const d = r.ok ? await r.json() : null;
          simStatus.textContent = d
            ? `SIM Sekolah Pro ONLINE — v${d.version || "?"} (Build ${d.build || "?"}) • Siap sinkron LJK & GAS!`
            : "Server SIM Sekolah Pro merespons status " + r.status;
        } catch (err) {
          simStatus.textContent = "Portal SIM Sekolah Pro aktif di sim-sekolah-pro.vercel.app (CORS version.json dibatasi browser; gunakan link Buka SIM Pro atau URL GAS /exec).";
        }
      });
      m.querySelector("#simpro-save-ping").addEventListener("click", async () => {
        const u = String(m.querySelector("#simpro-gas-url").value || "").trim();
        if (!u) { localStorage.removeItem("se26_gas_url"); simStatus.textContent = "URL GAS lokal dibersihkan."; return; }
        localStorage.setItem("se26_gas_url", u);
        simStatus.textContent = "Menghubungi endpoint GAS SIM Sekolah Pro (publicInfo)...";
        try {
          const r = await fetch(u, { method: "POST", headers: { "Content-Type": "text/plain" }, body: JSON.stringify({ action: "publicInfo", payload: {} }) });
          const txt = await r.text();
          const obj = JSON.parse(txt);
          simStatus.textContent = obj && obj.ok
            ? `Terhubung ke GAS ${obj.school_name || "SIM Sekolah Pro"}! Kunci LJK & identitas siap disinkronkan.`
            : "Respons diterima: " + txt.slice(0, 90);
          bridge.toast("Bridge GAS SIM Sekolah Pro tersimpan & aktif!");
        } catch (err) {
          simStatus.textContent = "URL GAS tersimpan (se26_gas_url). Pastikan deploy Web App GAS diatur 'Anyone'.";
        }
      });
      m.querySelector("#c-sync").addEventListener("click", bridge.closeModal);
      m.querySelector("#sync-exp-json").addEventListener("click", () => {
        const mitraData = window.MitraShowcase && window.MitraShowcase.exportData ? window.MitraShowcase.exportData() : null;
        const payload = { ...bridge.getState(), webExtra: extra, mitraShowcase: mitraData };
        const blob = new Blob([JSON.stringify(payload, null, 2)], { type: "application/json" });
        const a = document.createElement("a");
        a.href = URL.createObjectURL(blob);
        a.download = `SiAdmin_Sync_${new Date().toISOString().slice(0, 10)}.json`;
        a.click();
        setTimeout(() => URL.revokeObjectURL(a.href), 2000);
        bridge.toast("Berkas sinkronisasi JSON (termasuk Foto Mitra) diunduh.");
      });
      m.querySelector("#sync-imp-json").addEventListener("change", (ev) => {
        const f = ev.target.files[0]; if (!f) return;
        const r = new FileReader();
        r.onload = () => {
          try {
            const parsed = JSON.parse(String(r.result || "{}"));
            if (parsed.webExtra) { extra = { ...DEFAULT_EXTRA, ...parsed.webExtra }; saveExtra(extra); }
            if (parsed.mitraShowcase && window.MitraShowcase && window.MitraShowcase.importData) {
              window.MitraShowcase.importData(parsed.mitraShowcase);
            }
            if (parsed.profile) {
              const st = bridge.getState();
              Object.assign(st, parsed);
              bridge.saveAndRefresh();
              bridge.toast("Data sinkronisasi JSON & Foto Mitra berhasil dipulihkan.");
              bridge.closeModal();
            } else {
              bridge.toast("Format JSON tidak dikenali.");
            }
          } catch (e) { bridge.toast("Gagal membaca berkas JSON."); }
        };
        r.readAsText(f);
      });
      m.querySelector("#f-fb-sync").addEventListener("submit", (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        const nextCfg = {
          apiKey: String(fd.get("apiKey") || "").trim(),
          authDomain: String(fd.get("authDomain") || "").trim(),
          projectId: String(fd.get("projectId") || "").trim(),
          appId: String(fd.get("appId") || "").trim()
        };
        saveFbCfg(nextCfg);
        statusEl.textContent = "Konfigurasi Firebase Web tersimpan di browser lokal.";
      });
      m.querySelector("#btn-fb-clear").addEventListener("click", () => {
        localStorage.removeItem(FB_CFG_KEY);
        statusEl.textContent = "Konfigurasi lokal dihapus.";
        bridge.toast("Konfigurasi Firebase lokal dibersihkan.");
      });
      const initFb = async () => {
        const cur = loadFbCfg();
        if (!cur || !cur.apiKey || !cur.projectId || !cur.authDomain) {
          statusEl.textContent = "Isi dan simpan apiKey, authDomain, dan projectId terlebih dahulu.";
          return null;
        }
        const { initializeApp, getApps } = await import("https://www.gstatic.com/firebasejs/10.12.2/firebase-app.js");
        const { getAuth, GoogleAuthProvider, signInWithPopup } = await import("https://www.gstatic.com/firebasejs/10.12.2/firebase-auth.js");
        const { getFirestore, doc, setDoc, getDoc } = await import("https://www.gstatic.com/firebasejs/10.12.2/firebase-firestore.js");
        const app = getApps().length ? getApps()[0] : initializeApp(cur);
        const auth = getAuth(app);
        const cred = await signInWithPopup(auth, new GoogleAuthProvider());
        const db = getFirestore(app);
        return { cred, db, doc, setDoc, getDoc };
      };
      m.querySelector("#btn-fb-push").addEventListener("click", async () => {
        statusEl.textContent = "Memuat Firebase SDK & membuka Google Sign-In...";
        try {
          const fb = await initFb();
          if (!fb) return;
          const mitraData = window.MitraShowcase && window.MitraShowcase.exportData ? window.MitraShowcase.exportData() : null;
          const galCount = mitraData && Array.isArray(mitraData.gallery) ? mitraData.gallery.length : 0;
          await fb.setDoc(fb.doc(fb.db, "siadmin_web_sync", fb.cred.user.uid), {
            updatedAt: new Date().toISOString(),
            profile: bridge.getState().profile,
            mitraShowcase: mitraData,
            counts: {
              devices: bridge.getState().devices.length,
              journals: bridge.getState().journals.length,
              students: bridge.getState().students.length,
              assessments: bridge.getState().assessments.length,
              achievements: (extra.achievements || []).length,
              mitraGallery: galCount
            },
            snapshotJson: JSON.stringify({ ...bridge.getState(), webExtra: extra, mitraShowcase: mitraData })
          });
          statusEl.textContent = `Tersinkron ke Firestore (${fb.cred.user.email}) — termasuk ${galCount} foto galeri Mitra!`;
          bridge.toast("Berhasil sinkronisasi ke Firebase Cloud (termasuk Foto Sinar Mitra)!");
        } catch (err) {
          statusEl.textContent = "Gagal sinkronisasi: " + (err && err.message ? err.message : "Periksa domain resmi di Firebase Auth.");
        }
      });
      m.querySelector("#btn-fb-pull").addEventListener("click", async () => {
        statusEl.textContent = "Mengautentikasi Google & menarik data dari Firestore...";
        try {
          const fb = await initFb();
          if (!fb) return;
          const snap = await fb.getDoc(fb.doc(fb.db, "siadmin_web_sync", fb.cred.user.uid));
          if (!snap.exists()) {
            statusEl.textContent = "Belum ada cadangan Cloud untuk akun " + fb.cred.user.email;
            return;
          }
          const data = snap.data() || {};
          const parsed = data.snapshotJson ? JSON.parse(data.snapshotJson) : {};
          if (parsed.webExtra) { extra = { ...DEFAULT_EXTRA, ...parsed.webExtra }; saveExtra(extra); }
          const mitraObj = data.mitraShowcase || parsed.mitraShowcase;
          if (mitraObj && window.MitraShowcase && window.MitraShowcase.importData) {
            window.MitraShowcase.importData(mitraObj);
          }
          if (parsed.profile) {
            const st = bridge.getState();
            Object.assign(st, parsed);
            bridge.saveAndRefresh();
          }
          statusEl.textContent = `Data & Foto Sinar Mitra dipulihkan dari Cloud (${fb.cred.user.email})!`;
          bridge.toast("Sinkronisasi tarik dari Firebase berhasil!");
        } catch (err) {
          statusEl.textContent = "Gagal menarik data Cloud: " + (err && err.message ? err.message : "Error");
        }
      });
    });
  }

  function openHeatmapModal() {
    const bridge = B();
    const st = bridge.getState();
    const rows = st.students.map((s) => {
      const list = st.assessments.filter((a) => a.studentName.toLowerCase() === s.name.toLowerCase());
      const avg = list.length ? Math.round(list.reduce((t, a) => t + Number(a.score || 0), 0) / list.length) : null;
      const cls = avg === null ? "" : avg >= 88 ? "badge-ready" : avg >= 75 ? "" : "badge-danger";
      const lbl = avg === null ? "Belum" : avg >= 88 ? `${avg} (Pengayaan)` : avg >= 75 ? `${avg} (Tuntas)` : `${avg} (Remedial)`;
      return `<div class="item-card card-row"><strong>${esc(s.name)} (${esc(s.classGroup)})</strong><span class="badge ${cls}">${lbl}</span></div>`;
    }).join("");
    bridge.openModal(`
      <h3>Heatmap Ketuntasan TP / Rombel</h3>
      <div class="item-list">${rows || "<p>Belum ada data siswa.</p>"}</div>
      <div class="card-row"><button type="button" class="btn btn-outline" id="hm-p">Cetak PDF</button><button type="button" class="btn btn-primary" id="c-hm">Tutup</button></div>`, (m) => {
      m.querySelector("#c-hm").addEventListener("click", bridge.closeModal);
      m.querySelector("#hm-p").addEventListener("click", () => {
        const trs = st.students.map((s, i) => {
          const list = st.assessments.filter((a) => a.studentName.toLowerCase() === s.name.toLowerCase());
          const avg = list.length ? Math.round(list.reduce((t, a) => t + Number(a.score || 0), 0) / list.length) : "-";
          return `<tr><td>${i + 1}</td><td>${esc(s.name)}</td><td>${esc(s.classGroup)}</td><td>${avg}</td><td>${avg === "-" ? "Belum" : avg >= 88 ? "Pengayaan" : avg >= 75 ? "Tuntas" : "Remedial"}</td></tr>`;
        }).join("");
        bridge.print("HEATMAP KETUNTASAN ROMBEL & TP", `<table class="print-table"><thead><tr><th>No</th><th>Siswa</th><th>Kelas</th><th>Rata-rata</th><th>Status</th></tr></thead><tbody>${trs}</tbody></table>`);
      });
    });
  }

  function printMonthlyReport() {
    const bridge = B();
    const st = bridge.getState();
    const jp = st.journals.reduce((t, j) => t + Number(j.jp || 0), 0);
    const avg = st.assessments.length ? (st.assessments.reduce((t, a) => t + Number(a.score || 0), 0) / st.assessments.length).toFixed(1) : "-";
    bridge.print("LAPORAN BULANAN KEPALA SEKOLAH (1-KLIK PDF)", `
      <table class="print-table">
        <thead><tr><th>Indikator Administrasi</th><th>Capaian</th></tr></thead>
        <tbody>
          <tr><td>Total Perangkat Ajar (Kelas 7–9)</td><td>${st.devices.length} dokumen (${st.devices.filter((d) => d.status === "Siap").length} Siap)</td></tr>
          <tr><td>Total Jurnal Mengajar &amp; Realisasi JP</td><td>${st.journals.length} entri • ${jp} JP</td></tr>
          <tr><td>Siswa Terdaftar &amp; Rata-rata Nilai</td><td>${st.students.length} siswa • Rata-rata ${avg}</td></tr>
          <tr><td>Agenda Proyek Aktif</td><td>${extra.agenda.filter((a) => a.status !== "Selesai").length} proyek berjalan</td></tr>
          <tr><td>Prestasi &amp; Kejuaraan BI</td><td>${(extra.achievements || []).length} prestasi tercatat</td></tr>
          <tr><td>Literasi (GLS) &amp; Karya Mading</td><td>${extra.gls.length} buku • ${extra.mading.length} karya</td></tr>
          <tr><td>8 Dimensi Lulusan &amp; Pertemuan Wali</td><td>${extra.graduate.length} observasi • ${extra.meetings.length} pertemuan</td></tr>
        </tbody>
      </table>`);
  }

  /* ==================== 9. EKSPOR EXCEL (.XLSX), CONFETTI, KARTU PNG, SEMUA ALAT & COMMAND PALETTE ==================== */
  async function exportAllExcelXlsx() {
    const bridge = B();
    if (!bridge) return;
    bridge.toast("Menyiapkan Ekspor Excel (.xlsx)...");
    try {
      await bridge.loadScriptOnce("lib/xlsx.full.min.js");
      const XLSX = window.XLSX;
      if (!XLSX) { bridge.toast("Pustaka Excel gagal dimuat."); return; }
      const st = bridge.getState();
      const p = st.profile;
      const yr = new Date().getFullYear();
      const footerLeft = `${bridge.appName || "SiAdmin BI SMP"} by ${bridge.developer || "Ilyas Auliya Alqarany"} @${yr} • Seri Versi v${bridge.version || "3.0.0"} (Build ${bridge.buildNumber || "23"})`;
      const footerRight = `Waktu Unduh / Cetak: ${bridge.nowStampId ? bridge.nowStampId() : new Date().toLocaleString("id-ID")}`;

      const withHeaderFooter = (headers, rows, title) => [
        [p.governmentName + " — " + p.departmentName],
        [p.schoolName + " • NPSN: " + p.schoolNpsn],
        [title + ` — TP ${p.academicYear} (Semester ${p.semester})`],
        [],
        headers,
        ...rows,
        [],
        [footerLeft, "", "", footerRight]
      ];

      const wb = XLSX.utils.book_new();
      const devRows = st.devices.map((d, i) => [i + 1, `Kelas ${d.grade}`, d.category, d.code, d.title, Number(d.jp || 0), d.semester || "-", d.status]);
      XLSX.utils.book_append_sheet(wb, XLSX.utils.aoa_to_sheet(withHeaderFooter(["No", "Kelas", "Jenis", "Kode", "Judul Perangkat", "JP", "Semester", "Status"], devRows, "PERANGKAT AJAR DEEP LEARNING")), "Perangkat Deep Learning");

      const jrRows = st.journals.map((j, i) => [i + 1, j.date, j.classGroup, j.period, Number(j.jp || 0), j.topic, j.activity, j.absent || "Nihil", j.reflection || "-"]);
      XLSX.utils.book_append_sheet(wb, XLSX.utils.aoa_to_sheet(withHeaderFooter(["No", "Tanggal", "Rombel", "Jam", "JP", "Materi", "Kegiatan", "Absen", "Refleksi"], jrRows, "JURNAL MENGAJAR HARIAN")), "Jurnal Mengajar");

      const stRows = st.students.map((s, i) => [i + 1, s.name, s.nisn || "-", s.gender, s.classGroup]);
      XLSX.utils.book_append_sheet(wb, XLSX.utils.aoa_to_sheet(withHeaderFooter(["No", "Nama Siswa", "NISN", "JK", "Rombel"], stRows, "DATA SISWA")), "Data Siswa");

      const scRows = st.assessments.map((a, i) => [i + 1, a.date, a.studentName, a.classGroup, a.type, a.title, Number(a.score || 0), Number(a.score || 0) >= 75 ? "Tuntas" : "Remedial"]);
      XLSX.utils.book_append_sheet(wb, XLSX.utils.aoa_to_sheet(withHeaderFooter(["No", "Tanggal", "Nama Siswa", "Rombel", "Jenis", "Materi", "Nilai", "Status"], scRows, "REKAP NILAI SISWA")), "Rekap Nilai");

      const calRows = (st.calendarEvents || []).map((c, i) => [i + 1, c.dateIso, c.category, c.title, c.notes || "-"]);
      XLSX.utils.book_append_sheet(wb, XLSX.utils.aoa_to_sheet(withHeaderFooter(["No", "Tanggal", "Kategori", "Agenda", "Catatan"], calRows, "AGENDA KALENDER")), "Agenda Kalender");

      const fname = `SiAdmin_BI_SMP_${p.academicYear.replace("/", "-")}_${p.semester}.xlsx`;
      XLSX.writeFile(wb, fname);
      launchConfetti();
      bridge.toast(`Berhasil mengekspor ${fname}!`);
    } catch (e) {
      bridge.toast("Gagal mengekspor Excel: " + (e && e.message ? e.message : "Error"));
    }
  }

  function launchConfetti() {
    if (window.matchMedia("(prefers-reduced-motion: reduce)").matches) return;
    const c = document.createElement("canvas");
    c.style.cssText = "position:fixed;inset:0;width:100vw;height:100vh;pointer-events:none;z-index:20000;";
    c.width = window.innerWidth;
    c.height = window.innerHeight;
    document.body.appendChild(c);
    const ctx = c.getContext("2d");
    const colors = ["#2DD4BF", "#E0C06E", "#60A5FA", "#F472B6", "#34D399"];
    const parts = Array.from({ length: 65 }, () => ({
      x: Math.random() * c.width,
      y: -20 - Math.random() * 140,
      vx: (Math.random() - 0.5) * 4,
      vy: 3 + Math.random() * 4.5,
      r: 4 + Math.random() * 5,
      color: colors[Math.floor(Math.random() * colors.length)],
      rot: Math.random() * Math.PI
    }));
    let frames = 0;
    const tick = () => {
      ctx.clearRect(0, 0, c.width, c.height);
      parts.forEach((p) => {
        p.x += p.vx; p.y += p.vy; p.rot += 0.08;
        ctx.save();
        ctx.translate(p.x, p.y);
        ctx.rotate(p.rot);
        ctx.fillStyle = p.color;
        ctx.fillRect(-p.r / 2, -p.r / 2, p.r, p.r * 0.65);
        ctx.restore();
      });
      if (++frames < 110) requestAnimationFrame(tick);
      else c.remove();
    };
    requestAnimationFrame(tick);
  }

  function openSummaryCardModal() {
    const bridge = B();
    const st = bridge.getState();
    const p = st.profile;
    const readyCount = st.devices.filter((d) => d.status === "Siap").length;
    const totalJp = st.journals.reduce((s, j) => s + Number(j.jp || 0), 0);
    const avg = st.assessments.length ? (st.assessments.reduce((s, a) => s + Number(a.score || 0), 0) / st.assessments.length).toFixed(1) : "-";

    bridge.openModal(`
      <h3>Kartu Ringkasan Visual (PNG Share)</h3>
      <p style="font-size:0.78rem;color:var(--text-muted);">Unduh kartu ringkasan modern atau bagikan langsung ke WhatsApp Kepala Sekolah / MGMP.</p>
      <canvas id="summary-png-canvas" width="960" height="540" style="width:100%;height:auto;border-radius:14px;border:1px solid var(--border);"></canvas>
      <div class="card-row">
        <button type="button" class="btn btn-outline btn-sm" id="c-sum-png">Tutup</button>
        <div style="display:flex;gap:8px;">
          <button type="button" class="btn btn-outline btn-sm" id="btn-share-png">Bagikan</button>
          <button type="button" class="btn btn-primary btn-sm" id="btn-dl-png">Unduh PNG</button>
        </div>
      </div>`, (m) => {
      const cvs = m.querySelector("#summary-png-canvas");
      const ctx = cvs.getContext("2d");
      const grad = ctx.createLinearGradient(0, 0, 960, 540);
      grad.addColorStop(0, "#071019");
      grad.addColorStop(0.55, "#12243F");
      grad.addColorStop(1, "#0F766E");
      ctx.fillStyle = grad;
      ctx.fillRect(0, 0, 960, 540);

      ctx.strokeStyle = "rgba(224,192,110,0.45)";
      ctx.lineWidth = 3;
      ctx.strokeRect(24, 24, 912, 492);

      ctx.fillStyle = "#2DD4BF";
      ctx.font = "bold 20px sans-serif";
      ctx.fillText("SIADMIN BI SMP • KURIKULUM MERDEKA DEEP LEARNING FASE D", 54, 78);

      ctx.fillStyle = "#FAF6EE";
      ctx.font = "bold 42px Georgia, serif";
      ctx.fillText(p.schoolName, 54, 134);

      ctx.fillStyle = "#E0C06E";
      ctx.font = "22px sans-serif";
      ctx.fillText(`Guru: ${p.teacherName} • TP ${p.academicYear} (Semester ${p.semester})`, 54, 174);

      const cards = [
        ["PERANGKAT DL", `${readyCount}/${st.devices.length}`, "Dokumen Siap"],
        ["JURNAL & JP", `${totalJp} JP`, `${st.journals.length} Pertemuan`],
        ["SISWA AKTIF", `${st.students.length}`, "Kelas VII–IX"],
        ["RATA-RATA", `${avg}`, `${st.assessments.length} Asesmen`]
      ];
      cards.forEach(([lbl, val, sub], idx) => {
        const x = 54 + idx * 218;
        ctx.fillStyle = "rgba(14,27,46,0.85)";
        ctx.fillRect(x, 224, 200, 175);
        ctx.strokeStyle = "rgba(45,212,191,0.35)";
        ctx.lineWidth = 1.5;
        ctx.strokeRect(x, 224, 200, 175);
        ctx.fillStyle = "#BAC6D6";
        ctx.font = "bold 15px sans-serif";
        ctx.fillText(lbl, x + 18, 260);
        ctx.fillStyle = "#E0C06E";
        ctx.font = "bold 40px monospace";
        ctx.fillText(val, x + 18, 324);
        ctx.fillStyle = "#7FD1AE";
        ctx.font = "15px sans-serif";
        ctx.fillText(sub, x + 18, 366);
      });

      ctx.fillStyle = "#BAC6D6";
      ctx.font = "16px sans-serif";
      ctx.fillText(`${bridge.appName || "SiAdmin BI SMP"} by ${bridge.developer || "Ilyas Auliya Alqarany"} @${new Date().getFullYear()} • v${bridge.version || "3.0.0"}`, 54, 480);

      m.querySelector("#c-sum-png").addEventListener("click", bridge.closeModal);
      m.querySelector("#btn-dl-png").addEventListener("click", () => {
        const a = document.createElement("a");
        a.href = cvs.toDataURL("image/png");
        a.download = `Ringkasan_SiAdmin_BI_${new Date().toISOString().slice(0, 10)}.png`;
        a.click();
        launchConfetti();
        bridge.toast("Kartu Ringkasan PNG berhasil diunduh.");
      });
      m.querySelector("#btn-share-png").addEventListener("click", () => {
        cvs.toBlob(async (blob) => {
          if (blob && navigator.share && navigator.canShare) {
            const file = new File([blob], "Ringkasan_SiAdmin_BI.png", { type: "image/png" });
            if (navigator.canShare({ files: [file] })) {
              try {
                await navigator.share({ title: "Ringkasan SiAdmin BI SMP", text: `Laporan ${p.schoolName}`, files: [file] });
                return;
              } catch (e) {}
            }
          }
          const a = document.createElement("a");
          a.href = cvs.toDataURL("image/png");
          a.download = `Ringkasan_SiAdmin_BI_${new Date().toISOString().slice(0, 10)}.png`;
          a.click();
          bridge.toast("Perangkat tidak mendukung Share langsung; PNG diunduh.");
        });
      });
    });
  }

  /* ==================== 8B. EKSTRAKTOR BANK SOAL 18 MODUL AJAR & PAKET A/B ==================== */
  function openModulQuestionBankModal(defaultGrade, defaultCode) {
    const bridge = B();
    const qb = (window.SIADMIN_DEEP_LEARNING && window.SIADMIN_DEEP_LEARNING.questionBank) || { pg: [], esai: [] };
    let grade = Number(defaultGrade || bridge.getState().selectedGrade || 7);
    let modCode = defaultCode || "SEMUA";
    let mode = "list"; // "list" | "quiz"
    let quizAnswers = {};
    let quizSubmitted = false;
    let quizLimitMin = 15;
    let quizSecLeft = 0;
    let quizTimerId = null;

    const fmtQuizTimer = (s) => `${String(Math.floor(s / 60)).padStart(2, "0")}:${String(s % 60).padStart(2, "0")}`;
    const stopQuizTimer = () => { if (quizTimerId) { clearInterval(quizTimerId); quizTimerId = null; } };

    const shuffle = (arr) => [...arr].sort(() => Math.random() - 0.5);

    const buildPacketHtml = (label, pgList, esList) => {
      const letters = ["A", "B", "C", "D", "E"];
      const pgItems = pgList.map((item, idx) => {
        const paired = item.opts.map((txt, oi) => ({ txt, ok: oi === item.ans }));
        const mixed = label === "B" ? shuffle(paired) : paired;
        const ansIdx = mixed.findIndex((p) => p.ok);
        return {
          idx: idx + 1,
          ansLetter: letters[ansIdx >= 0 ? ansIdx : 0],
          html: `<div style="margin-bottom:8px;page-break-inside:avoid;"><strong>${idx + 1}. ${esc(item.q)}</strong><br>${mixed.map((p, j) => `${letters[j]}. ${esc(p.txt)}`).join("<br>")}</div>`
        };
      });
      const esHtml = esList.length
        ? `<h4 style="margin-top:12px;">II. SOAL URAIAN / ESAI</h4>${esList.map((e, i) => `<div style="margin-bottom:6px;"><strong>${i + 1}.</strong> ${esc(e.q)}</div>`).join("")}`
        : "";
      const keyLine = pgItems.map((x) => `${x.idx}.${x.ansLetter}`).join("  ");
      return {
        body: `<h4>PAKET ${label} — PILIHAN GANDA</h4>${pgItems.map((x) => x.html).join("")}${esHtml}`,
        keyLine
      };
    };

    const syncKeysToLjk = (pgList, paketLabel) => {
      try {
        const raw = localStorage.getItem("ljk1");
        const S = raw ? JSON.parse(raw) : { cfg: { sekolah: "SMPN 1 GONDANG", tp: "2026/2027", sem: "Ganjil", kelas: "", tgl: "", guru: "ILYAS, S.Pd.", nipG: "196908052007011026", kepsek: "SUBAI, S.Pd.", nipK: "196812071997031003", mapel: "Bahasa Indonesia", kkm: 75 }, keys: {}, hasil: [], thr: 0.3, tv: 140, fm: "all" };
        S.cfg = S.cfg || {};
        S.cfg.mapel = "Bahasa Indonesia";
        S.keys = S.keys || {};
        const letters = ["A", "B", "C", "D", "E"];
        const pgArr = Array(60).fill("");
        pgList.slice(0, 60).forEach((q, idx) => {
          const ansIdx = Number(q.ans || 0);
          pgArr[idx] = letters[Math.min(3, Math.max(0, ansIdx))] || "A";
        });
        const suffix = paketLabel === "B" ? "|B" : "";
        const ids = [`Bahasa Indonesia#${grade}${suffix}`, `Bahasa Indonesia${suffix}`];
        ids.forEach((kid) => {
          const existing = S.keys[kid] || { nIS: 5, isk: Array(20).fill(""), iss: Array(20).fill(2), bl: Array(5).fill("BS"), pg: Array(60).fill(""), kk: [[], [], [], [], []], bs: Array(5).fill().map(() => Array(5).fill("")), nPG: 30, nKK: 5, nBS: 5, mu: 20, w: { pg: 50, kk: 15, bs: 15, ur: 20 } };
          existing.pg = pgArr.slice();
          existing.nPG = Math.min(60, Math.max(1, pgList.length));
          existing.on = true;
          S.keys[kid] = existing;
        });
        localStorage.setItem("ljk1", JSON.stringify(S));
        const iframe = document.getElementById("ljk-iframe");
        if (iframe && iframe.contentWindow) iframe.contentWindow.location.reload();
        bridge.toast(`Kunci ${pgList.length} PG (${modCode} • Kelas ${grade} • Paket ${paketLabel}) dikirim ke Scan LJK!`);
      } catch (e) {
        bridge.toast("Gagal mengirim kunci ke Scan LJK.");
      }
    };

    const render = (m) => {
      const modCodes = ["SEMUA", ...new Set(qb.pg.filter((q) => q.grade === grade).map((q) => q.code))];
      if (!modCodes.includes(modCode)) modCode = "SEMUA";
      const pgList = qb.pg.filter((q) => q.grade === grade && (modCode === "SEMUA" || q.code === modCode));
      const esList = qb.esai.filter((q) => q.grade === grade && (modCode === "SEMUA" || q.code === modCode));

      let contentHtml = "";
      if (mode === "quiz") {
        const total = pgList.length;
        const correct = pgList.filter((q) => Number(quizAnswers[q.id]) === Number(q.ans)).length;
        const score = total ? Math.round((correct / total) * 100) : 0;
        contentHtml = `
          <div class="card-row" style="margin-bottom:6px;flex-wrap:wrap;">
            <label style="font-size:0.76rem;display:flex;align-items:center;gap:6px;">
              <span>Durasi Proktor:</span>
              <select id="qb-timer-sel" ${quizSubmitted ? "disabled" : ""} style="width:auto;padding:4px 8px;">
                <option value="0" ${quizLimitMin === 0 ? "selected" : ""}>Tanpa Timer</option>
                <option value="10" ${quizLimitMin === 10 ? "selected" : ""}>10 Menit</option>
                <option value="15" ${quizLimitMin === 15 ? "selected" : ""}>15 Menit</option>
                <option value="30" ${quizLimitMin === 30 ? "selected" : ""}>30 Menit</option>
              </select>
            </label>
            <span class="badge ${quizSecLeft > 0 && quizSecLeft <= 60 ? "badge-danger" : "badge-ready"}" id="qb-timer-badge">${quizLimitMin > 0 ? "Sisa Waktu: " + fmtQuizTimer(quizSecLeft) : "Mode Bebas Waktu"}</span>
          </div>
          <div class="item-list" style="max-height:42vh;overflow-y:auto;">
            ${pgList.map((q, idx) => `
              <div class="item-card">
                <strong style="font-size:0.82rem;">${idx + 1}. [${esc(q.code)}] ${esc(q.q)}</strong>
                ${q.opts.map((opt, oi) => {
                  const chosen = quizAnswers[q.id] === oi;
                  let extraStyle = "";
                  if (quizSubmitted) {
                    if (oi === q.ans) extraStyle = "color:var(--ready-fg);font-weight:700;";
                    else if (chosen) extraStyle = "color:var(--danger-fg);text-decoration:line-through;";
                  }
                  return `<label style="display:flex;gap:6px;align-items:flex-start;font-size:0.78rem;margin-top:3px;${extraStyle}"><input type="radio" name="qb_${esc(q.id)}" value="${oi}" ${chosen ? "checked" : ""} ${quizSubmitted ? "disabled" : ""} style="width:auto;margin-top:3px;" /> <span>${String.fromCharCode(65 + oi)}. ${esc(opt)}</span></label>`;
                }).join("")}
              </div>`).join("") || `<p>Belum ada soal pada filter ini.</p>`}
          </div>
          ${quizSubmitted ? `<div class="badge badge-ready" style="font-size:0.88rem;padding:8px 12px;">Skor Akhir: ${score} (${correct}/${total} benar)</div>` : ""}
          <div class="card-row" style="flex-wrap:wrap;">
            <button type="button" class="btn btn-outline btn-sm" id="qb-mode-list">Kembali ke Daftar</button>
            <div style="display:flex;gap:6px;flex-wrap:wrap;">
              ${quizSubmitted
                ? `<button type="button" class="btn btn-outline btn-sm" id="qb-to-ia">Analisis Butir</button><button type="button" class="btn btn-primary btn-sm" id="qb-save-score">Simpan Nilai (${score}) ke Rekap</button>`
                : `<button type="button" class="btn btn-primary btn-sm" id="qb-submit-quiz">Periksa Jawaban</button>`}
            </div>
          </div>`;
      } else {
        contentHtml = `
          <div class="item-list" style="max-height:42vh;overflow-y:auto;">
            ${pgList.map((q, idx) => `
              <div class="item-card">
                <div class="card-row"><span class="badge">${esc(q.code)} • PG #${idx + 1}</span><span class="badge badge-ready">Kunci: ${String.fromCharCode(65 + (q.ans || 0))}</span></div>
                <strong style="font-size:0.82rem;">${esc(q.q)}</strong>
                <p style="font-size:0.76rem;">${q.opts.map((o, j) => `${String.fromCharCode(65 + j)}. ${esc(o)}`).join(" • ")}</p>
              </div>`).join("")}
            ${esList.map((e, idx) => `
              <div class="item-card">
                <span class="badge">${esc(e.code)} • Esai #${idx + 1}</span>
                <p style="font-size:0.8rem;color:var(--text);">${esc(e.q)}</p>
              </div>`).join("")}
          </div>
          <div class="card-row" style="flex-wrap:wrap;">
            <button type="button" class="btn btn-primary btn-sm" id="qb-mode-quiz">Mulai Kuis Interaktif (${pgList.length} PG)</button>
            <button type="button" class="btn btn-outline btn-sm" id="qb-print-ab">Cetak Paket A/B + Kunci PDF</button>
            <button type="button" class="btn btn-outline btn-sm" id="qb-word-ab" style="color:#93C5FD;border-color:#93C5FD;">Unduh Word (.doc) A/B + Kisi-Kisi</button>
            <button type="button" class="btn btn-outline btn-sm" id="qb-kisi">Buat Kisi-Kisi PDF/Excel</button>
            <button type="button" class="btn btn-outline btn-sm" id="qb-kartu" style="color:#FDE68A;border-color:#F59E0B;">Kartu Soal ANBK (PDF/Word)</button>
            <button type="button" class="btn btn-outline btn-sm" id="qb-hots" style="color:#F9A8D4;border-color:#EC4899;">Uraian HOTS + Rubrik</button>
            <button type="button" class="btn btn-outline btn-sm" id="qb-export-cbt" style="color:#67E8F9;border-color:#06B6D4;">Ekspor Paket CBT (.cbt.json)</button>
            <button type="button" class="btn btn-outline btn-sm" id="qb-send-ljk" style="color:#7FD1AE;border-color:#7FD1AE;">Kirim Kunci ke Scan LJK</button>
          </div>`;
      }

      m.innerHTML = `
        <h3>Bank Soal Ekstraktor Modul Ajar (${qb.pg.length} PG • ${qb.esai.length} Esai)</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Soal diekstrak langsung dari 18 Modul Ajar Deep Learning Kelas VII–IX untuk kuis interaktif atau cetak Paket A &amp; B acak.</p>
        <div class="form-grid cols-2">
          <label class="field">Kelas
            <select id="qb-grade">${[7, 8, 9].map((g) => `<option value="${g}" ${grade === g ? "selected" : ""}>Kelas ${g}</option>`).join("")}</select>
          </label>
          <label class="field">Filter Modul / Bab
            <select id="qb-mod">${modCodes.map((c) => `<option value="${esc(c)}" ${modCode === c ? "selected" : ""}>${c === "SEMUA" ? "Semua Bab (Kelas " + grade + ")" : c}</option>`).join("")}</select>
          </label>
        </div>
        ${contentHtml}
        <button type="button" class="btn btn-outline btn-sm" id="qb-close">Tutup</button>`;

      m.querySelector("#qb-close").addEventListener("click", () => { stopQuizTimer(); bridge.closeModal(); });
      m.querySelector("#qb-grade").addEventListener("change", (ev) => { stopQuizTimer(); grade = Number(ev.target.value); modCode = "SEMUA"; quizAnswers = {}; quizSubmitted = false; render(m); });
      m.querySelector("#qb-mod").addEventListener("change", (ev) => { stopQuizTimer(); modCode = ev.target.value; quizAnswers = {}; quizSubmitted = false; render(m); });

      if (mode === "quiz") {
        const startProctorCountdown = () => {
          stopQuizTimer();
          if (quizLimitMin <= 0 || quizSubmitted) return;
          if (quizSecLeft <= 0) quizSecLeft = quizLimitMin * 60;
          quizTimerId = setInterval(() => {
            const b = m.querySelector("#qb-timer-badge");
            if (!b || quizSubmitted) { stopQuizTimer(); return; }
            quizSecLeft--;
            if (quizSecLeft <= 0) {
              stopQuizTimer();
              quizSubmitted = true;
              bridge.toast("Waktu habis! Jawaban dikumpulkan otomatis.");
              render(m);
            } else {
              b.textContent = "Sisa Waktu: " + fmtQuizTimer(quizSecLeft);
            }
          }, 1000);
        };
        startProctorCountdown();
        const tSel = m.querySelector("#qb-timer-sel");
        if (tSel) tSel.addEventListener("change", (ev) => {
          quizLimitMin = Number(ev.target.value);
          quizSecLeft = quizLimitMin * 60;
          render(m);
        });
        m.querySelectorAll("input[type=radio]").forEach((rad) => rad.addEventListener("change", (ev) => {
          const qid = ev.target.name.replace(/^qb_/, "");
          quizAnswers[qid] = Number(ev.target.value);
        }));
        m.querySelector("#qb-mode-list").addEventListener("click", () => { stopQuizTimer(); mode = "list"; render(m); });
        const subBtn = m.querySelector("#qb-submit-quiz");
        if (subBtn) subBtn.addEventListener("click", () => {
          stopQuizTimer();
          quizSubmitted = true;
          const total = pgList.length;
          const correct = pgList.filter((q) => Number(quizAnswers[q.id]) === Number(q.ans)).length;
          const score = total ? Math.round((correct / total) * 100) : 0;
          if (score >= 80) launchConfetti();
          render(m);
        });
        const iaBtn = m.querySelector("#qb-to-ia");
        if (iaBtn) iaBtn.addEventListener("click", () => { stopQuizTimer(); openItemAnalysisModal(); });
        const saveBtn = m.querySelector("#qb-save-score");
        if (saveBtn) saveBtn.addEventListener("click", () => {
          const st = bridge.getState();
          const total = pgList.length;
          const correct = pgList.filter((q) => Number(quizAnswers[q.id]) === Number(q.ans)).length;
          const score = total ? Math.round((correct / total) * 100) : 0;
          const student = st.students.find((s) => Number(s.grade) === grade) || st.students[0] || { name: "Siswa Uji", classGroup: grade === 9 ? "IX-A" : grade === 8 ? "VIII-A" : "VII-A" };
          st.assessments.unshift({
            id: uid("qb"),
            date: new Date().toISOString().slice(0, 10),
            studentName: student.name,
            grade,
            classGroup: student.classGroup,
            type: "Sumatif LM",
            title: `Bank Soal Modul ${modCode === "SEMUA" ? "Kelas " + grade : modCode}`,
            score
          });
          bridge.saveAndRefresh();
          bridge.toast(`Nilai ${score} (${student.name}) disimpan ke Rekap Nilai!`);
        });
      } else {
        m.querySelector("#qb-mode-quiz").addEventListener("click", () => {
          mode = "quiz"; quizAnswers = {}; quizSubmitted = false; quizSecLeft = quizLimitMin * 60; render(m);
        });
        m.querySelector("#qb-print-ab").addEventListener("click", () => {
          if (!pgList.length) { bridge.toast("Tidak ada soal PG pada filter ini."); return; }
          const pA = buildPacketHtml("A", pgList, esList);
          const pB = buildPacketHtml("B", shuffle(pgList), shuffle(esList));
          bridge.print(
            `NASKAH SOAL PAKET A & B — BAHASA INDONESIA KELAS ${grade} (${modCode})`,
            `${pA.body}<div style="page-break-before:always;"></div>${pB.body}<div style="page-break-before:always;"></div><h4>KUNCI JAWABAN</h4><p><strong>Paket A:</strong> ${esc(pA.keyLine)}</p><p style="margin-top:6px;"><strong>Paket B:</strong> ${esc(pB.keyLine)}</p>`
          );
        });
        const kisiBtn = m.querySelector("#qb-kisi");
        if (kisiBtn) kisiBtn.addEventListener("click", () => openKisiKisiModal(grade, modCode));
        const kartuBtn = m.querySelector("#qb-kartu");
        if (kartuBtn) kartuBtn.addEventListener("click", () => openKartuSoalModal(grade, modCode));
        const hotsBtn = m.querySelector("#qb-hots");
        if (hotsBtn) hotsBtn.addEventListener("click", () => openHotsEssayModal(grade, modCode));
        const wordBtn = m.querySelector("#qb-word-ab");
        if (wordBtn) wordBtn.addEventListener("click", () => {
          if (!pgList.length && !esList.length) { bridge.toast("Tidak ada soal pada filter ini."); return; }
          const st = bridge.getState();
          const p = st.profile;
          const pA = buildPacketHtml("A", pgList, esList);
          const pB = buildPacketHtml("B", shuffle(pgList), shuffle(esList));
          const kisiRows = [...pgList.map((q, i) => ({ no: i + 1, code: q.code, bab: q.bab, bentuk: "PG", kunci: String.fromCharCode(65 + Number(q.ans || 0)), q: q.q })), ...esList.map((e, i) => ({ no: pgList.length + i + 1, code: e.code, bab: e.bab, bentuk: "Esai", kunci: "Rubrik TP", q: e.q }))]
            .map((r) => `<tr><td>${r.no}</td><td>${esc(r.code)}</td><td>${esc(r.bab)}</td><td>Disajikan stimulus ${esc(r.bab)}, siswa menjawab: ${esc(String(r.q || "").slice(0, 80))}...</td><td>${r.bentuk}</td><td><strong>${esc(r.kunci)}</strong></td></tr>`).join("");
          const yr = new Date().getFullYear();
          const docHtml = `<!DOCTYPE html><html><head><meta charset="utf-8"><style>body{font-family:'Times New Roman',serif;font-size:11.5pt;color:#0f172a;margin:1.2cm;}h2,h3,h4{margin:6px 0;}table{width:100%;border-collapse:collapse;margin:8px 0;}th,td{border:1px solid #334155;padding:5px 7px;font-size:10pt;vertical-align:top;text-align:left;}th{background:#f1f5f9;}.kop{text-align:center;border-bottom:3px double #0f172a;padding-bottom:8px;margin-bottom:12px;}.ftr{margin-top:18px;border-top:1px solid #64748b;padding-top:6px;font-size:9pt;color:#475569;}</style></head><body>` +
            `<div class="kop"><strong>${esc(p.governmentName)}<br>${esc(p.departmentName)}<br>${esc(p.schoolName)}</strong><br><small>${esc(p.schoolAddress)}</small></div>` +
            `<h3>KISI-KISI &amp; NASKAH SOAL MULTI-PAKET (A &amp; B) — KELAS ${grade} (${esc(modCode)})</h3>` +
            `<p>Tahun Pelajaran ${esc(p.academicYear)} • Semester ${esc(p.semester)} • Mapel: Bahasa Indonesia</p>` +
            `<h4>I. TABEL KISI-KISI KURIKULUM MERDEKA</h4>` +
            `<table><thead><tr><th>No</th><th>Modul</th><th>Materi/Bab</th><th>Indikator Soal</th><th>Bentuk</th><th>Kunci</th></tr></thead><tbody>${kisiRows}</tbody></table>` +
            `<br clear="all" style="page-break-before:always" />` +
            `${pA.body}<br clear="all" style="page-break-before:always" />${pB.body}` +
            `<br clear="all" style="page-break-before:always" /><h4>KUNCI JAWABAN PEGANGAN GURU</h4><p><strong>Paket A:</strong> ${esc(pA.keyLine)}</p><p><strong>Paket B:</strong> ${esc(pB.keyLine)}</p>` +
            `<p style="margin-top:18px;">Mengetahui Kepala ${esc(p.schoolName)}, <strong>${esc(p.principalName)}</strong> • Guru Mapel: <strong>${esc(p.teacherName)}</strong></p>` +
            `<div class="ftr">${bridge.appName} by ${bridge.developer} @${yr} • Seri Versi v${bridge.version} • Waktu Unduh: ${bridge.nowStampId()}</div></body></html>`;
          const blob = new Blob(["\ufeff" + docHtml], { type: "application/msword" });
          const url = URL.createObjectURL(blob);
          const a = document.createElement("a");
          a.href = url;
          a.download = `Paket_AB_KisiKisi_BI_Kls${grade}_${modCode}.doc`;
          a.click();
          setTimeout(() => URL.revokeObjectURL(url), 1000);
          bridge.toast(`Word (.doc) Paket A/B + Kisi-Kisi Kelas ${grade} diunduh!`);
        });
        const exportCbtBtn = m.querySelector("#qb-export-cbt");
        if (exportCbtBtn) exportCbtBtn.addEventListener("click", () => {
          if (!pgList.length && !esList.length) { bridge.toast("Tidak ada soal untuk diekspor ke CBT."); return; }
          const st = bridge.getState();
          const tokenCbt = `BI${grade}${Math.random().toString(36).slice(2, 6).toUpperCase()}`;
          const cbtQuestions = [
            ...pgList.map((q, idx) => ({ id: `pg_${idx + 1}`, type: "PG", prompt: `[${q.code}] ${q.q}`, options: q.opts || [], answer: String.fromCharCode(65 + Number(q.ans || 0)) })),
            ...esList.map((e, idx) => ({ id: `es_${idx + 1}`, type: "URAIAN", prompt: `[${e.code}] ${e.q}`, options: [], answer: "" }))
          ];
          const pkgObj = {
            sessionId: `siadmin_cbt_${grade}_${Date.now()}`,
            token: tokenCbt,
            title: `Asesmen Bahasa Indonesia Kls ${grade} (${modCode})`,
            subject: "Bahasa Indonesia",
            className: grade === 9 ? "IX-A" : grade === 8 ? "VIII-A" : "VII-A",
            schoolName: st.profile.schoolName || "SMPN 1 GONDANG",
            durationMinutes: Math.max(20, cbtQuestions.length * 2),
            shuffleQuestions: true,
            shuffleOptions: true,
            maxViolations: 3,
            teacherWhatsApp: String(st.profile.whatsappNumber || "+6285645556908"),
            questions: cbtQuestions
          };
          const jsonStr = JSON.stringify(pkgObj, null, 2);
          const blob = new Blob([jsonStr], { type: "application/json" });
          const a = document.createElement("a");
          a.href = URL.createObjectURL(blob);
          a.download = `Paket_CBT_BI_Kls${grade}_${modCode}_${tokenCbt}.cbt.json`;
          a.click();
          setTimeout(() => URL.revokeObjectURL(a.href), 1500);
          bridge.toast(`Paket CBT (.cbt.json) diunduh • Token Siswa: ${tokenCbt} (siap buka di ujian.html SIM Sekolah Pro)!`);
        });
        const sendLjkBtn = m.querySelector("#qb-send-ljk");
        if (sendLjkBtn) sendLjkBtn.addEventListener("click", () => {
          if (!pgList.length) { bridge.toast("Tidak ada soal PG untuk dikirim."); return; }
          syncKeysToLjk(pgList, "A");
          bridge.closeModal();
          bridge.openLjk();
        });
      }
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  async function downloadExcelImportTemplate(kind) {
    const bridge = B();
    await bridge.loadScriptOnce("lib/xlsx.full.min.js");
    const XLSX = window.XLSX;
    if (!XLSX) { bridge.toast("Gagal memuat modul Excel."); return; }
    const aoa = kind === "scores"
      ? [
          ["Nama Lengkap", "NISN", "JK", "Kelas/Rombel", "Nilai Akhir"],
          ["Ahmad Fajar Ramadhan", "0123456001", "L", "VII-A", 88],
          ["Aulia Rahmawati", "0123456002", "P", "VII-A", 92]
        ]
      : [
          ["NISN", "Nama Lengkap", "JK (L/P)", "Kelas/Rombel"],
          ["0123456010", "Bima Sakti Putra", "L", "VII-A"],
          ["0123456011", "Citra Kirana Dewi", "P", "VII-A"]
        ];
    const wb = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(wb, XLSX.utils.aoa_to_sheet(aoa), kind === "scores" ? "Template Nilai" : "Template Siswa");
    XLSX.writeFile(wb, `Template_${kind === "scores" ? "Nilai" : "Siswa_Dapodik"}_SiAdmin.xlsx`);
    bridge.toast(`Template Excel ${kind === "scores" ? "Nilai" : "Siswa Dapodik"} diunduh.`);
  }

  /* ==================== 8C. IMPOR EXCEL MASTER (.XLSX / .XLS) ROMBEL & NILAI ==================== */
  function openImportExcelModal(defaultMode) {
    const bridge = B();
    let targetMode = defaultMode === "scores" ? "scores" : defaultMode === "leger" ? "leger" : "students";
    let parsedWb = null;
    let sheetNames = [];
    let selectedSheet = "";
    let rowsPreview = [];

    const parseRows = (ws) => {
      const XLSX = window.XLSX;
      const aoa = XLSX.utils.sheet_to_json(ws, { header: 1, defval: "" });
      return aoa.filter((r) => Array.isArray(r) && r.some((c) => String(c || "").trim() !== ""));
    };

    const detectCols = (aoa) => {
      let headerIdx = aoa.findIndex((r) => r.some((c) => /nama|siswa|peserta/i.test(String(c || ""))));
      if (headerIdx < 0) headerIdx = 0;
      const hdr = aoa[headerIdx].map((c) => String(c || "").toLowerCase().trim());
      const findCol = (rx, fb) => {
        const i = hdr.findIndex((h) => rx.test(h));
        return i >= 0 ? i : fb;
      };
      return {
        headerIdx,
        nameCol: findCol(/nama|siswa|peserta/i, 0),
        nisnCol: findCol(/nisn|nis|induk/i, 1),
        jkCol: findCol(/^jk$|kelamin|gender|l\/p/i, 2),
        kelasCol: findCol(/kelas|rombel|klp/i, 3),
        scoreCol: findCol(/nilai|skor|rerata|rata|akhir|sumatif/i, 4),
        descCol: findCol(/deskripsi|catatan|narasi|keterangan/i, 5)
      };
    };

    const render = (m) => {
      const meta = rowsPreview.length ? detectCols(rowsPreview) : null;
      const dataRows = meta ? rowsPreview.slice(meta.headerIdx + 1) : [];
      const legerTuntas = (targetMode === "leger" && meta) ? dataRows.filter((r) => Number(r[meta.scoreCol] || 0) >= 75).length : 0;
      const legerRem = (targetMode === "leger" && meta) ? dataRows.filter((r) => Number(r[meta.scoreCol] || 0) < 75).length : 0;
      m.innerHTML = `
        <h3>Impor Massal Excel (.xlsx / .xls) &amp; Leger e-Rapor</h3>
        <p style="font-size:0.78rem;color:var(--text-muted);">Baca file Excel langsung di browser untuk mengimpor <strong>Siswa/Rombel</strong>, <strong>Rekap Nilai</strong>, atau <strong>Leger e-Rapor (Lintas Rombel &amp; Deskripsi)</strong>.</p>
        <div class="form-grid cols-2">
          <label class="field">Target Impor
            <select id="ix-mode">
              <option value="students" ${targetMode === "students" ? "selected" : ""}>Data Siswa / Rombel</option>
              <option value="scores" ${targetMode === "scores" ? "selected" : ""}>Rekap Nilai Siswa</option>
              <option value="leger" ${targetMode === "leger" ? "selected" : ""}>Leger e-Rapor (Nilai &amp; Deskripsi)</option>
            </select>
          </label>
          <label class="field">Pilih File Excel (.xlsx / .xls)
            <input type="file" id="ix-file" accept=".xlsx,.xls,.csv" />
          </label>
        </div>
        ${sheetNames.length ? `
        <div class="form-grid cols-2">
          <label class="field">Pilih Sheet
            <select id="ix-sheet">${sheetNames.map((s) => `<option value="${esc(s)}" ${s === selectedSheet ? "selected" : ""}>${esc(s)}</option>`).join("")}</select>
          </label>
          ${(targetMode === "scores" || targetMode === "leger") ? `<label class="field">Judul Asesmen / Leger<input id="ix-title" value="${targetMode === "leger" ? "Leger e-Rapor Bahasa Indonesia" : "Impor Excel Master"}" /></label>` : `<div style="display:flex;align-items:flex-end;font-size:0.76rem;color:var(--text-muted);">Terdeteksi ${dataRows.length} baris data.</div>`}
        </div>
        ${targetMode === "leger" ? `<div class="badge badge-ready" style="margin-bottom:6px;">Pratinjau Leger: ${legerTuntas} Tuntas (&ge;75) • ${legerRem} Remedial (&lt;75)</div>` : ""}
        <div class="dl-table-wrap" style="max-height:34vh;">
          <table class="dl-table">
            <thead><tr><th>No</th><th>Nama</th><th>NISN</th><th>JK</th><th>Kelas</th>${(targetMode === "scores" || targetMode === "leger") ? "<th>Nilai</th>" : ""}${targetMode === "leger" ? "<th>Deskripsi</th>" : ""}</tr></thead>
            <tbody>
              ${dataRows.slice(0, 25).map((r, i) => `<tr><td>${i + 1}</td><td>${esc(r[meta.nameCol] || "")}</td><td>${esc(r[meta.nisnCol] || "")}</td><td>${esc(r[meta.jkCol] || "")}</td><td>${esc(r[meta.kelasCol] || "")}</td>${(targetMode === "scores" || targetMode === "leger") ? `<td>${esc(r[meta.scoreCol] || "")}</td>` : ""}${targetMode === "leger" ? `<td style="font-size:0.72rem;">${esc(String(r[meta.descCol] || "").slice(0, 60))}</td>` : ""}</tr>`).join("")}
            </tbody>
          </table>
        </div>` : `<div class="empty-state"><p style="font-size:0.8rem;">Pilih berkas Excel (.xlsx / .xls) Anda untuk melihat pratinjau otomatis.</p></div>`}
        <div class="card-row">
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-outline btn-sm" id="ix-close">Tutup</button>
            <button type="button" class="btn btn-outline btn-sm" id="ix-tpl">Unduh Template Siap Isi (.xlsx)</button>
          </div>
          ${dataRows.length ? `<button type="button" class="btn btn-primary btn-sm" id="ix-apply">Impor ${dataRows.length} Baris Sekarang</button>` : ""}
        </div>`;

      m.querySelector("#ix-close").addEventListener("click", bridge.closeModal);
      m.querySelector("#ix-tpl").addEventListener("click", () => downloadExcelImportTemplate(targetMode));
      m.querySelector("#ix-mode").addEventListener("change", (ev) => { targetMode = ev.target.value; render(m); });
      m.querySelector("#ix-file").addEventListener("change", async (ev) => {
        const f = ev.target.files[0];
        if (!f) return;
        bridge.toast("Membaca file Excel...");
        try {
          await bridge.loadScriptOnce("lib/xlsx.full.min.js");
          const buf = await f.arrayBuffer();
          parsedWb = window.XLSX.read(buf, { type: "array" });
          sheetNames = parsedWb.SheetNames || [];
          selectedSheet = sheetNames[0] || "";
          rowsPreview = selectedSheet ? parseRows(parsedWb.Sheets[selectedSheet]) : [];
          render(m);
        } catch (err) {
          bridge.toast("Gagal membaca file Excel: " + (err && err.message ? err.message : "Error"));
        }
      });
      const shSel = m.querySelector("#ix-sheet");
      if (shSel) shSel.addEventListener("change", (ev) => {
        selectedSheet = ev.target.value;
        rowsPreview = parsedWb && selectedSheet ? parseRows(parsedWb.Sheets[selectedSheet]) : [];
        render(m);
      });
      const applyBtn = m.querySelector("#ix-apply");
      if (applyBtn) applyBtn.addEventListener("click", () => {
        const st = bridge.getState();
        let added = 0;
        if (targetMode === "students") {
          const existing = new Set(st.students.map((s) => `${s.name.toLowerCase()}|${s.classGroup.toLowerCase()}`));
          dataRows.forEach((r) => {
            const name = String(r[meta.nameCol] || "").trim();
            if (!name || /^(no|nama|jumlah)/i.test(name)) return;
            const cg = String(r[meta.kelasCol] || "VII-A").trim();
            const key = `${name.toLowerCase()}|${cg.toLowerCase()}`;
            if (existing.has(key)) return;
            existing.add(key);
            const jkRaw = String(r[meta.jkCol] || "L").trim().toUpperCase();
            const grade = cg.toUpperCase().startsWith("IX") || cg.startsWith("9") ? 9 : cg.toUpperCase().startsWith("VIII") || cg.startsWith("8") ? 8 : 7;
            st.students.push({
              id: uid("xs"),
              name,
              nisn: String(r[meta.nisnCol] || "").trim(),
              gender: jkRaw.startsWith("P") ? "P" : "L",
              classGroup: cg,
              grade
            });
            added++;
          });
          bridge.saveAndRefresh();
          bridge.closeModal();
          launchConfetti();
          bridge.toast(`Berhasil mengimpor ${added} siswa dari Excel!`);
        } else {
          const title = String(m.querySelector("#ix-title")?.value || "Impor Excel Master").trim();
          dataRows.forEach((r) => {
            const name = String(r[meta.nameCol] || "").trim();
            const scRaw = parseFloat(String(r[meta.scoreCol] || "").replace(",", "."));
            if (!name || !isFinite(scRaw)) return;
            const cg = String(r[meta.kelasCol] || "VII-A").trim();
            const grade = cg.toUpperCase().startsWith("IX") || cg.startsWith("9") ? 9 : cg.toUpperCase().startsWith("VIII") || cg.startsWith("8") ? 8 : 7;
            const descTxt = targetMode === "leger" ? String(r[meta.descCol] || "").trim() : "";
            st.assessments.unshift({
              id: uid("xa"),
              date: new Date().toISOString().slice(0, 10),
              studentName: name,
              grade,
              classGroup: cg,
              type: targetMode === "leger" ? "Leger e-Rapor" : "Sumatif LM",
              title: title + (descTxt ? ` — ${descTxt.slice(0, 50)}` : ""),
              score: Math.max(0, Math.min(100, Math.round(scRaw)))
            });
            added++;
          });
          bridge.saveAndRefresh();
          bridge.closeModal();
          launchConfetti();
          bridge.toast(`Berhasil mengimpor ${added} nilai dari Excel!`);
        }
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8D. ANALISIS BUTIR SOAL (P, DP & PENGECOH) DARI SCAN LJK ==================== */
  function openItemAnalysisModal() {
    const bridge = B();
    let useDemo = false;

    const getLjkAnalysisData = (forceDemo) => {
      try {
        const raw = localStorage.getItem("ljk1");
        const S = raw ? JSON.parse(raw) : null;
        const hasil = S && Array.isArray(S.hasil) ? S.hasil : [];
        if (!forceDemo && hasil.length && S.keys) {
          const first = hasil[0];
          const mapel = first.mapel || "Bahasa Indonesia";
          const pk = first.pk || "A";
          const tgk = String(first.kelas || "").trim().match(/^([789])/)?.[1] || "";
          const b = pk === "B" ? "|B" : "";
          const kid = (tgk && S.keys[`${mapel}#${tgk}${b}`]?.on) ? `${mapel}#${tgk}${b}` : `${mapel}${b}`;
          const keyObj = S.keys[kid] || S.keys[Object.keys(S.keys)[0]];
          const nPG = Number(keyObj?.nPG || 30);
          const keyPg = Array.isArray(keyObj?.pg) ? keyObj.pg : [];
          const rows = hasil.filter((h) => h.a && Array.isArray(h.a.pg)).map((h) => {
            let correct = 0;
            for (let i = 0; i < nPG; i++) {
              if (keyPg[i] && h.a.pg[i] === keyPg[i]) correct++;
            }
            return { nama: h.nama || "Siswa", kelas: h.kelas || "-", pg: h.a.pg, score: correct };
          });
          if (rows.length) return { isDemo: false, label: `${mapel} • Paket ${pk} (${rows.length} LJK)`, nPG, keyPg, rows };
        }
      } catch (e) {}

      // Fallback demo dataset so teachers can inspect & print format anytime
      const demoKey = ["B", "C", "C", "B", "C", "A", "B", "B", "B", "C"];
      const demoNames = ["Ahmad Fajar", "Aulia Rahmawati", "Dimas Pratama", "Nadia Safira", "Raka Mahendra", "Siti Nurhaliza", "Bima Sakti", "Citra Kirana"];
      const demoPg = [
        ["B", "C", "C", "B", "C", "A", "B", "B", "B", "C"],
        ["B", "C", "C", "B", "C", "A", "B", "B", "A", "C"],
        ["B", "C", "C", "B", "A", "A", "B", "D", "B", "C"],
        ["B", "C", "A", "B", "C", "C", "B", "B", "C", "C"],
        ["B", "A", "C", "D", "C", "A", "D", "B", "D", "A"],
        ["A", "C", "B", "B", "B", "D", "B", "C", "A", "B"],
        ["B", "B", "D", "A", "D", "B", "C", "A", "D", "D"],
        ["C", "D", "A", "C", "B", "D", "A", "D", "C", "A"]
      ];
      const rows = demoNames.map((nama, idx) => {
        const pg = demoPg[idx];
        const score = pg.reduce((s, ans, i) => s + (ans === demoKey[i] ? 1 : 0), 0);
        return { nama, kelas: "VII-A", pg, score };
      });
      return { isDemo: true, label: "Simulasi 10 Butir (Belum ada scan di LJK)", nPG: 10, keyPg: demoKey, rows };
    };

    const computeItems = (ds) => {
      const sorted = [...ds.rows].sort((a, b) => b.score - a.score);
      const half = Math.max(1, Math.floor(sorted.length / 2));
      const upper = sorted.slice(0, half);
      const lower = sorted.slice(-half);
      const N = Math.max(1, ds.rows.length);
      const items = [];
      for (let i = 0; i < ds.nPG; i++) {
        const key = String(ds.keyPg[i] || "A").toUpperCase();
        const dist = { A: 0, B: 0, C: 0, D: 0, K: 0 };
        let benar = 0;
        ds.rows.forEach((r) => {
          const ans = String(r.pg[i] || "").toUpperCase();
          if (ans === "A" || ans === "B" || ans === "C" || ans === "D") dist[ans]++;
          else dist.K++;
          if (ans === key) benar++;
        });
        const P = +(benar / N).toFixed(2);
        const pUp = upper.filter((r) => String(r.pg[i] || "").toUpperCase() === key).length / upper.length;
        const pLo = lower.filter((r) => String(r.pg[i] || "").toUpperCase() === key).length / lower.length;
        const DP = +(pUp - pLo).toFixed(2);
        const pCat = P > 0.7 ? "Mudah" : P >= 0.3 ? "Sedang" : "Sukar";
        const dpCat = DP >= 0.4 ? "Baik Sekali" : DP >= 0.3 ? "Baik" : DP >= 0.2 ? "Cukup" : "Revisi";
        const rec = DP >= 0.2 && P >= 0.15 && P <= 0.9 ? "Diterima" : DP < 0.1 ? "Dibuang" : "Revisi";
        const distractorOk = ["A", "B", "C", "D"].filter((c) => c !== key).filter((c) => dist[c] / N >= 0.05).length;
        items.push({ no: i + 1, key, dist, P, pCat, DP, dpCat, rec, distractorOk });
      }
      return items;
    };

    const render = (m) => {
      const ds = getLjkAnalysisData(useDemo);
      const items = computeItems(ds);
      const accepted = items.filter((x) => x.rec === "Diterima").length;
      const revised = items.filter((x) => x.rec === "Revisi").length;
      const dropped = items.filter((x) => x.rec === "Dibuang").length;

      m.innerHTML = `
        <h3>Analisis Butir Soal PG (Indeks P, DP &amp; Pengecoh)</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Sumber: <strong>${esc(ds.label)}</strong> • Diterima: <strong>${accepted}</strong> • Revisi: <strong>${revised}</strong> • Dibuang: <strong>${dropped}</strong></p>
        <div class="card-row">
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-outline btn-sm" id="ia-toggle-demo">${ds.isDemo ? "Coba Muat Ulang Scan LJK Nyata" : "Lihat Contoh Simulasi"}</button>
            <button type="button" class="btn btn-primary btn-sm" id="ia-to-remedial">Program Remedial &amp; Soal Ulang</button>
          </div>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-outline btn-sm" id="ia-xlsx">Ekspor Excel (.xlsx)</button>
            <button type="button" class="btn btn-primary btn-sm" id="ia-print">Cetak PDF Resmi</button>
          </div>
        </div>
        <div class="dl-table-wrap" style="max-height:46vh;">
          <table class="dl-table">
            <thead><tr><th>No</th><th>Kunci</th><th>A / B / C / D</th><th>Indeks P</th><th>Daya Pembeda (DP)</th><th>Pengecoh Aktif</th><th>Rekomendasi</th></tr></thead>
            <tbody>
              ${items.map((x) => `
                <tr>
                  <td><strong>${x.no}</strong></td>
                  <td><span class="badge">${x.key}</span></td>
                  <td style="font-family:'JetBrains Mono',monospace;font-size:0.72rem;">${x.dist.A} / ${x.dist.B} / ${x.dist.C} / ${x.dist.D}</td>
                  <td><strong>${x.P}</strong> (${x.pCat})</td>
                  <td><strong>${x.DP}</strong> (${x.dpCat})</td>
                  <td>${x.distractorOk}/3</td>
                  <td><span class="badge ${x.rec === "Diterima" ? "badge-ready" : x.rec === "Revisi" ? "badge-draft" : "badge-danger"}">${x.rec}</span></td>
                </tr>`).join("")}
            </tbody>
          </table>
        </div>
        <button type="button" class="btn btn-outline btn-sm" id="ia-close">Tutup</button>`;

      m.querySelector("#ia-close").addEventListener("click", bridge.closeModal);
      m.querySelector("#ia-toggle-demo").addEventListener("click", () => { useDemo = !useDemo; render(m); });
      m.querySelector("#ia-to-remedial").addEventListener("click", () => openRemedialEnrichmentModal(items, ds));
      m.querySelector("#ia-print").addEventListener("click", () => {
        const trs = items.map((x) => `<tr><td>${x.no}</td><td>${x.key}</td><td>${x.dist.A}/${x.dist.B}/${x.dist.C}/${x.dist.D}</td><td>${x.P} (${x.pCat})</td><td>${x.DP} (${x.dpCat})</td><td>${x.distractorOk}/3</td><td><strong>${x.rec}</strong></td></tr>`).join("");
        bridge.print(
          `ANALISIS BUTIR SOAL KURIKULUM MERDEKA — ${ds.label.toUpperCase()}`,
          `<p style="font-size:11px;margin-bottom:6px;">Ringkasan: <strong>${accepted} Diterima</strong> • <strong>${revised} Perlu Revisi</strong> • <strong>${dropped} Dibuang</strong> (Total ${items.length} butir PG, N=${ds.rows.length} peserta).</p>
           <table class="print-table"><thead><tr><th>No</th><th>Kunci</th><th>Distribusi A/B/C/D</th><th>Indeks Kesukaran (P)</th><th>Daya Pembeda (DP)</th><th>Pengecoh</th><th>Rekomendasi</th></tr></thead><tbody>${trs}</tbody></table>`
        );
      });
      m.querySelector("#ia-xlsx").addEventListener("click", async () => {
        await bridge.loadScriptOnce("lib/xlsx.full.min.js");
        const XLSX = window.XLSX;
        if (!XLSX) return;
        const p = bridge.getState().profile;
        const yr = new Date().getFullYear();
        const aoa = [
          [`ANALISIS BUTIR SOAL — ${ds.label}`],
          [p.schoolName + " • TP " + p.academicYear + " (" + p.semester + ")"],
          [],
          ["No", "Kunci", "Jawab A", "Jawab B", "Jawab C", "Jawab D", "Kosong", "Indeks P", "Kategori P", "Daya Pembeda DP", "Kategori DP", "Pengecoh Aktif", "Rekomendasi"],
          ...items.map((x) => [x.no, x.key, x.dist.A, x.dist.B, x.dist.C, x.dist.D, x.dist.K, x.P, x.pCat, x.DP, x.dpCat, `${x.distractorOk}/3`, x.rec]),
          [],
          [`SiAdmin BI SMP by Ilyas Auliya Alqarany @${yr} • v${bridge.version}`, "", "", `Waktu Unduh: ${bridge.nowStampId()}`]
        ];
        const wb = XLSX.utils.book_new();
        XLSX.utils.book_append_sheet(wb, XLSX.utils.aoa_to_sheet(aoa), "Analisis Butir Soal");
        XLSX.writeFile(wb, `Analisis_Butir_Soal_SiAdmin_${new Date().toISOString().slice(0, 10)}.xlsx`);
        bridge.toast("Excel Analisis Butir Soal diunduh.");
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8E. RAPOR P5 & ASESMEN AUTENTIK + GENERATOR NARASI ==================== */
  function openP5NarrativeModal() {
    const bridge = B();
    const st = bridge.getState();
    const groups = ["SEMUA", ...new Set((st.students || []).map((s) => s.classGroup).filter(Boolean)).values()];
    const p5Themes = [
      { id: "kearifan", label: "Kearifan Lokal: Antologi Puisi & Cerita Rakyat", dim: "Berkebinekaan Global & Kreatif", tp: "mengapresiasi serta menulis karya sastra bermuatan nilai budaya lokal" },
      { id: "demokrasi", label: "Suara Demokrasi: Teks Tanggapan & Diskusi Santun", dim: "Bernalar Kritis & Mandiri", tp: "menyampaikan argumen berbasis data dengan bahasa santun dan objektif" },
      { id: "teknologi", label: "Berekayasa & Berteknologi: Teks Prosedur Digital", dim: "Gotong Royong & Kreatif", tp: "merancang teks prosedur multimoda yang runtut dan aplikatif" },
      { id: "lestari", label: "Gaya Hidup Berkelanjutan: Laporan Hasil Observasi", dim: "Beriman & Peduli Lingkungan", tp: "menyusun laporan observasi faktual tentang ekosistem sekolah" }
    ];
    let selGrp = "SEMUA";
    let selThemeId = p5Themes[0].id;

    const getPredicate = (avg) => {
      if (avg >= 88) return { code: "SB", label: "Sangat Berkembang", desc: "menunjukkan penguasaan sangat baik dan konsisten dalam" };
      if (avg >= 78) return { code: "BSH", label: "Berkembang Sesuai Harapan", desc: "mampu dengan baik dalam" };
      if (avg >= 75) return { code: "MB", label: "Mulai Berkembang", desc: "mulai menunjukkan kemajuan namun masih perlu penguatan terarah dalam" };
      return { code: "BB", label: "Belum Berkembang", desc: "memerlukan pendampingan intensif serta latihan bertahap untuk" };
    };

    const buildRows = () => {
      const theme = p5Themes.find((t) => t.id === selThemeId) || p5Themes[0];
      const students = (st.students || []).filter((s) => selGrp === "SEMUA" || s.classGroup === selGrp);
      return students.map((stu) => {
        const scList = (st.assessments || []).filter((a) => a.studentName === stu.name);
        const avg = scList.length ? Math.round(scList.reduce((acc, x) => acc + Number(x.score || 0), 0) / scList.length) : 80;
        const pred = getPredicate(avg);
        const weakest = scList.slice().sort((a, b) => Number(a.score) - Number(b.score))[0];
        const strongest = scList.slice().sort((a, b) => Number(b.score) - Number(a.score))[0];
        const followUp = avg >= 80
          ? `Terus kembangkan kreativitas literasi serta peran aktif pada proyek ${theme.label.split(":")[0]}.`
          : `Perlu bimbingan lanjutan pada materi ${weakest ? weakest.title : "pemahaman teks"} agar mencapai ketuntasan KKTP.`;
        const narrative = `Ananda ${stu.name} ${pred.desc} ${theme.tp} (nilai rerata ${avg} • ${pred.code}). Kekuatan utama tampak pada ${strongest ? strongest.title : "asesmen formatif Bahasa Indonesia"} berdimensi ${theme.dim}. ${followUp}`;
        return { stu, avg, pred, narrative, theme };
      });
    };

    const render = (m) => {
      const rows = buildRows();
      m.innerHTML = `
        <h3>Rapor Proyek P5 &amp; Generator Narasi e-Rapor</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Otomatis merangkai narasi deskripsi capaian TP Bahasa Indonesia &amp; Proyek P5 dari Rekap Nilai.</p>
        <div class="form-grid cols-2">
          <label class="field">Filter Rombel
            <select id="p5-grp">${groups.map((g) => `<option value="${esc(g)}" ${selGrp === g ? "selected" : ""}>${esc(g)}</option>`).join("")}</select>
          </label>
          <label class="field">Tema Proyek P5 &amp; Fokus TP
            <select id="p5-theme">${p5Themes.map((t) => `<option value="${t.id}" ${selThemeId === t.id ? "selected" : ""}>${esc(t.label)}</option>`).join("")}</select>
          </label>
        </div>
        <div class="card-row">
          <button type="button" class="btn btn-primary btn-sm" id="p5-copy-all">Salin Semua Narasi e-Rapor (${rows.length})</button>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-outline btn-sm" id="p5-xlsx">Ekspor Excel (.xlsx)</button>
            <button type="button" class="btn btn-primary btn-sm" id="p5-print">Cetak Lembar Kemajuan PDF</button>
          </div>
        </div>
        <div class="item-list" style="max-height:44vh;">
          ${rows.length ? rows.map((r, idx) => `
            <div class="item-card">
              <div class="card-row">
                <strong>${esc(r.stu.name)} (${esc(r.stu.classGroup)})</strong>
                <span class="badge ${r.avg >= 75 ? "badge-ready" : "badge-danger"}">Rerata ${r.avg} • ${r.pred.code}</span>
              </div>
              <p style="font-size:0.78rem;line-height:1.45;">${esc(r.narrative)}</p>
              <div style="display:flex;gap:6px;flex-wrap:wrap;">
                <button type="button" class="btn btn-outline btn-sm" data-copy-nar="${idx}">Salin Narasi</button>
                <button type="button" class="btn btn-outline btn-sm" data-mini-pdf="${idx}">Kartu Kendali Mini PDF</button>
                <button type="button" class="btn btn-primary btn-sm" data-wa-wali="${idx}" style="background:#16a34a;border-color:#16a34a;color:#fff;">Kirim WA Wali</button>
              </div>
            </div>`).join("") : `<div class="empty-state"><p>Belum ada siswa pada filter rombel ini.</p></div>`}
        </div>
        <button type="button" class="btn btn-outline btn-sm" id="p5-close">Tutup</button>`;

      m.querySelector("#p5-grp").addEventListener("change", (ev) => { selGrp = ev.target.value; render(m); });
      m.querySelector("#p5-theme").addEventListener("change", (ev) => { selThemeId = ev.target.value; render(m); });
      m.querySelector("#p5-close").addEventListener("click", bridge.closeModal);
      m.querySelectorAll("[data-copy-nar]").forEach((btn) => btn.addEventListener("click", () => {
        const row = rows[Number(btn.dataset.copyNar)];
        if (row && navigator.clipboard) {
          navigator.clipboard.writeText(row.narrative).then(() => bridge.toast(`Narasi ${row.stu.name} disalin.`));
        }
      }));
      m.querySelectorAll("[data-mini-pdf]").forEach((btn) => btn.addEventListener("click", () => {
        const r = rows[Number(btn.dataset.miniPdf)];
        if (!r) return;
        const p = st.profile;
        const scList = (st.assessments || []).filter((a) => a.studentName === r.stu.name);
        const scRows = scList.length
          ? scList.map((a, i) => `<tr><td>${i + 1}</td><td>${esc(a.type)}</td><td>${esc(a.title)}</td><td>${esc(a.date)}</td><td><strong>${a.score}</strong></td></tr>`).join("")
          : `<tr><td colspan="5">Rerata kumulatif sementara: ${r.avg}</td></tr>`;
        bridge.print(
          `KARTU KENDALI KETUNTASAN & PROYEK P5 — ${r.stu.name.toUpperCase()}`,
          `<p style="font-size:11px;"><strong>Nama Siswa:</strong> ${esc(r.stu.name)} • <strong>Kelas:</strong> ${esc(r.stu.classGroup)} • <strong>TP:</strong> ${esc(p.academicYear)} (${esc(p.semester)})</p>
           <table class="print-table"><thead><tr><th>No</th><th>Jenis</th><th>Kompetensi / Materi</th><th>Tanggal</th><th>Nilai</th></tr></thead><tbody>${scRows}</tbody></table>
           <div style="margin-top:10px;padding:8px;border:1px solid #334155;">
             <strong>Rerata: ${r.avg} • Predikat P5: ${r.pred.code} (${r.pred.label})</strong><br>
             <strong>Tema P5:</strong> ${esc(r.theme.label)}<br>
             <strong>Narasi Capaian:</strong> ${esc(r.narrative)}
           </div>
           <p style="margin-top:10px;font-size:10.5px;">Mengetahui Orang Tua / Wali Murid: ____________________________ (Tanda Tangan &amp; Tanggal)</p>`
        );
      }));
      m.querySelectorAll("[data-wa-wali]").forEach((btn) => btn.addEventListener("click", () => {
        const r = rows[Number(btn.dataset.waWali)];
        if (!r) return;
        const p = st.profile;
        const existingPhone = r.stu.parentPhone || "";
        const rawPhone = window.prompt(`Nomor WhatsApp Wali Murid ${r.stu.name} (format +628..., atau kosongkan untuk pilih kontak di WA):`, existingPhone);
        if (rawPhone === null) return;
        const digits = String(rawPhone || "").replace(/[^0-9]/g, "");
        const waNum = digits.startsWith("0") ? "62" + digits.slice(1) : digits;
        if (digits && digits !== existingPhone) {
          r.stu.parentPhone = waNum.startsWith("62") ? "+" + waNum : rawPhone.trim();
          bridge.saveAndRefresh();
        }
        const msg = [
          `Yth. Bapak/Ibu Wali Murid *${r.stu.name}* (${r.stu.classGroup}),`,
          `Berikut laporan perkembangan belajar Bahasa Indonesia & Proyek P5 di *${p.schoolName}* (${p.academicYear} ${p.semester}):`,
          ``,
          `• Rerata Nilai: *${r.avg}* (${r.pred.code} — ${r.pred.label})`,
          `• Tema P5: ${r.theme.label}`,
          `• Catatan Capaian: ${r.narrative}`,
          ``,
          `Hormat kami,`,
          `${p.teacherName} — ${p.schoolName} by ${bridge.developer} @${new Date().getFullYear()}`
        ].join("\n");
        const url = waNum ? `https://wa.me/${waNum}?text=${encodeURIComponent(msg)}` : `https://wa.me/?text=${encodeURIComponent(msg)}`;
        window.open(url, "_blank", "noopener");
      }));
      m.querySelector("#p5-copy-all").addEventListener("click", () => {
        const text = rows.map((r) => `${r.stu.name} (${r.stu.classGroup}) [${r.pred.code}]:\n${r.narrative}`).join("\n\n");
        if (navigator.clipboard) navigator.clipboard.writeText(text).then(() => bridge.toast(`${rows.length} narasi e-Rapor berhasil disalin!`));
      });
      m.querySelector("#p5-xlsx").addEventListener("click", async () => {
        await bridge.loadScriptOnce("lib/xlsx.full.min.js");
        const XLSX = window.XLSX;
        if (!XLSX) return;
        const p = st.profile;
        const aoa = [
          ["LEMBAR KEMAJUAN P5 & NARASI ASESMEN AUTENTIK BAHASA INDONESIA"],
          [`${p.schoolName} • TP ${p.academicYear} (${p.semester}) • Rombel: ${selGrp}`],
          [],
          ["No", "Nama Siswa", "Rombel", "Rerata", "Predikat P5", "Dimensi Profil", "Narasi Deskripsi e-Rapor"],
          ...rows.map((r, i) => [i + 1, r.stu.name, r.stu.classGroup, r.avg, `${r.pred.code} (${r.pred.label})`, r.theme.dim, r.narrative]),
          [],
          [`SiAdmin BI SMP by Ilyas Auliya Alqarany @${new Date().getFullYear()} • v${bridge.version}`, "", "", "", "", "", `Waktu Unduh: ${bridge.nowStampId()}`]
        ];
        const wb = XLSX.utils.book_new();
        XLSX.utils.book_append_sheet(wb, XLSX.utils.aoa_to_sheet(aoa), "Narasi P5 e-Rapor");
        XLSX.writeFile(wb, `Narasi_P5_Rapor_${selGrp}_${new Date().toISOString().slice(0, 10)}.xlsx`);
        bridge.toast("Excel Narasi P5 diunduh.");
      });
      m.querySelector("#p5-print").addEventListener("click", () => {
        const trs = rows.map((r, i) => `<tr><td>${i + 1}</td><td>${esc(r.stu.name)}</td><td>${esc(r.stu.classGroup)}</td><td><strong>${r.avg}</strong> (${r.pred.code})</td><td>${esc(r.narrative)}</td></tr>`).join("");
        bridge.print(
          `LEMBAR KEMAJUAN PROYEK P5 & ASESMEN AUTENTIK — ROMBEL ${selGrp}`,
          `<p style="font-size:11px;margin-bottom:6px;">Tema: <strong>${esc(rows[0] ? rows[0].theme.label : p5Themes[0].label)}</strong></p>
           <table class="print-table"><thead><tr><th>No</th><th>Nama Siswa</th><th>Rombel</th><th>Nilai</th><th>Deskripsi Narasi e-Rapor</th></tr></thead><tbody>${trs}</tbody></table>`
        );
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8F. PROGRAM REMEDIAL & PENGAYAAN OTOMATIS (DARI LJK) ==================== */
  function openRemedialEnrichmentModal(preItems, preDs) {
    const bridge = B();
    const st = bridge.getState();
    const qbPg = (window.SIADMIN_DEEP_LEARNING && window.SIADMIN_DEEP_LEARNING.questionBank && window.SIADMIN_DEEP_LEARNING.questionBank.pg) || [];
    let kktp = 75;
    let grade = Number(st.selectedGrade || 7);

    const getStudentScores = () => {
      try {
        const raw = localStorage.getItem("ljk1");
        const S = raw ? JSON.parse(raw) : null;
        const hasil = S && Array.isArray(S.hasil) ? S.hasil : [];
        if (hasil.length) {
          return {
            source: `Hasil Scan LJK (${hasil.length} siswa)`,
            rows: hasil.map((h) => ({
              nama: h.nama || "Siswa",
              kelas: h.kelas || "-",
              score: Math.round(Number(h.nilai || h.skor || 0))
            }))
          };
        }
      } catch (e) {}
      return {
        source: `Rekap Nilai SiAdmin (${st.assessments.length} entri)`,
        rows: (st.assessments || []).map((a) => ({
          nama: a.studentName,
          kelas: a.classGroup,
          score: Math.round(Number(a.score || 0))
        }))
      };
    };

    const render = (m) => {
      const ds = getStudentScores();
      const remedialList = ds.rows.filter((r) => r.score < kktp);
      const enrichList = ds.rows.filter((r) => r.score >= Math.max(kktp + 10, 85));
      const weakItems = Array.isArray(preItems) ? preItems.filter((x) => x.P < 0.45 || x.rec !== "Diterima") : [];
      const drillPool = qbPg.filter((q) => Number(q.grade) === grade).slice(0, Math.max(5, Math.min(10, weakItems.length || 5)));
      const letters = ["A", "B", "C", "D"];

      m.innerHTML = `
        <h3>Program Remedial &amp; Pengayaan Otomatis (Dari Analisis LJK)</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Sumber: <strong>${esc(ds.source)}</strong>${preDs ? ` • Basis butir: ${esc(preDs.label)}` : ""}</p>
        <div class="form-grid cols-2">
          <label class="field">KKTP Ketuntasan (0–100)
            <input type="number" id="rem-kktp" min="50" max="95" value="${kktp}" />
          </label>
          <label class="field">Bank Soal Latihan Ulang (Kelas)
            <select id="rem-grade">${[7, 8, 9].map((g) => `<option value="${g}" ${grade === g ? "selected" : ""}>Kelas ${g} (${qbPg.filter((q) => Number(q.grade) === g).length} PG)</option>`).join("")}</select>
          </label>
        </div>
        <div class="kpi-grid">
          <div class="kpi-card"><div class="kpi-val" style="color:#FCA5A5;">${remedialList.length}</div><div class="kpi-label">Peserta Remedial (&lt; ${kktp})</div></div>
          <div class="kpi-card"><div class="kpi-val" style="color:#7FD1AE;">${enrichList.length}</div><div class="kpi-label">Peserta Pengayaan</div></div>
          <div class="kpi-card"><div class="kpi-val">${drillPool.length}</div><div class="kpi-label">Soal Latihan Ulang PG</div></div>
        </div>
        <div class="item-list" style="max-height:38vh;">
          <div class="item-card">
            <strong>Daftar Peserta Remedial &amp; Strategi Pendampingan</strong>
            <p style="font-size:0.78rem;">${remedialList.length ? remedialList.map((r) => `${esc(r.nama)} (${esc(r.kelas)}: ${r.score})`).join(" • ") : "Semua siswa sudah mencapai KKTP — fokus ke pengayaan literasi."}</p>
            ${weakItems.length ? `<p style="font-size:0.74rem;color:var(--text-muted);">Butir perlu penguatan ulang (P rendah/revisi): <strong>No. ${weakItems.map((w) => w.no).join(", ")}</strong>.</p>` : ""}
          </div>
          <div class="item-card">
            <strong>Daftar Peserta Pengayaan (Tutor Sebaya &amp; Proyek Sastra)</strong>
            <p style="font-size:0.78rem;">${enrichList.length ? enrichList.map((r) => `${esc(r.nama)} (${esc(r.kelas)}: ${r.score})`).join(" • ") : "Belum ada nilai >= 85 pada dataset aktif."}</p>
          </div>
          <div class="item-card">
            <strong>Pratinjau ${drillPool.length} Soal Latihan Ulang (Kelas ${grade})</strong>
            <ol style="margin:6px 0 0 18px;font-size:0.76rem;line-height:1.45;">
              ${drillPool.map((q) => `<li>${esc(q.q)} <em>(Kunci: ${letters[q.ans] || "A"} • ${esc(q.code)})</em></li>`).join("")}
            </ol>
          </div>
        </div>
        <div class="card-row">
          <button type="button" class="btn btn-outline btn-sm" id="rem-close">Tutup</button>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-outline btn-sm" id="rem-send-ljk">Kirim Kunci Ulang ke LJK</button>
            <button type="button" class="btn btn-primary btn-sm" id="rem-print">Cetak Program &amp; Soal Remedial PDF</button>
          </div>
        </div>`;

      m.querySelector("#rem-kktp").addEventListener("change", (ev) => { kktp = Math.min(95, Math.max(50, Number(ev.target.value || 75))); render(m); });
      m.querySelector("#rem-grade").addEventListener("change", (ev) => { grade = Number(ev.target.value); render(m); });
      m.querySelector("#rem-close").addEventListener("click", bridge.closeModal);
      m.querySelector("#rem-send-ljk").addEventListener("click", () => {
        try {
          const raw = localStorage.getItem("ljk1");
          const S = raw ? JSON.parse(raw) : { cfg: { mapel: "Bahasa Indonesia", kkm: kktp }, keys: {}, hasil: [] };
          S.keys = S.keys || {};
          const pgArr = Array(60).fill("");
          drillPool.forEach((q, idx) => { pgArr[idx] = letters[Math.min(3, Math.max(0, Number(q.ans || 0)))] || "A"; });
          [`Bahasa Indonesia#${grade}`, "Bahasa Indonesia"].forEach((kid) => {
            const base = S.keys[kid] || { nIS: 5, isk: Array(20).fill(""), iss: Array(20).fill(2), bl: Array(5).fill("BS"), pg: Array(60).fill(""), kk: [[], [], [], [], []], bs: Array(5).fill().map(() => Array(5).fill("")), nPG: 30, nKK: 5, nBS: 5, mu: 20, w: { pg: 50, kk: 15, bs: 15, ur: 20 } };
            base.pg = pgArr.slice();
            base.nPG = drillPool.length;
            base.on = true;
            S.keys[kid] = base;
          });
          localStorage.setItem("ljk1", JSON.stringify(S));
          const iframe = document.getElementById("ljk-iframe");
          if (iframe && iframe.contentWindow) iframe.contentWindow.location.reload();
          bridge.toast(`Kunci ${drillPool.length} soal remedial Kelas ${grade} dikirim ke Scan LJK!`);
        } catch (e) { bridge.toast("Gagal mengirim kunci ke LJK."); }
      });
      m.querySelector("#rem-print").addEventListener("click", () => {
        const remTrs = remedialList.length
          ? remedialList.map((r, i) => `<tr><td>${i + 1}</td><td>${esc(r.nama)}</td><td>${esc(r.kelas)}</td><td>${r.score}</td><td>Pendampingan &amp; Tes Ulang PG</td></tr>`).join("")
          : `<tr><td colspan="5">Tidak ada peserta remedial (seluruh siswa tuntas KKTP ${kktp}).</td></tr>`;
        const enrTrs = enrichList.length
          ? enrichList.map((r, i) => `<tr><td>${i + 1}</td><td>${esc(r.nama)}</td><td>${esc(r.kelas)}</td><td>${r.score}</td><td>Tutor Sebaya &amp; Proyek Pengayaan</td></tr>`).join("")
          : `<tr><td colspan="5">Belum ada peserta pengayaan terdeteksi.</td></tr>`;
        const qsHtml = drillPool.map((q, i) => `<div style="margin-bottom:6px;page-break-inside:avoid;"><strong>${i + 1}. ${esc(q.q)}</strong><br>${q.opts.map((o, j) => `${letters[j]}. ${esc(o)}`).join("<br>")}</div>`).join("");
        const keyStr = drillPool.map((q, i) => `${i + 1}.${letters[q.ans] || "A"}`).join("  ");
        bridge.print(
          `PROGRAM REMEDIAL, PENGAYAAN & SOAL LATIHAN ULANG (KKTP ${kktp})`,
          `<h4>A. DAFTAR PESERTA REMEDIAL</h4>
           <table class="print-table"><thead><tr><th>No</th><th>Nama Siswa</th><th>Rombel</th><th>Nilai Awal</th><th>Bentuk Layanan</th></tr></thead><tbody>${remTrs}</tbody></table>
           <h4 style="margin-top:12px;">B. DAFTAR PESERTA PENGAYAAN</h4>
           <table class="print-table"><thead><tr><th>No</th><th>Nama Siswa</th><th>Rombel</th><th>Nilai</th><th>Kegiatan Pengayaan</th></tr></thead><tbody>${enrTrs}</tbody></table>
           <h4 style="margin-top:14px;">C. SOAL LATIHAN ULANG PILIHAN GANDA (KELAS ${grade})</h4>
           ${qsHtml}
           <p style="margin-top:10px;font-size:10.5px;"><strong>Kunci Pegangan Guru:</strong> ${esc(keyStr)}</p>`
        );
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8G. KARTU TANDA SELESAI BACA & PELACAK PROGRES 18 MODUL ==================== */
  function openModuleProgressModal(defaultGrade) {
    const bridge = B();
    const st = bridge.getState();
    let grade = Number(defaultGrade || st.selectedGrade || 7);
    extra.moduleProgress = extra.moduleProgress || {};

    const getModules = () => (st.devices || []).filter((d) => d.category === "Modul Ajar");

    const computeRow = (mod) => {
      const mp = extra.moduleProgress[mod.code] || { readDone: false, taughtDone: false };
      const babKey = String(mod.bab || mod.title || "").split(":")[0].toLowerCase();
      const matchedJournals = (st.journals || []).filter((j) =>
        Number(j.grade) === Number(mod.grade) &&
        (String(j.topic || "").toLowerCase().includes(babKey) || String(j.topic || "").toLowerCase().includes(String(mod.code || "").toLowerCase()))
      );
      const realizedJp = matchedJournals.reduce((acc, j) => acc + Number(j.jp || 0), 0);
      const targetJp = Number(mod.jp || 12);
      const gapJp = Math.max(0, targetJp - realizedJp);
      return { mod, mp, realizedJp, targetJp, gapJp, journalCount: matchedJournals.length };
    };

    const render = (m) => {
      const allMods = getModules();
      const allRows = allMods.map(computeRow);
      const readTotal = allRows.filter((r) => r.mp.readDone).length;
      const taughtTotal = allRows.filter((r) => r.mp.taughtDone || r.realizedJp >= r.targetJp).length;
      const totalTargetJp = allRows.reduce((s, r) => s + r.targetJp, 0);
      const totalRealJp = allRows.reduce((s, r) => s + r.realizedJp, 0);
      const gradeRows = allRows.filter((r) => Number(r.mod.grade) === grade);
      const nextRec = gradeRows.find((r) => !r.mp.taughtDone && r.gapJp > 0) || gradeRows.find((r) => !r.mp.taughtDone) || gradeRows[0];

      m.innerHTML = `
        <h3>Pelacak Progres Mengajar &amp; Tanda Selesai Baca 18 Modul</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Pantau status baca modul, realisasi JP Jurnal Mengajar, dan deteksi <em>Gap JP</em> Kelas VII–IX.</p>
        <div class="kpi-grid">
          <div class="kpi-card"><div class="kpi-val">${readTotal}/${allRows.length}</div><div class="kpi-label">Modul Selesai Dibaca</div></div>
          <div class="kpi-card"><div class="kpi-val">${taughtTotal}/${allRows.length}</div><div class="kpi-label">Bab Tuntas Diajarkan</div></div>
          <div class="kpi-card"><div class="kpi-val">${totalRealJp}/${totalTargetJp}</div><div class="kpi-label">Realisasi JP / Target JP</div></div>
        </div>
        ${nextRec ? `<div class="item-card" style="border-color:rgba(94,234,212,0.45);background:rgba(20,184,166,0.08);">
          <div class="card-row">
            <div>
              <strong>Rekomendasi Pertemuan Berikutnya (Kls ${grade})</strong>
              <p style="font-size:0.76rem;">${esc(nextRec.mod.code)} — ${esc(nextRec.mod.title)} (Sisa Gap: <strong>${nextRec.gapJp} JP</strong>)</p>
            </div>
            <button type="button" class="btn btn-primary btn-sm" id="mp-quick-next">+ Isi Jurnal Otomatis</button>
          </div>
        </div>` : ""}
        <div class="segmented">
          ${[7, 8, 9].map((g) => `<button type="button" class="seg-btn ${grade === g ? "active" : ""}" data-mp-g="${g}">Kelas ${g}</button>`).join("")}
        </div>
        <div class="item-list" style="max-height:38vh;">
          ${gradeRows.map((r) => `
            <div class="item-card">
              <div class="card-row">
                <span class="badge">${esc(r.mod.code)} • ${esc(r.mod.semester || "Kurikulum Merdeka")}</span>
                <span class="badge ${r.gapJp === 0 ? "badge-ready" : "badge-draft"}">${r.gapJp === 0 ? "Target JP Terpenuhi" : `Gap ${r.gapJp} JP`}</span>
              </div>
              <h4>${esc(r.mod.title)}</h4>
              <p style="font-size:0.76rem;">Realisasi Jurnal: <strong>${r.realizedJp} / ${r.targetJp} JP</strong> (${r.journalCount} pertemuan tercatat)</p>
              <div style="display:flex;gap:6px;flex-wrap:wrap;margin-top:6px;">
                <button type="button" class="btn btn-sm ${r.mp.readDone ? "btn-primary" : "btn-outline"}" data-tog-read="${esc(r.mod.code)}">${r.mp.readDone ? "✓ Selesai Dibaca" : "Tandai Selesai Baca"}</button>
                <button type="button" class="btn btn-sm ${r.mp.taughtDone ? "btn-primary" : "btn-outline"}" data-tog-taught="${esc(r.mod.code)}">${r.mp.taughtDone ? "✓ Selesai Diajarkan" : "Tandai Tuntas Mengajar"}</button>
                <button type="button" class="btn btn-outline btn-sm" data-open-mod="${esc(r.mod.id)}">Buka Modul</button>
                <button type="button" class="btn btn-primary btn-sm" data-jr-mod="${esc(r.mod.code)}">+ Isi Jurnal Bab Ini</button>
              </div>
            </div>`).join("")}
        </div>
        <div class="card-row">
          <button type="button" class="btn btn-outline btn-sm" id="mp-close">Tutup</button>
          <button type="button" class="btn btn-primary btn-sm" id="mp-print">Cetak Laporan Progres &amp; Gap JP PDF</button>
        </div>`;

      m.querySelectorAll("[data-mp-g]").forEach((b) => b.addEventListener("click", () => { grade = Number(b.dataset.mpG); render(m); }));
      m.querySelectorAll("[data-tog-read]").forEach((b) => b.addEventListener("click", () => {
        const code = b.dataset.togRead;
        const cur = extra.moduleProgress[code] || { readDone: false, taughtDone: false };
        extra.moduleProgress[code] = { ...cur, readDone: !cur.readDone, updatedAt: new Date().toISOString() };
        saveExtra(extra);
        if (extra.moduleProgress[code].readDone && getModules().every((md) => extra.moduleProgress[md.code]?.readDone)) launchConfetti();
        render(m);
      }));
      m.querySelectorAll("[data-tog-taught]").forEach((b) => b.addEventListener("click", () => {
        const code = b.dataset.togTaught;
        const cur = extra.moduleProgress[code] || { readDone: false, taughtDone: false };
        extra.moduleProgress[code] = { ...cur, taughtDone: !cur.taughtDone, updatedAt: new Date().toISOString() };
        saveExtra(extra);
        render(m);
      }));
      m.querySelectorAll("[data-open-mod]").forEach((b) => b.addEventListener("click", () => {
        const mod = getModules().find((x) => x.id === b.dataset.openMod);
        if (mod && bridge.openDevice) { bridge.closeModal(); bridge.openDevice(mod); }
      }));
      const launchQuickJournal = (r) => {
        if (!r || !bridge.openQuickJournal) return;
        bridge.closeModal();
        bridge.openQuickJournal({
          code: r.mod.code,
          grade: r.mod.grade,
          jp: Math.min(4, Math.max(2, r.gapJp || 2)),
          topic: `${r.mod.bab || r.mod.title} (${r.mod.code})`,
          activity: `Pembelajaran Deep Learning (${r.mod.element || "Menyimak/Membaca/Menulis"}): diskusi bermakna & asesmen formatif bab ${r.mod.code}.`
        });
      };
      const nextBtn = m.querySelector("#mp-quick-next");
      if (nextBtn) nextBtn.addEventListener("click", () => launchQuickJournal(nextRec));
      m.querySelectorAll("[data-jr-mod]").forEach((b) => b.addEventListener("click", () => {
        const row = gradeRows.find((r) => r.mod.code === b.dataset.jrMod);
        launchQuickJournal(row);
      }));
      m.querySelector("#mp-close").addEventListener("click", bridge.closeModal);
      m.querySelector("#mp-print").addEventListener("click", () => {
        const trs = allRows.map((r, i) => `<tr><td>${i + 1}</td><td>${esc(r.mod.code)}</td><td>Kls ${r.mod.grade}</td><td>${esc(r.mod.title)}</td><td>${r.realizedJp}/${r.targetJp} JP</td><td>${r.gapJp} JP</td><td>${r.mp.readDone ? "✓ Dibaca" : "Belum"} • ${r.mp.taughtDone ? "✓ Tuntas" : "Proses"}</td></tr>`).join("");
        bridge.print(
          "LAPORAN PROGRES MENGAJAR & GAP JP 18 MODUL AJAR (KELAS VII–IX)",
          `<table class="print-table"><thead><tr><th>No</th><th>Kode</th><th>Kls</th><th>Judul Modul Ajar</th><th>Realisasi</th><th>Gap JP</th><th>Status</th></tr></thead><tbody>${trs}</tbody></table>`
        );
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8H. GENERATOR KISI-KISI SOAL OTOMATIS (PDF & EXCEL) ==================== */
  function openKisiKisiModal(defaultGrade, defaultCode) {
    const bridge = B();
    const st = bridge.getState();
    const qb = (window.SIADMIN_DEEP_LEARNING && window.SIADMIN_DEEP_LEARNING.questionBank) || { pg: [], esai: [] };
    let grade = Number(defaultGrade || st.selectedGrade || 7);
    let modCode = defaultCode || "SEMUA";
    let formFilter = "SEMUA"; // SEMUA | PG | Esai

    const inferCogLevel = (qText, idx) => {
      const low = String(qText || "").toLowerCase();
      if (/mengapa|bandingkan|evaluasi|analisis|simpulkan|kritik|rancang|tulislah/.test(low)) return "L3 (Penalaran/HOTS)";
      if (/tentukan|klasifikasi|ubah|terapkan|perbaiki|contoh|identifikasi/.test(low) || idx % 3 === 1) return "L2 (Aplikasi)";
      return "L1 (Pemahaman)";
    };

    const buildRows = () => {
      const matchGradeMod = (item) => Number(item.grade) === grade && (modCode === "SEMUA" || item.code === modCode);
      const pgItems = formFilter === "Esai" ? [] : qb.pg.filter(matchGradeMod).map((q, i) => ({
        no: i + 1,
        code: q.code,
        bab: q.bab,
        bentuk: "PG",
        kunci: String.fromCharCode(65 + Number(q.ans || 0)),
        level: inferCogLevel(q.q, i),
        q: q.q
      }));
      const esItems = formFilter === "PG" ? [] : qb.esai.filter(matchGradeMod).map((e, i) => ({
        no: pgItems.length + i + 1,
        code: e.code,
        bab: e.bab,
        bentuk: "Uraian",
        kunci: "Rubrik TP",
        level: "L3 (Penalaran/HOTS)",
        q: e.q
      }));
      return [...pgItems, ...esItems].map((it) => {
        const modDoc = (st.devices || []).find((d) => d.code === it.code);
        const elem = modDoc ? modDoc.element : "Membaca & Menulis";
        const snippet = String(it.q || "").replace(/[?!.]+$/, "").slice(0, 88);
        return {
          ...it,
          elemen: elem,
          indikator: `Disajikan teks/stimulus ${it.bab}, peserta didik dapat menjawab: ${snippet}...`
        };
      });
    };

    const render = (m) => {
      const modCodes = ["SEMUA", ...new Set([...qb.pg, ...qb.esai].filter((x) => Number(x.grade) === grade).map((x) => x.code))];
      const rows = buildRows();
      m.innerHTML = `
        <h3>Generator Kisi-Kisi Soal Kurikulum Merdeka (Kelas ${grade})</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Otomatis menyusun Kisi-Kisi (Elemen CP, Materi/Bab, Indikator Soal, Level L1–L3 &amp; Kunci) dari 18 Modul.</p>
        <div class="form-grid cols-3">
          <label class="field">Kelas
            <select id="kk-grade">${[7, 8, 9].map((g) => `<option value="${g}" ${grade === g ? "selected" : ""}>Kelas ${g}</option>`).join("")}</select>
          </label>
          <label class="field">Modul / Bab
            <select id="kk-mod">${modCodes.map((c) => `<option value="${esc(c)}" ${modCode === c ? "selected" : ""}>${c === "SEMUA" ? "Semua Bab" : c}</option>`).join("")}</select>
          </label>
          <label class="field">Bentuk Soal
            <select id="kk-form">${["SEMUA", "PG", "Esai"].map((f) => `<option value="${f}" ${formFilter === f ? "selected" : ""}>${f}</option>`).join("")}</select>
          </label>
        </div>
        <div class="card-row">
          <span class="badge badge-ready">${rows.length} Butir Kisi-Kisi Siap Cetak</span>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-outline btn-sm" id="kk-xlsx">Ekspor Excel (.xlsx)</button>
            <button type="button" class="btn btn-primary btn-sm" id="kk-print">Cetak Kisi-Kisi PDF</button>
          </div>
        </div>
        <div class="dl-table-wrap" style="max-height:42vh;">
          <table class="dl-table">
            <thead><tr><th>No</th><th>Modul</th><th>Elemen CP</th><th>Indikator Soal</th><th>Level</th><th>Bentuk</th><th>Kunci</th></tr></thead>
            <tbody>
              ${rows.map((r) => `<tr><td>${r.no}</td><td><span class="badge">${esc(r.code)}</span></td><td>${esc(r.elemen)}</td><td style="font-size:0.74rem;">${esc(r.indikator)}</td><td>${esc(r.level)}</td><td>${esc(r.bentuk)}</td><td><strong>${esc(r.kunci)}</strong></td></tr>`).join("")}
            </tbody>
          </table>
        </div>
        <button type="button" class="btn btn-outline btn-sm" id="kk-close">Tutup</button>`;

      m.querySelector("#kk-grade").addEventListener("change", (ev) => { grade = Number(ev.target.value); modCode = "SEMUA"; render(m); });
      m.querySelector("#kk-mod").addEventListener("change", (ev) => { modCode = ev.target.value; render(m); });
      m.querySelector("#kk-form").addEventListener("change", (ev) => { formFilter = ev.target.value; render(m); });
      m.querySelector("#kk-close").addEventListener("click", bridge.closeModal);
      m.querySelector("#kk-xlsx").addEventListener("click", async () => {
        await bridge.loadScriptOnce("lib/xlsx.full.min.js");
        const XLSX = window.XLSX;
        if (!XLSX) return;
        const p = st.profile;
        const aoa = [
          [`KISI-KISI PENULISAN SOAL BAHASA INDONESIA KELAS ${grade} (${modCode})`],
          [`${p.schoolName} • TP ${p.academicYear} (${p.semester})`],
          [],
          ["No Soal", "Kode Modul", "Materi / Bab", "Elemen CP", "Indikator Soal", "Level Kognitif", "Bentuk", "Kunci"],
          ...rows.map((r) => [r.no, r.code, r.bab, r.elemen, r.indikator, r.level, r.bentuk, r.kunci]),
          [],
          [`SiAdmin BI SMP by Ilyas Auliya Alqarany @${new Date().getFullYear()} • v${bridge.version}`, "", "", "", "", "", "", `Waktu Unduh: ${bridge.nowStampId()}`]
        ];
        const wb = XLSX.utils.book_new();
        XLSX.utils.book_append_sheet(wb, XLSX.utils.aoa_to_sheet(aoa), `Kisi-Kisi Kls ${grade}`);
        XLSX.writeFile(wb, `Kisi_Kisi_Soal_Kls${grade}_${modCode}_${new Date().toISOString().slice(0, 10)}.xlsx`);
        bridge.toast("Excel Kisi-Kisi Soal diunduh.");
      });
      m.querySelector("#kk-print").addEventListener("click", () => {
        const trs = rows.map((r) => `<tr><td>${r.no}</td><td>${esc(r.code)}</td><td>${esc(r.elemen)}</td><td>${esc(r.indikator)}</td><td>${esc(r.level)}</td><td>${esc(r.bentuk)}</td><td><strong>${esc(r.kunci)}</strong></td></tr>`).join("");
        bridge.print(
          `KISI-KISI PENULISAN SOAL BAHASA INDONESIA KELAS ${grade} (${modCode})`,
          `<table class="print-table"><thead><tr><th>No</th><th>Modul</th><th>Elemen CP</th><th>Indikator Soal</th><th>Level</th><th>Bentuk</th><th>Kunci</th></tr></thead><tbody>${trs}</tbody></table>`
        );
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8I. BUNDEL SUPERVISI KEPALA SEKOLAH (1-KLIK PDF) ==================== */
  function openSupervisiBundleModal() {
    const bridge = B();
    const st = bridge.getState();
    let selGrade = "SEMUA"; // SEMUA | 7 | 8 | 9
    extra.moduleProgress = extra.moduleProgress || {};

    const countPromesChecked = (doc) => {
      const checks = (st.promesChecks && st.promesChecks[doc.id]) || {};
      return Object.values(checks).reduce((acc, arr) => acc + (Array.isArray(arr) ? arr.length : 0), 0);
    };

    const render = (m) => {
      const p = st.profile;
      const devs = st.devices.filter((d) => selGrade === "SEMUA" || Number(d.grade) === Number(selGrade));
      const mods = devs.filter((d) => d.category === "Modul Ajar");
      const jrs = st.journals.filter((j) => selGrade === "SEMUA" || Number(j.grade) === Number(selGrade));
      const scs = st.assessments.filter((a) => selGrade === "SEMUA" || Number(a.grade) === Number(selGrade));
      const totalPromesMarks = devs.filter((d) => d.category === "Promes").reduce((s, d) => s + countPromesChecked(d), 0);
      const tuntasPct = scs.length ? Math.round((scs.filter((a) => Number(a.score) >= 75).length / scs.length) * 100) : 0;

      m.innerHTML = `
        <h3>Paket Cetak Bundel Supervisi Kepala Sekolah (1-Klik PDF)</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Gabungkan ringkasan 33 Perangkat Deep Learning, realisasi Promes, Progres Modul, Jurnal Mengajar &amp; Ketuntasan Nilai ke dalam 1 berkas PDF resmi siap tanda tangan.</p>
        <label class="field">Cakupan Jenjang
          <select id="sup-grade">
            <option value="SEMUA" ${selGrade === "SEMUA" ? "selected" : ""}>Semua Jenjang (Kelas VII, VIII &amp; IX)</option>
            ${[7, 8, 9].map((g) => `<option value="${g}" ${String(selGrade) === String(g) ? "selected" : ""}>Khusus Kelas ${g}</option>`).join("")}
          </select>
        </label>
        <div class="kpi-grid">
          <div class="kpi-card"><div class="kpi-val">${devs.length}</div><div class="kpi-label">Perangkat DL</div></div>
          <div class="kpi-card"><div class="kpi-val">${totalPromesMarks}</div><div class="kpi-label">Minggu Promes ✓</div></div>
          <div class="kpi-card"><div class="kpi-val">${jrs.length} / ${tuntasPct}%</div><div class="kpi-label">Jurnal / Tuntas</div></div>
        </div>
        <div class="card-row">
          <button type="button" class="btn btn-outline btn-sm" id="sup-close">Tutup</button>
          <button type="button" class="btn btn-primary btn-sm" id="sup-print">Cetak Bundel Supervisi Resmi (PDF)</button>
        </div>`;

      m.querySelector("#sup-grade").addEventListener("change", (ev) => { selGrade = ev.target.value; render(m); });
      m.querySelector("#sup-close").addEventListener("click", bridge.closeModal);
      m.querySelector("#sup-print").addEventListener("click", () => {
        const devRows = devs.map((d, i) => `<tr><td>${i + 1}</td><td>Kls ${d.grade}</td><td>${esc(d.category)}</td><td>${esc(d.code)}</td><td>${esc(d.title)}</td><td>${Number(d.jp || 0)} JP</td><td>${esc(d.status)}</td></tr>`).join("");
        const modRows = mods.map((md, i) => {
          const mp = extra.moduleProgress[md.code] || {};
          const realJp = jrs.filter((j) => Number(j.grade) === Number(md.grade) && String(j.topic || "").toLowerCase().includes(String(md.bab || md.title || "").split(":")[0].toLowerCase())).reduce((a, b) => a + Number(b.jp || 0), 0);
          return `<tr><td>${i + 1}</td><td>${esc(md.code)}</td><td>${esc(md.title)}</td><td>${realJp}/${Number(md.jp || 0)} JP</td><td>${mp.readDone ? "✓ Dibaca" : "Proses"} • ${mp.taughtDone ? "✓ Diajarkan" : "Aktif"}</td></tr>`;
        }).join("");
        const jrRows = jrs.slice(0, 25).map((j, i) => `<tr><td>${i + 1}</td><td>${esc(j.date)}</td><td>${esc(j.classGroup)}</td><td>${esc(j.topic)}</td><td>${Number(j.jp || 0)} JP</td></tr>`).join("") || `<tr><td colspan="5">Belum ada jurnal tercatat pada periode ini.</td></tr>`;
        const bodyHtml = `
          <div style="border:1.5px solid #1e293b;padding:12px;margin-bottom:14px;">
            <h4 style="margin:0 0 6px 0;">RINGKASAN EKSEKUTIF SUPERVISI AKADEMIK</h4>
            <p style="font-size:11px;margin:2px 0;"><strong>Satuan Pendidikan:</strong> ${esc(p.schoolName)} (NPSN ${esc(p.schoolNpsn)})</p>
            <p style="font-size:11px;margin:2px 0;"><strong>Guru Mata Pelajaran:</strong> ${esc(p.teacherName)} (NIP ${esc(p.teacherNip)})</p>
            <p style="font-size:11px;margin:2px 0;"><strong>Tahun Pelajaran / Semester:</strong> ${esc(p.academicYear)} — ${esc(p.semester)} • <strong>Cakupan:</strong> ${selGrade === "SEMUA" ? "Kelas VII, VIII & IX" : "Kelas " + selGrade}</p>
            <p style="font-size:11px;margin:2px 0;"><strong>Capaian:</strong> ${devs.length} Perangkat Siap/Draf • ${totalPromesMarks} Minggu Promes Tercentang ✓ • ${jrs.length} Jurnal Mengajar • Ketuntasan Nilai ${tuntasPct}%</p>
          </div>
          <h4>I. DAFTAR PERANGKAT PEMBELAJARAN DEEP LEARNING (${devs.length} DOKUMEN)</h4>
          <table class="print-table"><thead><tr><th>No</th><th>Kls</th><th>Kategori</th><th>Kode</th><th>Judul Dokumen</th><th>JP</th><th>Status</th></tr></thead><tbody>${devRows}</tbody></table>
          <h4 style="margin-top:14px;">II. REALISASI PROGRES MODUL AJAR</h4>
          <table class="print-table"><thead><tr><th>No</th><th>Kode</th><th>Judul Modul</th><th>Realisasi JP</th><th>Status Mengajar</th></tr></thead><tbody>${modRows || `<tr><td colspan="5">Tidak ada modul pada cakupan ini.</td></tr>`}</tbody></table>
          <h4 style="margin-top:14px;">III. REKAP JURNAL MENGAJAR TERBARU</h4>
          <table class="print-table"><thead><tr><th>No</th><th>Tanggal</th><th>Rombel</th><th>Materi / TP</th><th>JP</th></tr></thead><tbody>${jrRows}</tbody></table>`;
        bridge.print(`BUNDEL SUPERVISI AKADEMIK KEPALA SEKOLAH — BAHASA INDONESIA (${selGrade === "SEMUA" ? "VII–IX" : "KELAS " + selGrade})`, bodyHtml);
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8J. SINKRON JADWALPRO & JADWAL MENGAJAR HARIAN ==================== */
  const DAY_NAMES_ID = ["Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"];

  function getTodayScheduleSlots() {
    extra.teachingSchedule = Array.isArray(extra.teachingSchedule) ? extra.teachingSchedule : [...DEFAULT_EXTRA.teachingSchedule];
    const todayIdx = new Date().getDay();
    return {
      dayIdx: todayIdx,
      dayName: DAY_NAMES_ID[todayIdx] || "Hari Ini",
      slots: extra.teachingSchedule.filter((s) => Number(s.dayIdx) === todayIdx),
      all: extra.teachingSchedule
    };
  }

  function openScheduleSyncModal() {
    const bridge = B();
    extra.teachingSchedule = Array.isArray(extra.teachingSchedule) ? extra.teachingSchedule : [...DEFAULT_EXTRA.teachingSchedule];

    const parseIcsText = (txt) => {
      const events = String(txt || "").split("BEGIN:VEVENT").slice(1);
      const added = [];
      events.forEach((blk) => {
        const dtMatch = blk.match(/DTSTART[^:]*:(\d{4})(\d{2})(\d{2})/);
        const sumMatch = blk.match(/SUMMARY:([^\r\n]+)/);
        if (!dtMatch || !sumMatch) return;
        const d = new Date(`${dtMatch[1]}-${dtMatch[2]}-${dtMatch[3]}T08:00:00`);
        const dayIdx = isNaN(d.getTime()) ? 1 : d.getDay();
        const sum = sumMatch[1].trim();
        const clsMatch = sum.match(/\b(VII|VIII|IX|[789])[-\s]?([A-H])\b/i);
        const jamMatch = sum.match(/Jam\s*([0-9\-–]+)/i);
        const classGroup = clsMatch ? `${clsMatch[1].toUpperCase()}-${clsMatch[2].toUpperCase()}` : "VII-A";
        const period = jamMatch ? `Jam ${jamMatch[1]} (2 JP)` : "1–2 (2 JP)";
        const exists = extra.teachingSchedule.some((s) => s.dayIdx === dayIdx && s.classGroup === classGroup && s.period === period);
        if (!exists) {
          added.push({ id: uid("js"), dayIdx, dayName: DAY_NAMES_ID[dayIdx] || "Senin", period, classGroup, jp: 2, babHint: sum });
        }
      });
      return added;
    };

    const render = (m) => {
      const list = extra.teachingSchedule;
      m.innerHTML = `
        <h3>Sinkron JadwalPro → Jadwal Mengajar Harian</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Kelola jadwal Bahasa Indonesia mingguan atau impor file <code>.ics</code> / <code>.json</code> dari <strong>JadwalPro Anti-Bentrok</strong> agar jadwal hari ini &amp; tombol isi jurnal muncul otomatis di Beranda.</p>
        <div class="card-row" style="flex-wrap:wrap;">
          <label class="btn btn-primary btn-sm" style="cursor:pointer;">Impor File JadwalPro (.ics / .json)<input type="file" accept=".ics,.json,text/calendar,application/json" id="sched-import-file" class="hidden" /></label>
          <button type="button" class="btn btn-outline btn-sm" id="sched-pull-gas">Tarik dari SIM Sekolah Pro (GAS)</button>
          <a href="https://jadwalpro-anti-bentrok.vercel.app" target="_blank" rel="noopener" class="btn btn-outline btn-sm" style="text-decoration:none;">Buka JadwalPro Web ↗</a>
        </div>
        <form id="f-add-slot" class="item-card" style="display:grid;gap:8px;">
          <strong style="font-size:0.8rem;">+ Tambah Slot Mengajar Mingguan</strong>
          <div class="form-grid cols-3">
            <label class="field">Hari<select name="dayIdx">${[1, 2, 3, 4, 5, 6].map((i) => `<option value="${i}">${DAY_NAMES_ID[i]}</option>`).join("")}</select></label>
            <label class="field">Kelas<input name="classGroup" value="VII-A" required /></label>
            <label class="field">Jam Ke-<input name="period" value="1–2 (2 JP)" required /></label>
          </div>
          <div class="form-grid cols-2">
            <label class="field">Materi / Bab<input name="babHint" placeholder="Contoh: Teks Deskripsi Bab 1" required /></label>
            <div style="display:flex;align-items:flex-end;"><button type="submit" class="btn btn-primary btn-sm">Tambah Slot</button></div>
          </div>
        </form>
        <div class="item-list" style="max-height:32vh;">
          ${list.length ? list.map((s) => `
            <div class="item-card">
              <div class="card-row">
                <div><strong>${esc(s.dayName)} • ${esc(s.classGroup)}</strong> <span class="badge">${esc(s.period)}</span><p style="font-size:0.75rem;">${esc(s.babHint || "Bahasa Indonesia")}</p></div>
                <button type="button" class="btn btn-danger btn-sm" data-del-slot="${esc(s.id)}">Hapus</button>
              </div>
            </div>`).join("") : `<div class="empty-state"><p>Belum ada slot jadwal tersimpan.</p></div>`}
        </div>
        <button type="button" class="btn btn-outline btn-sm" id="sched-close">Tutup</button>`;

      m.querySelector("#sched-close").addEventListener("click", () => { bridge.closeModal(); bridge.saveAndRefresh(); });
      const pullGasBtn = m.querySelector("#sched-pull-gas");
      if (pullGasBtn) pullGasBtn.addEventListener("click", async () => {
        try {
          const gasUrl = (localStorage.getItem("se26_gas_url") || "").trim();
          const syncKey = (localStorage.getItem("se26_sync_key") || "").trim();
          const token = (localStorage.getItem("se26_api_token") || "").trim();
          if (!gasUrl || (!token && !syncKey)) {
            bridge.closeModal();
            openSimProTwoWaySyncModal();
            return;
          }
          const res = await pullScheduleFromSimProGas(gasUrl, syncKey, token);
          bridge.toast(`${res.added} slot jadwal ditarik dari SIM Sekolah Pro!`);
          render(m);
        } catch (err) { bridge.toast("Gagal tarik jadwal: " + err.message); }
      });
      m.querySelectorAll("[data-del-slot]").forEach((b) => b.addEventListener("click", () => {
        extra.teachingSchedule = extra.teachingSchedule.filter((x) => x.id !== b.dataset.delSlot);
        saveExtra(extra); render(m);
      }));
      m.querySelector("#f-add-slot").addEventListener("submit", (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        const dayIdx = Number(fd.get("dayIdx") || 1);
        extra.teachingSchedule.push({
          id: uid("js"),
          dayIdx,
          dayName: DAY_NAMES_ID[dayIdx] || "Senin",
          period: String(fd.get("period")).trim(),
          classGroup: String(fd.get("classGroup")).trim(),
          jp: 2,
          babHint: String(fd.get("babHint")).trim()
        });
        saveExtra(extra); bridge.toast("Slot jadwal ditambahkan."); render(m);
      });
      m.querySelector("#sched-import-file").addEventListener("change", (ev) => {
        const f = ev.target.files[0]; if (!f) return;
        const r = new FileReader();
        r.onload = () => {
          const text = String(r.result || "");
          if (f.name.toLowerCase().endsWith(".ics") || text.includes("BEGIN:VCALENDAR")) {
            const added = parseIcsText(text);
            extra.teachingSchedule.push(...added);
            saveExtra(extra); bridge.toast(`${added.length} jadwal berhasil diimpor dari .ics JadwalPro!`); render(m);
          } else {
            try {
              const obj = JSON.parse(text);
              if (Array.isArray(obj.teachingSchedule)) {
                extra.teachingSchedule = obj.teachingSchedule;
                saveExtra(extra); bridge.toast(`${obj.teachingSchedule.length} slot jadwal dimuat.`); render(m);
              } else bridge.toast("Pilih file kalender guru (.ics) dari JadwalPro.");
            } catch (e) { bridge.toast("File tidak dikenali."); }
          }
        };
        r.readAsText(f);
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8K. ARSIP SNAPSHOT & RESTORE 1-KLIK (.ZIP) ==================== */
  function openPeriodZipBackupModal() {
    const bridge = B();
    const st = bridge.getState();
    const p = st.profile;

    const render = (m) => {
      m.innerHTML = `
        <h3>Arsip Snapshot &amp; Restore 1-Klik (.zip)</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Kompres seluruh data periode aktif (Perangkat, Jurnal, Nilai, Presensi, Agenda, Progres 18 Modul, Jadwal &amp; Parade Mitra) menjadi 1 berkas <code>.zip</code> aman untuk pindah perangkat atau cadangan Google Drive.</p>
        <div class="kpi-grid">
          <div class="kpi-card"><div class="kpi-val">${st.devices.length}</div><div class="kpi-label">Perangkat DL</div></div>
          <div class="kpi-card"><div class="kpi-val">${st.journals.length} / ${st.assessments.length}</div><div class="kpi-label">Jurnal / Nilai</div></div>
          <div class="kpi-card"><div class="kpi-val">${Object.keys(st.periods || {}).length || 1}</div><div class="kpi-label">Periode Arsip</div></div>
        </div>
        <div class="card-row" style="flex-wrap:wrap;">
          <button type="button" class="btn btn-primary btn-sm" id="zip-export-btn">Unduh Snapshot Periode (.zip)</button>
          ${bridge.isPublicMode() ? "" : `<label class="btn btn-outline btn-sm" style="cursor:pointer;">Pulihkan dari File (.zip)<input type="file" accept=".zip,application/zip" id="zip-restore-in" class="hidden" /></label>`}
        </div>
        <div id="zip-status" style="font-size:0.76rem;color:var(--text-muted);">Siap membuat paket arsip terkompresi (.zip).</div>
        <button type="button" class="btn btn-outline btn-sm" id="zip-close">Tutup</button>`;

      m.querySelector("#zip-close").addEventListener("click", bridge.closeModal);
      m.querySelector("#zip-export-btn").addEventListener("click", async () => {
        const statEl = m.querySelector("#zip-status");
        statEl.textContent = "Memuat pustaka JSZip & membungkus data...";
        await bridge.loadScriptOnce("lib/jszip.min.js");
        if (!window.JSZip) { statEl.textContent = "JSZip gagal dimuat."; return; }
        const zip = new window.JSZip();
        const mitraData = (window.MitraShowcase && window.MitraShowcase.exportData) ? window.MitraShowcase.exportData() : null;
        const manifest = {
          app: bridge.appName,
          version: bridge.version,
          build: bridge.buildNumber,
          academicYear: p.academicYear,
          semester: p.semester,
          exportedAt: new Date().toISOString(),
          counts: { devices: st.devices.length, journals: st.journals.length, students: st.students.length, assessments: st.assessments.length }
        };
        zip.file("manifest-snapshot.json", JSON.stringify(manifest, null, 2));
        zip.file("state-utama.json", JSON.stringify(st, null, 2));
        zip.file("extra-tools.json", JSON.stringify(extra, null, 2));
        if (mitraData) zip.file("mitra-showcase.json", JSON.stringify(mitraData, null, 2));
        zip.file("ringkasan-snapshot.txt", `${bridge.appName} v${bridge.version} (Build ${bridge.buildNumber})\nSekolah: ${p.schoolName}\nPeriode: ${p.academicYear} (${p.semester})\nWaktu Ekspor: ${bridge.nowStampId()}\n`);
        const blob = await zip.generateAsync({ type: "blob", compression: "DEFLATE" });
        const url = URL.createObjectURL(blob);
        const a = document.createElement("a");
        a.href = url;
        const safeYr = String(p.academicYear || "TP").replace(/[^0-9A-Za-z_-]+/g, "-");
        a.download = `Snapshot_SiAdmin_BI_${safeYr}_${p.semester}_${new Date().toISOString().slice(0, 10)}.zip`;
        a.click();
        setTimeout(() => URL.revokeObjectURL(url), 1000);
        statEl.textContent = "Snapshot .zip berhasil diunduh!";
        bridge.toast("Arsip Snapshot (.zip) siap disimpan!");
      });
      const rIn = m.querySelector("#zip-restore-in");
      if (rIn) rIn.addEventListener("change", async (ev) => {
        const f = ev.target.files[0]; if (!f) return;
        const statEl = m.querySelector("#zip-status");
        statEl.textContent = "Membaca arsip .zip...";
        await bridge.loadScriptOnce("lib/jszip.min.js");
        if (!window.JSZip) { statEl.textContent = "JSZip gagal dimuat."; return; }
        try {
          const zip = await window.JSZip.loadAsync(f);
          const stFile = zip.file("state-utama.json");
          if (!stFile) { statEl.textContent = "Berkas state-utama.json tidak ditemukan dalam .zip."; return; }
          const nextState = JSON.parse(await stFile.async("string"));
          const exFile = zip.file("extra-tools.json");
          if (exFile) {
            extra = { ...DEFAULT_EXTRA, ...JSON.parse(await exFile.async("string")) };
            saveExtra(extra);
          }
          const mFile = zip.file("mitra-showcase.json");
          if (mFile && window.MitraShowcase && window.MitraShowcase.importData) {
            window.MitraShowcase.importData(JSON.parse(await mFile.async("string")));
          }
          if (bridge.restoreFullState) {
            bridge.restoreFullState(nextState);
          }
          bridge.closeModal();
          bridge.toast("Snapshot .zip berhasil dipulihkan!");
        } catch (err) {
          statEl.textContent = "Gagal membaca berkas .zip: " + (err && err.message ? err.message : "format tidak valid");
        }
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8L. BANK RUBRIK MENULIS & BERBICARA (PDF + SKOR LANGSUNG) ==================== */
  function openWritingSpeakingRubricModal() {
    const bridge = B();
    const st = bridge.getState();
    const rubrics = [
      { id: "desk", title: "Menulis Teks Deskripsi (Kelas VII)", criteria: ["Kesesuaian Objek & Rincian Pancaindra", "Struktur (Identifikasi, Deskripsi Bagian, Simpulan)", "Kata Konkret, Majas & EYD V", "Kerapian & Daya Tarik Tulisan"] },
      { id: "puisi", title: "Menulis & Membacakan Puisi Rakyat / Modern", criteria: ["Kesesuaian Tema & Diksi Puitis", "Majas & Rima / Tipografi", "Intonasi, Pelafalan & Penghayatan Lisan", "Ekspresi & Kepercayaan Diri"] },
      { id: "lho", title: "Presentasi Laporan Hasil Observasi (Kelas VIII)", criteria: ["Akurasi Fakta & Data Objektif", "Keteraturan Struktur (Pernyataan Umum & Deskripsi)", "Kejelasan Artikulasi & Bahasa Baku", "Penguasaan Media / Tanya Jawab"] },
      { id: "pidato", title: "Pidato Persuasif & Debat Santun (Kelas IX)", criteria: ["Kekuatan Argumen & Bukti Pendukung", "Struktur Retoris (Salam, Isi, Ajakan)", "Kesantunan Berbahasa & Etika Berbicara", "Vokal, Kontak Mata & Pengelolaan Waktu"] },
      { id: "cerpen", title: "Menulis Cerpen & Resensi Buku (Kelas IX)", criteria: ["Keutuhan Alur, Tokoh & Konflik", "Kekayaan Sudut Pandang & Latar", "Gaya Bahasa, Dialog & Ketepatan Ejaan", "Orisinalitas Gagasan & Amanat"] }
    ];
    let selId = rubrics[0].id;
    let studentName = (st.students[0] && st.students[0].name) || "Siswa Uji";
    let scores = [3, 3, 4, 3];

    const render = (m) => {
      const rub = rubrics.find((r) => r.id === selId) || rubrics[0];
      const stuObj = st.students.find((s) => s.name === studentName) || st.students[0] || { name: studentName, classGroup: "VII-A", grade: 7 };
      const sumPts = scores.reduce((a, b) => a + b, 0);
      const finalScore = Math.round((sumPts / (rub.criteria.length * 4)) * 100);
      const lvlLabel = (pt) => pt === 4 ? "Sangat Baik (4)" : pt === 3 ? "Baik (3)" : pt === 2 ? "Cukup (2)" : "Perlu Bimbingan (1)";

      m.innerHTML = `
        <h3>Bank Rubrik Penilaian Keterampilan Menulis &amp; Berbicara</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Pilih rubrik keterampilan Kurikulum Merdeka, ketuk skor aspek 1–4, simpan langsung ke <strong>Rekap Nilai</strong> atau cetak <strong>PDF Rubrik Resmi</strong>.</p>
        <div class="form-grid cols-2">
          <label class="field">Rubrik Keterampilan
            <select id="rub-sel">${rubrics.map((r) => `<option value="${r.id}" ${selId === r.id ? "selected" : ""}>${esc(r.title)}</option>`).join("")}</select>
          </label>
          <label class="field">Siswa Dinilai
            <select id="rub-stu">${st.students.map((s) => `<option value="${esc(s.name)}" ${studentName === s.name ? "selected" : ""}>${esc(s.name)} (${esc(s.classGroup)})</option>`).join("")}</select>
          </label>
        </div>
        <div class="item-list">
          ${rub.criteria.map((cr, idx) => `
            <div class="item-card">
              <div class="card-row">
                <strong style="font-size:0.8rem;">${idx + 1}. ${esc(cr)}</strong>
                <span class="badge badge-ready">${lvlLabel(scores[idx])}</span>
              </div>
              <div style="display:flex;gap:6px;flex-wrap:wrap;">
                ${[1, 2, 3, 4].map((v) => `<button type="button" class="btn btn-sm ${scores[idx] === v ? "btn-primary" : "btn-outline"}" data-rub-idx="${idx}" data-rub-val="${v}">Skor ${v}</button>`).join("")}
              </div>
            </div>`).join("")}
        </div>
        <div class="card-row">
          <span class="badge badge-ready" style="font-size:0.9rem;padding:7px 12px;">Nilai Akhir: ${finalScore} / 100 (${sumPts}/${rub.criteria.length * 4})</span>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            ${bridge.isPublicMode() ? "" : `<button type="button" class="btn btn-primary btn-sm" id="rub-save">Simpan ke Rekap Nilai</button>`}
            <button type="button" class="btn btn-outline btn-sm" id="rub-print">Cetak Rubrik PDF</button>
            <button type="button" class="btn btn-outline btn-sm" id="rub-close">Tutup</button>
          </div>
        </div>`;

      m.querySelector("#rub-sel").addEventListener("change", (ev) => { selId = ev.target.value; render(m); });
      m.querySelector("#rub-stu").addEventListener("change", (ev) => { studentName = ev.target.value; render(m); });
      m.querySelectorAll("[data-rub-idx]").forEach((b) => b.addEventListener("click", () => {
        scores[Number(b.dataset.rubIdx)] = Number(b.dataset.rubVal);
        render(m);
      }));
      const saveBtn = m.querySelector("#rub-save");
      if (saveBtn) saveBtn.addEventListener("click", () => {
        st.assessments.unshift({
          id: uid("rub"),
          date: new Date().toISOString().slice(0, 10),
          studentName: stuObj.name,
          grade: Number(stuObj.grade || 7),
          classGroup: stuObj.classGroup || "VII-A",
          type: "Praktik / Unjuk Kerja",
          title: rub.title,
          score: finalScore
        });
        bridge.saveAndRefresh();
        if (finalScore >= 90) launchConfetti();
        bridge.toast(`Skor Rubrik ${finalScore} untuk ${stuObj.name} disimpan ke Rekap Nilai!`);
      });
      m.querySelector("#rub-print").addEventListener("click", () => {
        const rowsHtml = rub.criteria.map((cr, i) => `<tr><td>${i + 1}</td><td>${esc(cr)}</td><td style="text-align:center;"><strong>${scores[i]}</strong> / 4</td><td>${lvlLabel(scores[i])}</td></tr>`).join("");
        bridge.print(
          `LEMBAR PENILAIAN RUBRIK KETERAMPILAN — ${rub.title.toUpperCase()}`,
          `<p style="font-size:11px;"><strong>Nama Siswa:</strong> ${esc(stuObj.name)} • <strong>Kelas:</strong> ${esc(stuObj.classGroup)} • <strong>Nilai Akhir:</strong> ${finalScore}/100</p>
           <table class="print-table"><thead><tr><th>No</th><th>Aspek Keterampilan</th><th>Skor</th><th>Predikat Aspek</th></tr></thead><tbody>${rowsHtml}</tbody></table>`
        );
      });
      m.querySelector("#rub-close").addEventListener("click", bridge.closeModal);
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8M. KARTU SOAL SATUAN STANDAR ANBK (.DOC & PDF) ==================== */
  function openKartuSoalModal(defaultGrade, defaultCode) {
    const bridge = B();
    const st = bridge.getState();
    const qb = (window.SIADMIN_DEEP_LEARNING && window.SIADMIN_DEEP_LEARNING.questionBank) || { pg: [], esai: [] };
    let grade = Number(defaultGrade || st.selectedGrade || 7);
    let modCode = defaultCode || "SEMUA";

    const getItems = () => {
      const match = (x) => Number(x.grade) === grade && (modCode === "SEMUA" || x.code === modCode);
      const pgs = qb.pg.filter(match).map((q, i) => ({
        no: i + 1,
        bentuk: "Pilihan Ganda",
        code: q.code,
        bab: q.bab,
        kunci: String.fromCharCode(65 + Number(q.ans || 0)),
        level: /mengapa|evaluasi|analisis|bandingkan|simpulkan/.test(q.q.toLowerCase()) ? "L3 (HOTS)" : "L2 (Aplikasi)",
        soalHtml: `<strong>${esc(q.q)}</strong><br>${q.opts.map((o, j) => `${String.fromCharCode(65 + j)}. ${esc(o)}`).join("<br>")}`,
        indikator: `Disajikan teks/stimulus ${q.bab}, peserta didik dapat menentukan jawaban tepat: ${q.q.slice(0, 75)}...`
      }));
      const ess = qb.esai.filter(match).map((e, i) => ({
        no: pgs.length + i + 1,
        bentuk: "Uraian",
        code: e.code,
        bab: e.bab,
        kunci: "Rubrik Penskoran TP",
        level: "L3 (Penalaran)",
        soalHtml: `<strong>${esc(e.q)}</strong>`,
        indikator: `Disajikan tugas menulis/analisis ${e.bab}, peserta didik menyusun respons tertulis bermakna.`
      }));
      return [...pgs, ...ess];
    };

    const buildCardsHtml = (items) => {
      const p = st.profile;
      return items.map((it) => `
        <div style="border:1.5px solid #0f172a;padding:10px;margin-bottom:14px;page-break-inside:avoid;">
          <div style="text-align:center;font-weight:bold;border-bottom:1px solid #334155;padding-bottom:4px;margin-bottom:6px;">KARTU SOAL SATUAN — ${esc(p.schoolName)} (TP ${esc(p.academicYear)} ${esc(p.semester)})</div>
          <table class="print-table" style="width:100%;border-collapse:collapse;margin-bottom:6px;">
            <tr><td><strong>Mapel:</strong> Bahasa Indonesia</td><td><strong>Kelas:</strong> ${grade} (${esc(it.code)})</td><td><strong>No Soal:</strong> ${it.no}</td></tr>
            <tr><td><strong>Materi:</strong> ${esc(it.bab)}</td><td><strong>Level Kognitif:</strong> ${esc(it.level)}</td><td><strong>Bentuk:</strong> ${esc(it.bentuk)}</td></tr>
            <tr><td colspan="3"><strong>Indikator Soal:</strong> ${esc(it.indikator)}</td></tr>
            <tr><td colspan="3"><strong>Rumusan Butir Soal:</strong><br>${it.soalHtml}</td></tr>
            <tr><td colspan="2"><strong>Kunci / Pedoman:</strong> ${esc(it.kunci)}</td><td><strong>Penyusun:</strong> ${esc(p.teacherName)}</td></tr>
          </table>
        </div>`).join("");
    };

    const render = (m) => {
      const modCodes = ["SEMUA", ...new Set([...qb.pg, ...qb.esai].filter((x) => Number(x.grade) === grade).map((x) => x.code))];
      const items = getItems();
      m.innerHTML = `
        <h3>Generator Kartu Soal Satuan Standar ANBK (Kelas ${grade})</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Konversi tiap butir soal modul menjadi <strong>Kartu Soal Satuan</strong> resmi lengkap Indikator, Level L1–L3, Rumusan Soal &amp; Kunci untuk pemberkasan PAS/PAT.</p>
        <div class="form-grid cols-2">
          <label class="field">Kelas
            <select id="ks-grade">${[7, 8, 9].map((g) => `<option value="${g}" ${grade === g ? "selected" : ""}>Kelas ${g}</option>`).join("")}</select>
          </label>
          <label class="field">Modul / Bab
            <select id="ks-mod">${modCodes.map((c) => `<option value="${esc(c)}" ${modCode === c ? "selected" : ""}>${c === "SEMUA" ? "Semua Bab (" + items.length + " Kartu)" : c}</option>`).join("")}</select>
          </label>
        </div>
        <div class="card-row" style="flex-wrap:wrap;">
          <span class="badge badge-ready">${items.length} Kartu Soal Siap Unduh</span>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-outline btn-sm" id="ks-doc">Unduh Word (.doc)</button>
            <button type="button" class="btn btn-primary btn-sm" id="ks-print">Cetak Kartu Soal PDF</button>
          </div>
        </div>
        <div class="item-list" style="max-height:38vh;">
          ${items.slice(0, 8).map((it) => `<div class="item-card"><div class="card-row"><span class="badge">${esc(it.code)} • No ${it.no} (${esc(it.bentuk)})</span><span class="badge badge-ready">${esc(it.level)}</span></div><p style="font-size:0.76rem;">${it.soalHtml}</p></div>`).join("")}
          ${items.length > 8 ? `<p style="font-size:0.74rem;color:var(--text-muted);text-align:center;">+ ${items.length - 8} kartu soal lainnya siap dicetak di PDF/Word.</p>` : ""}
        </div>
        <button type="button" class="btn btn-outline btn-sm" id="ks-close">Tutup</button>`;

      m.querySelector("#ks-grade").addEventListener("change", (ev) => { grade = Number(ev.target.value); modCode = "SEMUA"; render(m); });
      m.querySelector("#ks-mod").addEventListener("change", (ev) => { modCode = ev.target.value; render(m); });
      m.querySelector("#ks-close").addEventListener("click", bridge.closeModal);
      m.querySelector("#ks-print").addEventListener("click", () => {
        bridge.print(`KARTU SOAL SATUAN ASESMEN BAHASA INDONESIA — KELAS ${grade} (${modCode})`, buildCardsHtml(items));
      });
      m.querySelector("#ks-doc").addEventListener("click", () => {
        const p = st.profile;
        const yr = new Date().getFullYear();
        const docHtml = `<!DOCTYPE html><html><head><meta charset="utf-8"><style>body{font-family:'Times New Roman',serif;font-size:10.5pt;margin:1.2cm;}table{width:100%;border-collapse:collapse;}td{border:1px solid #334155;padding:4px 6px;vertical-align:top;}</style></head><body>` +
          buildCardsHtml(items) +
          `<div style="margin-top:12px;font-size:9pt;color:#475569;">${bridge.appName} by ${bridge.developer} @${yr} • v${bridge.version} • Waktu Unduh: ${bridge.nowStampId()} • Kepsek: ${esc(p.principalName)}</div></body></html>`;
        const blob = new Blob(["\ufeff" + docHtml], { type: "application/msword" });
        const url = URL.createObjectURL(blob);
        const a = document.createElement("a");
        a.href = url;
        a.download = `Kartu_Soal_Satuan_Kls${grade}_${modCode}.doc`;
        a.click();
        setTimeout(() => URL.revokeObjectURL(url), 1000);
        bridge.toast(`Word (.doc) ${items.length} Kartu Soal Kelas ${grade} diunduh!`);
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8N. PENGINGAT BROWSER JADWAL MENGAJAR HARIAN ==================== */
  function triggerScheduleBrowserReminder(manualClick) {
    const bridge = B();
    const info = getTodayScheduleSlots();
    if (!info.slots.length) {
      if (manualClick) bridge.toast(`Tidak ada jadwal Bahasa Indonesia hari ini (${info.dayName}).`);
      return;
    }
    const todayKey = "siadmin_sched_notif_" + new Date().toISOString().slice(0, 10);
    if (!manualClick && localStorage.getItem(todayKey) === "1") return;
    const summary = info.slots.map((s) => `${s.classGroup} (${s.period})`).join(", ");
    const notifyInApp = () => {
      try { localStorage.setItem(todayKey, "1"); } catch (e) {}
      bridge.toast(`Pengingat Mengajar ${info.dayName}: ${summary}`);
    };
    if ("Notification" in window) {
      if (Notification.permission === "granted") {
        try {
          new Notification(`Jadwal Mengajar Hari Ini (${info.dayName})`, {
            body: `Kelas Bahasa Indonesia: ${summary}. Klik + Isi Jurnal di Beranda SiAdmin BI SMP.`,
            icon: "assets/icon-192.png"
          });
        } catch (e) {}
        notifyInApp();
      } else if (manualClick && Notification.permission !== "denied") {
        Notification.requestPermission().then((perm) => {
          if (perm === "granted") {
            new Notification(`Pengingat SiAdmin BI SMP Aktif (${info.dayName})`, {
              body: `Jadwal hari ini: ${summary}`,
              icon: "assets/icon-192.png"
            });
          }
          notifyInApp();
        });
      } else if (manualClick) {
        notifyInApp();
      }
    } else if (manualClick) {
      notifyInApp();
    }
  }

  /* ==================== 8O. EKSPOR CSV SIAP DAPODIK & E-RAPOR ==================== */
  function openDapodikEraporCsvModal() {
    const bridge = B();
    const st = bridge.getState();
    let mode = "erapor"; // erapor | presensi | siswa
    let sep = ";";

    const csvEscape = (v) => {
      const s = String(v == null ? "" : v).replace(/\r?\n/g, " ");
      return (s.includes(sep) || s.includes('"')) ? `"${s.replace(/"/g, '""')}"` : s;
    };

    const buildCsvRows = () => {
      const students = st.students || [];
      if (mode === "siswa") {
        return [
          ["NISN", "Nama Lengkap", "L/P", "Tingkat", "Rombel"],
          ...students.map((s) => [s.nisn || "", s.name, s.gender || "L", s.grade || 7, s.classGroup || "VII-A"])
        ];
      }
      if (mode === "presensi") {
        const dates = Object.keys(st.attendance || {});
        return [
          ["NISN", "Nama Siswa", "Rombel", "Hadir (H)", "Sakit (S)", "Izin (I)", "Alpha (A)", "Hari Tercatat"],
          ...students.map((s) => {
            let H = 0, S = 0, I = 0, A = 0;
            dates.forEach((dk) => {
              const code = (st.attendance[dk] && st.attendance[dk][s.id]) || "";
              if (code === "H") H++; else if (code === "S") S++; else if (code === "I") I++; else if (code === "A") A++;
            });
            return [s.nisn || "", s.name, s.classGroup || "", H, S, I, A, dates.length];
          })
        ];
      }
      return [
        ["NISN", "Nama Siswa", "Rombel", "Nilai Rerata BI", "Predikat e-Rapor", "Deskripsi Capaian Kompetensi & P5"],
        ...students.map((s) => {
          const sc = (st.assessments || []).filter((a) => a.studentName === s.name);
          const avg = sc.length ? Math.round(sc.reduce((t, x) => t + Number(x.score || 0), 0) / sc.length) : 80;
          const pred = avg >= 88 ? "Sangat Baik (SB)" : avg >= 78 ? "Baik (BSH)" : avg >= 75 ? "Cukup (MB)" : "Perlu Bimbingan (BB)";
          const best = sc.slice().sort((a, b) => Number(b.score) - Number(a.score))[0];
          const desc = `Ananda ${s.name} menunjukkan capaian ${pred} pada mata pelajaran Bahasa Indonesia${best ? ` terutama materi ${best.title}` : ""}.`;
          return [s.nisn || "", s.name, s.classGroup || "", avg, pred, desc];
        })
      ];
    };

    const render = (m) => {
      const rows = buildCsvRows();
      const preview = rows.slice(0, 6);
      m.innerHTML = `
        <h3>Ekspor CSV Siap Unggah Dapodik &amp; e-Rapor</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Pilih jenis berkas CSV UTF-8 lengkap pemetaan NISN, Rombel, Rerata Nilai, Deskripsi e-Rapor, atau Rekap Presensi.</p>
        <div class="form-grid cols-2">
          <label class="field">Jenis Format CSV
            <select id="csv-mode">
              <option value="erapor" ${mode === "erapor" ? "selected" : ""}>Nilai &amp; Deskripsi Capaian e-Rapor</option>
              <option value="presensi" ${mode === "presensi" ? "selected" : ""}>Rekap Kehadiran Dapodik (H/S/I/A)</option>
              <option value="siswa" ${mode === "siswa" ? "selected" : ""}>Master Data Siswa (NISN &amp; Rombel)</option>
            </select>
          </label>
          <label class="field">Pemisah Kolom CSV
            <select id="csv-sep">
              <option value=";" ${sep === ";" ? "selected" : ""}>Titik Koma ( ; ) — Excel Indonesia</option>
              <option value="," ${sep === "," ? "selected" : ""}>Koma ( , ) — Standar Internasional</option>
            </select>
          </label>
        </div>
        <div class="dl-table-wrap" style="max-height:34vh;">
          <table class="dl-table">
            <thead><tr>${preview[0].map((c) => `<th>${esc(c)}</th>`).join("")}</tr></thead>
            <tbody>${preview.slice(1).map((r) => `<tr>${r.map((c) => `<td style="font-size:0.74rem;">${esc(c)}</td>`).join("")}</tr>`).join("")}</tbody>
          </table>
        </div>
        <div class="card-row">
          <button type="button" class="btn btn-outline btn-sm" id="csv-close">Tutup</button>
          <button type="button" class="btn btn-primary btn-sm" id="csv-dl">Unduh File .CSV (${rows.length - 1} Baris)</button>
        </div>`;

      m.querySelector("#csv-mode").addEventListener("change", (ev) => { mode = ev.target.value; render(m); });
      m.querySelector("#csv-sep").addEventListener("change", (ev) => { sep = ev.target.value; render(m); });
      m.querySelector("#csv-close").addEventListener("click", bridge.closeModal);
      m.querySelector("#csv-dl").addEventListener("click", () => {
        const csvText = "\ufeff" + rows.map((r) => r.map(csvEscape).join(sep)).join("\r\n");
        const blob = new Blob([csvText], { type: "text/csv;charset=utf-8;" });
        const url = URL.createObjectURL(blob);
        const a = document.createElement("a");
        a.href = url;
        a.download = `SiAdmin_${mode}_Dapodik_eRapor_${new Date().toISOString().slice(0, 10)}.csv`;
        a.click();
        setTimeout(() => URL.revokeObjectURL(url), 1000);
        bridge.toast(`CSV ${mode.toUpperCase()} (${rows.length - 1} data) diunduh!`);
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8P. MODE PRESENTASI MENGAJAR LAYAR PENUH (SLIDE / FOCUS MODE) ==================== */
  function openPresentationModeModal(defaultDevice) {
    const bridge = B();
    const st = bridge.getState();
    const moduls = (st.devices || []).filter((d) => d.category === "Modul Ajar");
    let selMod = (defaultDevice && defaultDevice.category === "Modul Ajar") ? defaultDevice : (moduls.find((d) => Number(d.grade) === Number(st.selectedGrade)) || moduls[0]);
    if (!selMod) { bridge.toast("Belum ada Modul Ajar."); return; }
    let slideIdx = 0;
    let timerSec = 0;
    let timerId = null;

    const buildSlides = (mod) => {
      const txt = String(mod.fullText || mod.notes || "");
      const blocks = txt.split(/\n{2,}/).map((b) => b.trim()).filter(Boolean);
      return [
        { tag: `SLIDE 1 / 4 • IDENTITAS & TUJUAN`, title: mod.title, body: `${mod.bab || ""} • Kelas ${mod.grade} • Elemen: ${mod.element || "Menyimak/Membaca/Menulis"}\nAlokasi Waktu: ${Number(mod.jp || 12)} JP (${mod.semester || "Kurikulum Merdeka"}).\n\n${blocks[0] || mod.notes || ""}` },
        { tag: `SLIDE 2 / 4 • PEMANTIK & MINDFUL LEARNING`, title: `Apersepsi & Pertanyaan Pemantik`, body: blocks[1] || "Ajak peserta didik mengamati fenomena nyata terkait materi, bernapas tenang (Mindful), dan menyampaikan pengalaman awal secara lisan." },
        { tag: `SLIDE 3 / 4 • INTI & MEANINGFUL LEARNING`, title: `Eksplorasi Konsep & Kerja Kelompok`, body: blocks[2] || "Siswa menganalisis teks/model secara berkelompok, menyusun peta gagasan, dan mendiskusikan temuan berbasis bukti." },
        { tag: `SLIDE 4 / 4 • JOYFUL REFLECTION & ASESMEN`, title: `Presentasi, Refleksi & Tindak Lanjut`, body: blocks[3] || "Setiap kelompok mempresentasikan karya/simpulan singkat, menulis refleksi 1 kalimat pencapaian hari ini, dan mengonfirmasi tugas rumah." }
      ];
    };

    const fmtSec = (sec) => `${String(Math.floor(sec / 60)).padStart(2, "0")}:${String(sec % 60).padStart(2, "0")}`;

    const render = (m) => {
      const slides = buildSlides(selMod);
      slideIdx = Math.max(0, Math.min(slides.length - 1, slideIdx));
      const cur = slides[slideIdx];
      m.innerHTML = `
        <div class="card-row">
          <select id="pres-mod" style="max-width:260px;">${moduls.map((md) => `<option value="${esc(md.id)}" ${md.id === selMod.id ? "selected" : ""}>${esc(md.code)} (Kls ${md.grade}) — ${esc(md.title.slice(0, 34))}</option>`).join("")}</select>
          <div style="display:flex;gap:6px;flex-wrap:wrap;align-items:center;">
            <span class="badge badge-ready" id="pres-timer-lbl">${timerSec > 0 ? "Timer: " + fmtSec(timerSec) : "Timer Siap"}</span>
            <button type="button" class="btn btn-outline btn-sm" id="pres-t5">5m</button>
            <button type="button" class="btn btn-outline btn-sm" id="pres-t15">15m</button>
            <button type="button" class="btn btn-primary btn-sm" id="pres-fs">Layar Penuh LCD</button>
          </div>
        </div>
        <div id="pres-stage" style="background:linear-gradient(145deg,#071422,#0f2634);color:#f8fafc;border:1px solid rgba(94,234,212,0.38);border-radius:20px;padding:24px 22px;min-height:240px;display:flex;flex-direction:column;justify-content:center;gap:12px;">
          <span style="font-size:0.74rem;letter-spacing:0.12em;font-weight:800;color:#5eead4;">${esc(cur.tag)}</span>
          <h2 style="margin:0;font-size:1.45rem;line-height:1.25;color:#ffffff;">${esc(cur.title)}</h2>
          <p style="margin:0;font-size:1rem;line-height:1.62;color:#dbeafe;white-space:pre-line;">${esc(cur.body)}</p>
        </div>
        <div class="card-row">
          <div style="display:flex;gap:6px;">
            <button type="button" class="btn btn-outline btn-sm" id="pres-prev" ${slideIdx === 0 ? "disabled" : ""}>&larr; Sebelumnya</button>
            <button type="button" class="btn btn-primary btn-sm" id="pres-next" ${slideIdx === slides.length - 1 ? "disabled" : ""}>Berikutnya &rarr;</button>
          </div>
          <button type="button" class="btn btn-outline btn-sm" id="pres-close">Tutup</button>
        </div>`;

      const startTimer = (mins) => {
        if (timerId) clearInterval(timerId);
        timerSec = mins * 60;
        const lbl = m.querySelector("#pres-timer-lbl");
        if (lbl) lbl.textContent = "Timer: " + fmtSec(timerSec);
        timerId = setInterval(() => {
          timerSec--;
          const l2 = m.querySelector("#pres-timer-lbl");
          if (!l2) { clearInterval(timerId); return; }
          if (timerSec <= 0) {
            clearInterval(timerId);
            l2.textContent = "Waktu Selesai!";
            bridge.toast("Waktu aktivitas slide selesai!");
          } else l2.textContent = "Timer: " + fmtSec(timerSec);
        }, 1000);
      };

      m.querySelector("#pres-mod").addEventListener("change", (ev) => {
        const found = moduls.find((x) => x.id === ev.target.value);
        if (found) { selMod = found; slideIdx = 0; render(m); }
      });
      m.querySelector("#pres-t5").addEventListener("click", () => startTimer(5));
      m.querySelector("#pres-t15").addEventListener("click", () => startTimer(15));
      m.querySelector("#pres-prev").addEventListener("click", () => { slideIdx = Math.max(0, slideIdx - 1); render(m); });
      m.querySelector("#pres-next").addEventListener("click", () => { slideIdx = Math.min(slides.length - 1, slideIdx + 1); render(m); });
      m.querySelector("#pres-fs").addEventListener("click", () => {
        const stage = m.querySelector("#pres-stage");
        if (stage && stage.requestFullscreen) stage.requestFullscreen().catch(() => {});
      });
      m.querySelector("#pres-close").addEventListener("click", () => {
        if (timerId) clearInterval(timerId);
        bridge.closeModal();
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8Q. GENERATOR SOAL URAIAN / HOTS + RUBRIK OTOMATIS ==================== */
  function openHotsEssayModal(defaultGrade, defaultCode) {
    const bridge = B();
    const st = bridge.getState();
    const qb = (window.SIADMIN_DEEP_LEARNING && window.SIADMIN_DEEP_LEARNING.questionBank) || { pg: [], esai: [] };
    let grade = Number(defaultGrade || st.selectedGrade || 7);
    let modCode = defaultCode || "SEMUA";

    const buildHotsRows = () => {
      const list = (qb.esai || []).filter((e) => Number(e.grade) === grade && (modCode === "SEMUA" || e.code === modCode));
      return list.map((e, idx) => {
        const modDoc = (st.devices || []).find((d) => d.code === e.code);
        const excerpt = String(modDoc?.notes || modDoc?.bab || e.bab).slice(0, 120);
        return {
          no: idx + 1,
          code: e.code,
          bab: e.bab,
          q: e.q,
          stimulus: `Konteks ${e.bab}: ${excerpt}`,
          rubrik: "Skor 4: Gagasan kritis & bukti tekstual sangat lengkap sesuai EYD V; Skor 3: Tepat & runtut; Skor 2: Cukup relevan; Skor 1: Perlu bimbingan."
        };
      });
    };

    const render = (m) => {
      const modCodes = ["SEMUA", ...new Set((qb.esai || []).filter((x) => Number(x.grade) === grade).map((x) => x.code))];
      const rows = buildHotsRows();
      m.innerHTML = `
        <h3>Generator Soal Uraian / HOTS + Kunci Rubrik (Kelas ${grade})</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">33 Soal Esai/Uraian HOTS nyata dari 18 Modul Ajar lengkap stimulus teks &amp; rubrik penskoran AKM/ANBK.</p>
        <div class="form-grid cols-2">
          <label class="field">Kelas
            <select id="ho-grade">${[7, 8, 9].map((g) => `<option value="${g}" ${grade === g ? "selected" : ""}>Kelas ${g}</option>`).join("")}</select>
          </label>
          <label class="field">Modul / Bab
            <select id="ho-mod">${modCodes.map((c) => `<option value="${esc(c)}" ${modCode === c ? "selected" : ""}>${c === "SEMUA" ? "Semua Bab (" + rows.length + " Soal)" : c}</option>`).join("")}</select>
          </label>
        </div>
        <div class="item-list" style="max-height:42vh;">
          ${rows.map((r) => `
            <div class="item-card">
              <div class="card-row"><span class="badge">${esc(r.code)} • HOTS #${r.no}</span><span class="badge badge-ready">L3 Penalaran</span></div>
              <p style="font-size:0.74rem;color:var(--text-muted);"><em>${esc(r.stimulus)}</em></p>
              <strong style="font-size:0.82rem;">${esc(r.q)}</strong>
              <p style="font-size:0.73rem;margin-top:4px;color:#7FD1AE;"><strong>Rubrik:</strong> ${esc(r.rubrik)}</p>
            </div>`).join("") || `<div class="empty-state"><p>Tidak ada soal esai pada filter ini.</p></div>`}
        </div>
        <div class="card-row" style="flex-wrap:wrap;">
          <button type="button" class="btn btn-outline btn-sm" id="ho-close">Tutup</button>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-outline btn-sm" id="ho-xlsx">Ekspor Excel (.xlsx)</button>
            <button type="button" class="btn btn-outline btn-sm" id="ho-doc">Unduh Word (.doc)</button>
            <button type="button" class="btn btn-primary btn-sm" id="ho-print">Cetak HOTS + Rubrik PDF</button>
          </div>
        </div>`;

      m.querySelector("#ho-grade").addEventListener("change", (ev) => { grade = Number(ev.target.value); modCode = "SEMUA"; render(m); });
      m.querySelector("#ho-mod").addEventListener("change", (ev) => { modCode = ev.target.value; render(m); });
      m.querySelector("#ho-close").addEventListener("click", bridge.closeModal);
      m.querySelector("#ho-print").addEventListener("click", () => {
        const trs = rows.map((r) => `<tr><td>${r.no}</td><td>${esc(r.code)}</td><td><em>${esc(r.stimulus)}</em><br><strong>${esc(r.q)}</strong></td><td style="font-size:10px;">${esc(r.rubrik)}</td></tr>`).join("");
        bridge.print(
          `SOAL URAIAN / HOTS AKM & RUBRIK PENSKORAN — KELAS ${grade} (${modCode})`,
          `<table class="print-table"><thead><tr><th>No</th><th>Modul</th><th>Stimulus &amp; Pertanyaan HOTS</th><th>Pedoman / Rubrik Penskoran</th></tr></thead><tbody>${trs}</tbody></table>`
        );
      });
      m.querySelector("#ho-doc").addEventListener("click", () => {
        const p = st.profile;
        const yr = new Date().getFullYear();
        const trs = rows.map((r) => `<tr><td>${r.no}</td><td>${esc(r.code)}</td><td><em>${esc(r.stimulus)}</em><br><strong>${esc(r.q)}</strong></td><td>${esc(r.rubrik)}</td></tr>`).join("");
        const docHtml = `<!DOCTYPE html><html><head><meta charset="utf-8"><style>body{font-family:'Times New Roman',serif;font-size:11pt;margin:1.2cm;}table{width:100%;border-collapse:collapse;}th,td{border:1px solid #334155;padding:5px 7px;vertical-align:top;text-align:left;}th{background:#f1f5f9;}</style></head><body>` +
          `<h3>SOAL URAIAN HOTS &amp; RUBRIK PENSKORAN — KELAS ${grade} (${esc(p.schoolName)})</h3>` +
          `<table><thead><tr><th>No</th><th>Modul</th><th>Stimulus &amp; Soal HOTS</th><th>Rubrik Skor 1–4</th></tr></thead><tbody>${trs}</tbody></table>` +
          `<p style="margin-top:12px;font-size:9pt;color:#475569;">${bridge.appName} by ${bridge.developer} @${yr} • v${bridge.version} • Waktu Unduh: ${bridge.nowStampId()}</p></body></html>`;
        const blob = new Blob(["\ufeff" + docHtml], { type: "application/msword" });
        const url = URL.createObjectURL(blob);
        const a = document.createElement("a");
        a.href = url;
        a.download = `Soal_Uraian_HOTS_Kls${grade}_${modCode}.doc`;
        a.click();
        setTimeout(() => URL.revokeObjectURL(url), 1000);
        bridge.toast(`Word (.doc) Soal HOTS Kelas ${grade} diunduh.`);
      });
      m.querySelector("#ho-xlsx").addEventListener("click", async () => {
        await bridge.loadScriptOnce("lib/xlsx.full.min.js");
        const XLSX = window.XLSX;
        if (!XLSX) return;
        const aoa = [
          [`BANK SOAL URAIAN / HOTS BAHASA INDONESIA KELAS ${grade} (${modCode})`],
          [`${st.profile.schoolName} • TP ${st.profile.academicYear}`],
          [],
          ["No", "Kode Modul", "Bab", "Stimulus", "Pertanyaan Uraian HOTS", "Rubrik Penskoran"],
          ...rows.map((r) => [r.no, r.code, r.bab, r.stimulus, r.q, r.rubrik]),
          [],
          [`SiAdmin BI SMP by Ilyas Auliya Alqarany @${new Date().getFullYear()} • v${bridge.version}`, "", "", "", "", `Waktu Unduh: ${bridge.nowStampId()}`]
        ];
        const wb = XLSX.utils.book_new();
        XLSX.utils.book_append_sheet(wb, XLSX.utils.aoa_to_sheet(aoa), `HOTS Kls ${grade}`);
        XLSX.writeFile(wb, `Soal_Uraian_HOTS_Kls${grade}_${modCode}.xlsx`);
        bridge.toast("Excel Soal Uraian HOTS diunduh.");
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8R. KARTU ABSENSI KELAS BULANAN 1–31 (PDF & EXCEL) ==================== */
  function openMonthlyAttendanceSheetModal() {
    const bridge = B();
    const st = bridge.getState();
    const groups = ["SEMUA", ...new Set((st.students || []).map((s) => s.classGroup).filter(Boolean)).values()];
    let selGrp = "SEMUA";
    let selMonth = new Date().toISOString().slice(0, 7); // YYYY-MM

    const render = (m) => {
      const students = (st.students || []).filter((s) => selGrp === "SEMUA" || s.classGroup === selGrp);
      const days = Array.from({ length: 31 }, (_, i) => i + 1);
      const rows = students.map((s, idx) => {
        let H = 0, S = 0, I = 0, A = 0;
        const cols = days.map((d) => {
          const iso = `${selMonth}-${String(d).padStart(2, "0")}`;
          const code = (st.attendance && st.attendance[iso] && st.attendance[iso][s.id]) || "";
          if (code === "H") H++; else if (code === "S") S++; else if (code === "I") I++; else if (code === "A") A++;
          return code;
        });
        const recDays = H + S + I + A;
        const pct = recDays > 0 ? Math.round((H / recDays) * 100) : 100;
        const warn = pct < 85 || A >= 2;
        return { no: idx + 1, stu: s, cols, H, S, I, A, pct, warn };
      });
      const warnList = rows.filter((r) => r.warn);

      m.innerHTML = `
        <h3>Kartu Hadir / Absensi Kelas Bulanan (Tgl 1–31)</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Cetak daftar hadir bulanan (Landscape A4), pantau syarat ketuntasan <strong>&ge;85%</strong>, atau cetak <strong>Surat Pembinaan Wali Murid</strong> (${warnList.length} perlu perhatian).</p>
        <div class="form-grid cols-2">
          <label class="field">Filter Rombel
            <select id="att-m-grp">${groups.map((g) => `<option value="${esc(g)}" ${selGrp === g ? "selected" : ""}>${esc(g)}</option>`).join("")}</select>
          </label>
          <label class="field">Bulan &amp; Tahun
            <input type="month" id="att-m-ym" value="${esc(selMonth)}" />
          </label>
        </div>
        <div class="dl-table-wrap" style="max-height:38vh;">
          <table class="dl-table">
            <thead><tr><th>No</th><th>Nama Siswa</th><th>Rombel</th><th>H / S / I / A</th><th>% Hadir &amp; Syarat (&ge;85%)</th></tr></thead>
            <tbody>
              ${rows.map((r) => `<tr><td>${r.no}</td><td><strong>${esc(r.stu.name)}</strong></td><td>${esc(r.stu.classGroup)}</td><td>${r.H} / ${r.S} / ${r.I} / ${r.A}</td><td><span class="badge ${r.warn ? "badge-danger" : "badge-ready"}">${r.pct}% • ${r.warn ? "Perlu Pembinaan" : "Memenuhi"}</span></td></tr>`).join("") || `<tr><td colspan="5">Tidak ada siswa.</td></tr>`}
            </tbody>
          </table>
        </div>
        <div class="card-row" style="flex-wrap:wrap;">
          <button type="button" class="btn btn-outline btn-sm" id="att-m-close">Tutup</button>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-outline btn-sm" id="att-m-surat" style="color:#FCA5A5;border-color:#FCA5A5;">Surat Pembinaan Wali PDF</button>
            <button type="button" class="btn btn-outline btn-sm" id="att-m-xlsx">Ekspor Excel 1–31 (.xlsx)</button>
            <button type="button" class="btn btn-primary btn-sm" id="att-m-print">Cetak Kartu Hadir 1–31 PDF</button>
          </div>
        </div>`;

      m.querySelector("#att-m-grp").addEventListener("change", (ev) => { selGrp = ev.target.value; render(m); });
      m.querySelector("#att-m-ym").addEventListener("change", (ev) => { selMonth = ev.target.value || selMonth; render(m); });
      m.querySelector("#att-m-close").addEventListener("click", bridge.closeModal);
      m.querySelector("#att-m-surat").addEventListener("click", () => {
        const targets = warnList.length ? warnList : rows.slice(0, 1);
        if (!targets.length) { bridge.toast("Tidak ada data siswa."); return; }
        const p = st.profile;
        const lettersHtml = targets.map((r) => `
          <div style="padding:8px 0;page-break-after:always;">
            <p style="font-size:11px;">Nomor: 421.3/BK-BI/${new Date().getFullYear()}<br>Perihal: <strong>Pemberitahuan &amp; Pembinaan Kehadiran Siswa</strong></p>
            <p style="font-size:11.5px;line-height:1.6;">Kepada Yth. Orang Tua / Wali Murid dari <strong>${esc(r.stu.name)}</strong> (Kelas ${esc(r.stu.classGroup)}),<br>di Tempat.</p>
            <p style="font-size:11.5px;line-height:1.6;">Dengan hormat, berdasarkan rekap absensi bulan <strong>${esc(selMonth)}</strong> di ${esc(p.schoolName)}, kehadiran ananda tercatat <strong>${r.pct}%</strong> (Hadir: ${r.H}, Sakit: ${r.S}, Izin: ${r.I}, Alpha: ${r.A}) di bawah batas syarat ketuntasan minimal <strong>85%</strong>. Kami mengharap kehadiran Bapak/Ibu Wali Murid untuk konsultasi pembinaan bersama guru mata pelajaran &amp; wali kelas demi kelancaran belajar siswa.</p>
          </div>`).join("");
        bridge.print(`SURAT PEMBINAAN KEHADIRAN WALI MURID (${selMonth})`, lettersHtml);
      });
      m.querySelector("#att-m-print").addEventListener("click", () => {
        const hdrDays = days.map((d) => `<th style="font-size:8px;padding:2px;text-align:center;">${d}</th>`).join("");
        const trs = rows.map((r) => `<tr><td>${r.no}</td><td style="white-space:nowrap;">${esc(r.stu.name)}</td>${r.cols.map((c) => `<td style="font-size:8px;padding:2px;text-align:center;">${esc(c)}</td>`).join("")}<td style="text-align:center;">${r.H}</td><td style="text-align:center;">${r.S}</td><td style="text-align:center;">${r.I}</td><td style="text-align:center;">${r.A}</td></tr>`).join("");
        bridge.print(
          `DAFTAR HADIR SISWA BULANAN (${selMonth}) — ROMBEL ${selGrp}`,
          `<table class="print-table"><thead><tr><th>No</th><th>Nama Siswa</th>${hdrDays}<th>H</th><th>S</th><th>I</th><th>A</th></tr></thead><tbody>${trs}</tbody></table>`,
          true
        );
      });
      m.querySelector("#att-m-xlsx").addEventListener("click", async () => {
        await bridge.loadScriptOnce("lib/xlsx.full.min.js");
        const XLSX = window.XLSX;
        if (!XLSX) return;
        const aoa = [
          [`DAFTAR HADIR BULANAN (${selMonth}) — ROMBEL ${selGrp}`],
          [st.profile.schoolName + " • TP " + st.profile.academicYear],
          [],
          ["No", "NISN", "Nama Siswa", "Rombel", ...days.map((d) => String(d)), "H", "S", "I", "A"],
          ...rows.map((r) => [r.no, r.stu.nisn || "", r.stu.name, r.stu.classGroup, ...r.cols, r.H, r.S, r.I, r.A]),
          [],
          [`SiAdmin BI SMP by Ilyas Auliya Alqarany @${new Date().getFullYear()} • v${bridge.version}`, "", "", "", `Waktu Unduh: ${bridge.nowStampId()}`]
        ];
        const wb = XLSX.utils.book_new();
        XLSX.utils.book_append_sheet(wb, XLSX.utils.aoa_to_sheet(aoa), `Absensi ${selMonth}`);
        XLSX.writeFile(wb, `Absensi_Bulanan_${selMonth}_${selGrp}.xlsx`);
        bridge.toast(`Excel Absensi 1–31 (${selMonth}) diunduh.`);
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8S. KARTU SAKU FLASHCARD MAJAS, IDIOM & EYD V (A4 PDF) ==================== */
  function openLiteraryFlashcardsModal(defaultDeck) {
    const bridge = B();
    let deck = defaultDeck === "eyd" ? "eyd" : "majas"; // majas | eyd
    const MAJAS_CARDS = [
      { front: "Metafora", sub: "Majas Perbandingan", back: "Menyamakan sesuatu secara langsung (cth: Raja siang mulai tenggelam)." },
      { front: "Personifikasi", sub: "Majas Perbandingan", back: "Memberi sifat manusia pada benda mati/alam (cth: Angin malam berbisik)." },
      { front: "Simile / Asosiasi", sub: "Majas Perbandingan", back: "Perbandingan berkait kata bagai, seperti, laksana." },
      { front: "Hiperbola", sub: "Majas Penegasan", back: "Melebih-lebihkan kenyataan untuk efek emosional." },
      { front: "Litotes", sub: "Majas Pertentangan", back: "Merendahkan diri secara santun (cth: Mampir ke gubuk sederhana kami)." },
      { front: "Ironi", sub: "Majas Sindiran", back: "Sindiran halus menyatakan kebalikan maksud sebenarnya." },
      { front: "Banting Tulang", sub: "Idiom / Ungkapan", back: "Bekerja keras dengan sekuat tenaga." },
      { front: "Kepala Dingin", sub: "Idiom / Ungkapan", back: "Tenang, sabar & rasional menghadapi masalah." }
    ];
    const EYD_CARDS = [
      { front: "apotek / apotik", sub: "EYD V Kata Baku", back: "Bentuk Baku: APOTEK" },
      { front: "aktif / aktip", sub: "EYD V Kata Baku", back: "Bentuk Baku: AKTIF" },
      { front: "analisis / analisa", sub: "EYD V Kata Baku", back: "Bentuk Baku: ANALISIS" },
      { front: "izin / ijin", sub: "EYD V Kata Baku", back: "Bentuk Baku: IZIN" },
      { front: "jadwal / jadual", sub: "EYD V Kata Baku", back: "Bentuk Baku: JADWAL" },
      { front: "karier / karir", sub: "EYD V Kata Baku", back: "Bentuk Baku: KARIER" },
      { front: "praktik / praktek", sub: "EYD V Kata Baku", back: "Bentuk Baku: PRAKTIK" },
      { front: "risiko / resiko", sub: "EYD V Kata Baku", back: "Bentuk Baku: RISIKO" }
    ];

    const render = (m) => {
      const cards = deck === "eyd" ? EYD_CARDS : MAJAS_CARDS;
      m.innerHTML = `
        <h3>Kartu Saku / Flashcard Belajar Bahasa Indonesia (A4)</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Cetak kartu saku bergunting untuk permainan kelompok <em>Joyful Learning</em> di kelas.</p>
        <div class="h-scroll" style="margin-bottom:8px;">
          <button type="button" class="chip ${deck === "majas" ? "active" : ""}" id="fc-majas">Kartu Majas &amp; Idiom (${MAJAS_CARDS.length})</button>
          <button type="button" class="chip ${deck === "eyd" ? "active" : ""}" id="fc-eyd">Kartu EYD V Kata Baku (${EYD_CARDS.length})</button>
        </div>
        <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));gap:8px;max-height:42vh;overflow-y:auto;">
          ${cards.map((c) => `
            <div class="item-card" style="border-style:dashed;border-color:#5EEAD4;">
              <span class="badge badge-ready">${esc(c.sub)}</span>
              <h4 style="margin:4px 0;">${esc(c.front)}</h4>
              <p style="font-size:0.76rem;">${esc(c.back)}</p>
            </div>`).join("")}
        </div>
        <div class="card-row">
          <button type="button" class="btn btn-outline btn-sm" id="fc-close">Tutup</button>
          <button type="button" class="btn btn-primary btn-sm" id="fc-print">Cetak Kartu Saku Siap Gunting A4 PDF</button>
        </div>`;

      m.querySelector("#fc-majas").addEventListener("click", () => { deck = "majas"; render(m); });
      m.querySelector("#fc-eyd").addEventListener("click", () => { deck = "eyd"; render(m); });
      m.querySelector("#fc-close").addEventListener("click", bridge.closeModal);
      m.querySelector("#fc-print").addEventListener("click", () => {
        const grid = cards.map((c, idx) => `
          <div style="border:2px dashed #1B365D;border-radius:8px;padding:10px;background:#fdfbf5;page-break-inside:avoid;">
            <div style="font-size:9px;font-weight:700;color:#0f766e;">KARTU #${idx + 1} • ${esc(c.sub.toUpperCase())}</div>
            <div style="font-size:15px;font-weight:700;color:#1B365D;margin:6px 0;">${esc(c.front)}</div>
            <div style="border-top:1px dotted #94a3b8;padding-top:5px;font-size:11px;color:#334155;">${esc(c.back)}</div>
          </div>`).join("");
        bridge.print(
          `KARTU SAKU FLASHCARD (${deck === "eyd" ? "EYD V KATA BAKU" : "MAJAS & IDIOM"}) — SIAP GUNTING`,
          `<div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">${grid}</div>`
        );
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8T. GENERATOR LKPD INTERAKTIF QR & MODE SISWA (?mode=lkpd) ==================== */
  function openInteractiveLkpdStudentPortal(modCodeParam) {
    const bridge = B();
    const st = bridge.getState();
    const qb = (window.SIADMIN_DEEP_LEARNING && window.SIADMIN_DEEP_LEARNING.questionBank) || { pg: [], esai: [] };
    const moduls = (st.devices || []).filter((d) => d.category === "Modul Ajar");
    const mod = moduls.find((d) => d.code === modCodeParam) || moduls[0];
    if (!mod) return;
    const pgList = (qb.pg || []).filter((q) => q.code === mod.code).slice(0, 5);
    const esItem = (qb.esai || []).find((e) => e.code === mod.code);

    bridge.openModal(`
      <div class="card-row"><span class="badge badge-ready">LKPD INTERAKTIF SISWA • ${esc(mod.code)}</span><span class="badge">Kelas ${mod.grade}</span></div>
      <h3>${esc(mod.title)}</h3>
      <p style="font-size:0.78rem;color:var(--text-muted);">${esc(mod.bab || "")} • ${esc(st.profile.schoolName)} • Guru: ${esc(st.profile.teacherName)}</p>
      <div class="item-card" style="font-size:0.78rem;">
        <strong>Ringkasan Materi &amp; Tujuan Pembelajaran</strong>
        <p style="margin-top:4px;white-space:pre-line;">${esc((mod.notes || mod.fullText || "").slice(0, 320))}</p>
      </div>
      <form id="f-lkpd-stu" class="form-grid" style="max-height:44vh;overflow-y:auto;">
        <div class="form-grid cols-2">
          <label class="field">Nama Siswa<input name="stuName" required placeholder="Tulis nama lengkap..." /></label>
          <label class="field">Kelas / Rombel<input name="stuCls" required value="${mod.grade === 9 ? "IX-A" : mod.grade === 8 ? "VIII-A" : "VII-A"}" /></label>
        </div>
        ${pgList.map((q, i) => `
          <div class="item-card">
            <strong style="font-size:0.8rem;">${i + 1}. ${esc(q.q)}</strong>
            ${q.opts.map((o, oi) => `<label style="display:flex;gap:6px;align-items:flex-start;font-size:0.76rem;margin-top:3px;"><input type="radio" name="lp_${i}" value="${oi}" required style="width:auto;margin-top:3px;" /><span>${String.fromCharCode(65 + oi)}. ${esc(o)}</span></label>`).join("")}
          </div>`).join("")}
        ${esItem ? `<label class="field">Tugas Uraian: ${esc(esItem.q)}<textarea name="essayAns" rows="3" required placeholder="Tulis jawabanmu sesuai EYD V..."></textarea></label>` : ""}
        <div id="lkpd-stu-res"></div>
        <div class="card-row">
          <button type="submit" class="btn btn-primary btn-sm">Periksa &amp; Unduh Bukti LKPD</button>
          <button type="button" class="btn btn-outline btn-sm" id="lp-exit">Keluar ke Aplikasi</button>
        </div>
      </form>`, (m) => {
      m.querySelector("#lp-exit").addEventListener("click", () => {
        bridge.closeModal();
        window.history.replaceState({}, "", window.location.pathname);
      });
      m.querySelector("#f-lkpd-stu").addEventListener("submit", (ev) => {
        ev.preventDefault();
        const fd = new FormData(ev.target);
        const sName = String(fd.get("stuName") || "").trim();
        const sCls = String(fd.get("stuCls") || "").trim();
        let ok = 0;
        pgList.forEach((q, i) => { if (Number(fd.get(`lp_${i}`)) === Number(q.ans)) ok++; });
        const score = pgList.length ? Math.round((ok / pgList.length) * 100) : 100;
        const ess = String(fd.get("essayAns") || "").trim();
        m.querySelector("#lkpd-stu-res").innerHTML = `<div class="badge badge-ready" style="font-size:0.86rem;padding:8px;">Skor Pilihan Ganda: ${score} (${ok}/${pgList.length} benar) — Bukti siap dikirim ke guru!</div>`;
        if (score >= 80) launchConfetti();
        bridge.print(
          `BUKTI PENGERJAAN LKPD INTERAKTIF — ${mod.code}`,
          `<p><strong>Nama Siswa:</strong> ${esc(sName)} • <strong>Kelas:</strong> ${esc(sCls)} • <strong>Modul:</strong> ${esc(mod.title)}</p>
           <p><strong>Skor PG Otomatis:</strong> ${score} (${ok}/${pgList.length} benar)</p>
           ${esItem ? `<p><strong>Soal Uraian:</strong> ${esc(esItem.q)}<br><strong>Jawaban Siswa:</strong> ${esc(ess)}</p>` : ""}`
        );
      });
    }, { wide: true });
  }

  function openInteractiveLkpdModal(defaultGrade, defaultCode) {
    const bridge = B();
    const st = bridge.getState();
    const moduls = (st.devices || []).filter((d) => d.category === "Modul Ajar");
    let grade = Number(defaultGrade || st.selectedGrade || 7);
    let selCode = defaultCode || (moduls.find((d) => Number(d.grade) === grade) || moduls[0])?.code || "MA-7.1";

    const render = async (m) => {
      const gradeMods = moduls.filter((d) => Number(d.grade) === grade);
      if (!gradeMods.some((d) => d.code === selCode) && gradeMods[0]) selCode = gradeMods[0].code;
      const base = window.location.href.split("?")[0];
      const lkpdUrl = `${base}?mode=lkpd&mod=${encodeURIComponent(selCode)}`;

      m.innerHTML = `
        <h3>Generator LKPD Interaktif Siswa (Link &amp; QR Code)</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Bagikan QR Code atau tautan ke grup kelas agar siswa mengerjakan latihan modul langsung di HP dan mengunduh bukti skornya.</p>
        <div class="form-grid cols-2">
          <label class="field">Kelas
            <select id="lk-grade">${[7, 8, 9].map((g) => `<option value="${g}" ${grade === g ? "selected" : ""}>Kelas ${g}</option>`).join("")}</select>
          </label>
          <label class="field">Pilih Modul Ajar
            <select id="lk-mod">${gradeMods.map((d) => `<option value="${esc(d.code)}" ${d.code === selCode ? "selected" : ""}>${esc(d.code)} — ${esc(d.title)}</option>`).join("")}</select>
          </label>
        </div>
        <div id="lk-qr-box" style="display:flex;justify-content:center;padding:12px;background:#ffffff;border-radius:14px;"></div>
        <input readonly value="${esc(lkpdUrl)}" style="font-size:0.74rem;font-family:'JetBrains Mono',monospace;" />
        <div class="card-row" style="flex-wrap:wrap;">
          <button type="button" class="btn btn-outline btn-sm" id="lk-copy">Salin Tautan</button>
          <button type="button" class="btn btn-primary btn-sm" id="lk-preview">Pratinjau Mode Siswa</button>
          <button type="button" class="btn btn-outline btn-sm" id="lk-close">Tutup</button>
        </div>`;

      m.querySelector("#lk-grade").addEventListener("change", (ev) => { grade = Number(ev.target.value); render(m); });
      m.querySelector("#lk-mod").addEventListener("change", (ev) => { selCode = ev.target.value; render(m); });
      m.querySelector("#lk-copy").addEventListener("click", () => {
        navigator.clipboard?.writeText(lkpdUrl).catch(() => {});
        bridge.toast("Tautan LKPD Interaktif disalin!");
      });
      m.querySelector("#lk-preview").addEventListener("click", () => openInteractiveLkpdStudentPortal(selCode));
      m.querySelector("#lk-close").addEventListener("click", bridge.closeModal);
      try {
        await bridge.loadScriptOnce("lib/qrcode.min.js");
        const box = m.querySelector("#lk-qr-box");
        box.innerHTML = "";
        if (window.QRCode) new window.QRCode(box, { text: lkpdUrl, width: 165, height: 165, colorDark: "#0E1B2E", colorLight: "#FFFFFF" });
      } catch (e) {}
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8U. REKAP SEMESTER GABUNGAN KE EXCEL 1-KLIK PER ROMBEL ==================== */
  function openSemesterRombelReportModal() {
    const bridge = B();
    const st = bridge.getState();
    const groups = ["SEMUA", ...new Set((st.students || []).map((s) => s.classGroup).filter(Boolean)).values()];
    let selGrp = "SEMUA";

    const buildRows = () => {
      const dates = Object.keys(st.attendance || {});
      return (st.students || []).filter((s) => selGrp === "SEMUA" || s.classGroup === selGrp).map((s, idx) => {
        const sc = (st.assessments || []).filter((a) => a.studentName === s.name);
        const avg = sc.length ? Math.round(sc.reduce((t, x) => t + Number(x.score || 0), 0) / sc.length) : 80;
        let H = 0, S = 0, I = 0, A = 0;
        dates.forEach((dk) => {
          const code = (st.attendance[dk] && st.attendance[dk][s.id]) || "";
          if (code === "H") H++; else if (code === "S") S++; else if (code === "I") I++; else if (code === "A") A++;
        });
        const pctAtt = (H + S + I + A) > 0 ? Math.round((H / (H + S + I + A)) * 100) : 100;
        const ex = (st.extras || []).filter((e) => (e.student || "").toLowerCase() === s.name.toLowerCase()).map((e) => `${e.activity} (${e.predicate})`).join(", ") || "Baik";
        const ach = (extra.achievements || []).filter((a) => a.studentName.toLowerCase() === s.name.toLowerCase()).length;
        const p5 = avg >= 88 ? "SB" : avg >= 78 ? "BSH" : avg >= 75 ? "MB" : "BB";
        return { no: idx + 1, stu: s, avg, H, S, I, A, pctAtt, ex, ach, p5 };
      });
    };

    const render = (m) => {
      const rows = buildRows();
      m.innerHTML = `
        <h3>Rekapitulasi Kehadiran &amp; Nilai Semesteran Gabungan (Serah Terima Wali Kelas)</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Gabungkan nilai BI, persentase presensi, ekskul, prestasi &amp; predikat P5 per rombel menjadi 1 berkas Excel/PDF siap serah terima wali kelas.</p>
        <label class="field">Pilih Rombel
          <select id="sr-grp">${groups.map((g) => `<option value="${esc(g)}" ${selGrp === g ? "selected" : ""}>${esc(g)}</option>`).join("")}</select>
        </label>
        <div class="dl-table-wrap" style="max-height:38vh;">
          <table class="dl-table">
            <thead><tr><th>No</th><th>Nama</th><th>Rombel</th><th>Rerata BI</th><th>P5</th><th>Hadir %</th><th>Ekskul</th></tr></thead>
            <tbody>
              ${rows.map((r) => `<tr><td>${r.no}</td><td><strong>${esc(r.stu.name)}</strong></td><td>${esc(r.stu.classGroup)}</td><td><strong>${r.avg}</strong></td><td><span class="badge badge-ready">${r.p5}</span></td><td>${r.pctAtt}%</td><td style="font-size:0.74rem;">${esc(r.ex)}</td></tr>`).join("")}
            </tbody>
          </table>
        </div>
        <div class="card-row" style="flex-wrap:wrap;">
          <button type="button" class="btn btn-outline btn-sm" id="sr-close">Tutup</button>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-outline btn-sm" id="sr-print">Cetak Rekap Wali Kelas PDF</button>
            <button type="button" class="btn btn-primary btn-sm" id="sr-xlsx">Ekspor Raport_SiAdmin (.xlsx)</button>
          </div>
        </div>`;

      m.querySelector("#sr-grp").addEventListener("change", (ev) => { selGrp = ev.target.value; render(m); });
      m.querySelector("#sr-close").addEventListener("click", bridge.closeModal);
      m.querySelector("#sr-print").addEventListener("click", () => {
        const trs = rows.map((r) => `<tr><td>${r.no}</td><td>${esc(r.stu.nisn || "-")}</td><td>${esc(r.stu.name)}</td><td>${esc(r.stu.classGroup)}</td><td><strong>${r.avg}</strong></td><td>${r.p5}</td><td>${r.pctAtt}% (H:${r.H} A:${r.A})</td><td>${esc(r.ex)}</td></tr>`).join("");
        bridge.print(
          `REKAP SEMESTERAN GABUNGAN SERAH TERIMA WALI KELAS — ${selGrp}`,
          `<table class="print-table"><thead><tr><th>No</th><th>NISN</th><th>Nama Siswa</th><th>Rombel</th><th>Rerata BI</th><th>P5</th><th>Presensi</th><th>Ekskul</th></tr></thead><tbody>${trs}</tbody></table>`
        );
      });
      m.querySelector("#sr-xlsx").addEventListener("click", async () => {
        await bridge.loadScriptOnce("lib/xlsx.full.min.js");
        const XLSX = window.XLSX;
        if (!XLSX) return;
        const p = st.profile;
        const aoa = [
          [`REKAP SEMESTERAN GABUNGAN BAHASA INDONESIA — ROMBEL ${selGrp}`],
          [`${p.schoolName} • TP ${p.academicYear} (${p.semester}) • Guru: ${p.teacherName}`],
          [],
          ["No", "NISN", "Nama Siswa", "Rombel", "Rerata BI", "Predikat P5", "Hadir", "Sakit", "Izin", "Alpha", "% Hadir", "Ekskul", "Jml Prestasi BI"],
          ...rows.map((r) => [r.no, r.stu.nisn || "", r.stu.name, r.stu.classGroup, r.avg, r.p5, r.H, r.S, r.I, r.A, `${r.pctAtt}%`, r.ex, r.ach]),
          [],
          [`SiAdmin BI SMP by Ilyas Auliya Alqarany @${new Date().getFullYear()} • v${bridge.version}`, "", "", "", "", "", "", "", "", "", "", "", `Waktu Unduh: ${bridge.nowStampId()}`]
        ];
        const wb = XLSX.utils.book_new();
        XLSX.utils.book_append_sheet(wb, XLSX.utils.aoa_to_sheet(aoa), `Raport ${selGrp}`);
        XLSX.writeFile(wb, `Raport_SiAdmin_${selGrp}_${new Date().toISOString().slice(0, 10)}.xlsx`);
        bridge.toast(`Excel Raport_SiAdmin (${selGrp}) berhasil diunduh!`);
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  /* ==================== 8V. BANK SOAL SASTRA DAERAH / KEARIFAN LOKAL MOJOKERTO ==================== */
  function openMojokertoLocalWisdomModal() {
    const bridge = B();
    const st = bridge.getState();
    let grade = Number(st.selectedGrade || 7);

    const LOCAL_PACKS = {
      7: {
        title: "Paket Kelas 7 — Teks Deskripsi: Pesona Candi Bajang Ratu & Petilasan Majapahit Trowulan",
        passage: "Menjelang senja di Trowulan, Kabupaten Mojokerto, gapura bata merah Candi Bajang Ratu menjulang anggun di tengah hamparan rumput hijau. Relief naga dan garis simetris pada kaki candi memperlihatkan kehalusan seni arsitektur era Kerajaan Majapahit. Angin semilir dari perbukitan Gondang membawa suasana teduh bagi para pelajar yang mengamati langsung warisan budaya leluhur.",
        pg: [
          { q: "Objek utama yang digambarkan pada teks deskripsi kearifan lokal Mojokerto di atas adalah...", opts: ["Pasar tradisional Gondang", "Candi Bajang Ratu di Trowulan", "Museum Gunung Penanggungan", "Pelabuhan Kuno Canggu"], ans: 1 },
          { q: "Kesan pencaindraan yang terasa pada kalimat 'angin semilir dari perbukitan Gondang membawa suasana teduh' adalah...", opts: ["Penglihatan", "Perabaan/perasaan suhu", "Pengecapan", "Pendengaran"], ans: 1 }
        ],
        esai: "Tulislah 1 paragraf teks deskripsi (4–5 kalimat) mengenai tempat bersejarah atau wisata alam di sekitar Kecamatan Gondang / Kabupaten Mojokerto!"
      },
      8: {
        title: "Paket Kelas 8 — Laporan Hasil Observasi: Ekosistem Agrowisata & Sungai Brantas–Pacet–Gondang",
        passage: "Wilayah lereng Gunung Welirang di Pacet hingga Gondang, Kabupaten Mojokerto, memiliki tutupan lahan subur seluas ribuan hektare dengan sistem terasering tradisional. Berdasarkan pengamatan lapang, kejernihan mata air pegunungan mendukung budidaya padi, tanaman hortikultura, serta ekowisata edukatif bagi siswa SMP Negeri 1 Gondang.",
        pg: [
          { q: "Ciri kebahasaan teks Laporan Hasil Observasi yang tampak pada kutipan di atas adalah penggunaan...", opts: ["Kalimat ajakan berjualan", "Data objektif dan istilah teknis (terasering, hortikultura)", "Majas hiperbola yang berlebihan", "Dialog antartokoh fiktif"], ans: 1 },
          { q: "Gagasan utama paragraf observasi Mojokerto tersebut adalah...", opts: ["Kekeringan di pusat kota", "Kesuburan lahan dan potensi mata air lereng Welirang untuk pertanian dan ekowisata", "Cara membuat terasering dari beton", "Sejarah pendirian pasar hewan"], ans: 1 }
        ],
        esai: "Susunlah kerangka Laporan Hasil Observasi singkat tentang lingkungan hijau di SMPN 1 Gondang beserta 2 kalimat fakta!"
      },
      9: {
        title: "Paket Kelas 9 — Teks Pidato Persuasif & Tanggapan: Pemuda Mojokerto Penjaga Literasi Nusantara",
        passage: "Saudara-saudara generasi muda Bumi Majapahit, dahulu Nusantara disatukan dengan semangat literasi Kakawin Nagarakretagama dan Sumpah Palapa. Kini di era digital, tanggung jawab kita sebagai pelajar SMP di Mojokerto adalah menggunakan bahasa Indonesia yang santun, kritis terhadap hoaks, dan melestarikan kisah daerah ke panggung nasional.",
        pg: [
          { q: "Kalimat persuasif utama yang ingin disampaikan pembicara dalam pidato di atas adalah...", opts: ["Pelajar tidak perlu belajar bahasa daerah", "Generasi muda Mojokerto wajib menjaga literasi digital yang santun, kritis, dan mencintai budaya lokal", "Sumpah Palapa hanya perlu dihafal tanpa makna", "Era digital mengharuskan penghapusan buku cetak"], ans: 1 },
          { q: "Rujukan nilai sejarah yang digunakan orator untuk memperkuat argumennya adalah...", opts: ["Revolusi Industri Eropa", "Kakawin Nagarakretagama dan Sumpah Palapa Majapahit", "Kerajaan Kutai di Kalimantan", "Prasasti Kedukan Bukit"], ans: 1 }
        ],
        esai: "Buatlah bagian pembuka dan ajakan (2 paragraf) pidato persuasif bertema 'Literasi Pelajar SMPN 1 Gondang di Era Digital'!"
      }
    };

    const render = (m) => {
      const pk = LOCAL_PACKS[grade] || LOCAL_PACKS[7];
      m.innerHTML = `
        <h3>Sastra Daerah &amp; Kearifan Lokal Mojokerto (Pengayaan Kls ${grade})</h3>
        <p style="font-size:0.76rem;color:var(--text-muted);">Paket pengayaan Bahasa Indonesia bermuatan lokal Bumi Majapahit / Trowulan / Pacet–Gondang siap cetak PDF &amp; Word.</p>
        <div class="segmented">
          ${[7, 8, 9].map((g) => `<button type="button" class="seg-btn ${grade === g ? "active" : ""}" data-mj-g="${g}">Kelas ${g}</button>`).join("")}
        </div>
        <div class="item-card">
          <strong>${esc(pk.title)}</strong>
          <p style="font-size:0.8rem;line-height:1.55;margin-top:6px;">${esc(pk.passage)}</p>
        </div>
        <div class="item-list" style="max-height:28vh;">
          ${pk.pg.map((q, i) => `<div class="item-card"><strong style="font-size:0.78rem;">PG ${i + 1}. ${esc(q.q)}</strong><p style="font-size:0.75rem;">${q.opts.map((o, j) => `${String.fromCharCode(65 + j)}. ${esc(o)}`).join(" • ")} <em>(Kunci: ${String.fromCharCode(65 + q.ans)})</em></p></div>`).join("")}
          <div class="item-card"><strong style="font-size:0.78rem;">Tugas Uraian:</strong><p style="font-size:0.76rem;">${esc(pk.esai)}</p></div>
        </div>
        <div class="card-row">
          <button type="button" class="btn btn-outline btn-sm" id="mj-close">Tutup</button>
          <button type="button" class="btn btn-primary btn-sm" id="mj-print">Cetak Paket Kearifan Lokal PDF</button>
        </div>`;

      m.querySelectorAll("[data-mj-g]").forEach((b) => b.addEventListener("click", () => { grade = Number(b.dataset.mjG); render(m); }));
      m.querySelector("#mj-close").addEventListener("click", bridge.closeModal);
      m.querySelector("#mj-print").addEventListener("click", () => {
        bridge.print(
          `PENGAYAAN SASTRA & KEARIFAN LOKAL MOJOKERTO — KELAS ${grade}`,
          `<p style="font-size:11.5px;line-height:1.6;"><strong>${esc(pk.title)}</strong></p>
           <div style="border:1px solid #334155;padding:10px;background:#f8fafc;margin:8px 0;font-size:11px;line-height:1.6;">${esc(pk.passage)}</div>
           ${pk.pg.map((q, i) => `<div style="margin-bottom:8px;font-size:11px;"><strong>${i + 1}. ${esc(q.q)}</strong><br>${q.opts.map((o, j) => `${String.fromCharCode(65 + j)}. ${esc(o)}`).join("<br>")}</div>`).join("")}
           <p style="font-size:11px;"><strong>Uraian / Proyek Menulis:</strong> ${esc(pk.esai)}</p>
           <p style="font-size:10px;margin-top:8px;"><em>Kunci PG: ${pk.pg.map((q, i) => `${i + 1}.${String.fromCharCode(65 + q.ans)}`).join("  ")}</em></p>`
        );
      });
    };
    bridge.openModal(`<div></div>`, render, { wide: true });
  }

  function openAllToolsModal() {
    const bridge = B();
    const tools = [
      ["simpro_portal", "Portal SIM Sekolah Pro (Akses Bolak-Balik)", "Buka langsung portal induk sim-sekolah-pro.vercel.app di dalam SiAdmin BI SMP"],
      ["simpro_2way", "Sync 2-Arah SIM Sekolah Pro (Siswa, Jurnal, LJK)", "Login PIN/Akun GAS, tarik daftar siswa resmi & dorong jurnal/LJK"],
      ["kaldik_jatim", "Impor Kaldik Jatim 2026/2027 (25 Libur/Kegiatan)", "Muat hari efektif & tanggal libur Jawa Timur dari SIM Sekolah Pro ke Kalender"],
      ["lkpd_qr", "Generator LKPD Interaktif Siswa (Link & QR)", "Bagikan QR & tautan ?mode=lkpd agar siswa mengerjakan di HP"],
      ["rombel_raport", "Rekap Nilai & Presensi Semesteran (Raport .xlsx)", "Gabungkan nilai BI, presensi, ekskul, prestasi & P5 per rombel"],
      ["mojokerto_local", "Sastra Daerah & Kearifan Lokal Mojokerto (Kls 7–9)", "Paket pengayaan Teks Deskripsi Trowulan, LHO Pacet & Pidato Majapahit"],
      ["flashcard_bi", "Kartu Saku Majas, Idiom & EYD V (Flashcard A4)", "Cetak kartu belajar siap gunting untuk aktivitas Joyful Learning"],
      ["hots_essay", "Generator Soal Uraian / HOTS + Rubrik", "33 soal esai AKM dari 18 Modul + rubrik skor 1–4 (PDF, Word & Excel)"],
      ["att_sheet", "Kartu Hadir / Absensi Bulanan 1–31 (PDF & Excel)", "Daftar hadir bulanan Landscape siap tempel kelas per rombel"],
      ["import_leger", "Impor Massal Leger e-Rapor (.xlsx)", "Tinjau tuntas/remedial lintas kelas & impor nilai + deskripsi"],
      ["literacy_cert", "Piagam Literasi GLS & Mading Terbaik (PDF)", "Cetak massal piagam A4 Landscape bernomor urut untuk pembaca/penulis terbaik"],
      ["dapodik_csv", "Ekspor CSV Siap Dapodik & e-Rapor", "Unduh CSV Nilai, Deskripsi e-Rapor & Rekap Presensi H/S/I/A ber-NISN"],
      ["slide_focus", "Mode Presentasi Mengajar LCD (18 Modul)", "Layar penuh Slide/Focus Mode untuk proyektor kelas + timer aktivitas"],
      ["writing_rubric", "Bank Rubrik Menulis & Berbicara (PDF + Skor)", "Nilai praktik pidato, puisi, deskripsi, LHO & cerpen langsung masuk Rekap Nilai"],
      ["kartu_soal", "Kartu Soal Satuan Standar ANBK (PDF & .doc)", "Konversi soal modul jadi kartu soal resmi lengkap indikator & L1–L3"],
      ["schedule_sync", "Sinkron JadwalPro → Jadwal Mengajar Harian", "Impor .ics/.json JadwalPro atau atur slot kelas mingguan di Beranda"],
      ["zip_backup", "Arsip Snapshot & Restore 1-Klik (.zip)", "Kompres & pulihkan data periode, progres modul & Parade Mitra (.zip)"],
      ["supervisi_bundle", "Bundel Supervisi Kepala Sekolah (1-Klik PDF)", "Gabungkan daftar 33 perangkat, Promes, progres 18 modul & jurnal siap tanda tangan Kepsek"],
      ["kisi_kisi", "Generator Kisi-Kisi Soal (PDF & Excel)", "Kisi-kisi Kurikulum Merdeka (Elemen CP, Indikator, L1–L3 & Kunci) dari 18 Modul"],
      ["p5_narrative", "Rapor P5 & Narasi e-Rapor + WA Wali", "Narasi capaian TP/P5 + kirim WhatsApp Wali Murid & Kartu Kendali Mini PDF"],
      ["remedial_auto", "Program Remedial & Pengayaan Otomatis", "Otomatis dari Scan LJK + pilih soal latihan ulang dari 72 PG Bank Soal"],
      ["module_progress", "Pelacak Progres & Selesai Baca 18 Modul", "Pantau realisasi JP Jurnal vs target & Gap JP Kelas VII–IX"],
      ["item_analysis", "Analisis Butir Soal LJK (P, DP & Pengecoh)", "Hitung Indeks Kesukaran P, Daya Pembeda DP & Pengecoh dari Scan LJK"],
      ["modul_qbank", "Ekstraktor Bank Soal 18 Modul + Paket A/B", "72 PG & 33 Esai nyata + Kirim Kunci ke Scan LJK & cetak Paket A/B"],
      ["xlsx_import", "Impor Massal Excel (.xlsx / .xls)", "Tarik data rombel siswa & nilai langsung dari file Excel"],
      ["xlsx_export", "Ekspor Excel Multi-Sheet (.xlsx)", "Unduh Perangkat, Jurnal, Siswa, Nilai & Kalender berfooter resmi"],
      ["summary_png", "Buat Kartu Ringkasan Visual (PNG)", "Siap unduh & bagikan ke WhatsApp / Kepala Sekolah"],
      ["qr_public", "QR Code & Mode Baca Publik", "Tautan ?mode=publik aman dibagikan tanpa izin edit"],
      ["mitra_showcase", "Parade Foto & Galeri Sinar Mitra", "Pita nama, 3 bingkai (Emas/Cyan/Merdeka) & galeri 6 guru"],
      ["guide_tour", "Petunjuk Penggunaan & Tur Sorot", "Panduan interaktif seluruh fitur SiAdmin BI SMP"],
      ["pwa_reminders", "PWA Offline & Pengingat Tenggat", "Pasang ke layar utama + notifikasi tenggat"],
      ["kktp_rtl", "Analisis KKTP & RTL", "Peta remedial/pengayaan + draf RTL PDF"],
      ["cert_batch", "Piagam Juara Batch (Landscape A4)", "Cetak seluruh prestasi bernomor urut"],
      ["cloud_sync", "Sinkronisasi Cloud & Bridge JSON", "Firebase Web Google Sign-In / JSON Android↔Web"],
      ["desk_labels", "Label Meja, Denah & Berita Acara", "12 kartu/hal. A4 + daftar hadir & BA"],
      ["achievements", "Rekap Prestasi & Kejuaraan BI", "FLS2N, puisi, cerpen, debat + cetak PDF"],
      ["ljk_presisi", "Koreksi LJK Presisi (by Ilyas)", "Kamera/foto optik, analisis butir & ekspor"],
      ["ljk_import", "Impor Hasil LJK → Rekap Nilai", "Tarik otomatis hasil ljk1 ke Rekap Nilai"],
      ["ljk_tpl", "Template LJK BI (20/30/40 PG + Esai)", "Siap cetak A4/F4 dengan penanda sudut"],
      ["agenda", "Agenda Proyek & Tenggat Tugas", "Jadwal proyek rombel + papan pengumuman PDF"],
      ["portfolio", "Bundel Portofolio Siswa (PDF)", "1 klik rangkuman semester per siswa"],
      ["heatmap", "Heatmap Ketuntasan TP/Rombel", "Pemetaan Pengayaan, Tuntas & Remedial"],
      ["anbk", "Tryout ANBK Multigenre (Kls 7–9)", "Paket Kelas 7, 8 & 9 + timer & kunci PDF"],
      ["seating", "Denah Tempat Duduk Kelas", "Acak kursi & cetak denah PDF"],
      ["scoreboard", "Papan Skor Kuis Kelompok", "Poin langsung +1/+5/+10/-1 & PDF"],
      ["tasks", "Cek Kelengkapan Tugas", "LKPD, proyek & status remedi"],
      ["gls", "Jurnal Literasi Sekolah (GLS)", "Buku dibaca, halaman & bintang baca"],
      ["mading", "Portofolio Mading Literasi", "Puisi, cerpen, opini & resensi"],
      ["graduate", "8 Dimensi Profil Lulusan", "BB / MB / BSH / SB Kemendikdasmen"],
      ["meetings", "Catatan Pertemuan Wali Murid", "Konsultasi, home visit & PDF"],
      ["cards", "Kartu Peserta Ujian (A4 PDF)", "Otomatis dari daftar siswa"],
      ["monthly", "Laporan Bulanan Kepsek (PDF)", "Agregasi 1-klik siap tanda tangan"]
    ];
    bridge.openModal(`
      <h3>Semua Alat SiAdmin BI SMP (${tools.length} Modul)</h3>
      <div class="item-list">
        ${tools.map(([k, t, d]) => `<button type="button" class="item-card" style="text-align:left;cursor:pointer;font-family:inherit;" data-wt="${k}"><strong>${esc(t)}</strong><p>${esc(d)}</p></button>`).join("")}
      </div>
      <button type="button" class="btn btn-outline" id="c-at">Tutup</button>`, (m) => {
      m.querySelector("#c-at").addEventListener("click", bridge.closeModal);
      m.querySelectorAll("[data-wt]").forEach((b) => b.addEventListener("click", () => runTool(b.dataset.wt)));
    });
  }

  function runTool(key) {
    const bridge = B();
    if (!bridge) return;
    if (key === "simpro_portal") { bridge.closeModal(); bridge.openSimPro && bridge.openSimPro(); }
    else if (key === "simpro_2way") openSimProTwoWaySyncModal();
    else if (key === "kaldik_jatim") { bridge.closeModal(); importKaldikJatimPreset(); }
    else if (key === "lkpd_qr") openInteractiveLkpdModal();
    else if (key === "rombel_raport") openSemesterRombelReportModal();
    else if (key === "mojokerto_local") openMojokertoLocalWisdomModal();
    else if (key === "flashcard_bi") openLiteraryFlashcardsModal();
    else if (key === "hots_essay") openHotsEssayModal();
    else if (key === "att_sheet") openMonthlyAttendanceSheetModal();
    else if (key === "import_leger") openImportExcelModal("leger");
    else if (key === "literacy_cert") openLiteracyCertBatchModal();
    else if (key === "dapodik_csv") openDapodikEraporCsvModal();
    else if (key === "slide_focus") openPresentationModeModal();
    else if (key === "writing_rubric") openWritingSpeakingRubricModal();
    else if (key === "kartu_soal") openKartuSoalModal();
    else if (key === "schedule_sync") openScheduleSyncModal();
    else if (key === "zip_backup") openPeriodZipBackupModal();
    else if (key === "supervisi_bundle") openSupervisiBundleModal();
    else if (key === "kisi_kisi") openKisiKisiModal();
    else if (key === "p5_narrative") openP5NarrativeModal();
    else if (key === "remedial_auto") openRemedialEnrichmentModal();
    else if (key === "module_progress") openModuleProgressModal();
    else if (key === "item_analysis") openItemAnalysisModal();
    else if (key === "modul_qbank") openModulQuestionBankModal();
    else if (key === "xlsx_import") openImportExcelModal("students");
    else if (key === "xlsx_export") { bridge.closeModal(); exportAllExcelXlsx(); }
    else if (key === "summary_png") openSummaryCardModal();
    else if (key === "qr_public") bridge.openQrPublic && bridge.openQrPublic();
    else if (key === "mitra_showcase") { bridge.closeModal(); window.MitraShowcase && window.MitraShowcase.openModal(); }
    else if (key === "guide_tour") bridge.openGuide && bridge.openGuide();
    else if (key === "pwa_reminders") openPwaRemindersModal();
    else if (key === "kktp_rtl") openKktpRtlModal();
    else if (key === "cert_batch") printCertificateBatchWeb(bridge, extra.achievements || []);
    else if (key === "cloud_sync") openCloudSyncModal();
    else if (key === "desk_labels") openDeskLabelsModal();
    else if (key === "achievements") openAchievementsModal();
    else if (key === "ljk_presisi") { bridge.closeModal(); bridge.openLjk(); }
    else if (key === "ljk_import") { bridge.closeModal(); importLjkResultsToWeb(); }
    else if (key === "ljk_tpl") openLjkTemplateModal();
    else if (key === "agenda") openProjectAgendaModal();
    else if (key === "portfolio") openPortfolioModal();
    else if (key === "heatmap") openHeatmapModal();
    else if (key === "anbk") openAnbkModal();
    else if (key === "seating") openSeatingModal();
    else if (key === "scoreboard") openScoreboardModal();
    else if (key === "tasks") openTasksModal();
    else if (key === "gls") openGlsModal();
    else if (key === "mading") openMadingModal();
    else if (key === "graduate") openGraduateModal();
    else if (key === "meetings") openMeetingsModal();
    else if (key === "cards") openExamCardsModal();
    else if (key === "monthly") printMonthlyReport();
  }

  function openGlobalSearchModal() {
    const bridge = B();
    const st = bridge.getState();
    bridge.openModal(`
      <h3>Command Palette &amp; Pencarian AI (Ctrl+K)</h3>
      <p style="font-size:0.76rem;color:var(--text-muted);">Cari 33 perangkat Deep Learning, siswa, jurnal, atau ketik perintah cepat: <code>kelas 8</code>, <code>mode terang</code>, <code>ekspor excel</code>, <code>ljk</code>, <code>semester genap</code>.</p>
      <input id="gs-input" placeholder="Ketik kata kunci atau perintah..." autofocus />
      <div id="gs-results" class="item-list" style="max-height:52vh;overflow-y:auto;"></div>
      <button type="button" class="btn btn-outline" id="c-gs">Tutup</button>`, (m) => {
      const box = m.querySelector("#gs-results");
      const smartActions = [
        { kw: ["kelas 7", "vii"], t: "Perintah Cepat: Buka Perangkat Kelas 7", s: "Langsung ke 11 dokumen Deep Learning Kelas VII", go: () => bridge.gotoTab("perangkat", 7) },
        { kw: ["kelas 8", "viii"], t: "Perintah Cepat: Buka Perangkat Kelas 8", s: "Langsung ke 11 dokumen Deep Learning Kelas VIII", go: () => bridge.gotoTab("perangkat", 8) },
        { kw: ["kelas 9", "ix"], t: "Perintah Cepat: Buka Perangkat Kelas 9", s: "Langsung ke 11 dokumen Deep Learning Kelas IX", go: () => bridge.gotoTab("perangkat", 9) },
        { kw: ["terang", "light", "siang"], t: "Perintah Cepat: Aktifkan Mode Terang", s: "Ubah tema menjadi Warm Light", go: () => bridge.setTheme && bridge.setTheme("light") },
        { kw: ["gelap", "dark", "malam"], t: "Perintah Cepat: Aktifkan Mode Gelap", s: "Ubah tema menjadi Deep Ink Navy", go: () => bridge.setTheme && bridge.setTheme("dark") },
        { kw: ["butir", "analisis", "daya pembeda", "pengecoh"], t: "Perintah Cepat: Analisis Butir Soal LJK", s: "Hitung Indeks P, Daya Pembeda DP & Pengecoh A/B/C/D", go: openItemAnalysisModal },
        { kw: ["p5", "narasi", "rapor", "e-rapor"], t: "Perintah Cepat: Rapor Proyek P5 & Narasi e-Rapor", s: "Generator narasi otomatis per siswa + salin massal & PDF", go: openP5NarrativeModal },
        { kw: ["remedial", "pengayaan", "latihan ulang"], t: "Perintah Cepat: Program Remedial & Pengayaan LJK", s: "Peserta remedial + soal latihan ulang PG otomatis + PDF", go: () => openRemedialEnrichmentModal() },
        { kw: ["progres", "selesai baca", "gap jp"], t: "Perintah Cepat: Pelacak Progres & Gap JP 18 Modul", s: "Status baca & mengajar Kelas VII–IX + isi jurnal otomatis", go: () => openModuleProgressModal() },
        { kw: ["kisi", "kisi-kisi", "indikator"], t: "Perintah Cepat: Generator Kisi-Kisi Soal PDF/Excel", s: "Indikator, Elemen CP, Level L1–L3 & Kunci dari 18 Modul", go: () => openKisiKisiModal() },
        { kw: ["supervisi", "kepsek", "bundel"], t: "Perintah Cepat: Bundel Supervisi Kepala Sekolah PDF", s: "1-klik paket perangkat, Promes, progres modul & jurnal", go: openSupervisiBundleModal },
        { kw: ["jadwalpro", "jadwal mengajar", "ics"], t: "Perintah Cepat: Sinkron JadwalPro → Jadwal Harian", s: "Impor .ics JadwalPro & tampilkan kelas hari ini di Beranda", go: openScheduleSyncModal },
        { kw: ["zip", "snapshot", "restore", "backup"], t: "Perintah Cepat: Arsip Snapshot & Restore 1-Klik (.zip)", s: "Ekspor atau pulihkan cadangan periode lengkap dalam file .zip", go: openPeriodZipBackupModal },
        { kw: ["rubrik", "menulis", "berbicara", "pidato"], t: "Perintah Cepat: Bank Rubrik Menulis & Berbicara", s: "Nilai keterampilan 1–4 langsung masuk ke Rekap Nilai + PDF", go: openWritingSpeakingRubricModal },
        { kw: ["kartu soal", "anbk satuan"], t: "Perintah Cepat: Kartu Soal Satuan ANBK (PDF/.doc)", s: "Kartu soal satuan resmi lengkap indikator, level & kunci", go: () => openKartuSoalModal() },
        { kw: ["dapodik", "csv", "e-rapor"], t: "Perintah Cepat: Ekspor CSV Dapodik & e-Rapor", s: "Unduh CSV Nilai, Deskripsi Capaian & Presensi ber-NISN", go: openDapodikEraporCsvModal },
        { kw: ["presentasi", "lcd", "slide", "focus"], t: "Perintah Cepat: Mode Presentasi Mengajar LCD", s: "Tampilan slide 18 Modul proyektor kelas + timer 5/15 menit", go: () => openPresentationModeModal() },
        { kw: ["leger", "e-rapor impor", "nilai massal"], t: "Perintah Cepat: Impor Massal Leger e-Rapor (.xlsx)", s: "Tinjau tuntas/remedial lintas kelas dari leger Excel", go: () => openImportExcelModal("leger") },
        { kw: ["piagam literasi", "sertifikat gls", "mading terbaik"], t: "Perintah Cepat: Piagam Literasi GLS & Mading PDF", s: "Cetak massal piagam A4 Landscape pembaca/penulis terbaik", go: openLiteracyCertBatchModal },
        { kw: ["hots", "uraian", "esai", "akm"], t: "Perintah Cepat: Soal Uraian HOTS + Rubrik Otomatis", s: "33 soal esai dari 18 Modul lengkap rubrik PDF/Word/Excel", go: () => openHotsEssayModal() },
        { kw: ["absensi bulanan", "1-31", "kartu hadir"], t: "Perintah Cepat: Kartu Hadir Bulanan 1–31 (PDF/Excel)", s: "Rekap presensi 31 hari + syarat 85% & surat pembinaan", go: openMonthlyAttendanceSheetModal },
        { kw: ["flashcard", "kartu saku", "eyd v", "majas"], t: "Perintah Cepat: Kartu Saku Majas & EYD V (A4)", s: "Cetak flashcard siap gunting untuk pembelajaran kelas", go: () => openLiteraryFlashcardsModal() },
        { kw: ["lkpd", "qr siswa", "interaktif"], t: "Perintah Cepat: Generator LKPD Interaktif QR Siswa", s: "Bagikan QR Code ?mode=lkpd agar siswa latihan via HP", go: () => openInteractiveLkpdModal() },
        { kw: ["raport rombel", "rekap gabungan", "wali kelas"], t: "Perintah Cepat: Rekap Semesteran Gabungan (.xlsx)", s: "Ekspor nilai, presensi, ekskul & P5 siap serah terima wali kelas", go: openSemesterRombelReportModal },
        { kw: ["mojokerto", "trowulan", "kearifan lokal", "gondang"], t: "Perintah Cepat: Sastra & Kearifan Lokal Mojokerto", s: "Paket pengayaan lokal Trowulan/Pacet/Majapahit Kls 7–9", go: openMojokertoLocalWisdomModal },
        { kw: ["sim sekolah pro", "simpro", "portal"], t: "Perintah Cepat: Buka Portal SIM Sekolah Pro (Overlay)", s: "Akses bolak-balik sim-sekolah-pro.vercel.app langsung di aplikasi", go: () => bridge.openSimPro && bridge.openSimPro() },
        { kw: ["sync 2 arah", "tarik siswa", "kirim jurnal", "gas"], t: "Perintah Cepat: Sync 2-Arah SIM Sekolah Pro", s: "Login PIN/Akun GAS, tarik siswa resmi & dorong jurnal/LJK", go: openSimProTwoWaySyncModal },
        { kw: ["kaldik", "jatim", "libur", "hari efektif"], t: "Perintah Cepat: Impor Kaldik Jatim 2026/2027", s: "Muat 25 tanggal libur & kegiatan Kaldik Jatim ke Kalender", go: () => importKaldikJatimPreset() },
        { kw: ["cloud", "bridge", "firebase"], t: "Perintah Cepat: Pengaturan Cloud & Bridge JSON", s: "Konektor endpoint GAS, Firebase Web & JSON Android↔Web", go: openCloudSyncModal },
        { kw: ["impor excel", "import excel", "rombel"], t: "Perintah Cepat: Impor Massal Excel (.xlsx)", s: "Tarik daftar siswa atau nilai langsung dari file Excel", go: () => openImportExcelModal("students") },
        { kw: ["soal", "bank soal", "paket a", "paket b", "ulangan"], t: "Perintah Cepat: Ekstraktor Bank Soal 18 Modul", s: "72 PG & 33 Esai nyata Kelas VII–IX + kirim kunci LJK", go: () => openModulQuestionBankModal() },
        { kw: ["excel", "xlsx"], t: "Perintah Cepat: Ekspor Excel Multi-Sheet (.xlsx)", s: "Unduh seluruh perangkat, jurnal, nilai & agenda", go: exportAllExcelXlsx },
        { kw: ["ljk", "scan", "koreksi"], t: "Perintah Cepat: Buka Koreksi LJK Presisi", s: "Pindai LJK kamera/foto", go: () => bridge.openLjk() },
        { kw: ["genap"], t: "Perintah Cepat: Pindah ke Semester Genap", s: "Beralih arsip periode Semester Genap", go: () => bridge.switchPeriod && bridge.switchPeriod(st.profile.academicYear, "Genap") },
        { kw: ["ganjil"], t: "Perintah Cepat: Pindah ke Semester Ganjil", s: "Beralih arsip periode Semester Ganjil", go: () => bridge.switchPeriod && bridge.switchPeriod(st.profile.academicYear, "Ganjil") },
        { kw: ["mitra", "foto", "sinar"], t: "Perintah Cepat: Atur Parade Foto Sinar Mitra", s: "Unggah foto profil, galeri 6 guru & tema bingkai", go: () => window.MitraShowcase && window.MitraShowcase.openModal() },
        { kw: ["panduan", "petunjuk", "guide", "bantuan"], t: "Perintah Cepat: Buka Petunjuk Penggunaan", s: "Panduan lengkap & tur sorot interaktif", go: () => bridge.openGuide && bridge.openGuide() }
      ];
      const draw = (q) => {
        const items = [];
        smartActions.forEach((sa) => {
          if (!q || sa.kw.some((k) => q.includes(k) || k.includes(q)) || sa.t.toLowerCase().includes(q)) {
            items.push(sa);
          }
        });
        st.devices.forEach((d) => {
          const hay = `${d.title} ${d.category} ${d.code} ${d.bab || ""} ${d.notes || ""}`.toLowerCase();
          if (!q || hay.includes(q)) items.push({ t: `Perangkat Kls ${d.grade}: ${d.title}`, s: `${d.category} • ${d.code} • ${d.jp || 0} JP`, go: () => { if (bridge.openDevice) bridge.openDevice(d); else bridge.gotoTab("perangkat", d.grade); } });
        });
        st.students.forEach((s) => { if (!q || s.name.toLowerCase().includes(q) || s.classGroup.toLowerCase().includes(q)) items.push({ t: `Siswa: ${s.name}`, s: s.classGroup, go: () => { bridge.gotoTab("nilai", null, "siswa"); } }); });
        st.journals.forEach((j) => { if (!q || j.topic.toLowerCase().includes(q)) items.push({ t: `Jurnal: ${j.topic}`, s: j.date, go: () => { bridge.gotoTab("jurnal"); } }); });
        (st.calendarEvents || []).forEach((c) => { if (!q || c.title.toLowerCase().includes(q)) items.push({ t: `Agenda Kalender: ${c.title}`, s: `${c.dateIso} • ${c.category}`, go: () => { bridge.gotoTab("home"); } }); });
        extra.agenda.forEach((a) => { if (!q || a.title.toLowerCase().includes(q)) items.push({ t: `Proyek: ${a.title}`, s: a.classGroup, go: openProjectAgendaModal }); });
        (extra.achievements || []).forEach((a) => { if (!q || a.studentName.toLowerCase().includes(q) || a.competitionName.toLowerCase().includes(q)) items.push({ t: `Prestasi: ${a.studentName}`, s: `${a.rank} — ${a.competitionName}`, go: openAchievementsModal }); });
        box.innerHTML = items.slice(0, 22).map((it, idx) => `<button type="button" class="item-card" style="text-align:left;cursor:pointer;font-family:inherit;" data-gs-i="${idx}"><strong>${esc(it.t)}</strong><p>${esc(it.s)}</p></button>`).join("") || `<div class="empty-state"><p>Tidak ditemukan hasil untuk "${esc(q)}".</p></div>`;
        box.querySelectorAll("[data-gs-i]").forEach((b) => b.addEventListener("click", () => { bridge.closeModal(); items[Number(b.dataset.gsI)].go(); }));
      };
      draw("");
      m.querySelector("#gs-input").addEventListener("input", (ev) => draw(ev.target.value.trim().toLowerCase()));
      m.querySelector("#c-gs").addEventListener("click", bridge.closeModal);
    });
  }

  window.SiAdminFeatures = {
    importLjkResultsToWeb,
    openLjkTemplateModal,
    openProjectAgendaModal,
    openPortfolioModal,
    openDeskLabelsModal,
    openAchievementsModal,
    openKktpRtlModal,
    openPwaRemindersModal,
    openCloudSyncModal,
    exportAllExcelXlsx,
    openImportExcelModal,
    openItemAnalysisModal,
    openP5NarrativeModal,
    openRemedialEnrichmentModal,
    openModuleProgressModal,
    openKisiKisiModal,
    openSupervisiBundleModal,
    openScheduleSyncModal,
    openPeriodZipBackupModal,
    getTodayScheduleSlots,
    openWritingSpeakingRubricModal,
    openKartuSoalModal,
    triggerScheduleBrowserReminder,
    openDapodikEraporCsvModal,
    openPresentationModeModal,
    downloadExcelImportTemplate,
    openLiteracyCertBatchModal,
    openHotsEssayModal,
    openMonthlyAttendanceSheetModal,
    openLiteraryFlashcardsModal,
    openInteractiveLkpdModal,
    openInteractiveLkpdStudentPortal,
    openSemesterRombelReportModal,
    openMojokertoLocalWisdomModal,
    openSimProTwoWaySyncModal,
    importKaldikJatimPreset,
    openPwaRemindersModal,
    launchConfetti,
    openSummaryCardModal,
    openModulQuestionBankModal,
    openAllToolsModal,
    openGlobalSearchModal,
    runTool
  };

  document.addEventListener("DOMContentLoaded", () => {
    const sBtn = document.getElementById("btn-topbar-search");
    if (sBtn) sBtn.addEventListener("click", openGlobalSearchModal);
    const tBtn = document.getElementById("btn-topbar-tools");
    if (tBtn) tBtn.addEventListener("click", openAllToolsModal);
    const iBtn = document.getElementById("btn-import-ljk-web");
    if (iBtn) iBtn.addEventListener("click", importLjkResultsToWeb);
  });
})();
