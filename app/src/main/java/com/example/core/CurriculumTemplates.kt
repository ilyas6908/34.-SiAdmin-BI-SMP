package com.example.core

import com.example.data.DeviceCategory
import com.example.data.DocumentStatus
import com.example.data.TeachingDevice

/**
 * Templat awal Kurikulum Merdeka Fase D Bahasa Indonesia SMP (Kelas 7, 8, dan 9).
 */
object CurriculumTemplates {

    fun templatesForGrade(grade: Int): List<TeachingDevice> = when (grade) {
        7 -> grade7Templates()
        8 -> grade8Templates()
        9 -> grade9Templates()
        else -> emptyList()
    }

    private fun grade7Templates(): List<TeachingDevice> = listOf(
        TeachingDevice(
            grade = 7,
            category = DeviceCategory.CP_ATP.name,
            semester = "Tahunan",
            code = "ATP-7.0",
            title = "CP & ATP Bahasa Indonesia Kelas VII (Fase D)",
            element = "Semua Elemen",
            durationJp = 180,
            objectives = "Peserta didik mampu menyimak, membaca/memirsa, berbicara/mempresentasikan, serta menulis teks deskripsi, cerita fantasi, prosedur, laporan hasil observasi, buku fiksi/nonfiksi, dan surat.",
            content = "Semester Ganjil:\n1. Jelajah Nusantara (Teks Deskripsi) — 30 JP\n2. Berkelana di Dunia Imajinasi (Puisi Rakyat & Cerita Fantasi) — 30 JP\n3. Hal yang Baik bagi Tubuh (Teks Prosedur) — 30 JP\n\nSemester Genap:\n4. Aksi Nyata Para Pelindung Bumi (Teks Berita) — 30 JP\n5. Membuka Gerbang Dunia (Buku Fiksi & Nonfiksi) — 30 JP\n6. Sampaikan Melalui Surat (Surat Pribadi & Resmi) — 30 JP",
            status = DocumentStatus.Siap.name
        ),
        TeachingDevice(
            grade = 7,
            category = DeviceCategory.PROTA.name,
            semester = "Tahunan",
            code = "PROTA-7",
            title = "Program Tahunan (Prota) Kelas VII",
            element = "Semua Elemen",
            durationJp = 180,
            objectives = "Distribusi alokasi waktu tahunan 36 minggu efektif (5 JP/minggu) mata pelajaran Bahasa Indonesia Kelas VII.",
            content = "• Bab 1 Teks Deskripsi: 30 JP (6 minggu)\n• Bab 2 Puisi Rakyat & Cerita Fantasi: 30 JP (6 minggu)\n• Bab 3 Teks Prosedur: 30 JP (6 minggu)\n• Bab 4 Teks Berita: 30 JP (6 minggu)\n• Bab 5 Buku Fiksi & Nonfiksi: 30 JP (6 minggu)\n• Bab 6 Surat Pribadi & Surat Resmi: 30 JP (6 minggu)\nTotal: 180 JP / Tahun Pelajaran.",
            status = DocumentStatus.Siap.name
        ),
        TeachingDevice(
            grade = 7,
            category = DeviceCategory.PROMES.name,
            semester = "Ganjil",
            code = "PROMES-7.1",
            title = "Program Semester Ganjil Kelas VII",
            element = "Semua Elemen",
            durationJp = 90,
            objectives = "Pemetaan pekan efektif pembelajaran Bahasa Indonesia Kelas VII Semester Ganjil (Juli – Desember).",
            content = "Juli–Agustus: Bab 1 Teks Deskripsi (Minggu 1–6, 30 JP)\nSeptember: Bab 2 Puisi Rakyat & Cerita Fantasi (Minggu 7–9, 15 JP) + STS\nOktober: Lanjutan Bab 2 (Minggu 10–12, 15 JP)\nNovember: Bab 3 Teks Prosedur (Minggu 13–17, 25 JP)\nDesember: Review, Asesmen Sumatif Akhir Semester (5 JP).",
            status = DocumentStatus.Siap.name
        ),
        TeachingDevice(
            grade = 7,
            category = DeviceCategory.MODUL_AJAR.name,
            semester = "Ganjil",
            code = "MA-7.1",
            title = "Modul Ajar: Jelajah Nusantara (Teks Deskripsi)",
            element = "Menulis",
            durationJp = 6,
            objectives = "Peserta didik mampu mengidentifikasi informasi dalam teks deskripsi, menganalisis majas & kata konkret, serta menulis teks deskripsi tentang tempat wisata atau budaya lokal dengan ejaan baku.",
            content = "Profil Pelajar Pancasila: Berkebinekaan Global, Kreatif, Mandiri.\n\nPertanyaan Pemantik:\nApa ciri khas daerah tempat tinggalmu yang paling mudah dibayangkan oleh pembaca?\n\nLangkah Pembelajaran:\n1. Pendahuluan (15 menit): Salam, apersepsi foto destinasi Nusantara, tujuan belajar.\n2. Kegiatan Inti (60 menit): Membaca contoh teks deskripsi, menelaah struktur (identifikasi & deskripsi bagian), merancang kerangka tulisan menggunakan kartu kata pancaindra, dan menulis draf.\n3. Penutup (15 menit): Refleksi berpasangan dan umpan balik singkat.",
            status = DocumentStatus.Siap.name
        ),
        TeachingDevice(
            grade = 7,
            category = DeviceCategory.ASESMEN.name,
            semester = "Ganjil",
            code = "ASM-7.1",
            title = "Rubrik Asesmen Menulis Teks Deskripsi",
            element = "Menulis",
            durationJp = 2,
            objectives = "Mengukur ketepatan struktur, pilihan kata konkret/pancaindra, kesesuaian ejaan (EYD V), dan kerapian paragraf.",
            content = "Kriteria Penilaian (Skor 1–4):\n1. Kesesuaian Struktur (Identifikasi & Deskripsi Bagian): 30%\n2. Diksi & Kalimat Perincian Pancaindra: 30%\n3. Ejaan, Tanda Baca & Kalimat Efektif (EYD V): 25%\n4. Kerapian & Orisinalitas Deskripsi: 15%\n\nKonversi Nilai Akhir = (Total Skor / 16) × 100.\nKKTP: Minimal 75 (Kategori Cakap).",
            status = DocumentStatus.Siap.name
        )
    )

