/* SiAdmin BI SMP — Web Feature Parity Module (Build 20 / v2.7.0)
 * Memberikan paritas penuh fitur emulator Android di GitHub Pages:
 * Impor LJK Presisi, Template LJK BI, Agenda Proyek, Portofolio Siswa PDF,
 * Denah Duduk, Papan Skor Kuis, Cek Tugas, GLS, Mading, 8 Dimensi, Wali Murid,
 * Kartu Ujian, Tryout ANBK, Heatmap TP, Laporan Bulanan Kepsek, Bundel Supervisi,
 * Pencarian Global & Semua Alat.
 */
(function () {
  "use strict";

  const EXTRA_KEY = "siadmin_web_extra_v20";
  const DEFAULT_EXTRA = {
    agenda: [
      { id: "ag-7", title: "Antologi Puisi Rakyat & Deklamasi", category: "Puisi", grade: 7, classGroup: "VII-A", dueDateIso: addDaysIso(7), notes: "Minimal 2 bait pantun atau syair bertema lingkungan sekolah.", status: "Aktif" },
      { id: "ag-8", title: "Proyek Menulis Cerpen Remaja", category: "Cerpen", grade: 8, classGroup: "VIII-A", dueDateIso: addDaysIso(14), notes: "Panjang 2–3 halaman, perhatikan kaidah EYD V.", status: "Aktif" },
      { id: "ag-9", title: "Laporan Hasil Observasi & Presentasi", category: "Observasi", grade: 9, classGroup: "IX-A", dueDateIso: addDaysIso(21), notes: "Kerjakan berkelompok (4 siswa) di sekitar SMPN 1 Gondang.", status: "Aktif" }
    ],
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
    meetings: []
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
        const ex = (st.extras || []).filter((e) => eq(e.studentName));
        const pr = (st.peers || []).filter((p) => eq(p.targetName));
        const grad = extra.graduate.filter((g) => eq(g.studentName));
        const mt = extra.meetings.filter((x) => eq(x.studentName));
        return { s, scores, att, gls, mad, ex, pr, grad, mt };
      };
      const draw = () => {
        const b = getBundle();
        m.querySelector("#pf-summary").innerHTML = `
          <strong>${esc(b.s.name)}</strong> (${esc(b.s.classGroup)}) • NISN: ${esc(b.s.nisn || "-")}<br>
          Nilai: ${b.scores.length} • Presensi: ${b.att.length} hr • GLS: ${b.gls.length} buku • Mading: ${b.mad.length} karya<br>
          Ekskul: ${b.ex.length} • Peer: ${b.pr.length} • 8 Dimensi: ${b.grad.length} • Wali Murid: ${b.mt.length}`;
      };
      draw();
      sel.addEventListener("change", draw);
      m.querySelector("#c-pf").addEventListener("click", bridge.closeModal);
      m.querySelector("#pf-print").addEventListener("click", () => {
        const b = getBundle();
        const avg = b.scores.length ? (b.scores.reduce((t, a) => t + Number(a.score || 0), 0) / b.scores.length).toFixed(1) : "-";
        const h = b.att.filter((c) => c === "H").length;
        const scRows = b.scores.map((a, i) => `<tr><td>${i + 1}</td><td>${esc(a.type)}</td><td>${esc(a.title)}</td><td>${a.score}</td></tr>`).join("") || `<tr><td colspan="4">Belum ada nilai.</td></tr>`;
        bridge.print("PORTOFOLIO DIGITAL SISWA PER SEMESTER", `
          <div style="border:1px solid #8C7743;padding:8px;margin-bottom:8px;">
            <strong>${esc(b.s.name)}</strong> • NISN: ${esc(b.s.nisn || "-")} • Kelas: ${esc(b.s.classGroup)}
          </div>
          <h4>1. Akademik (Rata-rata: ${avg})</h4>
          <table class="print-table"><thead><tr><th>No</th><th>Jenis</th><th>Judul</th><th>Skor</th></tr></thead><tbody>${scRows}</tbody></table>
          <h4 style="margin-top:8px;">2. Presensi, Literasi &amp; Karakter</h4>
          <p style="font-size:11px;">Kehadiran Hadir: ${h}/${b.att.length} hari • GLS: ${b.gls.length} buku • Karya Mading: ${b.mad.length} karya • Ekskul: ${b.ex.map((e) => `${esc(e.activity)} (${esc(e.predicate)})`).join(", ") || "-"} • Peer: ${b.pr.length} catatan • 8 Dimensi: ${b.grad.length} observasi • Wali Murid: ${b.mt.length} pertemuan.</p>`);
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
        <button type="button" class="btn btn-outline" id="c-sl">Tutup</button>`, (m) => {
        m.querySelector("#c-sl").addEventListener("click", bridge.closeModal);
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
    openSimpleListModal({
      key: "tasks",
      title: "Daftar Cek Kelengkapan Tugas",
      fields: [
        { name: "taskTitle", label: "Nama Tugas / LKPD / Proyek", req: true },
        { name: "studentName", label: "Nama Siswa & Rombel", req: true },
        { name: "status", label: "Status (Tuntas / Belum / Remedi)", ph: "Tuntas" }
      ],
      rowTitle: (x) => `${x.studentName} — ${x.taskTitle}`,
      rowSub: (x) => `Status: ${x.status || "Tuntas"} • ${x.date}`
    });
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

  function openAnbkModal() {
    const bridge = B();
    if (anbkTimer) { clearInterval(anbkTimer); anbkTimer = null; }
    const qs = [
      { q: "Gagasan utama teks literasi di atas menekankan pentingnya...", opts: ["Membaca cepat tanpa mencatat", "Menghubungkan informasi teks dengan pengalaman nyata", "Menghafal seluruh tanggal peristiwa", "Mengabaikan data infografik"], ans: 1 },
      { q: "Sikap kritis pembaca saat menemukan dua sumber berbeda adalah...", opts: ["Memilih yang paling pendek", "Memverifikasi fakta dan sudut pandang kedua teks", "Menyebarkan keduanya tanpa cek", "Menolak semua bacaan digital"], ans: 1 }
    ];
    let sec = 600;
    bridge.openModal(`
      <h3>Tryout ANBK / Literasi HOTS Kelas 9</h3>
      <div style="display:flex;justify-content:space-between;align-items:center;"><span class="badge">Stimulus Literasi</span><strong id="anbk-t" style="color:var(--secondary);font-family:'JetBrains Mono',monospace;">10:00</strong></div>
      <div class="item-card" style="font-size:0.8rem;"><em>"Di era digital, literasi bukan sekadar membaca huruf, melainkan kemampuan memilah kebenaran informasi, mengevaluasi sumber, serta merumuskan simpulan berbasis bukti."</em></div>
      <form id="f-anbk" class="form-grid">
        ${qs.map((x, i) => `<div class="item-card"><strong style="font-size:0.82rem;">${i + 1}. ${esc(x.q)}</strong>${x.opts.map((o, j) => `<label style="display:flex;gap:6px;font-size:0.78rem;margin-top:4px;"><input type="radio" name="q${i}" value="${j}" required /> ${esc(o)}</label>`).join("")}</div>`).join("")}
        <div id="anbk-out"></div>
        <div class="card-row"><button type="button" class="btn btn-outline" id="c-an">Tutup</button><button type="submit" class="btn btn-primary">Periksa Skor</button></div>
      </form>`, (m) => {
      anbkTimer = setInterval(() => {
        if (--sec <= 0) { clearInterval(anbkTimer); anbkTimer = null; return; }
        const el = m.querySelector("#anbk-t");
        if (el) el.textContent = `${String(Math.floor(sec / 60)).padStart(2, "0")}:${String(sec % 60).padStart(2, "0")}`;
      }, 1000);
      m.querySelector("#c-an").addEventListener("click", () => { clearInterval(anbkTimer); anbkTimer = null; bridge.closeModal(); });
      m.querySelector("#f-anbk").addEventListener("submit", (ev) => {
        ev.preventDefault();
        clearInterval(anbkTimer); anbkTimer = null;
        const fd = new FormData(ev.target);
        const ok = qs.filter((x, i) => Number(fd.get("q" + i)) === x.ans).length;
        const score = Math.round((ok / qs.length) * 100);
        m.querySelector("#anbk-out").innerHTML = `<div class="badge badge-ready" style="font-size:0.9rem;padding:8px 12px;">Skor Tryout ANBK: ${score} (${ok}/${qs.length} benar)</div>`;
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
          <tr><td>Literasi (GLS) &amp; Karya Mading</td><td>${extra.gls.length} buku • ${extra.mading.length} karya</td></tr>
          <tr><td>8 Dimensi Lulusan &amp; Pertemuan Wali</td><td>${extra.graduate.length} observasi • ${extra.meetings.length} pertemuan</td></tr>
        </tbody>
      </table>`);
  }

  /* ==================== 6. SEMUA ALAT & PENCARIAN GLOBAL ==================== */
  function openAllToolsModal() {
    const bridge = B();
    const tools = [
      ["ljk_presisi", "Koreksi LJK Presisi (by Ilyas)", "Kamera/foto optik, analisis butir & ekspor"],
      ["ljk_import", "Impor Hasil LJK → Rekap Nilai", "Tarik otomatis hasil ljk1 ke Rekap Nilai"],
      ["ljk_tpl", "Template LJK BI (20/30/40 PG + Esai)", "Siap cetak A4/F4 dengan penanda sudut"],
      ["agenda", "Agenda Proyek & Tenggat Tugas", "Jadwal proyek rombel + papan pengumuman PDF"],
      ["portfolio", "Bundel Portofolio Siswa (PDF)", "1 klik rangkuman semester per siswa"],
      ["heatmap", "Heatmap Ketuntasan TP/Rombel", "Pemetaan Pengayaan, Tuntas & Remedial"],
      ["anbk", "Tryout ANBK / Literasi HOTS", "Stimulus bacaan, timer & koreksi otomatis"],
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
      <h3>Semua Alat SiAdmin BI SMP</h3>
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
    if (key === "ljk_presisi") { bridge.closeModal(); bridge.openLjk(); }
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
      <h3>Pencarian Cepat Lintas Modul</h3>
      <input id="gs-input" placeholder="Cari perangkat, siswa, jurnal, atau alat..." autofocus />
      <div id="gs-results" class="item-list" style="max-height:52vh;overflow-y:auto;"></div>
      <button type="button" class="btn btn-outline" id="c-gs">Tutup</button>`, (m) => {
      const box = m.querySelector("#gs-results");
      const draw = (q) => {
        const items = [];
        st.devices.forEach((d) => { if (!q || d.title.toLowerCase().includes(q) || d.category.toLowerCase().includes(q)) items.push({ t: `Perangkat Kls ${d.grade}: ${d.title}`, s: d.category, go: () => { bridge.gotoTab("perangkat", d.grade); } }); });
        st.students.forEach((s) => { if (!q || s.name.toLowerCase().includes(q) || s.classGroup.toLowerCase().includes(q)) items.push({ t: `Siswa: ${s.name}`, s: s.classGroup, go: () => { bridge.gotoTab("nilai", null, "siswa"); } }); });
        st.journals.forEach((j) => { if (!q || j.topic.toLowerCase().includes(q)) items.push({ t: `Jurnal: ${j.topic}`, s: j.date, go: () => { bridge.gotoTab("jurnal"); } }); });
        extra.agenda.forEach((a) => { if (!q || a.title.toLowerCase().includes(q)) items.push({ t: `Proyek: ${a.title}`, s: a.classGroup, go: openProjectAgendaModal }); });
        box.innerHTML = items.slice(0, 18).map((it, idx) => `<button type="button" class="item-card" style="text-align:left;cursor:pointer;font-family:inherit;" data-gs-i="${idx}"><strong>${esc(it.t)}</strong><p>${esc(it.s)}</p></button>`).join("") || "<p>Tidak ditemukan hasil.</p>";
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
