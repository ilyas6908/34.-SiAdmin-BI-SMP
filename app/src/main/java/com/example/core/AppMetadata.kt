package com.example.core

import android.content.Context
import com.example.BuildConfig
import java.util.Calendar

data class ReleaseNote(
    val versionName: String,
    val buildNumber: Int,
    val releaseDate: String,
    val headline: String,
    val highlights: List<String>
)

data class RoadmapSuggestion(
    val targetVersion: String,
    val title: String,
    val description: String
)

/**
 * Standar PAKETAPLIKASI.MD milik Ilyas Auliya Alqarany.
 * Sumber tunggal identitas aplikasi, tahun berjalan dinamis, versi, build, dan catatan rilis.
 */
object AppMetadata {
    const val APP_NAME = "SiAdmin BI SMP"
    const val DEVELOPER_NAME = "Ilyas Auliya Alqarany"
    const val PACKAGE_STANDARD_NAME = "PAKETAPLIKASI.MD"
    const val GITHUB_PAGES_URL = "https://ilyas6908.github.io"

    private const val PREFS_NAME = "siadmin_app_prefs"
    private const val KEY_DISMISSED_BUILD = "dismissed_build_number"

    val versionName: String
        get() = BuildConfig.VERSION_NAME

    val buildNumber: Int
        get() = BuildConfig.VERSION_CODE

    fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    fun footerCopyrightText(year: Int = currentYear()): String =
        "$APP_NAME by $DEVELOPER_NAME @$year"

    fun versionBadgeText(): String =
        "v$versionName (Build $buildNumber)"

    fun versionCheckPillText(): String =
        "Seri Versi v$versionName • Build $buildNumber • Cek Update"

    fun buildNotificationText(): String {
        val current = currentReleaseNote()
        return "Build #${current.buildNumber} • v${current.versionName} — ${current.headline}"
    }