    private fun grade8Templates(): List<TeachingDevice> = listOf(
        TeachingDevice(
            grade = 8,
            category = DeviceCategory.CP_ATP.name,
            semester = "Tahunan",
            code = "ATP-8.0",
            title = "CP & ATP Bahasa Indonesia Kelas VIII (Fase D)",
            element = "Semua Elemen",
            durationJp = 180,
            objectives = "Peserta didik mampu menganalisis dan memproduksi teks LHO, iklan/slogan/poster, artikel ilmiah populer, ulasan karya fiksi, puisi modern, dan teks pidato.",
            content = "Semester Ganjil:\n1. Menulis Teks Laporan Hasil Observasi (LHO) — 30 JP\n2. Membuat Iklan, Slogan, dan Poster — 30 JP\n3. Menulis Artikel Ilmiah Populer — 30 JP\n\nSemester Genap:\n4. Mengulas Karya Fiksi (Cerpen) — 30 JP\n5. Menciptakan Puisi — 30 JP\n6. Menulis Teks Pidato — 30 JP",
            status = DocumentStatus.Siap.name
        ),
        TeachingDevice(
            grade = 8,
            category = DeviceCategory.PROTA.name,
            semester = "Tahunan",
            code = "PROTA-8",
            title = "Program Tahunan (Prota) Kelas VIII",
            element = "Semua Elemen",
            durationJp = 180,
            objectives = "Rencana distribusi jam pelajaran Bahasa Indonesia Kelas VIII sepanjang satu tahun ajaran.",
            content = "• Bab 1 Teks LHO: 30 JP\n• Bab 2 Iklan, Slogan & Poster: 30 JP\n• Bab 3 Artikel Ilmiah Populer: 30 JP\n• Bab 4 Karya Fiksi: 30 JP\n• Bab 5 Puisi: 30 JP\n• Bab 6 Teks Pidato: 30 JP\nTotal: 180 JP.",
            status = DocumentStatus.Siap.name
        ),
        TeachingDevice(
            grade = 8,
            category = DeviceCategory.PROMES.name,
            semester = "Ganjil",
            code = "PROMES-8.1",
            title = "Program Semester Ganjil Kelas VIII",
            element = "Semua Elemen",
            durationJp = 90,
            objectives = "Pemetaan minggu efektif Semester Ganjil Kelas VIII Bahasa Indonesia.",
            content = "Juli–Agustus: Bab 1 Teks Laporan Hasil Observasi (30 JP)\nSeptember–Oktober: Bab 2 Iklan, Slogan, dan Poster (30 JP)\nNovember–Desember: Bab 3 Artikel Ilmiah Populer & SAS (30 JP).",
            status = DocumentStatus.Siap.name
        ),
        TeachingDevice(
            grade = 8,
            category = DeviceCategory.MODUL_AJAR.name,
            semester = "Ganjil",
            code = "MA-8.1",
            title = "Modul Ajar: Menulis Teks Laporan Hasil Observasi",
            element = "Membaca & Memirsa",
            durationJp = 6,
            objectives = "Peserta didik mampu membedakan data dan fakta, mengidentifikasi topik utama & gagasan pendukung, serta menyusun teks LHO berdasarkan pengamatan lingkungan sekolah.",
            content = "Profil Pelajar Pancasila: Bernalar Kritis, Gotong Royong.\n\nKegiatan Pembelajaran:\n1. Pengamatan lapangan sekitar sekolah secara berkelompok.\n2. Pencatatan fakta objektif dalam tabel observasi.\n3. Penyusunan paragraf definisi umum, deskripsi bagian, dan simpulan.\n4. Presentasi galeri berjalan (gallery walk) dan revisi sebaya.",
            status = DocumentStatus.Siap.name
        ),
        TeachingDevice(
            grade = 8,
            category = DeviceCategory.ASESMEN.name,
            semester = "Genap",
            code = "ASM-8.2",
            title = "Instrumen Asesmen Praktik Berpidato",
            element = "Berbicara & Mempresentasikan",
            durationJp = 2,
            objectives = "Menilai ketepatan struktur pidato, intonasi, artikulasi, penguasaan audiens, dan kekuatan pesan persuasif.",
            content = "Aspek Penilaian:\n• Struktur (Salam pembuka, isi, penutup): 25%\n• Ketepatan data/argumen & relevansi tema: 25%\n• Vokal, artikulasi, jeda & intonasi: 25%\n• Ekspresi, kontak mata & kepercayaan diri: 25%\nKKTP: Minimal 75.",
            status = DocumentStatus.Draf.name
        )
    )

