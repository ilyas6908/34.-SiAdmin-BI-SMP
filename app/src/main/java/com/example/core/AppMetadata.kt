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
            targetVersion = "v1.4",
            title = "Koreksi Esai & Karya Tulis Siswa via Foto",
            description = "Foto karangan/teks siswa lalu beri masukan EYD V, kohesi paragraf, dan skor rubrik Bahasa Indonesia secara otomatis."
        ),
        RoadmapSuggestion(
            targetVersion = "v1.5",
            title = "Rekap Kehadiran Bulanan & Grafik Progres",
            description = "Grafik ketuntasan klasikal per bab/semester dan rekap hadir/sakit/izin/alpha per rombel Kelas 7–9."
        ),
        RoadmapSuggestion(
            targetVersion = "v1.6",
            title = "Kalender Pendidikan & Hitung Pekan Efektif",
            description = "Atur hari libur untuk menghitung pekan efektif & JP otomatis ke Prota dan Promes."
        ),
        RoadmapSuggestion(
            targetVersion = "v1.7",
            title = "Daya Pembeda (DP), Efektivitas Pengecoh & Bank Soal",
            description = "Tambahkan analisis Daya Pembeda (kelompok atas vs bawah), sebaran opsi pengecoh A/B/C/D, dan simpan soal kategori Dipakai ke Bank Soal."
        )
    )
}
