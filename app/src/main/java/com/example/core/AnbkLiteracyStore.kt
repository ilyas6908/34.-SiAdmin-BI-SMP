package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class AnbkQuestion(
    val id: String,
    val type: String, // "PG" | "PG_KOMPLEKS" | "URAIAN"
    val level: String, // "C4 Analisis" | "C5 Evaluasi" | "C6 Kreasi"
    val prompt: String,
    val options: List<String> = emptyList(),
    val correctIndices: List<Int> = emptyList(),
    val rubricOrExplanation: String = ""
)

data class AnbkPacket(
    val id: String,
    val title: String,
    val textCategory: String, // "Teks Informasi" | "Teks Sastra"
    val targetMinutes: Int,
    val stimulusTitle: String,
    val stimulusBody: String,
    val questions: List<AnbkQuestion>
)

data class AnbkAttemptRecord(
    val id: String = UUID.randomUUID().toString(),
    val packetId: String,
    val packetTitle: String,
    val participantName: String,
    val classGroup: String,
    val score: Int,
    val correctCount: Int,
    val objectiveCount: Int,
    val finishedAtDisplay: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

/**
 * Bank Soal HOTS & Paket Tryout ANBK/Literasi Membaca SMP Kelas 9 (Kurikulum Merdeka Fase D).
 */
object AnbkLiteracyStore {
    const val PREFS_NAME = "siadmin_anbk_literacy_prefs"
    const val KEY_ATTEMPTS = "attempts_json"

    val defaultPackets: List<AnbkPacket> = listOf(
        AnbkPacket(
            id = "anbk_pkt_1",
            title = "Paket 1 — Literasi Lingkungan & Pengelolaan Sampah Sekolah",
            textCategory = "Teks Informasi",
            targetMinutes = 25,
            stimulusTitle = "Bank Sampah Sekolah: Dari Limbah Menjadi Literasi Finansial",
            stimulusBody = """
                Setiap hari Jumat pagi, halaman belakang SMPN 1 Gondang berubah ramai. Para siswa kelas VII hingga IX membawa kantong terpilah berisi botol plastik bersih, kardus bekas, dan kertas ujian yang sudah tidak terpakai. Program Bank Sampah "Tunas Hijau" ini dirintis sejak 2024 sebagai respons atas produksi sampah harian sekolah yang sempat mencapai 42 kg per hari.

                Sebelum program berjalan, 65% sampah sekolah berupa plastik sekali pakai dan kertas yang langsung diangkut ke tempat pembuangan sementara. Setelah enam bulan pendampingan OSIS dan guru, volume sampah yang dikirim ke TPS turun drastis menjadi hanya 18 kg per hari. Sisa 24 kg lainnya berhasil dipilah, ditimbang, lalu dijual ke pengepul mitra.

                Menariknya, setiap kelas memiliki buku tabungan sampah digital. Dalam satu semester, rata-rata satu rombel mengumpulkan saldo Rp185.000,00. Dana tersebut dikembalikan kepada kelas untuk membeli rak buku sudut baca, bibit tanaman toga, atau mendukung proyek P5. Meski demikian, koordinator program mencatat satu tantangan utama: konsistensi siswa dalam membilas botol minuman agar tidak menimbulkan bau dan mengundang lalat di ruang penyimpanan.
            """.trimIndent(),
            questions = listOf(
                AnbkQuestion(
                    id = "p1_q1",
                    type = "PG",
                    level = "C4 Analisis",
                    prompt = "Berdasarkan teks, berapa persen penurunan volume sampah yang dikirim ke TPS setelah enam bulan program berjalan?",
                    options = listOf(
                        "A. Sekitar 42,9%",
                        "B. Sekitar 57,1%",
                        "C. Sekitar 65,0%",
                        "D. Sekitar 76,0%"
                    ),
                    correctIndices = listOf(1),
                    rubricOrExplanation = "Volume awal 42 kg turun menjadi 18 kg (berkurang 24 kg). Persentase penurunan = (24 / 42) × 100% ≈ 57,1%."
                ),
                AnbkQuestion(
                    id = "p1_q2",
                    type = "PG_KOMPLEKS",
                    level = "C5 Evaluasi",
                    prompt = "Manakah pernyataan yang SESUAI dengan manfaat dan tantangan program Bank Sampah pada teks? (Pilih lebih dari satu)",
                    options = listOf(
                        "A. Saldo tabungan sampah dapat mendukung fasilitas literasi kelas seperti sudut baca.",
                        "B. Seluruh siswa sudah selalu membilas botol plastik sebelum menabung.",
                        "C. Pengolahan sampah menurunkan beban sampah harian yang dikirim ke TPS.",
                        "D. Program sepenuhnya dijalankan tanpa keterlibatan guru dan OSIS."
                    ),
                    correctIndices = listOf(0, 2),
                    rubricOrExplanation = "Pernyataan A sesuai (membeli rak buku sudut baca) dan C sesuai (42 kg turun ke 18 kg). B dan D bertentangan dengan isi teks."
                ),
                AnbkQuestion(
                    id = "p1_q3",
                    type = "PG",
                    level = "C4 Analisis",
                    prompt = "Mengapa penulis menyebut program ini berkaitan erat dengan 'literasi finansial'?",
                    options = listOf(
                        "A. Karena siswa diajak berjualan makanan di halaman belakang sekolah.",
                        "B. Karena setiap kelas mencatat saldo tabungan hasil sampah dan mengelolanya untuk kebutuhan bersama.",
                        "C. Karena sekolah mengganti seluruh biaya SPP dengan botol plastik bekas.",
                        "D. Karena pengepul mitra meminjamkan uang modal kepada pengurus OSIS."
                    ),
                    correctIndices = listOf(1),
                    rubricOrExplanation = "Teks menekankan penggunaan buku tabungan sampah digital dan pengelolaan saldo Rp185.000,00 per semester untuk kegiatan bermanfaat."
                ),
                AnbkQuestion(
                    id = "p1_q4",
                    type = "URAIAN",
                    level = "C6 Kreasi",
                    prompt = "Usulkan dua langkah konkret yang bisa dilakukan OSIS agar tantangan utama pada paragraf terakhir (botol tidak dibilas) dapat teratasi!",
                    rubricOrExplanation = "Skor penuh (2 poin) jika mengusulkan dua solusi realistis dan sesuai konteks sekolah, misalnya: menyediakan titik bilas air keran di dekat pos penimbangan, membuat aturan penolakan/pengurangan poin untuk botol kotor, atau poster panduan pemilahan di kelas."
                )
            )
        ),
        AnbkPacket(
            id = "anbk_pkt_2",
            title = "Paket 2 — Literasi Sastra & Analisis Watak Cerpen",
            textCategory = "Teks Sastra",
            targetMinutes = 25,
            stimulusTitle = "Sepatu Hujan di Beranda Perpustakaan",
            stimulusBody = """
                Hujan turun sejak jam pelajaran keempat. Raka menatap sepatunya yang basah kuyup dari balik jendela kelas IX-C. Besok pagi ada seleksi final lomba baca puisi tingkat kabupaten, dan hanya satu pasang sepatu pantofel hitam milik ayahnya yang masih utuh di rumah—itu pun sedikit longgar di tumit.

                "Kamu belum pulang, Ka?" tanya Dinda sambil merapikan setumpuk buku di rak beranda perpustakaan. Sejak ayahnya dirawat di puskesmas bulan lalu, Raka sering singgah di perpustakaan menunggu hujan reda sekaligus meminjam kumpulan puisi Chairil Anwar.

                "Menunggu agak reda saja, Din," jawab Raka pelan, menyembunyikan kaus kakinya yang mulai berubah warna kecokelatan.

                Dinda tidak banyak berkomentar. Ia masuk sebentar ke ruang pustakawan lalu keluar membawa dua lembar koran bekas dan selembar pengering sepatu sederhana dari kain bersih. "Sumpal pakai koran malam ini. Besok pagi pasti kering dan tidak bau. Omong-omong, bait kedua puisimu tadi pagi bikin satu kelas merinding—jangan sampai batal tampil hanya karena sepatu."

                Raka terdiam sejenak. Ada rasa hangat yang merambat pelan, jauh lebih cepat dari dinginnya air hujan di sepatunya.
            """.trimIndent(),
            questions = listOf(
                AnbkQuestion(
                    id = "p2_q1",
                    type = "PG",
                    level = "C4 Analisis",
                    prompt = "Watak tokoh Dinda yang paling menonjol berdasarkan tindakan dan dialognya adalah ...",
                    options = listOf(
                        "A. Peka, peduli, dan suportif tanpa mempermalukan teman.",
                        "B. Pemalu dan enggan membantu orang yang sedang kesulitan.",
                        "C. Suka menyindir teman agar cepat memperbaiki diri.",
                        "D. Kaku dan hanya mementingkan kerapian buku perpustakaan."
                    ),
                    correctIndices = listOf(0),
                    rubricOrExplanation = "Dinda tidak mengomentari kondisi sepatu Raka secara menyakitkan, langsung memberi solusi praktis (koran bekas), dan menyemangati Raka tampil lomba puisi."
                ),
                AnbkQuestion(
                    id = "p2_q2",
                    type = "PG",
                    level = "C5 Evaluasi",
                    prompt = "Makna kalimat kiasan 'Ada rasa hangat yang merambat pelan, jauh lebih cepat dari dinginnya air hujan di sepatunya' adalah ...",
                    options = listOf(
                        "A. Raka merasa kepanasan karena mengenakan kaus kaki yang tebal.",
                        "B. Raka merasakan haru dan semangat baru berkat kepedulian Dinda.",
                        "C. Hujan di luar perpustakaan tiba-tiba berhenti dan matahari terbit.",
                        "D. Sepatu Raka langsung kering seketika setelah dibungkus koran."
                    ),
                    correctIndices = listOf(1),
                    rubricOrExplanation = "Rasa hangat merupakan ungkapan metaforis untuk perasaan tersentuh, dihargai, dan kembali bersemangat."
                ),
                AnbkQuestion(
                    id = "p2_q3",
                    type = "PG_KOMPLEKS",
                    level = "C4 Analisis",
                    prompt = "Konflik apa saja yang dihadapi Raka dalam kutipan cerpen tersebut? (Pilih lebih dari satu)",
                    options = listOf(
                        "A. Keterbatasan sepatu yang layak pakai menjelang lomba puisi.",
                        "B. Perselisihan hebat dengan Dinda karena merusak buku perpustakaan.",
                        "C. Kekhawatiran akan kondisi keluarga karena ayahnya sedang dirawat.",
                        "D. Ketidakmampuan menghafal bait pertama puisi yang akan dibacakan."
                    ),
                    correctIndices = listOf(0, 2),
                    rubricOrExplanation = "Teks menunjukkan masalah sepatu basah/keterbatasan sepatu pantofel (A) dan kondisi ayah Raka yang dirawat di puskesmas (C)."
                ),
                AnbkQuestion(
                    id = "p2_q4",
                    type = "URAIAN",
                    level = "C6 Kreasi",
                    prompt = "Bagaimana penilaianmu terhadap efektivitas alur dialog singkat Dinda dalam membangun pesan empati cerita?",
                    rubricOrExplanation = "Skor penuh jika menjelaskan bahwa dialog Dinda singkat, tidak menggurui, dibarengi tindakan nyata (koran bekas), serta memberi penguatan emosional kepada Raka."
                )
            )
        ),
        AnbkPacket(
            id = "anbk_pkt_3",
            title = "Paket 3 — Literasi Digital & Verifikasi Informasi Publik",
            textCategory = "Teks Informasi",
            targetMinutes = 20,
            stimulusTitle = "Cek Sebelum Sebar: Mengapa Berita Palsu Cepat Menyebar?",
            stimulusBody = """
                Sebuah pesan berantai di grup percakapan menyebutkan bahwa seluruh siswa SMP akan diliburkan mendadak selama tiga hari akibat cuaca ekstrem. Dalam waktu kurang dari dua puluh menit, pesan tersebut sudah diteruskan ke lima belas grup wali murid sebelum pihak sekolah sempat mengklarifikasi.

                Kajian literasi digital menunjukkan ada tiga ciri utama pesan hoaks bertema pendidikan: (1) menggunakan kalimat serba mendesak dan huruf kapital berlebihan, (2) tidak mencantumkan nomor surat resmi atau tautan instansi berwenang seperti Dinas Pendidikan, dan (3) meminta penerima segera menyebarkan pesan ke sebanyak mungkin grup.

                Kebiasaan memverifikasi informasi dalam 30 detik—dengan memeriksa tanggal terbit, membandingkan minimal dua sumber tepercaya, dan menghubungi wali kelas atau kanal resmi sekolah—dapat mencegah kepanikan massal dan menjaga kepercayaan publik.
            """.trimIndent(),
            questions = listOf(
                AnbkQuestion(
                    id = "p3_q1",
                    type = "PG",
                    level = "C4 Analisis",
                    prompt = "Ciri pesan berantai yang paling jelas mengindikasikan informasi palsu menurut teks adalah ...",
                    options = listOf(
                        "A. Mencantumkan tanggal terbit dan tanda tangan resmi kepala sekolah.",
                        "B. Disampaikan langsung oleh wali kelas pada jam pelajaran.",
                        "C. Menggunakan kalimat mendesak, tanpa nomor surat resmi, dan meminta segera disebarkan.",
                        "D. Memuat tautan menuju situs Dinas Pendidikan daerah."
                    ),
                    correctIndices = listOf(2),
                    rubricOrExplanation = "Paragraf kedua menyebutkan tepat ketiga indikator tersebut sebagai ciri utama pesan hoaks bertema pendidikan."
                ),
                AnbkQuestion(
                    id = "p3_q2",
                    type = "PG_KOMPLEKS",
                    level = "C5 Evaluasi",
                    prompt = "Langkah verifikasi 30 detik yang dianjurkan penulis sebelum meneruskan berita sekolah adalah ... (Pilih lebih dari satu)",
                    options = listOf(
                        "A. Memeriksa tanggal terbit informasi.",
                        "B. Langsung meneruskan ke grup lain agar banyak orang tahu lebih cepat.",
                        "C. Membandingkan dengan minimal dua sumber yang tepercaya.",
                        "D. Mengonfirmasi lewat wali kelas atau kanal resmi sekolah."
                    ),
                    correctIndices = listOf(0, 2, 3),
                    rubricOrExplanation = "Paragraf ketiga menegaskan memeriksa tanggal terbit (A), membandingkan dua sumber tepercaya (C), dan menghubungi wali kelas/kanal resmi (D)."
                ),
                AnbkQuestion(
                    id = "p3_q3",
                    type = "URAIAN",
                    level = "C6 Kreasi",
                    prompt = "Tulis satu contoh balasan sopan dan edukatif (maksimal 3 kalimat) jika ada anggota grup kelas yang membagikan kabar libur belum terverifikasi!",
                    rubricOrExplanation = "Skor penuh jika bahasa santun, mengingatkan untuk menunggu konfirmasi resmi sekolah/Dinas Pendidikan, dan tidak menyalahkan secara kasar."
                )
            )
        ),
        AnbkPacket(
            id = "anbk_pkt_4_k7",
            title = "Paket 4 (Kelas 7) — Teks Deskripsi & Multigenre Wisata Lokal",
            textCategory = "Teks Informasi",
            targetMinutes = 20,
            stimulusTitle = "Sejuknya Pagi di Taman Baca & Kebun Bambu Gondang",
            stimulusBody = """
                Setiap Sabtu pagi, aroma tanah basah menyambut para pengunjung kebun bambu di kaki perbukitan Gondang. Rumpun bambu yang menjulang membentuk terowongan hijau alami, meredam terik matahari sekaligus memantulkan suara gemerisik daun ketika angin berembus pelan.

                Di sisi timur kebun terdapat gubuk kayu sederhana bernama "Saung Aksara". Rak-rak bambunya menyimpan lebih dari 250 buku cerita rakyat, ensiklopedia alam, dan majalah remaja. Pengunjung boleh membaca sepuasnya tanpa dipungut biaya, asalkan mengembalikan buku ke posisi semula dan tidak mencoret halamannya.
            """.trimIndent(),
            questions = listOf(
                AnbkQuestion(
                    id = "p4_q1",
                    type = "PG",
                    level = "C4 Analisis",
                    prompt = "Citraan (pancaindra) yang paling dominan pada paragraf pertama teks deskripsi tersebut adalah ...",
                    options = listOf(
                        "A. Pengecapan dan perabaan.",
                        "B. Penciuman, penglihatan, dan pendengaran.",
                        "C. Hanya penglihatan saja.",
                        "D. Gerak cepat dan kemarahan."
                    ),
                    correctIndices = listOf(1),
                    rubricOrExplanation = "Frasa 'aroma tanah basah' (penciuman), 'terowongan hijau alami' (penglihatan), dan 'suara gemerisik daun' (pendengaran)."
                ),
                AnbkQuestion(
                    id = "p4_q2",
                    type = "PG_KOMPLEKS",
                    level = "C5 Evaluasi",
                    prompt = "Aturan yang wajib dipatuhi pengunjung Saung Aksara menurut teks adalah ... (Pilih lebih dari satu)",
                    options = listOf(
                        "A. Mengembalikan buku ke rak semula setelah selesai membaca.",
                        "B. Membayar tiket masuk setiap Sabtu pagi.",
                        "C. Menjaga halaman buku agar tidak dicoret.",
                        "D. Membawa pulang buku tanpa izin."
                    ),
                    correctIndices = listOf(0, 2),
                    rubricOrExplanation = "Teks menegaskan gratis tanpa biaya, tetapi wajib mengembalikan buku ke posisi semula (A) dan tidak mencoret halamannya (C)."
                ),
                AnbkQuestion(
                    id = "p4_q3",
                    type = "URAIAN",
                    level = "C6 Kreasi",
                    prompt = "Buat dua kalimat deskripsi baru untuk mengajak temanmu berkunjung ke taman baca sekolah!",
                    rubricOrExplanation = "Skor penuh jika memakai diksi konkret/pancaindra yang hidup dan sesuai ejaan EYD V."
                )
            )
        ),
        AnbkPacket(
            id = "anbk_pkt_5_k8",
            title = "Paket 5 (Kelas 8) — Teks Eksposisi & Poster Bebas Perundungan",
            textCategory = "Teks Informasi",
            targetMinutes = 20,
            stimulusTitle = "Kata Baik Membangun Ruang Kelas yang Aman",
            stimulusBody = """
                Perundungan tidak selalu berbentuk kekerasan fisik. Cemoohan di media sosial, menjuluki teman dengan nama yang merendahkan, atau sengaja mengucilkan seseorang dari kelompok belajar termasuk perundungan verbal dan sosial yang dampaknya bisa bertahan bertahun-tahun.

                Sebuah survei literasi karakter di tingkat SMP menunjukkan bahwa siswa yang merasa aman secara emosional memiliki tingkat keaktifan berdiskusi dua kali lebih tinggi dibanding mereka yang takut ditertawakan. Oleh karena itu, membangun budaya saling menghargai—dimulai dari kebiasaan mendengar saat teman berpresentasi dan menegur dengan santun—adalah tanggung jawab bersama seluruh warga sekolah.
            """.trimIndent(),
            questions = listOf(
                AnbkQuestion(
                    id = "p5_q1",
                    type = "PG",
                    level = "C4 Analisis",
                    prompt = "Tesis (pendapat utama) yang disampaikan penulis dalam teks eksposisi tersebut adalah ...",
                    options = listOf(
                        "A. Perundungan hanya terjadi di luar lingkungan sekolah.",
                        "B. Perundungan verbal dan sosial sama berbahayanya dan perlu dicegah melalui budaya saling menghargai.",
                        "C. Siswa yang aktif berdiskusi tidak pernah membaca media sosial.",
                        "D. Menjuluki teman dengan nama ejekan adalah hal yang wajar."
                    ),
                    correctIndices = listOf(1),
                    rubricOrExplanation = "Paragraf pertama mengidentifikasi ragam perundungan nonfisik dan paragraf kedua menegaskan pentingnya rasa aman serta budaya saling menghargai."
                ),
                AnbkQuestion(
                    id = "p5_q2",
                    type = "PG_KOMPLEKS",
                    level = "C5 Evaluasi",
                    prompt = "Tindakan nyata yang sesuai dengan ajakan teks untuk menciptakan kelas yang aman adalah ... (Pilih lebih dari satu)",
                    options = listOf(
                        "A. Menyimak dengan sopan ketika teman sedang berpresentasi.",
                        "B. Menertawakan kesalahan pelafalan teman di depan kelas.",
                        "C. Menegur perilaku kurang pantas dengan bahasa yang santun.",
                        "D. Mengucilkan siswa baru dari tugas kelompok."
                    ),
                    correctIndices = listOf(0, 2),
                    rubricOrExplanation = "Paragraf kedua secara eksplisit mencontohkan kebiasaan mendengar saat presentasi (A) dan menegur dengan santun (C)."
                ),
                AnbkQuestion(
                    id = "p5_q3",
                    type = "URAIAN",
                    level = "C6 Kreasi",
                    prompt = "Tuliskan satu slogan positif (6–10 kata) untuk poster anti-perundungan di kelas VIII!",
                    rubricOrExplanation = "Skor penuh jika persuasif, singkat (6–10 kata), positif, dan bebas unsur ejekan."
                )
            )
        )
    )

    fun loadAttempts(context: Context): List<AnbkAttemptRecord> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ATTEMPTS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                AnbkAttemptRecord(
                    id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                    packetId = o.optString("packetId"),
                    packetTitle = o.optString("packetTitle"),
                    participantName = o.optString("participantName"),
                    classGroup = o.optString("classGroup"),
                    score = o.optInt("score", 0),
                    correctCount = o.optInt("correctCount", 0),
                    objectiveCount = o.optInt("objectiveCount", 0),
                    finishedAtDisplay = o.optString("finishedAtDisplay"),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            }
        }.getOrDefault(emptyList()).sortedByDescending { it.createdAtMillis }
    }

    fun saveAttempt(context: Context, record: AnbkAttemptRecord) {
        val list = loadAttempts(context).toMutableList()
        list.add(0, record)
        persist(context, list.take(100))
    }

    fun deleteAttempt(context: Context, id: String) {
        persist(context, loadAttempts(context).filterNot { it.id == id })
    }

    private fun persist(context: Context, list: List<AnbkAttemptRecord>) {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("packetId", r.packetId)
                    put("packetTitle", r.packetTitle)
                    put("participantName", r.participantName)
                    put("classGroup", r.classGroup)
                    put("score", r.score)
                    put("correctCount", r.correctCount)
                    put("objectiveCount", r.objectiveCount)
                    put("finishedAtDisplay", r.finishedAtDisplay)
                    put("createdAtMillis", r.createdAtMillis)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ATTEMPTS, arr.toString())
            .apply()
    }
}
