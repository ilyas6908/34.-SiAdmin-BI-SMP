# PAKETAPLIKASI.MD — Standar Paket Aplikasi Ilyas Auliya Alqarany

Dokumen ini adalah **standar wajib** yang harus diterapkan pada setiap aplikasi buatan **Ilyas Auliya Alqarany** (termasuk **SiAdmin BI SMP** dan setiap proyek berikutnya).

## 1. Identitas & Hak Cipta
- **Format Nama Aplikasi:** Dinamis sesuai `app_name` / `metadata.json` (contoh pada proyek ini: `SiAdmin BI SMP`).
- **Format Pemilik / Pengembang:** `by Ilyas Auliya Alqarany`
- **Tahun Berjalan Dinamis:** `@<tahun berjalan>` (diambil otomatis dari kalender sistem, **bukan** angka hardcoded).
- **Kalimat Footer Baku:**
  ```text
  <NAMA APLIKASI> by Ilyas Auliya Alqarany @<tahun berjalan>
  ```

## 2. Versi, Nomor Build & Notifikasi Build (Di Atas Footer)
- **Sumber Versi Tunggal:** `versionName` dan `versionCode` diambil otomatis dari `BuildConfig.VERSION_NAME` dan `BuildConfig.VERSION_CODE`.
- **Notifikasi Build di Atas Footer Aplikasi:**
  - Tampil sebagai pita ringkas tepat di atas footer aplikasi saat ada build baru.
  - Memuat nomor build, versi, dan ringkasan rilis aktif sesuai versi yang sedang berjalan.
  - **Hilang setelah diketuk:** Saat pengguna mengklik notifikasi pembaruan, dialog **Riwayat Versi & Build** terbuka dan notifikasi otomatis disembunyikan untuk build tersebut (tersimpan di `SharedPreferences`), lalu akan muncul kembali secara otomatis ketika `versionCode` naik pada build berikutnya.
- **Aturan Kenaikan Versi:** Setiap pembaruan fitur atau perbaikan bug wajib menaikkan `versionCode` (build ke-N) dan menambahkan entri baru pada daftar `releaseHistory`.

## 3. Footer Aplikasi Persisten (Rata Tengah + Tombol Cek Update)
- **Posisi:** Selalu terlihat rapi di bagian bawah shell aplikasi (di atas area aman *navigation/gesture bar* sistem).
- **Tata Letak Rata Tengah:**
  1. Baris utama (tebal): `<NAMA APLIKASI> by Ilyas Auliya Alqarany @<tahun berjalan>`
  2. Baris sekolah (jika sudah diisi di menu Lainnya): `<Nama Sekolah> • NPSN: <NPSN> • <Kota/Alamat>`
  3. Baris pejabat/guru (jika sudah diisi di menu Lainnya): `Guru: <Nama Guru> (NIP. <NIP>) • Kepsek: <Nama Kepsek> (NIP. <NIP>)`
  4. Tombol kapsul (*pill*) berbingkai: `Seri Versi v<VERSION_NAME> • Build <VERSION_CODE> • Cek Update` (area sentuh minimal `48.dp`) untuk memeriksa pembaruan & membuka riwayat versi.

## 4. Standar Footer Dokumen Siap Cetak (PDF / Print)
Setiap dokumen yang diekspor, diunduh, atau dicetak (CP/ATP, Prota, Promes, Modul Ajar, Asesmen, Jurnal Mengajar, Rekap Nilai, dan Bundel Administrasi) **WAJIB** memuat:
- **Kop Surat / Header Resmi** (nama sekolah, NPSN, alamat, tahun pelajaran, semester).
- **Isi Terstruktur** rapi dalam margin kertas A4.
- **Blok Tanda Tangan** (Mengetahui Kepala Sekolah & Guru Mata Pelajaran, lengkap dengan NIP).
- **Footer Cetak Wajib di Setiap Halaman:**
  - **Rata Kiri:** `<NAMA APLIKASI> by Ilyas Auliya Alqarany @<tahun berjalan>`
  - **Rata Kanan:** `<Tanggal & Waktu Unduh/Cetak>` (format Indonesia, contoh: `01 Jan 2027, 03:54 WIB`)

