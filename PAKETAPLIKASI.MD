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
- **Tampilan Versi di Footer:** Wajib menampilkan versi aplikasi dan nomor build, contoh: `v1.1.0 (Build 3)`.
- **Notifikasi Build di Atas Footer Aplikasi:**
  - Tampil sebagai pita/strip ringkas tepat di atas footer aplikasi.
  - Memuat nomor build, versi, dan ringkasan rilis aktif sesuai versi yang sedang berjalan.
  - Contoh: `Build #3 • v1.1.0 — Koreksi LJK Foto, Impor/Ekspor CSV, Validasi Cetak & Siap Vercel/GitHub`.
  - Dapat diketuk pengguna untuk membuka **Riwayat Build & Catatan Rilis**.
- **Aturan Kenaikan Versi:** Setiap pembaruan fitur atau perbaikan bug wajib menaikkan `versionCode` (build ke-N) dan menambahkan entri baru pada daftar `AppReleaseHistory`.

## 3. Footer Aplikasi Persisten
- **Posisi:** Selalu terlihat rapi di bagian bawah layar shell aplikasi (di atas area aman *navigation/gesture bar* sistem).
- **Tata Letak:**
  - Kiri: `<NAMA APLIKASI> by Ilyas Auliya Alqarany @<tahun berjalan>`
  - Kanan: `v<VERSION_NAME> (Build <VERSION_CODE>)`

## 4. Standar Footer Dokumen Siap Cetak (PDF / Print)
Setiap dokumen yang diekspor, diunduh, atau dicetak (CP/ATP, Prota, Promes, Modul Ajar, Asesmen, Jurnal Mengajar, Rekap Nilai, dan Bundel Administrasi) **WAJIB** memuat:
- **Kop Surat / Header Resmi** (nama sekolah, NPSN, alamat, tahun pelajaran, semester).
- **Isi Terstruktur** rapi dalam margin kertas A4.
- **Blok Tanda Tangan** (Mengetahui Kepala Sekolah & Guru Mata Pelajaran, lengkap dengan NIP) serta **Kode Verifikasi Dokumen**.
- **Footer Cetak Wajib di Setiap Halaman:**
  - **Rata Kiri:** `<NAMA APLIKASI> by Ilyas Auliya Alqarany @<tahun berjalan>`
  - **Rata Kanan:** `<Tanggal & Waktu Unduh/Cetak>` (format Indonesia, contoh: `01 Jan 2027, 03:54 WIB`)

## 5. Standar Navigasi Bawah Pill-Style (Multi-Device)
- **Struktur Menu (Maksimal 5 item):**
  - Diawali **`Beranda`**, diikuti menu inti sesuai fungsi aplikasi (pada **SiAdmin BI SMP**: **`Perangkat`**, **`Jurnal`**, **`Nilai`**), dan diakhiri **`Lainnya`** dengan ikon kotak 4 titik (`GridView`).
- **Gaya Visual Item Aktif (Pill Berbingkai):** Kapsul membulat (`16.dp`) dengan latar kontras lembut, garis bingkai tipis, ikon & label tebal warna aksen.
- **Responsif Semua Perangkat:** Ponsel (< 600dp) memakai `PillBottomNavigationBar`; Tablet/Foldable/Desktop (>= 600dp) memakai `PillNavigationRail` bergaya pill yang sama. Area sentuh minimum **48.dp**.

## 6. Standar Khusus Domain SiAdmin BI SMP & Deploy Web
- **Pengelompokan Perangkat Ajar:** Dikelompokkan per jenjang **Kelas 7**, **Kelas 8**, dan **Kelas 9** (Kurikulum Merdeka Fase D — Bahasa Indonesia).
- **Fitur Lanjutan v1.1.0:** Koreksi LJK (pratinjau foto + kunci jawaban + hitung skor otomatis), impor/ekspor CSV daftar siswa & rekap nilai, kode verifikasi cetak PDF, serta konfigurasi siap auto-deploy **GitHub Pages** (`.github/workflows/pages.yml`) dan **Vercel** (`vercel.json`).

## 7. Riwayat Build Standar (SiAdmin BI SMP)
| Build | Versi | Tanggal | Ringkasan Pembaruan |
| :---: | :---: | :---: | :--- |
| Build 3 | v1.1.0 | 2027-01-01 | Koreksi LJK foto + kunci jawaban, impor/ekspor CSV, kode validasi PDF, konfigurasi auto-deploy GitHub Pages & Vercel, serta tombol salin link share. |
| Build 2 | v1.0.1 | 2027-01-01 | Navigasi bawah pill-style berbingkai (`Beranda`, `Perangkat`, `Jurnal`, `Nilai`, `Lainnya` ikon grid), adaptif semua perangkat (HP/Tablet/Web), dan pembaruan `PAKETAPLIKASI.MD`. |
| Build 1 | v1.0.0 | 2027-01-01 | Rilis perdana: Menu Kelas 7–9, Jurnal Mengajar, Rekap Nilai, Sinkronisasi Cloud Google, Cetak PDF A4 & Standar PAKETAPLIKASI.MD. |
