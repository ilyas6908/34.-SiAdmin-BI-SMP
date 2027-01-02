# PRD — SiAdmin BI SMP (Administrasi Guru Bahasa Indonesia SMP Deep Learning)

> Disusun sesuai standar **ZettBOT v4.2** & **PAKETAPLIKASI.MD (26 Pilar)**  
> Pemilik / Pengembang: **Ilyas Auliya Alqarany** (`ilyas6908@gmail.com`)

---

## ZONA ATAS: SPESIFIKASI KEBUTUHAN PRODUK (BLUEPRINT AWAL)

### 1. Nama Projek & Problem Statement
- **Nama Projek:** `SiAdmin BI SMP`
- **Masalah yang Diselesaikan:** Guru Bahasa Indonesia SMP (Kelas VII, VIII, IX — Fase D Kurikulum Merdeka Deep Learning) membutuhkan satu aplikasi web & PWA serbaguna yang memuat perangkat ajar nyata hasil penyusunan Deep Learning (CP BSKAP 046/H/KR/2025, ATP, Prota, Promes, KKTP, dan 18 Modul Ajar Bab 1–6 lintas kelas VII–IX), terintegrasi langsung dengan Jurnal Mengajar, Rekap Nilai & Presensi, Koreksi LJK Presisi, Kalender Agenda Interaktif, Arsitektur Lintas Periode (Semester & Tahun Pelajaran), Ekspor PDF Resmi & Excel multi-sheet, serta berjalan mulus secara online (Vercel + GitHub Pages) maupun offline (PWA).

### 2. Peran Pengguna
1. **Guru Bahasa Indonesia (Mode Kerja Penuh):** Mengakses, mengedit, mencetak PDF, mengekspor Excel, mengelola jurnal, nilai, presensi, agenda kalender, dan LJK.
2. **Pengawas / Kepala Sekolah / Publik (`?mode=publik`):** Mode Baca Publik (*read-only*) tanpa tombol ubah/hapus untuk memantau perangkat ajar, statistik, kalender agenda, dan dokumen.

### 3. Arsitektur & Lingkungan Kerja
- **Tipe:** Progressive Web App (PWA) Statis Modular Vanilla JS + Code-Splitting On-Demand (`xlsx.full.min.js`, `qrcode.min.js`, `deep-learning-data.js`, `web-features.js`) + Sinkronisasi Cloud Opsional (Firebase Web / JSON Bridge Android ↔ Web) + Pendamping Android (`app/`).
- **Hosting:** Vercel Production (`https://siadmin-bi-smp.vercel.app`) & GitHub Pages (`https://ilyas6908.github.io/34.-SiAdmin-BI-SMP/`).
- **Penyimpanan Lokal:** `localStorage` terstruktur per periode (`AcademicYear` × `Semester`) sehingga pergantian semester/tahun pelajaran tidak menimpa data arsip semester sebelumnya.

### 4. Alur Kerja Aplikasi (User Flow)
1. **Layar Awal / Hero Flagship:** Menampilkan banner gelap modern dengan pendar cahaya, teks mengetik bergantian, kartu 3 keunggulan (Linear Magic Border), tombol masuk Ruang Kerja, atau akses Mode Baca Publik.
2. **Beranda (Home):** Bento Grid KPI beranimasi (count-up + SVG sparklines + Live Pulse), Onboarding 3-langkah + Tur Sorot Interaktif, Kalender Grid 1 Bulan Interaktif + Agenda/Pengumuman (terhubung badge WA & lonceng), Kartu Ringkasan PNG siap share, dan Parade Foto/Tim Sinar Memancar + Marquee Mitra (Pilar 26).
3. **Perangkat Ajar (Kelas 7, 8, 9):** Menampilkan **33 dokumen Deep Learning nyata** (`CP`, `ATP`, `Prota`, `Promes`, `KKTP`, `Modul Ajar 1–6` tiap jenjang) lengkap dengan pembaca terstruktur (Bab, TP, JP, Dimensi Profil Lulusan, Langkah Mindful-Meaningful-Joyful, Asesmen + Soal PG/Esai), editor langsung, cetak PDF berkop resmi SMPN 1 Gondang, dan ekspor Excel `.xlsx` multi-sheet.
4. **Jurnal Mengajar:** Catat realisasi pertemuan harian & JP per kelas/rombel dengan undo toast saat hapus, filter periode aktif, dan cetak PDF resmi.
5. **Nilai & Kehadiran:** Rekap Nilai, Data Siswa (impor CSV), Presensi Harian, Ekskul & Peer Assessment, Kuis Majas, serta integrasi langsung **Koreksi LJK Presisi** (`koreksi-ljk.html`).
6. **Lainnya & Alat (22+ Modul):** Identitas Sekolah & Kop Surat 2 logo (default `logo-kab.png` & `logo-sekolah.png`), Preset Tema & Aksen Warna, Manajer Lintas Periode, Command Palette (`Ctrl+K`), QR Code & Mode Publik, Panduan/Petunjuk (`Guide`), serta Riwayat Versi (`update-notifier.js`).

### 5. Desain Basis Data (State & Periode)
- `periods`: `{ "2026/2027|Ganjil": { journals, assessments, attendance, extras, peers, letters, agenda } }`
- `devices`: Array perangkat ajar dengan struktur `{ id, grade, category, code, title, bab, semester, element, jp, status, notes, deepLearningDoc }`
- `students`: Master siswa `{ id, name, nisn, gender, grade, classGroup }`
- `calendarEvents`: Agenda & pengumuman kalender `{ id, dateIso, title, category, notes }`
- `profile`: 10 komponen identitas resmi sekolah (`PEMERINTAH KABUPATEN MOJOKERTO`, `DINAS PENDIDIKAN`, `SMPN 1 GONDANG`, `NPSN 20502646`, Kepala Sekolah `SUBAI, S.Pd.`, Guru `ILYAS, S.Pd.`, logo kiri/kanan).

