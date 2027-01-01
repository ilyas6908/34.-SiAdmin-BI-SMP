package com.example.core

data class SampleTextItem(
    val id: String,
    val grade: Int,
    val textType: String,
    val title: String,
    val structureSummary: String,
    val body: String
)

data class StandardWordEntry(
    val standard: String,
    val nonStandard: String,
    val note: String
)

data class EydRuleEntry(
    val title: String,
    val rule: String,
    val correctExample: String,
    val wrongExample: String
)

/**
 * Bank Teks Bacaan Autentik SMP (Kelas 7–9), Kamus Kata Baku/Tidak Baku, & Ringkasan Kaidah EYD V (v2.3).
 * Sepenuhnya offline sehingga cepat diakses guru di dalam kelas.
 */
object LanguageReferenceBank {

    val sampleTexts: List<SampleTextItem> = listOf(
        SampleTextItem(
            id = "tx_7_desk",
            grade = 7,
            textType = "Teks Deskripsi",
            title = "Perpustakaan Pagi di Sekolah Kami",
            structureSummary = "Identifikasi • Deskripsi Bagian • Simpulan/Kesan",
            body = "Setiap pukul 06.45, perpustakaan sekolah kami mulai dipadati siswa yang ingin meminjam buku sebelum bel masuk berbunyi. " +
                "Dinding ruang baca dicat hijau muda yang meneduhkan mata, berpadu dengan rak-rak kayu jati yang tertata rapi di sisi kiri dan kanan.\n\n" +
                "Aroma kertas baru dan wangi kayu memenuhi ruangan berpendingin alami ini. Di dekat jendela besar, dua meja panjang menghadap langsung ke taman bunga sepatu yang sedang bermekaran. " +
                "Suasana hening dan cahaya matahari pagi membuat siapa pun betah membaca hingga berjam-jam."
        ),
        SampleTextItem(
            id = "tx_7_puisi",
            grade = 7,
            textType = "Puisi Rakyat (Pantun & Gurindam)",
            title = "Pantun Semangat Belajar",
            structureSummary = "Sampiran (baris 1–2) • Isi (baris 3–4) • Rima a-b-a-b",
            body = "Pagi cerah burung bernyanyi,\nHinggap tenang di dahan jati.\nRajin membaca setiap hari,\nIlmu bertambah terang di hati.\n\n" +
                "Gurindam Nasihat:\nApabila terpelihara lidah,\nNiscaya dapat daripadanya faedah."
        ),
        SampleTextItem(
            id = "tx_7_prosedur",
            grade = 7,
            textType = "Teks Prosedur",
            title = "Cara Membuat Pupuk Kompos Sederhana dari Daun Kering",
            structureSummary = "Tujuan • Alat & Bahan • Langkah-Langkah • Penegasan Ulang",
            body = "Tujuan: Memanfaatkan daun kering di halaman sekolah menjadi kompos alami yang menyuburkan tanaman.\n\n" +
                "Alat dan Bahan: Ember bertutup, daun kering, tanah subur, air secukupnya, dan sarung tangan.\n\n" +
                "Langkah-langkah:\n1. Cacah daun kering menjadi potongan kecil agar cepat terurai.\n2. Masukkan lapisan tanah tipis ke dasar ember, lalu tumpuk daun kering di atasnya.\n3. Percikkan air secukupnya agar campuran lembap, bukan tergenang.\n4. Tutup rapat ember dan aduk setiap tujuh hari sekali.\n5. Setelah 4–6 minggu, kompos siap digunakan ketika berbau seperti tanah hutan."
        ),
        SampleTextItem(
            id = "tx_8_lho",
            grade = 8,
            textType = "Teks Laporan Hasil Observasi (LHO)",
            title = "Kantin Sehat Sekolah",
            structureSummary = "Definisi Umum • Deskripsi Bagian • Simpulan",
            body = "Kantin sehat sekolah merupakan unit layanan pangan di lingkungan satuan pendidikan yang menyediakan makanan bergizi, higienis, dan terjangkau bagi warga sekolah. " +
                "Kantin ini terletak di sebelah timur lapangan upacara dengan luas sekitar 48 meter persegi.\n\n" +
                "Bagian depan kantin terdiri atas lima meja saji tertutup kaca bening untuk melindungi makanan dari debu. Menu yang dijual antara lain nasi goreng sayur, soto ayam tanpa penyedap berlebihan, buah potong, serta air mineral. " +
                "Keberadaan kantin sehat terbukti membantu siswa mengurangi konsumsi jajanan kemasan berpewarna."
        ),
        SampleTextItem(
            id = "tx_8_berita",
            grade = 8,
            textType = "Teks Berita",
            title = "Festival Literasi Pelajar SMP Sukses Digelar",
            structureSummary = "Kepala Berita (ADIKSIMBA) • Tubuh Berita • Ekor Berita",
            body = "JAKARTA — Sebanyak 240 siswa dari enam sekolah menengah pertama mengikuti Festival Literasi Pelajar yang diselenggarakan di Aula Pendidikan Kota, Sabtu (18/10/2026). " +
                "Kegiatan ini bertujuan menumbuhkan minat baca dan kemampuan menulis kreatif remaja.\n\n" +
                "Ketua panitia menyampaikan bahwa lomba yang digelar meliputi menulis cerpen, resensi buku, dan pembacaan puisi. " +
                "Para peserta juga berkesempatan mengikuti lokakarya kepenulisan bersama pegiat literasi daerah hingga pukul 15.00 WIB."
        ),
        SampleTextItem(
            id = "tx_8_iklan",
            grade = 8,
            textType = "Teks Iklan, Slogan & Poster",
            title = "Kampanye Membawa Botol Minum Sendiri",
            structureSummary = "Orientasi/Headline • Tubuh Pesan • Justifikasi/Ajakan",
            body = "Slogan: \"Satu Tumbler Hari Ini, Seribu Plastik Berkurang Esok Hari!\"\n\n" +
                "Poster Layanan Masyarakat:\nMari kurangi sampah plastik sekali pakai di lingkungan sekolah. Bawalah botol minum isi ulang dari rumah setiap hari. " +
                "Tersedia stasiun air minum bersih gratis di depan koridor perpustakaan dan gedung olahraga."
        ),
        SampleTextItem(
            id = "tx_9_pidato",
            grade = 9,
            textType = "Teks Pidato Persuasif",
            title = "Bijak Menggunakan Gawai di Kalangan Pelajar",
            structureSummary = "Salam & Sapaan • Pernyataan Posisi • Argumen • Penguatan & Penutup",
            body = "Assalamualaikum warahmatullahi wabarakatuh. Yang terhormat Bapak/Ibu Guru serta teman-teman yang saya banggakan.\n\n" +
                "Pada era digital ini, gawai telah menjadi bagian yang tidak terpisahkan dari keseharian kita. Namun, tanpa pengendalian diri, gawai justru dapat menyita waktu belajar dan menurunkan kualitas istirahat. " +
                "Oleh karena itu, mari kita terapkan disiplin waktu layar: gunakan gawai maksimal dua jam di luar keperluan belajar dan letakkan ponsel saat berdiskusi bersama keluarga. " +
                "Dengan kebiasaan kecil ini, teknologi benar-benar menjadi kawan bagi prestasi kita."
        ),
        SampleTextItem(
            id = "tx_9_rekon",
            grade = 9,
            textType = "Teks Rekon (Pengalaman)",
            title = "Kunjungan Edukatif ke Museum Geologi",
            structureSummary = "Orientasi • Urutan Peristiwa • Reorientasi",
            body = "Pada libur akhir semester lalu, kelas IX-A melaksanakan kunjungan belajar ke Museum Geologi. Kami berangkat pukul 07.30 menggunakan bus sekolah dengan didampingi wali kelas.\n\n" +
                "Sesampainya di lokasi, pemandu menjelaskan sejarah pembentukan bumi serta fosil purba yang ditemukan di Nusantara. Saya sangat terkesan saat menyaksikan replika kerangka gajah purba yang begitu besar. " +
                "Perjalanan ini membuat pelajaran sejarah alam terasa hidup dan sulit dilupakan."
        ),
        SampleTextItem(
            id = "tx_9_eksplanasi",
            grade = 9,
            textType = "Teks Eksplanasi",
            title = "Proses Terjadinya Pelangi",
            structureSummary = "Pernyataan Umum • Deretan Penjelas (Sebab-Akibat) • Interpretasi",
            body = "Pelangi merupakan fenomena optik alami yang kerap muncul setelah hujan reda ketika sinar matahari menembus butiran air di udara.\n\n" +
                "Ketika cahaya matahari mengenai tetesan hujan, cahaya tersebut mengalami pembiasan, pemantulan di dalam butir air, lalu terurai menjadi spektrum warna: merah, jingga, kuning, hijau, biru, nila, dan ungu. " +
                "Perbedaan sudut pembiasan tiap panjang gelombang warna itulah yang menghasilkan lengkungan warna-warni indah di langit."
        ),
        SampleTextItem(
            id = "tx_9_argumentasi",
            grade = 9,
            textType = "Teks Diskusi / Argumentasi",
            title = "Perlukah Jam Baca 15 Menit Sebelum Pelajaran Pertama?",
            structureSummary = "Isu • Argumen Mendukung • Argumen Menentang • Simpulan/Saran",
            body = "Program membaca 15 menit sebelum pelajaran dimulai masih menuai beragam tanggapan. Pihak yang mendukung menilai kebiasaan ini memperkaya kosakata dan melatih fokus siswa sejak pagi.\n\n" +
                "Sementara itu, sebagian pihak berpendapat alokasi 15 menit berpotensi memotong waktu pelajaran pertama jika tidak diawasi dengan baik. " +
                "Oleh sebab itu, program literasi akan berjalan efektif apabila disertai pemilihan buku yang diminati siswa dan pencatatan jurnal baca yang ringkas."
        )
    )