    fun isBuildNotificationDismissed(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_DISMISSED_BUILD, -1) == buildNumber
    }

    fun dismissBuildNotification(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_DISMISSED_BUILD, buildNumber)
            .apply()
    }

    val releaseHistory: List<ReleaseNote> = listOf(
        ReleaseNote(
            versionName = "2.9.0",
            buildNumber = 22,
            releaseDate = "01 Jan 2027",
            headline = "Piagam Batch, Daftar Hadir & Berita Acara Ujian, Analisis KKTP/RTL AI & PWA Offline GitHub Pages",
            highlights = listOf(
                "Cetak Piagam Juara & Sertifikat Literasi Batch PDF (v2.24): hasilkan seluruh piagam Landscape A4 berbingkai navy-emas bernomor urut otomatis langsung dari Rekap Prestasi BI di Android & GitHub Pages.",
                "Daftar Hadir & Berita Acara Ruang Ujian Sinkron Label Meja (v2.25): 2 halaman A4 resmi (kolom tanda tangan zig-zag peserta sesuai nomor bangku + formulir berita acara pengawas) langsung dari modal Label Nama Meja.",
                "Analisis Ketercapaian KKTP & Rencana Tindak Lanjut (RTL) AI (v2.26): pemetaan otomatis materi/siswa di bawah KKTP (70/75/78/80), penyusun RTL via Firebase AI Logic (Android) + draf cepat offline (Android & Web), lengkap cetak PDF resmi.",
                "Mode PWA Offline Penuh & Pengingat Tenggat di GitHub Pages (v2.27): dilengkapi manifest.webmanifest, Service Worker (sw.js), tombol pasang aplikasi web, dan notifikasi browser tenggat proyek H-7."
            )
        ),
        ReleaseNote(
            versionName = "2.8.0",
            buildNumber = 21,
            releaseDate = "01 Jan 2027",
            headline = "Label Meja & Denah Ruang Ujian, Rekap Prestasi BI, Bank Soal AKM Kelas 7–9 & Sinkronisasi Cloud Web",
            highlights = listOf(
                "Sinkronisasi Cloud & Bridge JSON Web ↔ Android (v2.20): di GitHub Pages guru dapat mengisi konfigurasi Firebase Web milik sendiri (Google Sign-In + Firestore, tersimpan lokal tanpa kunci tertanam & tanpa login anonim) atau memakai jembatan Ekspor/Pulihkan JSON 1-klik.",
                "Cetak Label Nama Meja (12 kartu/hal. A4) & Denah Pengawas Ruang Ujian (v2.21): tersedia di Android dan GitHub Pages lengkap filter rombel, pilihan 2–5 kolom bangku, nomor peserta otomatis, kop resmi SMPN 1 Gondang, dan blok tanda tangan.",
                "Rekap Prestasi & Sertifikat Kejuaraan Bahasa Indonesia (v2.22): arsip juara FLS2N, puisi, cerpen, debat, pidato, pantun, jurnalistik & literasi lengkap lampiran foto piagam via Android Photo Picker (tanpa izin penyimpanan luas) dan laporan PDF Kepala Sekolah.",
                "Bank Soal Teks Multigenre & Tryout AKM Khusus Kelas 7 & 8 (v2.23): AnbkLiteracyStore diperluas menjadi 5 paket (Kelas 7 Deskripsi Wisata Lokal, Kelas 8 Eksposisi Bebas Perundungan, + 3 paket Kelas 9), dan Web GitHub Pages kini mendukung pilihan paket Kelas 7/8/9 + cetak soal & kunci PDF.",
                "Cadangan lokal JSON (LocalBackupManager) otomatis menyertakan data Rekap Prestasi Bahasa Indonesia."
            )
        ),
        ReleaseNote(
            versionName = "2.7.0",
            buildNumber = 20,
            releaseDate = "01 Jan 2027",
            headline = "Impor LJK Presisi ke Cloud, Template LJK BI, Agenda Proyek, Portofolio Siswa PDF & Paritas Penuh Web GitHub",
            highlights = listOf(
                "Impor Hasil Koreksi LJK Presisi ke Rekap Nilai Cloud: tombol satu klik (ikon unggah cloud di header Koreksi LJK Presisi) membaca hasil ljk1, melewati duplikat otomatis, dan langsung menyimpan nilai ke Firebase Firestore.",
                "Template Lembar LJK Khusus Bahasa Indonesia (PG 20/30/40 + Uraian): cetak A4/F4 lengkap kop resmi SMPN 1 Gondang, 4 penanda sudut optik hitam untuk pemindaian kamera, bulatan A–D, dan kotak skor uraian.",
                "Kalender Agenda Proyek & Tenggat Tugas Siswa per Rombel: kelola tenggat proyek Puisi, Cerpen, Debat, Observasi, Drama, dan Resensi lengkap hitung mundur H-N, status selesai, serta cetak papan pengumuman PDF.",
                "Bundel Portofolio Digital Siswa Per Semester (1-Klik PDF): menggabungkan nilai akademik, presensi H/S/I/A, GLS, karya mading, ekskul & peer assessment, 8 Dimensi Lulusan, dan catatan wali murid menjadi 1 berkas PDF.",
                "Paritas Penuh GitHub Pages (web-features.js): Pencarian Global, Semua Alat (16 modul), Impor LJK→Nilai, Template LJK BI, Agenda Proyek, Portofolio PDF, Denah Duduk, Papan Skor Kuis, Cek Tugas, GLS, Mading, 8 Dimensi, Wali Murid, Kartu Ujian, ANBK, Heatmap TP & Laporan Bulanan Kepsek."
            )
        ),
        ReleaseNote(
            versionName = "2.6.0",
            buildNumber = 19,
            releaseDate = "01 Jan 2027",
            headline = "Penanaman Presisi Aplikasi Koreksi LJK (by Ilyas) di Android & GitHub Pages + Bridge Unduhan & Sinkron Identitas",
            highlights = listOf(
                "Mesin Koreksi LJK Presisi (koreksi-ljk.html) ditanam utuh tanpa mengubah logika optik, koordinat bulatan, homografi kamera/foto, kunci PG/Kompleks/B-S/Isian, maupun analisis butir soal.",
                "Tersedia langsung di Android melalui layar penuh WebView (chip Beranda 'LJK Presisi', tab Nilai → Koreksi LJK, Semua Alat Nilai, serta menu Lainnya) lengkap dengan pemilih berkas/foto ganda, izin kamera runtime & cetak PDF langsung.",
                "Jembatan unduhan native (window.claude → MediaStore Downloads / CreateDocument SAF tanpa izin penyimpanan luas) sehingga seluruh ekspor PDF, Word (DOCX), Excel (XLSX), CSV & JSON dari Koreksi LJK berfungsi mulus di ponsel.",
                "Tombol Sinkron Identitas 1-klik mengisi nama sekolah SMPN 1 Gondang, TP, Semester, Guru & Kepala Sekolah langsung ke konfigurasi LJK tanpa menghapus kunci jawaban atau hasil yang sudah tersimpan.",
                "Versi Web GitHub Pages ikut menyertakan koreksi-ljk.html dengan overlay layar penuh, tautan Tab Baru, tombol Sinkron ID, dan fallback unduhan Blob otomatis di browser."
            )
        ),
        ReleaseNote(
            versionName = "2.5.0",
            buildNumber = 18,
            releaseDate = "01 Jan 2027",
            headline = "Tampilan Seragam Semua Device, Web GitHub Interaktif, Mode Gelap/Font, Bank Majas, Ekskul/Peer & Surat Resmi",
            highlights = listOf(
                "Tampilan Seragam & Perbaikan Kontras di Semua Device: Mode Gelap (Biru Tinta Akademik) dijadikan standar baku di Android dan GitHub Pages, overlay kartu hero selalu kontras tinggi (tidak pudar di mode gelap), serta jarak tombol Masuk dengan Google aman dari footer.",
                "Aplikasi Web GitHub Pages Interaktif Penuh: tampilan awal persis seperti foto aplikasi dengan seluruh 5 menu bawah pill-style (Beranda, Perangkat, Jurnal, Nilai, Lainnya) aktif sepenuhnya memakai penyimpanan lokal browser (localStorage), impor/ekspor CSV & JSON, serta cetak PDF berkop SMPN 1 Gondang.",
                "Mode Gelap/Terang/Ikut Sistem & Ukuran Font Bacaan Nyaman (menu Lainnya): pilih skala Normal, Besar, atau Ekstra Besar tersimpan otomatis.",
                "Bank Idiom, Peribahasa & Majas SMP + Kuis Kilat (Beranda, Perangkat & Semua Alat Nilai): 32 entri tematik Fase D, kuis interaktif, riwayat skor, dan cetak lembar kerja PDF.",
                "Rekap Nilai Ekstrakurikuler & Penilaian Antar-Teman (Beranda & Semua Alat Nilai) serta Generator Surat Resmi Siswa PDF (Keterangan Aktif, Tugas Lomba & Dispensasi berkop resmi SMPN 1 Gondang)."
            )
        ),
        ReleaseNote(
            versionName = "2.4.0",
            buildNumber = 17,
            releaseDate = "01 Jan 2027",
            headline = "Bank Soal HOTS & Tryout ANBK, Portofolio Mading, Kartu QR Presensi & Dashboard Progres JP",
            highlights = listOf(
                "Bank Soal HOTS & Paket Tryout ANBK/Literasi Kelas 9 (Beranda, Perangkat & Semua Alat Nilai): 3 paket stimulus bacaan panjang, soal PG/PG Kompleks/Uraian, hitung mundur waktu ujian, koreksi otomatis & pembahasan, riwayat nilai, serta cetak paket PDF + kunci jawaban.",
                "Portofolio Mading & Ekstrakurikuler Literasi Sekolah (Beranda & Semua Alat Nilai): katalog karya Puisi, Cerpen, Opini, Resensi, Pantun, dan Berita lengkap foto karya (Photo Picker), bintang karya terbaik, cetak edisi PDF, dan Piagam Penulis Terbaik Landscape A4.",
                "Kartu QR Presensi & Validasi Cepat Ujian (Beranda, Semua Alat Nilai & Lainnya): kode QR unik per siswa (ZXing), pemindai kamera offline (CameraX) + fallback input NISN/kode manual, otomatis mencatat status Hadir (H) ke presensi harian, log validasi, dan cetak 8 kartu/halaman A4 PDF.",
                "Dashboard Progres Target Prota/Promes vs Realisasi JP (Beranda, Perangkat, Semua Alat Nilai & Lainnya): membandingkan target JP efektif & perangkat terhadap realisasi JP jurnal per rombel, peringatan keterlambatan <50%, pintasan Isi Jurnal, serta laporan PDF Landscape A4.",
                "Cadangan JSON lokal diperbarui untuk menyimpan riwayat tryout ANBK, karya mading literasi, dan log pindai QR."
            )
        ),
        ReleaseNote(
            versionName = "2.3.0",
            buildNumber = 16,
            releaseDate = "01 Jan 2027",
            headline = "Identitas Resmi SMPN 1 Gondang, Kop Surat Terpusat, Drop-down Semester & Logo Kabupaten/Sekolah",
            highlights = listOf(
                "Identitas sekolah resmi default (tetap bisa diubah) untuk SMPN 1 Gondang, Pemerintah Kabupaten Mojokerto, Dinas Pendidikan, alamat Karangkuten Gondang Mojokerto 61372, NPSN 20502646, TP 2026/2027, Kepala Sekolah SUBAI, S.Pd. (NIP 196812071997031003), dan Guru ILYAS, S.Pd. (NIP 196908052007011026).",
                "Drop-down Semester (Ganjil / Genap) di formulir Identitas Sekolah, tombol cepat Default, serta pratinjau langsung Kop Surat Resmi di menu Lainnya.",
                "Logo Kabupaten (kiri) dan Logo Sekolah (kanan) mudah dipasang, diganti, atau dihapus via galeri (Photo Picker) dan otomatis tampil pada seluruh dokumen PDF.",
                "Mesin Kop Surat terpusat (KopSuratHelper) diterapkan pada seluruh 10 eksportir PDF termasuk Bundel Supervisi, Analisis Soal, Piagam Apresiasi & Laporan Bulanan Kepsek.",
                "Aturan Firestore & cadangan lokal JSON diperbarui agar Pemerintah Daerah & Dinas Pendidikan ikut tersinkronisasi, dan seluruh standar identitas resmi dicatat di PAKETAPLIKASI.MD."
            )
        ),
        ReleaseNote(
            versionName = "2.2.0",
            buildNumber = 15,
            releaseDate = "01 Jan 2027",
            headline = "Audit Jalur Menu, Notifikasi Jadwal, Bank Teks/KBBI-EYD V, Heatmap TP & Laporan Bulanan Kepsek",
            highlights = listOf(
                "Audit & perbaikan jalur aplikasi menyeluruh: dialog tanda tangan digital anti-geser (Ortu & Guru), Pencarian Global langsung ke kelas/sub-tab/alat, menu ringkas 'Semua Alat' di tab Nilai, BackHandler panel detail tablet, ringkasan pemulihan cadangan JSON lengkap, dan perbaikan Papan Skor kelompok.",
                "Pengingat Jadwal Harian & Notifikasi Jam Mengajar: AlarmManager hemat baterai (tanpa izin exact alarm) + izin notifikasi Android 13+, atur jam mulai, opsi 5/10/15/30 menit sebelum masuk, sakelar global, dan tombol Uji Notifikasi.",
                "Bank Teks Bacaan & Kamus KBBI/EYD V Ringkas (Beranda & Perangkat): 10 contoh teks autentik Kelas 7–9, kamus 53 pasang kata baku/tidak baku, 8 kaidah EYD V, pencarian cepat, salin teks, dan fitur Cek Kalimat AI.",
                "Dashboard Progres Ketuntasan Per Rombel & TP (Heatmap): matriks siswa × materi/TP berkode warna Pengayaan/Tuntas/Remedial, peringatan materi terendah, dialog detail sel, baris % tuntas, dan cetak PDF Landscape A4.",
                "Laporan Bulanan Kepala Sekolah (1-Klik PDF di menu Lainnya): agregasi otomatis JP dari Jurnal, presensi H/S/I/A, ketuntasan asesmen, log konseling/apresiasi & pertemuan wali murid lengkap tanda tangan resmi."
            )
        ),
        ReleaseNote(
            versionName = "2.1.0",
            buildNumber = 14,
            releaseDate = "01 Jan 2027",
            headline = "Ekspor e-Rapor, Generator Soal AI (PDF/Teks), Papan Skor Kelompok & Berita Acara TTD Digital",
            highlights = listOf(
                "Ekspor Template Rekap Nilai e-Rapor (tombol e-Rapor di menu Nilai): format kolom CSV/Excel (UTF-8 BOM, pemisah ; atau ,) lengkap dengan NA, Predikat, Status KKTP, deskripsi capaian kompetensi otomatis, serta cetak PDF Landscape A4.",
                "Generator Soal Cepat dari Materi PDF/Teks AI (tombol Soal AI di menu Perangkat): tempel paragraf bacaan atau lampirkan halaman PDF asli perangkat (via Gemini Vision tanpa mengubah berkas PDF) untuk membuat soal PG + Uraian, simpan ke Bank Soal & cetak PDF + Kunci Jawaban.",
                "Papan Skor Kelompok & Kalkulator Kuis Cepat (Beranda & Nilai): tarik kelompok langsung dari Spinner, beri poin +1/+5/+10/-1 dengan peringkat animasi langsung, reset ronde & cetak rekap PDF.",
                "Catatan Pertemuan Wali Murid & Tanda Tangan Digital (Beranda & Nilai): simpan konsultasi/home visit lengkap dengan 2 kanvas tanda tangan jari (Ortu & Guru) dan cetak Berita Acara PDF bertanda tangan."
            )
        ),
        ReleaseNote(
            versionName = "2.0.0",
            buildNumber = 13,
            releaseDate = "01 Jan 2027",
            headline = "Impor PDF Asli Tanpa Kompresi (+ Viewer), Timer, Cek Tugas, Kartu Ujian & Mind Map AI",
            highlights = listOf(
                "Impor File PDF Asli Perangkat Kelas 7, 8 & 9 (menu Perangkat): disalin byte-for-byte tanpa kompresi sehingga kualitas & ukuran berkas 100% utuh, lengkap dengan penampil PDF internal (zoom cubit, geser, navigasi halaman, simpan salinan asli & cetak langsung).",
                "Perbaikan menyeluruh menu aktif: denah duduk tidak reset saat ubah baris/kolom, clamp tanggal presensi aman, pesan dikte suara jurnal lebih jelas + refresh jadwal otomatis, serta pencocokan nama siswa pada deskripsi rapor.",
                "Timer Diskusi, Kuis & Ujian Interaktif layar penuh (Beranda & tab Nilai): cincin progres animasi, preset 2–90 menit, peringatan menit akhir & bunyi selesai.",
                "Daftar Cek Kelengkapan Tugas & Tagihan (LKPD/Proyek/Harian/Remedi) + cetak PDF Portrait A4.",
                "Kartu Peserta Ujian STS/SAS/SAT (menu Lainnya): cetak kartu siap gunting (8 kartu/halaman A4) otomatis dari daftar siswa.",
                "Peta Pikiran (Mind Map) & Kerangka Teks AI (menu Perangkat & Beranda): kerangka otomatis 4 cabang berwarna + cetak lembar kerja siswa Landscape A4."
            )
        ),
        ReleaseNote(
            versionName = "1.9.0",
            buildNumber = 12,
            releaseDate = "01 Jan 2027",
            headline = "Spinner & Kelompok, Denah Duduk, Presensi Bulanan, Berita Acara Ujian & Konseling",
            highlights = listOf(
                "Spinner Roda Pengacak Nama & Pembagi Kelompok (Beranda, tab Nilai & tab Siswa): putar roda animasi untuk tugas/tanya jawab, bagi kelompok otomatis (opsi campur L/P merata), simpan riwayat & cetak PDF.",
                "Pengacak Tempat Duduk & Denah Kelas (tombol Denah): atur baris/kolom, acak bebas / selang-seling L/P / abjad, tukar 2 kursi manual & cetak Landscape A4.",
                "Daftar Hadir Harian & Rekap Presensi Bulanan (tombol Presensi): input cepat H/S/I/A per pertemuan, tombol Semua Hadir & cetak matriks bulanan PDF Landscape A4.",
                "Template Surat Tugas & Berita Acara Ujian (menu Lainnya): cetak Berita Acara STS/SAS/SAT + Daftar Hadir Peserta (2 hal.) serta Surat Tugas Pengawas.",
                "Catatan Konseling & Apresiasi Kedisiplinan (tombol Konseling): log apresiasi positif & pembinaan terhubung 8 Dimensi Lulusan, pencarian global & cetak PDF."
            )
        ),
        ReleaseNote(
            versionName = "1.8.0",
            buildNumber = 11,
            releaseDate = "01 Jan 2027",
            headline = "Surat & Laporan Ortu, Kisi-Kisi AI, Jurnal Literasi (GLS) & Pencarian Global",
            highlights = listOf(
                "Surat Undangan & Laporan Perkembangan Orang Tua (tombol Ortu di menu Nilai): ringkasan otomatis nilai, kehadiran, 8 Dimensi Lulusan & GLS siap cetak PDF.",
                "Generator Kisi-Kisi & Kartu Soal Otomatis AI (tombol Kisi-Kisi di Bank Soal): susun tabel CP/TP, Materi, Indikator, Level C1–C6, Bentuk, Stem & Kunci cetak Landscape A4.",
                "Catatan Literasi & Jurnal Baca Siswa (tombol GLS di menu Nilai): lacak judul buku, halaman, bintang baca & peringkat teraktif lengkap dengan cetak PDF.",
                "Pencarian Cepat Lintas Modul (ikon Cari di bilah atas): temukan siswa, perangkat ajar, jurnal mengajar, nilai, bank soal, dan GLS dalam satu ketukan."
            )
        ),
        ReleaseNote(
            versionName = "1.7.0",
            buildNumber = 10,
            releaseDate = "01 Jan 2027",
            headline = "Pengingat Ujian & Rapor, Kartu Belajar AI, Tren Semester & Arsip Kenaikan Kelas",
            highlights = listOf(
                "Kartu Pengingat Jadwal Ujian & Tenggat Rapor langsung di Beranda: hitung mundur otomatis STS/SAS/SAT/Rapor beserta checklist kesiapan soal & koreksi.",
                "Kartu Belajar (Flashcard) & Ringkasan Materi AI di menu Perangkat (tombol Kartu): susun 6 kartu kilat dua sisi sesuai topik Kelas 7–9 + cetak PDF siap gunting.",
                "Statistik Tren Lintas Semester di menu Nilai (tombol Tren): grafik perbandingan rata-rata nilai, kehadiran %, dan sebaran capaian 8 Dimensi Lulusan (Ganjil vs Genap) + cetak PDF.",
                "Arsip Tahun Pelajaran & Kenaikan Kelas Otomatis (1 Klik) di menu Lainnya: simpan snapshot lokal sebelum menaikkan rombel siswa (7→8, 8→9, 9→Lulus)."
            )
        ),
        ReleaseNote(
            versionName = "1.6.0",
            buildNumber = 9,
            releaseDate = "01 Jan 2027",
            headline = "Bobot Nilai Akhir Rapor, Piagam Apresiasi PDF, Cadangan JSON & Rubrik Unjuk Kerja",
            highlights = listOf(
                "Perhitungan Bobot Nilai Akhir Rapor otomatis (tombol Bobot Rapor di menu Nilai): atur persentase Formatif, Sumatif LM, SAS/SAT & KKTP, tarik nilai otomatis, dan cetak Leger PDF.",
                "Cetak Piagam / Sertifikat Apresiasi Landscape A4 berbingkai emas & kop sekolah (tombol Piagam di menu Nilai) otomatis bagi siswa Pengayaan & capaian SB pada 8 Dimensi Lulusan.",
                "Ekspor & Pulihkan Cadangan Data Lokal 1 File JSON di menu Lainnya (Jadwal, Logo Kop, Kalender JP, Analisis Soal, Bank Soal, 8 Dimensi, Bobot Rapor & Rubrik) tanpa izin penyimpanan luas.",
                "Template Rubrik Unjuk Kerja Pidato, Diskusi Kelompok & Drama (tombol Rubrik di menu Nilai) lengkap dengan perhitungan skor otomatis skala 100, umpan balik, dan cetak PDF."
            )
        ),
        ReleaseNote(
            versionName = "1.5.0",
            buildNumber = 8,
            releaseDate = "01 Jan 2027",
            headline = "Paket Soal A/B, 8 Dimensi Profil Lulusan (Kemendikdasmen), Bundel Supervisi & Dikte Jurnal",
            highlights = listOf(
                "Pengacakan Paket Soal A/B di sub-tab 5. Bank Soal: acak nomor & opsi otomatis beserta Lembar LJK Kosong dan Kunci Jawaban Guru dalam satu PDF.",
                "Portofolio & Observasi 8 Dimensi Profil Lulusan resmi Kemendikdasmen (Keimanan & Ketakwaan, Kewargaan, Penalaran Kritis, Kreativitas, Kolaborasi, Kemandirian, Kesehatan, Komunikasi) dengan skala BB/MB/BSH/SB, foto karya, dan cetak PDF.",
                "Bundel Supervisi Kepala Sekolah (1 Klik PDF di menu Lainnya): Sampul, Daftar Isi, Pekan Efektif/JP, Perangkat Ajar, Jurnal, Nilai, Analisis Soal & 8 Dimensi Lulusan siap tanda tangan.",
                "Dikte Jurnal Mengajar (Voice-to-Journal) berbahasa Indonesia di form Jurnal untuk mengisi materi, kegiatan, dan refleksi langsung lewat suara."
            )
        ),
        ReleaseNote(
            versionName = "1.4.0",
            buildNumber = 7,
            releaseDate = "01 Jan 2027",
            headline = "Koreksi Esai AI, Grafik Progres & Kehadiran, Kalender JP, Daya Pembeda & Bank Soal",
            highlights = listOf(
                "Koreksi Esai & Karya Tulis via Foto (Gemini Vision) di menu Nilai: saran skor rubrik, evaluasi struktur teks, EYD V, dan kohesi paragraf.",
                "Rekap Kehadiran & Grafik Progres (tombol Grafik di menu Nilai): diagram batang rata-rata nilai per rombel terhadap garis KKTP serta persentase hadir/sakit/izin/alpha.",
                "Kalender Pendidikan & Hitung Pekan Efektif/JP (tombol JP di menu Perangkat): otomatis hitung pekan efektif & JP tahunan + cetak PDF resmi.",
                "Daya Pembeda (DP), Efektivitas Pengecoh A/B/C/D, serta tab baru 5. Bank Soal (simpan soal berlabel Dipakai & cetak kisi-kisi PDF)."
            )
        ),
        ReleaseNote(
            versionName = "1.3.0",
            buildNumber = 6,
            releaseDate = "01 Jan 2027",
            headline = "Analisis Butir Soal PG, Program Remedial & Pengayaan (PDF 4 Bagian)",
            highlights = listOf(
                "Tab baru Analisis di menu Nilai sesuai format Kurikulum Merdeka: 1. Identitas & Ringkasan, 2. Analisis PG (Indeks Kesukaran P = B/JS & Rekomendasi Butir), 3. Program Remedial (Nilai Akhir MAX), dan 4. Program Pengayaan.",
                "Terhubung otomatis dengan Scan LJK AI: setiap hasil koreksi LJK langsung masuk ke tabel analisis, daftar remedial, dan daftar pengayaan.",
                "Cetak PDF A4 lengkap 4 bagian (Portrait + Landscape agar tidak terpotong) lengkap dengan Logo Kop, tanggal Indonesia asli, tanda tangan, dan footer standar PAKETAPLIKASI.MD.",
                "Ekspor CSV menyeluruh untuk seluruh tabel Analisis PG, tingkat kesukaran, remedial, dan pengayaan."
            )
        ),
        ReleaseNote(
            versionName = "1.2.0",
            buildNumber = 5,
            releaseDate = "01 Jan 2027",
            headline = "Asisten AI, Deskripsi Rapor, Logo Kop PDF, Jadwal & Scan LJK AI",
            highlights = listOf(
                "Asisten AI Bahasa Indonesia (Gemini via Firebase AI Logic) untuk membuat contoh teks, soal PG/uraian, LKPD/rubrik, dan pemantik langsung simpan ke Perangkat.",
                "Tab Rapor baru di menu Nilai: draf deskripsi capaian e-Rapor otomatis dari nilai siswa dengan tombol Haluskan AI.",
                "Unggah Logo Pemda (kiri) & Logo Sekolah (kanan) di menu Lainnya untuk tampil otomatis di semua kop surat PDF.",
                "Jadwal mengajar mingguan & pengingat jurnal harian di menu Jurnal dengan tombol cepat Isi Jurnal.",
                "Scan Foto LJK Otomatis (Gemini Vision) dan statistik Analisis Butir Soal untuk tindak lanjut remedial."
            )
        ),
        ReleaseNote(
            versionName = "1.1.1",
            buildNumber = 4,
            releaseDate = "01 Jan 2027",
            headline = "Footer rata tengah + Cek Update, notifikasi hilang saat diklik & footer cetak rapi",
            highlights = listOf(
                "Notifikasi pembaruan di atas footer otomatis hilang setelah diklik (dan muncul kembali saat ada build baru).",
                "Footer aplikasi rata tengah menampilkan identitas sekolah/guru/kepsek dinamis dan tombol pill Cek Update.",
                "Footer dokumen cetak PDF kembali rapi kiri-kanan: nama aplikasi @tahun di kiri, tanggal & waktu cetak di kanan.",
                "Tautan share langsung dihapus dari aplikasi dan halaman web."
            )
        ),
        ReleaseNote(
            versionName = "1.1.0",
            buildNumber = 3,
            releaseDate = "01 Jan 2027",
            headline = "Koreksi LJK Foto, Impor/Ekspor CSV & Siap Vercel/GitHub",
            highlights = listOf(
                "Tab baru Koreksi LJK di menu Nilai: pilih foto LJK via Photo Picker, atur kunci jawaban A/B/C/D, centang jawaban siswa, hitung skor otomatis, dan simpan langsung ke Rekap Nilai.",
                "Impor daftar siswa massal dari file CSV dan ekspor Rekap Nilai ke CSV (siap diolah ke e-Rapor, tanpa izin penyimpanan luas).",
                "Konfigurasi siap auto-deploy untuk GitHub Pages (.github/workflows/pages.yml) dan Vercel (vercel.json)."
            )
        ),
        ReleaseNote(
            versionName = "1.0.1",
            buildNumber = 2,
            releaseDate = "01 Jan 2027",
            headline = "Navigasi bawah pill-style responsif & halaman web GitHub Pages",
            highlights = listOf(
                "Navigasi bawah modern dengan kapsul aktif berbingkai (Beranda, Perangkat, Jurnal, Nilai, dan Lainnya berikon grid 4 kotak).",
                "Responsif penuh di HP, foldable, tablet (NavigationRail pill-style), dan halaman web pendamping.",
                "Standar navigasi bawah pill-style resmi ditambahkan ke PAKETAPLIKASI.MD."
            )
        ),
        ReleaseNote(
            versionName = "1.0.0",
            buildNumber = 1,
            releaseDate = "01 Jan 2027",
            headline = "Rilis perdana: Perangkat Kelas 7–9, Cloud Google & Cetak PDF",
            highlights = listOf(
                "Pengelompokan perangkat ajar Kurikulum Merdeka Fase D per Kelas 7, 8, dan 9.",
                "Jurnal mengajar harian serta rekap nilai & kehadiran siswa per rombel.",
                "Sinkronisasi cloud antarperangkat menggunakan akun Google (Firebase Firestore).",
                "Cetak PDF A4 siap cetak dengan kop sekolah, blok tanda tangan, dan footer standar kiri-kanan."
            )
        )
    )

    fun currentReleaseNote(): ReleaseNote =
        releaseHistory.firstOrNull { it.buildNumber == buildNumber } ?: releaseHistory.first()

    val developmentSuggestions: List<RoadmapSuggestion> = listOf(
        RoadmapSuggestion(
            targetVersion = "v2.28",
            title = "Widget Layar Utama Android (Jadwal Mengajar & Tenggat Proyek)",
            description = "Tampilkan jam mengajar hari ini dan hitung mundur agenda proyek terdekat langsung di layar depan ponsel guru."
        ),
        RoadmapSuggestion(
            targetVersion = "v2.29",
            title = "Rekap Kehadiran Semester Otomatis & Grafik Komparasi Rombel",
            description = "Bandingkan persentase Hadir/Sakit/Izin/Alpa antarkelas 7, 8 & 9 per bulan dengan grafik batang interaktif dan ekspor PDF Landscape."
        ),
        RoadmapSuggestion(
            targetVersion = "v2.30",
            title = "Template Rapor Projek Penguatan Profil Pelajar Pancasila (P5)",
            description = "Form catatan proses, ceklis dimensi, dan ekspor PDF laporan proyek kokurikuler Fase D siap tanda tangan wali kelas & Kepala Sekolah."
        ),
        RoadmapSuggestion(
            targetVersion = "v2.31",
            title = "Impor Massal Daftar Siswa dari Excel/CSV Pintar (Pratinjau & Validasi)",
            description = "Deteksi otomatis kolom NISN, Nama, L/P & Kelas beserta pencegahan duplikat sebelum disimpan di Android & GitHub Pages."
        )
    )
}