## 5. Standar Navigasi Bawah 5-Slot Pill-Glass (Wajib Setiap Aplikasi)
- **Struktur Menu (Maksimal 5 item):**
  - Diawali **`Beranda`** (ikon *gauge-arc*), diikuti 3 menu/aksi inti aplikasi (pada **SiAdmin BI SMP**: **`Jurnal`** ikon buku, **`Nilai`** ikon dokumen centang, **`Scan LJK`** ikon kamera langsung ke mesin LJK), dan diakhiri **`Lainnya`** dengan ikon kotak 4 titik (*drawer* & pusat **Perangkat Ajar Deep Learning**, Pengaturan, serta Semua Alat).
- **Gaya Visual Item Aktif (Pill-Glass Teal-Mint):** Bilah gelap *teal-charcoal* (`#0F1D22`); item aktif berbentuk kapsul membulat (`16px`) dengan latar kaca lembut (`rgba(45, 212, 191, 0.12)`), garis bingkai tipis (`rgba(94, 234, 212, 0.34)`), serta ikon & label tebal cyan-mint (`#5EEAD4`; adaptif mode terang `#0D9488`).
- **Responsif Semua Perangkat:** Ponsel, Tablet, iOS, iPad, Android, PC, Laptop & Mac (`env(safe-area-inset-bottom)`), area sentuh minimum `44px–48px`.

## 6. Standar Khusus Domain SiAdmin BI SMP & Deploy Web
- **Pengelompokan Perangkat Ajar:** Dikelompokkan per jenjang **Kelas 7**, **Kelas 8**, dan **Kelas 9** (Kurikulum Merdeka Fase D — Bahasa Indonesia).
- **Fitur Lanjutan:** Asisten AI teks/soal/LKPD, Koreksi Esai via Foto (AI), Deskripsi Rapor (e-Rapor), Logo Kop PDF, Jadwal Mengajar & Notifikasi Jam Mengajar, Dikte Suara Jurnal, Kalender Pekan Efektif & JP, Grafik Progres & Kehadiran, Scan LJK AI, Analisis Butir Soal (Indeks P, Daya Pembeda DP & Pengecoh), Remedial (MAX), Pengayaan, Bank Soal + Acak Paket A/B & LJK PDF, 8 Dimensi Profil Lulusan (Kemendikdasmen), Bundel Supervisi Kepsek (1 Klik PDF), Bobot Nilai Akhir Rapor, Piagam Apresiasi PDF, Cadangan & Pulihkan JSON (ringkasan lengkap), Rubrik Unjuk Kerja (Pidato/Diskusi/Drama), Pengingat Ujian & Rapor, Kartu Belajar (Flashcard) AI, Tren Lintas Semester, Arsip Tahun Pelajaran & Kenaikan Kelas Otomatis, Surat & Laporan Orang Tua (PDF), Generator Kisi-Kisi & Kartu Soal AI, Jurnal Literasi Sekolah (GLS), Pencarian Cepat Lintas Modul (rute kelas/sub-tab/alat), Spinner Roda Pengacak Nama & Pembagi Kelompok (PDF), Pengacak Tempat Duduk & Denah Kelas (Landscape A4), Presensi Harian & Rekap Bulanan (Landscape A4), Berita Acara & Surat Tugas Ujian (2 Hal. PDF), Catatan Konseling & Apresiasi Kedisiplinan Siswa, Impor PDF Asli Kelas 7/8/9 Tanpa Kompresi + Penampil PDF Internal, Timer Diskusi/Kuis/Ujian Interaktif, Daftar Cek Kelengkapan Tugas (PDF), Kartu Peserta Ujian STS/SAS/SAT (PDF), Peta Pikiran (Mind Map) & Kerangka Teks AI (Landscape A4), Ekspor Template e-Rapor (CSV/Excel & PDF), Generator Soal Cepat dari Materi PDF/Teks (AI), Papan Skor Kelompok & Kalkulator Kuis Cepat (PDF), Catatan Pertemuan Wali Murid & Tanda Tangan Digital Dialog Anti-Geser (PDF), Bank Teks Bacaan & Kamus KBBI/EYD V + Cek Kalimat AI, Dashboard Heatmap Progres Ketuntasan Per Rombel & TP (Landscape A4), Menu Ringkas Semua Alat Nilai, Laporan Bulanan Kepala Sekolah (1-Klik PDF), Bank Soal HOTS & Tryout ANBK/Literasi Kelas 7–9 (+ Timer & PDF Kunci), Portofolio Mading & Ekstrakurikuler Literasi (+ Foto & Piagam Penulis Terbaik), Kartu QR Presensi & Validasi Cepat Ujian (CameraX + ZXing Offline & Fallback Manual), Dashboard Progres Target Prota/Promes vs Realisasi JP (Landscape A4), Mode Gelap (Baku)/Terang & Skala Font Bacaan Seragam Semua Device, Web App Interaktif GitHub Pages (Seluruh 5 Menu Aktif + LocalStorage + Cetak PDF), Bank Majas, Idiom & Peribahasa SMP + Kuis Kilat (PDF), Rekap Nilai Ekstrakurikuler & Penilaian Antar-Teman (PDF), Generator Surat Keterangan Aktif, Lomba & Dispensasi Siswa (PDF Berkop Resmi), Mesin Koreksi LJK Presisi (by Ilyas) Tertanam Penuh + Impor Hasil LJK → Rekap Nilai Cloud, Template Lembar LJK BI 20/30/40 PG + Esai (A4/F4 PDF), Kalender Agenda Proyek & Tenggat Tugas Siswa (PDF), Bundel Portofolio Digital Siswa Per Semester (1-Klik PDF), Label Nama Meja & Nomor Bangku (12/hal. A4) + Denah Pengawas Ruang Ujian (PDF), Rekap Prestasi & Kejuaraan Bahasa Indonesia (+ Foto Piagam Photo Picker & PDF), Sinkronisasi Cloud Firebase Web (Konfigurasi Lokal Tanpa Kunci Tertanam) & Bridge JSON Android ↔ Web, **Piagam Juara Batch (Landscape A4 PDF)**, **Daftar Hadir & Berita Acara Ruang Ujian Sinkron Label Meja (2 Hal. A4)**, **Analisis Ketercapaian KKTP & Rencana Tindak Lanjut (RTL) AI/PDF**, **Mode PWA Offline Penuh (`manifest.webmanifest` + `sw.js`) & Pengingat Tenggat di GitHub Pages**, serta **Paritas Penuh Web GitHub Pages (`web-features.js`, 22 modul)**.
- **Aturan Wajib Saran Pengembangan Berkelanjutan:** Setiap selesai eksekusi pembaruan / build, **WAJIB** selalu menyajikan **saran pengembangan baru** yang relevan untuk iterasi berikutnya (dan memperbarui daftar `developmentSuggestions` di `AppMetadata.kt`).