    val standardWords: List<StandardWordEntry> = listOf(
        StandardWordEntry("aktif", "aktip", "Serapan dari bahasa asing memakai huruf 'f'."),
        StandardWordEntry("aktivitas", "aktifitas", "Akhiran serapan '-tas' mengikuti bentuk dasar 'aktiv'."),
        StandardWordEntry("analisis", "analisa", "Bentuk baku KBBI berakhiran '-is'."),
        StandardWordEntry("apotek", "apotik", "Gunakan vokal 'e', bukan 'i'."),
        StandardWordEntry("atlet", "atlit", "Bentuk baku memakai huruf 'e'."),
        StandardWordEntry("atletik", "atlitik", "Selaras dengan kata baku 'atlet'."),
        StandardWordEntry("besok", "esok (kurang tepat untuk lisan sehari-hari tertentu)", "Catatan: 'esok' baku untuk makna 'keesokan/masa depan'."),
        StandardWordEntry("bus", "bis", "Bentuk baku KBBI adalah 'bus'."),
        StandardWordEntry("cenderamata", "cinderamata", "Bentuk baku menggunakan 'e' setelah 'c'."),
        StandardWordEntry("daftar", "daptar", "Huruf 'f' tidak diubah menjadi 'p'."),
        StandardWordEntry("detail", "detil", "Bentuk baku menyerap 'detail'."),
        StandardWordEntry("diagnosis", "diagnosa", "Akhiran serapan '-sis' baku dalam KBBI."),
        StandardWordEntry("efektif", "efektip", "Bentuk baku berakhiran 'f'."),
        StandardWordEntry("efektivitas", "efektifitas", "Turunan kata sifat berakhiran '-if' memakai 'v'."),
        StandardWordEntry("ekstrem", "ekstrim", "Gunakan 'e' pada suku kata akhir."),
        StandardWordEntry("februari", "pebruari", "Nama bulan baku dimulai huruf 'F'."),
        StandardWordEntry("foto", "photo", "Ejaan baku bahasa Indonesia memakai 'f'."),
        StandardWordEntry("frekuensi", "frekwensi", "Gunakan 'ku', bukan 'kw'."),
        StandardWordEntry("gizi", "gisi", "Bentuk baku memakai huruf 'z'."),
        StandardWordEntry("hafal", "hapal", "Gunakan 'f' untuk kata serapan baku."),
        StandardWordEntry("hakikat", "hakekat", "Gunakan vokal 'i', bukan 'e'."),
        StandardWordEntry("hierarki", "hirarki", "Mengikuti ejaan serapan baku 'ie'."),
        StandardWordEntry("ijazah", "ijasah", "Gunakan huruf 'z' pada suku kata akhir."),
        StandardWordEntry("izin", "ijin", "Bentuk baku KBBI memakai 'z'."),
        StandardWordEntry("jadwal", "jadual", "Gunakan huruf 'w', bukan 'u'."),
        StandardWordEntry("jenazah", "jenasah", "Bentuk baku memakai 'z'."),
        StandardWordEntry("karier", "karir", "Bentuk baku menggunakan 'ie'."),
        StandardWordEntry("kategori", "katagori", "Vokal kedua adalah 'e', bukan 'a'."),
        StandardWordEntry("kreativitas", "kreatifitas", "Akhiran '-itas' pada dasar 'kreatif' memakai 'v'."),
        StandardWordEntry("kualitas", "kwalitas", "Gunakan 'ku', bukan 'kw'."),
        StandardWordEntry("kuesioner", "kuisioner", "Bentuk baku menyerap 'kuesioner'."),
        StandardWordEntry("kwitansi", "kuitansi (baku: kuitansi)", "Catatan: KBBI menetapkan 'kuitansi' sebagai bentuk baku."),
        StandardWordEntry("lembap", "lembab", "Bentuk baku KBBI berakhiran 'p'."),
        StandardWordEntry("maaf", "maap", "Gunakan huruf 'f' di akhir kata."),
        StandardWordEntry("mengubah", "merubah", "Kata dasarnya 'ubah', bukan 'rubah' (hewan)."),
        StandardWordEntry("metode", "metoda", "Akhiran baku memakai 'e'."),
        StandardWordEntry("miliar", "milyar", "Bentuk baku memakai 'i', bukan 'y'."),
        StandardWordEntry("nasihat", "nasehat", "Gunakan vokal 'i', bukan 'e'."),
        StandardWordEntry("objek", "obyek", "Bentuk baku memakai huruf 'j'."),
        StandardWordEntry("paham", "faham", "Dalam KBBI baku ditulis 'paham'."),
        StandardWordEntry("praktik", "praktek", "Gunakan 'i' pada suku kata kedua."),
        StandardWordEntry("provinsi", "propinsi", "Bentuk baku menggunakan huruf 'v'."),
        StandardWordEntry("risiko", "resiko", "Bentuk baku menggunakan 'i', bukan 'e'."),
        StandardWordEntry("sekadar", "sekedar", "Kata dasarnya 'kadar', sehingga baku 'sekadar'."),
        StandardWordEntry("sekretaris", "sekertaris", "Huruf 'r' berada sebelum 'e' (se-kre-ta-ris)."),
        StandardWordEntry("silakan", "silahkan", "Kata dasarnya 'sila', tanpa huruf 'h'."),
        StandardWordEntry("sistem", "sistim", "Gunakan vokal 'e', bukan 'i'."),
        StandardWordEntry("subjek", "subyek", "Bentuk baku memakai huruf 'j'."),
        StandardWordEntry("teknik", "tehnik", "Bentuk baku memakai 'k', bukan 'h'."),
        StandardWordEntry("tidak", "nggak / ndak", "Bentuk baku ragam tulis resmi."),
        StandardWordEntry("ubah", "rubah", "Rubah = nama hewan; ubah = menjadi berbeda."),
        StandardWordEntry("utang", "hutang", "Bentuk baku KBBI tanpa huruf 'h'."),
        StandardWordEntry("zaman", "jaman", "Bentuk baku memakai huruf 'z'.")
    ).map {
        if (it.standard == "kwitansi") StandardWordEntry("kuitansi", "kwitansi", "Bentuk baku KBBI memakai 'ku', bukan 'kw'.")
        else it
    }

