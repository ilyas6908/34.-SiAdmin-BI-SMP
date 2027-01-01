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
            targetVersion = "v1.7",
            title = "Pengingat Jadwal Ujian & Rekap Nilai Ujian Harian",
            description = "Kalender hitung mundur STS/SAS/SAT & notifikasi persiapan soal/naskah serta pengingat koreksi otomatis sebelum tenggat rapor."
        ),
        RoadmapSuggestion(
            targetVersion = "v1.8",
            title = "Peta Konsep & Kartu Belajar Bahasa Indonesia (AI)",
            description = "Ubah ringkasan materi Kelas 7–9 menjadi kartu kilat (flashcard) & lembar pengayaan mandiri siap cetak PDF untuk siswa."
        ),
        RoadmapSuggestion(
            targetVersion = "v1.9",
            title = "Statistik Ketuntasan Lintas Semester & Rapor Kelas",
            description = "Bandingkan tren rata-rata nilai, kehadiran, dan sebaran capaian 8 Dimensi Lulusan antar semester dalam satu grafik laporan."
        ),
        RoadmapSuggestion(
            targetVersion = "v2.0",
            title = "Arsip Tahun Pelajaran & Kenaikan Kelas Otomatis",
            description = "Simpan arsip tahun pelajaran lama secara aman dan naikkan rombel siswa (7→8, 8→9) dalam sekali klik saat tahun ajaran baru."
        )
    )
}