## 7. Standar Identitas Sekolah & Kop Surat Resmi (Editable)
Setiap aplikasi dalam paket wajib menyediakan **10 komponen identitas sekolah resmi** yang dapat diubah langsung melalui menu **Lainnya** (tersinkron ke Cloud Firestore & cadangan JSON lokal) dan ditampilkan otomatis di footer aplikasi, blok tanda tangan, serta kop surat seluruh dokumen PDF:
1. **Pemerintah Daerah / Instansi Induk:** `PEMERINTAH KABUPATEN MOJOKERTO`
2. **Dinas / Naungan:** `DINAS PENDIDIKAN`
3. **Nama Sekolah:** `SMPN 1 GONDANG`
4. **Alamat Lengkap:** `Jalan Raya Karangkuten, Kecamatan Gondang, Kabupaten Mojokerto 61372`
5. **NPSN:** `20502646`
6. **Tahun Pelajaran:** `2026/2027` *(editabel)*
7. **Semester:** Drop-down pilihan `Ganjil` / `Genap`
8. **Kepala Sekolah:** `SUBAI, S.Pd.` — **NIP:** `196812071997031003`
9. **Nama Guru:** `ILYAS, S.Pd.` — **NIP:** `196908052007011026`
10. **Logo Kop Surat (Bisa Diubah):** **Logo Kabupaten (Kiri)** & **Logo Sekolah (Kanan)** diunggah/diganti lewat galeri (`Photo Picker`, tanpa izin penyimpanan luas).