### 6. Aturan Validasi & Logika Khusus
- Semua mutasi data dilindungi sanitasi HTML (`esc()`), tanpa nested template literals bermasalah, dan penghapusan dilengkapi **Toast Undo** (`Urungkan`).
- Mode Baca Publik (`?mode=publik`) menonaktifkan seluruh kontrol tambah/edit/hapus.
- Pergantian `Tahun Pelajaran` / `Semester` memisahkan arsip data operasional antar periode.
- Seluruh dokumen cetak PDF dan Excel `.xlsx` wajib menyertakan Kop Surat resmi 2 baris, tanda tangan Kepala Sekolah & Guru, serta footer kiri `<Nama Aplikasi> by Ilyas Auliya Alqarany @<tahun berjalan>` dan kanan `Waktu Unduh / Cetak`.

### 7. Rencana Antarmuka
- Bottom Navigation Bar 5-Slot (`Beranda`, `Perangkat`, `Jurnal`, `Nilai`, `Lainnya`) responsif HP/Tablet/Desktop (`safe-area-inset-bottom`, target sentuh `>= 44px`).
- Topbar dengan Command Palette (`Ctrl+K`), Lonceng Agenda, Semua Alat, Tema Gelap/Terang, Petunjuk (`Guide`), dan Info Versi.
- Floating WhatsApp CTA (`+628XXXXXX`) dengan badge agenda merah berkedip.
- Smart Floating Hover Tooltip Engine (`.sim-hover-tip`) dengan pintasan `Alt+H`.

### 8. Kriteria Pengujian
- Seluruh 33 dokumen Deep Learning Kelas 7, 8, 9 tampil, dapat dibaca utuh, diedit, dicetak PDF, dan diekspor Excel `.xlsx`.
- Semua modal alat (`web-features.js`) termasuk Portfolio (`student` & `target`), LJK Presisi, KKTP & RTL, Label Meja, Piagam Batch berjalan tanpa error konsol.
- PWA `manifest.webmanifest` & `sw.js` valid, `version.json` & `update-notifier.js` sinkron (v3.0.0 Build 23), GitHub & Vercel terhubung dan mengembalikan HTTP `200 OK`.

---

## ZONA BAWAH: MASTER CONTEXT & LOGIKA SISTEM TERKINI (LIVING CONTEXT)

- **Status Arsitektur Aktif:** Web App + PWA Modular (HTML5, CSS3, Vanilla JS, `deep-learning-data.js`, `app.js`, `web-features.js`, `lib/update-notifier.js`, `lib/mitra-showcase.js`, `lib/xlsx.full.min.js`, `lib/qrcode.min.js`, `koreksi-ljk.html`).
- **Versi Aktif:** `v3.18.0` (`Build 41`) — disinkronkan di `version.json`, `app.js`, `sw.js`, `index.html`, dan `PAKETAPLIKASI.MD`.
- **Integrasi Deep Learning:** 33 dokumen nyata dari `#DEEP LEARNING 7 BARU`, `#DEEP LEARNING 8 BARU`, `#DEEP LEARNING 9 BARU` (masing-masing jenjang: 1 CP, 1 ATP, 1 Prota, 1 Promes, 1 KKTP, dan 6 Modul Ajar Bab 1–6) + **72 soal PG & 33 soal Esai** (`questionBank`) dikemas ke `deep-learning-data.js` dan terhubung otomatis ke **Parade Foto Sinar Mitra (Top Halaman Utama)**, **Dikte Suara Universal (`id-ID` di Jurnal & seluruh menu teks/pencarian)**, **PWA Multi-Device Installable (HP/Tablet/iOS/iPad/Mac/PC)**, **Portal Bolak-Balik SIM Sekolah Pro (Lencana Status GAS, Presensi 2-Arah, Sync Siswa/Jadwal/Nilai SAS & Paket CBT `.cbt.json`, Kaldik Jatim 2026/2027)**, **LKPD Interaktif QR (`?mode=lkpd`)**, **Kearifan Lokal Mojokerto**, tab **Perangkat**, **Mode Presentasi LCD 18 Modul**, **Bank Soal Modul + Timer Proktor**, **Soal Uraian HOTS + Rubrik**, **Kartu Soal ANBK**, **Kisi-Kisi & Word (.doc) Paket A/B**, **Rubrik Menulis/Berbicara**, **Template, Leger, Raport Rombel `.xlsx` & CSV Dapodik/e-Rapor**, **Absensi Bulanan 1–31 & Surat Pembinaan >=85%**, **Papan Tagihan LKPD Rombel + WA**, **Kartu Saku Flashcard A4**, **Portofolio Kokurikuler & Piagam GLS/Mading PDF**, **Bundel Supervisi Kepsek PDF**, **Analisis Butir Soal LJK**, **Program Remedial & Pengayaan**, **Narasi P5 & WA Wali**, **Pengingat JadwalPro Harian**, **Kalkulator Target JP Efektif**, dan **Snapshot `.zip` / Ekspor Excel `.xlsx`**.
- **Pembaruan Terakhir (Build 41):** Mesin **Dikte Suara Universal** (`Web Speech API id-ID`, live interim, toggle stop, & dispatch event `input`/`change`) pada seluruh menu input teks & pencarian (`SiAdmin BI SMP` & `SIM Sekolah Pro`) termasuk Jurnal Mengajar, Agenda Kalender, Pengumuman, Surat Resmi, Perangkat Deep Learning, KBBI & `Ctrl+K`.