    private fun grade9Templates(): List<TeachingDevice> = listOf(
        TeachingDevice(
            grade = 9,
            category = DeviceCategory.CP_ATP.name,
            semester = "Tahunan",
            code = "ATP-9.0",
            title = "CP & ATP Bahasa Indonesia Kelas IX (Fase D)",
            element = "Semua Elemen",
            durationJp = 180,
            objectives = "Mematangkan capaian akhir Fase D pada teks deskripsi reflektif, prosedur kompleks, rekon, komunikasi ujung jari, laporan diskusi, dan argumentasi.",
            content = "Semester Ganjil:\n1. Demi Keluarga (Teks Deskripsi Reflektif) — 30 JP\n2. Buku-Buku Berbicara (Teks Prosedur) — 30 JP\n3. Komunikasi Ujung Jari (Teks Rekon & Fakta/Opini) — 30 JP\n\nSemester Genap:\n4. Dari Hobi Menjadi Pundi-Pundi (Teks Eksplanasi) — 30 JP\n5. Menuju Laut (Teks Laporan & Infografik) — 30 JP\n6. Merencanakan Masa Depan (Teks Argumentasi & Diskusi) — 30 JP",
            status = DocumentStatus.Siap.name
        ),
        TeachingDevice(
            grade = 9,
            category = DeviceCategory.PROTA.name,
            semester = "Tahunan",
            code = "PROTA-9",
            title = "Program Tahunan (Prota) Kelas IX",
            element = "Semua Elemen",
            durationJp = 180,
            objectives = "Pemetaan alokasi waktu 1 tahun penuh kelas IX menuju kelulusan akhir Fase D.",
            content = "• Bab 1 Teks Deskripsi Reflektif: 30 JP\n• Bab 2 Teks Prosedur: 30 JP\n• Bab 3 Teks Rekon: 30 JP\n• Bab 4 Teks Eksplanasi: 30 JP\n• Bab 5 Teks Laporan & Infografik: 30 JP\n• Bab 6 Teks Argumentasi & Diskusi: 30 JP\nTotal: 180 JP.",
            status = DocumentStatus.Siap.name
        ),
        TeachingDevice(
            grade = 9,
            category = DeviceCategory.PROMES.name,
            semester = "Ganjil",
            code = "PROMES-9.1",
            title = "Program Semester Ganjil Kelas IX",
            element = "Semua Elemen",
            durationJp = 90,
            objectives = "Rencana pelaksanaan pembelajaran mingguan Bahasa Indonesia Kelas IX Semester Ganjil.",
            content = "Juli–Agustus: Bab 1 Demi Keluarga (30 JP)\nSeptember–Oktober: Bab 2 Buku-Buku Berbicara & STS (30 JP)\nNovember–Desember: Bab 3 Komunikasi Ujung Jari & SAS (30 JP).",
            status = DocumentStatus.Siap.name
        ),
        TeachingDevice(
            grade = 9,
            category = DeviceCategory.MODUL_AJAR.name,
            semester = "Ganjil",
            code = "MA-9.3",
            title = "Modul Ajar: Fakta, Opini & Asumsi (Teks Rekon)",
            element = "Menyimak",
            durationJp = 6,
            objectives = "Peserta didik mampu menyimak dan membedakan pernyataan fakta, opini, serta asumsi dalam teks rekon digital dengan kritis.",
            content = "Profil Pelajar Pancasila: Bernalar Kritis, Mandiri.\n\nKegiatan Inti:\n1. Menyimak cuplikan berita/video pendek literasi digital.\n2. Mengklasifikasi kalimat fakta, opini, dan asumsi ke dalam lembar kerja.\n3. Diskusi kelompok cara memverifikasi informasi sebelum menyebarkan.\n4. Menulis teks rekon singkat berdasarkan pengalaman belajar mandiri.",
            status = DocumentStatus.Siap.name
        ),
        TeachingDevice(
            grade = 9,
            category = DeviceCategory.ASESMEN.name,
            semester = "Genap",
            code = "ASM-9.6",
            title = "Asesmen Sumatif Akhir Fase D (Argumentasi)",
            element = "Menulis",
            durationJp = 4,
            objectives = "Menilai kemampuan merumuskan tesis, menyajikan bukti relevan, dan menarik simpulan logis dalam esai argumentasi.",
            content = "Komponen Rubrik:\n• Ketajaman Tesis & Posisi Penulis: 25%\n• Kekuatan Argumen & Bukti Pendukung: 30%\n• Kohesi, Koherensi & Kalimat Efektif: 25%\n• Ketepatan Ejaan & Kutipan: 20%\nSkala Nilai: 0–100 (KKTP: 78).",
            status = DocumentStatus.Draf.name
        )
    )
}