## 8. Riwayat Build Standar (SiAdmin BI SMP)
| Build | Versi | Tanggal | Ringkasan Pembaruan |
| :---: | :---: | :---: | :--- |
| Build 26 | v3.3.0 | 2027-01-02 | **Analisis Butir Soal PG Langsung di Web dari Hasil Scan LJK** (Indeks Kesukaran $P$, Daya Pembeda $DP$, Distribusi Pengecoh A/B/C/D + Cetak PDF & Ekspor Excel), **Mode Dikte Suara Web Speech API (`id-ID`) di Jurnal Mengajar**, serta **Sinkronisasi Standar Navigasi Bawah 5-Slot Pill-Glass ke Aplikasi Ekosistem `ilyas6908`**. |
| Build 25 | v3.2.0 | 2027-01-02 | **Navigasi Bawah 5-Slot Pill-Glass Standar Baku** (`Beranda`, `Jurnal`, `Nilai`, `Scan LJK`, `Lainnya` + akses cepat `Perangkat Ajar Deep Learning` di `Lainnya` & `Beranda` dan ditambahkan permanen ke `PAKETAPLIKASI.MD`), **Sinkron Kunci Jawaban Otomatis Paket A/B → Mesin Koreksi LJK (`localStorage.ljk1`)**, **Generator RPP / Modul Ajar Ringkas 1-Halaman & LKPD PDF**, serta **Import Rombel & Nilai Massal langsung dari Excel `.xlsx`/`.xls` (`lib/xlsx.full.min.js`)**. |
| Build 24 | v3.1.0 | 2027-01-02 | **Ekstraktor Bank Soal 18 Modul Ajar (`72 PG + 33 Esai`) + Kuis Interaktif & Acak Paket A/B PDF**, **Matriks Ceklis Minggu Efektif Interaktif pada Promes (`Jul–Jun`, Isi Otomatis & Cetak PDF `✓`)**, serta **Sinkronisasi Cloud Firestore Real-Time (`Push & Pull`) untuk `mitraShowcase`**. |
| Build 23 | v3.0.0 | 2027-01-02 | **Reka Ulang 26 Pilar `PAKETAPLIKASI.MD` + Integrasi 33 Dokumen Deep Learning Nyata (`deep-learning-data.js`)** dari folder `#DEEP LEARNING 7/8/9 BARU` (CP BSKAP 046/H/KR/2025, ATP, Prota, Promes, KKTP & 18 Modul Ajar Bab 1–6 VII–IX), Manajer Lintas Periode (`Tahun Pelajaran × Semester`), Kalender Grid 1 Bulan + Badge WA & Lonceng, Parade Foto Sinar Mitra (`mitra-showcase.js`), `update-notifier.js`, Command Palette AI (`Ctrl+K`), Ekspor Excel multi-sheet `.xlsx`, Mode Baca Publik (`?mode=publik`) + QR Dinamis, Tur Sorot + Toast Undo, perbaikan bug Portofolio, serta sinkron GitHub & Vercel (`siadmin-bi-smp`). |
| Build 22 | v2.9.0 | 2027-01-01 | **Piagam Juara Batch Landscape A4** (`v2.24`), **Daftar Hadir & Berita Acara Ruang Ujian Sinkron Label Meja (2 hal. A4)** (`v2.25`), **Analisis Ketercapaian KKTP & RTL AI/PDF** (`v2.26`), serta **Mode PWA Offline (`manifest.webmanifest`, `sw.js`) & Pengingat Tenggat di GitHub Pages** (`v2.27`, kini 22 modul paritas penuh). |
| Build 21 | v2.8.0 | 2027-01-01 | **Sinkronisasi Cloud & Bridge JSON Web ↔ Android** (`v2.20`, konfigurasi Firebase Web opsional di `localStorage` tanpa kunci tertanam/login anonim + jembatan JSON 1-klik), **Label Nama Meja (12/hal. A4) & Denah Pengawas Ruang Ujian** (`v2.21`), **Rekap Prestasi & Kejuaraan Bahasa Indonesia (+ Foto Piagam Photo Picker & PDF)** (`v2.22`), serta **Bank Soal Multigenre & Tryout AKM Khusus Kelas 7 & 8** (`v2.23`, kini 5 paket Kelas 7–9 di Android & Web). |
| Build 20 | v2.7.0 | 2027-01-01 | **Impor Hasil Koreksi LJK Presisi ke Rekap Nilai Cloud** (`v2.16`), **Template Lembar LJK BI 20/30/40 PG + Esai A4/F4** (`v2.17`), **Kalender Agenda Proyek & Tenggat Tugas PDF** (`v2.18`), **Bundel Portofolio Digital Siswa 1-Klik PDF** (`v2.19`), serta **Paritas Penuh GitHub Pages (`web-features.js`)** mencakup Pencarian Global, Semua Alat (16 modul), Denah Duduk, Skor Kuis, Cek Tugas, GLS, Mading, 8 Dimensi, Wali Murid, Kartu Ujian, ANBK, Heatmap & Laporan Bulanan Kepsek. |
| Build 19 | v2.6.0 | 2027-01-01 | **Penanaman Presisi `koreksi-ljk.html` (by Ilyas)** di **Android** (`WebView` layar penuh, pemilih foto/ganda, izin kamera runtime, cetak PDF langsung, jembatan unduhan `window.claude` → `MediaStore Downloads`/SAF untuk PDF/Word/Excel/CSV/JSON, serta tombol Sinkron Identitas SMPN 1 Gondang) dan **GitHub Pages** (`koreksi-ljk.html` + overlay layar penuh + fallback unduhan Blob browser). |
| Build 18 | v2.5.0 | 2027-01-01 | **Tampilan Seragam Semua Device & Perbaikan Kontras Hero/Login**, **Web App Interaktif GitHub Pages** (tampilan awal persis foto + 5 menu aktif penuh dengan `localStorage`, CSV, JSON & PDF), **Mode Gelap/Terang/Sistem & Ukuran Font Bacaan**, **Bank Majas/Idiom/Peribahasa + Kuis Kilat (PDF)**, **Rekap Nilai Ekstrakurikuler & Peer Assessment (PDF)**, serta **Generator Surat Resmi Siswa PDF** (Aktif, Lomba & Dispensasi). |
| Build 17 | v2.4.0 | 2027-01-01 | **Bank Soal HOTS & Tryout ANBK/Literasi Kelas 9** (timer, koreksi otomatis & PDF kunci), **Portofolio Mading & Ekstrakurikuler Literasi** (foto, bintang terbaik, edisi PDF & Piagam Penulis Terbaik), **Kartu QR Presensi & Validasi Cepat Ujian** (CameraX + ZXing offline, fallback NISN manual, auto-hadir & 8 kartu/hal. A4), serta **Dashboard Progres Target Prota/Promes vs Realisasi JP** (peringatan <50% & Landscape A4). |
| Build 16 | v2.3.0 | 2027-01-01 | **Standar Identitas Resmi SMPN 1 Gondang (10 poin)**, **Kop Surat terpusat (`KopSuratHelper`)** di seluruh 10 eksportir PDF, **Drop-down Semester (`Ganjil`/`Genap`)**, pratinjau langsung Kop Surat & tombol `Default`, slot **Logo Kabupaten (kiri) & Logo Sekolah (kanan)** yang dapat diubah, pembaruan aturan Firestore + cadangan JSON lokal, serta pencatatan standar resmi ke `PAKETAPLIKASI.MD`. |
| Build 15 | v2.2.0 | 2027-01-01 | **Audit & perbaikan jalur menu menyeluruh** (dialog TTD anti-geser, rute Pencarian Global langsung ke kelas/sub-tab/alat, menu ringkas Semua Alat, BackHandler tablet, ringkasan JSON lengkap, Papan Skor), **Notifikasi Jadwal Mengajar**, **Bank Teks & Kamus KBBI/EYD V (+ Cek AI)**, **Heatmap Ketuntasan TP/Rombel (Landscape A4)**, serta **Laporan Bulanan Kepala Sekolah (1-Klik PDF)**. |
| Build 14 | v2.1.0 | 2027-01-01 | **Ekspor Template Rekap Nilai e-Rapor** (CSV/Excel UTF-8 BOM + PDF Landscape), **Generator Soal Cepat dari Materi PDF/Teks (AI)** (+ Bank Soal & PDF Kunci), **Papan Skor Kelompok & Kalkulator Kuis Cepat** (sinkron Spinner + PDF), serta **Catatan Pertemuan Wali Murid & Tanda Tangan Digital** (Ortu & Guru + Berita Acara PDF). |
| Build 13 | v2.0.0 | 2027-01-01 | **Impor File PDF Asli Kelas 7, 8 & 9 Tanpa Kompresi + Penampil PDF Internal** (zoom cubit, navigasi halaman, salinan asli & cetak langsung), perbaikan bug Denah/Presensi/Jurnal/Rapor, **Timer Interaktif**, **Cek Kelengkapan Tugas (PDF)**, **Kartu Peserta Ujian (8/hal. A4)**, serta **Peta Pikiran (Mind Map) AI (Landscape A4)**. |
| Build 12 | v1.9.0 | 2027-01-01 | **Spinner Roda Pengacak Nama & Pembagi Kelompok Siswa** (+ PDF & riwayat), **Pengacak Tempat Duduk & Denah Kelas** (swap manual & Landscape A4), **Daftar Hadir Harian & Rekap Presensi Bulanan** (Landscape A4), **Template Surat Tugas & Berita Acara Ujian** (+ Daftar Hadir Peserta), dan **Catatan Konseling & Apresiasi Kedisiplinan** (8 Dimensi Lulusan). |
| Build 11 | v1.8.0 | 2027-01-01 | **Surat Undangan & Laporan Orang Tua (PDF)**, **Generator Kisi-Kisi & Kartu Soal Otomatis AI** (Landscape A4), **Catatan Literasi & Bintang Baca GLS**, **Pencarian Cepat Lintas Modul**, serta penguncian aturan wajib saran baru tiap selesai eksekusi. |
| Build 10 | v1.7.0 | 2027-01-01 | **Pengingat Jadwal Ujian & Tenggat Rapor** (checklist di Beranda), **Kartu Belajar (Flashcard) & Ringkasan Materi AI** (+ PDF siap gunting), **Statistik Tren Lintas Semester & 8 Dimensi**, serta **Arsip Tahun Pelajaran & Kenaikan Kelas Otomatis (7→8, 8→9, 9→Lulus)**. |
| Build 9 | v1.6.0 | 2027-01-01 | Perhitungan **Bobot Nilai Akhir Rapor** (+ Leger PDF), cetak **Piagam Apresiasi Landscape A4** (Pengayaan & SB 8 Dimensi), **Cadangan & Pulihkan Data Lokal (1 File JSON)**, serta **Rubrik Unjuk Kerja (Pidato, Diskusi & Drama)**. |
| Build 8 | v1.5.0 | 2027-01-01 | Pengacakan Paket Soal A/B + LJK Kosong PDF, Portofolio **8 Dimensi Profil Lulusan (Kemendikdasmen)** + foto karya, **Bundel Supervisi Kepsek (1 Klik PDF)**, dan **Dikte Jurnal Mengajar (Voice-to-Journal)**. |
| Build 7 | v1.4.0 | 2027-01-01 | Koreksi Esai via Foto (EYD V & rubrik AI), Grafik Progres & Rekap Kehadiran, Kalender Pendidikan & Pekan Efektif/JP, Daya Pembeda (DP), Efektivitas Pengecoh A/B/C/D, dan Bank Soal PDF. |
| Build 6 | v1.3.0 | 2027-01-01 | Modul lengkap Analisis Butir Soal PG (Indeks Kesukaran P & Rekomendasi Butir), Program Remedial (Nilai Akhir MAX), dan Program Pengayaan sesuai format Kurikulum Merdeka — terhubung otomatis dengan LJK AI & cetak PDF 4 bagian (Portrait + Landscape). |
| Build 5 | v1.2.0 | 2027-01-01 | Asisten AI teks/soal/LKPD, Deskripsi Rapor otomatis (e-Rapor), Logo Pemda & Sekolah di kop surat PDF, Jadwal Mengajar & pengingat jurnal, serta Scan LJK otomatis (AI) & Analisis Butir Soal. |
| Build 4 | v1.1.1 | 2027-01-01 | Notifikasi pembaruan hilang saat diklik, footer rata tengah dengan tombol pill `Cek Update`, footer dokumen cetak kembali kiri-kanan murni, serta penghapusan tautan share langsung. |
| Build 3 | v1.1.0 | 2027-01-01 | Koreksi LJK foto + kunci jawaban, impor/ekspor CSV, serta konfigurasi auto-deploy GitHub Pages & Vercel. |
| Build 2 | v1.0.1 | 2027-01-01 | Navigasi bawah pill-style berbingkai (`Beranda`, `Perangkat`, `Jurnal`, `Nilai`, `Lainnya` ikon grid), adaptif semua perangkat (HP/Tablet/Web), dan pembaruan `PAKETAPLIKASI.MD`. |
| Build 1 | v1.0.0 | 2027-01-01 | Rilis perdana: Menu Kelas 7–9, Jurnal Mengajar, Rekap Nilai, Sinkronisasi Cloud Google, Cetak PDF A4 & Standar PAKETAPLIKASI.MD. |
