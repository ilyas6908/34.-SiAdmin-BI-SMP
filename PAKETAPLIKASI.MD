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
- **Tampilan Versi di Footer:** Wajib menampilkan versi aplikasi dan nomor build, contoh: `v1.0.0 (Build 1)`.
- **Notifikasi Build di Atas Footer Aplikasi:**
  - Tampil sebagai pita/strip ringkas tepat di atas footer aplikasi.
  - Memuat nomor build, versi, dan ringkasan rilis aktif sesuai versi yang sedang berjalan.
  - Contoh: `Build #1 • v1.0.0 — Rilis perdana: Perangkat Kelas 7–9, Sinkronisasi Cloud Google & Cetak PDF`.
  - Dapat diketuk pengguna untuk membuka **Riwayat Build & Catatan Rilis**.
- **Aturan Kenaikan Versi:** Setiap pembaruan fitur atau perbaikan bug wajib menaikkan `versionCode` (build ke-N) dan menambahkan entri baru pada daftar `AppReleaseHistory`.

## 3. Footer Aplikasi Persisten
- **Posisi:** Selalu terlihat rapi di bagian bawah layar shell aplikasi (di atas area aman *navigation/gesture bar* sistem) atau di bawah navigasi bawah sesuai ergonomi layar.
- **Tata Letak:**
  - Kiri: `<NAMA APLIKASI> by Ilyas Auliya Alqarany @<tahun berjalan>`
  - Kanan: `v<VERSION_NAME> (Build <VERSION_CODE>)`

## 4. Standar Footer Dokumen Siap Cetak (PDF / Print)
Setiap dokumen yang diekspor, diunduh, atau dicetak (CP/ATP, Prota, Promes, Modul Ajar, Asesmen, Jurnal Mengajar, Rekap Nilai, dan Bundel Administrasi) **WAJIB** memuat:
- **Kop Surat / Header Resmi** (nama sekolah, NPSN, alamat, tahun pelajaran, semester).
- **Isi Terstruktur** rapi dalam margin kertas A4.
- **Blok Tanda Tangan** (Mengetahui Kepala Sekolah & Guru Mata Pelajaran, lengkap dengan NIP).
- **Footer Cetak Wajib di Setiap Halaman:**
  - **Rata Kiri:** `<NAMA APLIKASI> by Ilyas Auliya Alqarany @<tahun berjalan>`
  - **Rata Kanan:** `<Tanggal & Waktu Unduh/Cetak>` (format Indonesia, contoh: `01 Jan 2027, 03:54 WIB`)

## 5. Navigasi Bawah & Pola Multi-Perangkat
- **Struktur Navigasi Utama:** Dimulai dari **`Home`**, diikuti menu inti sesuai fungsi aplikasi (**`Perangkat`**, **`Jurnal`**, **`Nilai`**), dan ditutup dengan **`Lainnya`**.
- **Dukungan Multi-Perangkat (Responsive & Adaptive):**
  - Ponsel (`Compact`, lebar < 600dp): `NavigationBar` di bagian bawah.
  - Tablet / Foldable / Desktop (`Medium` / `Expanded`, lebar >= 600dp): otomatis beralih ke `NavigationRail` di sisi kiri dengan lebar konten terkelola nyaman.
  - Mendukung sinkronisasi cloud multi-perangkat berbasis akun Google agar data tetap utuh saat berpindah HP, tablet, atau perangkat baru.

## 6. Standar Khusus Domain SiAdmin BI SMP
- **Pengelompokan Perangkat Ajar:** Wajib dikelompokkan per jenjang **Kelas 7**, **Kelas 8**, dan **Kelas 9** (Kurikulum Merdeka Fase D — Bahasa Indonesia).
- **Cakupan Perangkat:** CP & ATP, Prota, Promes, Modul Ajar, serta Asesmen & Rubrik.

## 7. Riwayat Build Standar (SiAdmin BI SMP)
| Build | Versi | Tanggal | Ringkasan Pembaruan |
| :---: | :---: | :---: | :--- |
| Build 1 | v1.0.0 | 2027-01-01 | Rilis perdana: Menu Kelas 7–9, Jurnal Mengajar, Rekap Nilai, Sinkronisasi Cloud Google, Cetak PDF A4 & Standar PAKETAPLIKASI.MD. |
