package com.example.core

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

    val versionName: String
        get() = BuildConfig.VERSION_NAME

    val buildNumber: Int
        get() = BuildConfig.VERSION_CODE

    fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    fun footerCopyrightText(year: Int = currentYear()): String =
        "$APP_NAME by $DEVELOPER_NAME @$year"

    fun versionBadgeText(): String =
        "v$versionName (Build $buildNumber)"

    fun buildNotificationText(): String {
        val current = currentReleaseNote()
        return "Build #${current.buildNumber} • v${current.versionName} — ${current.headline}"
    }

    val releaseHistory: List<ReleaseNote> = listOf(
        ReleaseNote(
            versionName = "1.0.0",
            buildNumber = 1,
            releaseDate = "01 Jan 2027",
            headline = "Rilis perdana: Perangkat Kelas 7–9, Cloud Google & Cetak PDF",
            highlights = listOf(
                "Pengelompokan perangkat ajar Kurikulum Merdeka Fase D per Kelas 7, 8, dan 9 (CP/ATP, Prota, Promes, Modul Ajar, Asesmen).",
                "Jurnal mengajar harian serta rekap nilai & kehadiran siswa per rombel.",
                "Sinkronisasi cloud antarperangkat menggunakan akun Google (Firebase Firestore).",
                "Cetak PDF A4 siap cetak dengan kop sekolah, blok tanda tangan, dan footer standar kiri-kanan.",
                "Penerapan penuh standar PAKETAPLIKASI.MD: navigasi adaptif multi-perangkat, notifikasi build di atas footer, dan versi dinamis."
            )
        )
    )

    fun currentReleaseNote(): ReleaseNote =
        releaseHistory.firstOrNull { it.buildNumber == buildNumber } ?: releaseHistory.first()

    val developmentSuggestions: List<RoadmapSuggestion> = listOf(
        RoadmapSuggestion(
            targetVersion = "v1.1",
            title = "Asisten Modul Ajar & Rubrik AI",
            description = "Menyusun pemantik, diferensiasi belajar, LKPD, dan soal asesmen otomatis sesuai topik teks Kelas 7, 8, dan 9."
        ),
        RoadmapSuggestion(
            targetVersion = "v1.2",
            title = "Impor & Ekspor Daftar Siswa CSV",
            description = "Unggah data rombel dari Dapodik/Excel dan ekspor rekap nilai akhir untuk diolah ke e-Rapor."
        ),
        RoadmapSuggestion(
            targetVersion = "v1.3",
            title = "Jadwal Mengajar & Pengingat Jurnal",
            description = "Tampilan jadwal mingguan interaktif lengkap dengan pengingat mengisi jurnal dan target Prota/Promes."
        ),
        RoadmapSuggestion(
            targetVersion = "v1.4",
            title = "QR Validasi & Berbagi Paket MGMP",
            description = "Menambahkan kode QR keaslian di footer dokumen cetak serta berbagi perangkat antar-rekan MGMP Bahasa Indonesia."
        ),
        RoadmapSuggestion(
            targetVersion = "v1.5",
            title = "Logo Kop Surat Sekolah & Mode Hemat Tinta",
            description = "Unggah logo resmi sekolah/pemda melalui Photo Picker dan pilihan cetak hitam-putih hemat tinta."
        )
    )
}