    val eydRules: List<EydRuleEntry> = listOf(
        EydRuleEntry(
            title = "Imbuhan di- vs Kata Depan di",
            rule = "Imbuhan pasif 'di-' ditulis serangkai dengan kata kerja. Kata depan 'di' (penunjuk tempat/waktu) ditulis terpisah.",
            correctExample = "Buku itu dibaca oleh Rani di perpustakaan.",
            wrongExample = "Buku itu di baca oleh Rani diperpustakaan."
        ),
        EydRuleEntry(
            title = "Partikel pun",
            rule = "Partikel 'pun' ditulis terpisah dari kata yang mendahuluinya, kecuali pada konjungsi baku (meskipun, walaupun, adapun, bagaimanapun).",
            correctExample = "Apa pun masalahnya, kita selesaikan meskipun sulit.",
            wrongExample = "Apapun masalahnya, kita selesaikan meski pun sulit."
        ),
        EydRuleEntry(
            title = "Huruf Kapital Nama Geografi & Jabatan",
            rule = "Huruf kapital dipakai jika nama geografi mengiringi jenisnya (Pulau Jawa) dan jabatan diikuti nama orang/instansi.",
            correctExample = "Siswa mengunjungi Pantai Parangtritis bersama Ibu Kepala Sekolah.",
            wrongExample = "Siswa mengunjungi pantai Parangtritis bersama ibu kepala sekolah."
        ),
        EydRuleEntry(
            title = "Tanda Koma (,) Sebelum Konjungsi Intrakalimat",
            rule = "Gunakan koma sebelum kata 'tetapi', 'melainkan', dan 'sedangkan', serta setelah konjungsi antarkalimat di awal kalimat.",
            correctExample = "Ia rajin berlatih, tetapi tetap rendah hati. Oleh karena itu, ia dihormati.",
            wrongExample = "Ia rajin berlatih tetapi tetap rendah hati. Oleh karena itu ia dihormati."
        ),
        EydRuleEntry(
            title = "Tanda Koma pada Perincian",
            rule = "Gunakan koma di antara unsur-unsur pemerincian lebih dari dua, termasuk sebelum kata 'dan' atau 'atau'.",
            correctExample = "Alat yang dibawa meliputi buku, pensil, penggaris, dan penghapus.",
            wrongExample = "Alat yang dibawa meliputi buku pensil penggaris dan penghapus."
        ),
        EydRuleEntry(
            title = "Huruf Miring untuk Kata Asing & Judul Buku",
            rule = "Gunakan huruf miring untuk judul buku/majalah yang dikutip dalam teks dan ungkapan bahasa asing/daerah yang belum diserap.",
            correctExample = "Ia meresensi novel Laskar Pelangi dengan pendekatan literasi kritis.",
            wrongExample = "Ia meresensi novel 'Laskar Pelangi' dengan pendekatan literasi kritis."
        ),
        EydRuleEntry(
            title = "Tanda Petik Dua (“...”) untuk Kalimat Langsung",
            rule = "Tanda baca penutup (titik, tanya, seru) diletakkan di dalam tanda petik pada akhir kutipan langsung.",
            correctExample = "Ibu berkata, “Jangan lupa mengumpulkan tugas hari ini.”",
            wrongExample = "Ibu berkata “Jangan lupa mengumpulkan tugas hari ini”."
        ),
        EydRuleEntry(
            title = "Penulisan Angka & Lambang Bilangan",
            rule = "Bilangan yang dapat dinyatakan dengan satu atau dua kata ditulis dengan huruf, kecuali dalam pemerincian/data.",
            correctExample = "Ada tiga kelompok diskusi di kelas VIII-A dengan total 24 siswa.",
            wrongExample = "Ada 3 kelompok diskusi di kelas VIII-A dengan total dua puluh empat siswa."
        )
    )
}
