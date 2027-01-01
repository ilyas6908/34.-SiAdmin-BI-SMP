package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class LiteraryEntry(
    val id: String,
    val category: String, // "Majas" | "Idiom" | "Peribahasa"
    val subtype: String,  // e.g. "Perbandingan", "Pertentangan", "Ungkapan"
    val phrase: String,
    val meaning: String,
    val example: String,
    val grade: Int
)

data class LiteraryQuizAttempt(
    val id: String,
    val dateIso: String,
    val categoryFilter: String,
    val score: Int,
    val total: Int
)

/**
 * Bank Idiom, Peribahasa & Majas Bahasa Indonesia SMP (Kurikulum Merdeka Fase D)
 * lengkap kuis interaktif & penyimpanan riwayat skor lokal.
 */
object LiteraryFigureStore {
    const val PREFS_NAME = "siadmin_literary_figure_prefs"
    const val KEY_ATTEMPTS = "quiz_attempts_json"

    val categories = listOf("Semua", "Majas", "Idiom", "Peribahasa")

    val entries: List<LiteraryEntry> = listOf(
        // MAJAS
        LiteraryEntry("mj1", "Majas", "Perbandingan (Metafora)", "Raja siang mulai tenggelam di ufuk barat.", "Menyamakan matahari secara langsung dengan 'raja siang'.", "Saat senja tiba, raja siang perlahan pamit di balik bukit Gondang.", 7),
        LiteraryEntry("mj2", "Majas", "Perbandingan (Simile)", "Wajahnya bersinar bagaikan bulan purnama.", "Perbandingan langsung menggunakan kata hubung seperti, bagai, laksana.", "Semangat belajar siswa kelas VII-A bagaikan api yang tak pernah padam.", 7),
        LiteraryEntry("mj3", "Majas", "Perbandingan (Personifikasi)", "Angin malam berbisik lembut di antara dedaunan.", "Memberi sifat manusia kepada benda mati atau alam.", "Pena di mejaku seolah menari-nari mengikuti gagasan cerita.", 7),
        LiteraryEntry("mj4", "Majas", "Pertentangan (Hiperbola)", "Tangisannya mampu membanjiri seluruh ruang kelas.", "Ungkapan melebih-lebihkan kenyataan untuk penekanan.", "Ia belajar membanting tulang hingga suaranya serak membela argumen.", 8),
        LiteraryEntry("mj5", "Majas", "Pertentangan (Litotes)", "Silakan mampir ke gubuk sederhana kami ini.", "Merendahkan diri secara berlebihan demi kesopanan.", "Terima kasih, sumbangan kecil ini tidak berarti apa-apa dibanding usaha kalian.", 8),
        LiteraryEntry("mj6", "Majas", "Pertentangan (Ironi)", "Rapi sekali tulisanmu, bahkan semut pun sulit membacanya.", "Sindiran halus dengan menyatakan kebalikan dari maksud sebenarnya.", "Pagi sekali kamu datang, bel pelajaran kedua baru saja berbunyi.", 8),
        LiteraryEntry("mj7", "Majas", "Pertentangan (Paradoks)", "Ia merasa kesepian di tengah riuhnya keramaian kota.", "Menyandingkan dua pernyataan yang tampak bertentangan namun benar.", "Dalam kekalahannya, justru tersimpan kemenangan besar bagi kejujuran.", 9),
        LiteraryEntry("mj8", "Majas", "Penegasan (Anafora)", "Bangkitlah wahai pelajar, bangkitlah wahai generasi penerus bangsa.", "Pengulangan kata yang sama pada awal kalimat atau larik berurutan.", "Aku ingin menulis, aku ingin membaca, aku ingin terus berkarya.", 8),
        LiteraryEntry("mj9", "Majas", "Penegasan (Klimaks)", "Mulai dari anak-anak, remaja, hingga orang tua ikut kerja bakti.", "Urutan gagasan yang semakin meningkat intensitasnya.", "Dari kelas kecil, lomba kecamatan, hingga tingkat nasional ia raih.", 9),
        LiteraryEntry("mj10", "Majas", "Sindiran (Sarkasme)", "Dasar pemalas, tugas sepele saja tidak pernah kamu selesaikan!", "Sindiran kasar dan langsung yang dapat menyinggung perasaan.", "Hindari majas sarkasme dalam debat santun di lingkungan sekolah.", 9),
        LiteraryEntry("mj11", "Majas", "Perbandingan (Alegori)", "Hidup ini ibarat perahu yang berlayar mengarungi samudra luas.", "Kiasan berkelanjutan yang membandingkan konsep utuh melalui cerita simbolik.", "Dalam puisi itu, pelaut melambangkan remaja yang menata masa depan.", 9),
        LiteraryEntry("mj12", "Majas", "Perbandingan (Eufemisme)", "Kakeknya telah berpulang ke rahmatullah tadi malam.", "Penghalusan ungkapan agar terdengar lebih sopan dan tidak kasar.", "Pihak sekolah membantu siswa yang kurang mampu secara ekonomi.", 7),

        // IDIOM
        LiteraryEntry("id1", "Idiom", "Ungkapan", "Banting tulang", "Bekerja keras dengan sekuat tenaga.", "Ayahnya banting tulang demi menyekolahkan ketiga anaknya.", 7),
        LiteraryEntry("id2", "Idiom", "Ungkapan", "Buah tangan", "Oleh-oleh yang dibawa setelah bepergian.", "Guru kami membawa buah tangan buku cerita dari pameran literasi.", 7),
        LiteraryEntry("id3", "Idiom", "Ungkapan", "Ringan tangan", "Suka menolong dan membantu sesama.", "Raka dikenal ringan tangan saat piket kelas berlangsung.", 7),
        LiteraryEntry("id4", "Idiom", "Ungkapan", "Tinggi hati", "Sombong atau angkuh atas kelebihan diri.", "Walau juara pidato, Nadia tidak pernah tinggi hati kepada temannya.", 8),
        LiteraryEntry("id5", "Idiom", "Ungkapan", "Kepala dingin", "Tenang dan sabar dalam menghadapi masalah.", "Ketua OSIS menyelesaikan perbedaan pendapat dengan kepala dingin.", 8),
        LiteraryEntry("id6", "Idiom", "Ungkapan", "Gulung tikar", "Mengalami kebangkrutan atau menutup usaha.", "Toko kaset itu gulung tikar karena perubahan teknologi digital.", 8),
        LiteraryEntry("id7", "Idiom", "Ungkapan", "Kambing hitam", "Orang yang dipersalahkan padahal belum tentu bersalah.", "Jangan jadikan anggota kelompok lain sebagai kambing hitam.", 9),
        LiteraryEntry("id8", "Idiom", "Ungkapan", "Meja hijau", "Pengadilan tempat menyelesaikan perkara hukum.", "Sengketa lahan tersebut akhirnya dibawa ke meja hijau.", 9),
        LiteraryEntry("id9", "Idiom", "Ungkapan", "Anak emas", "Orang atau siswa kesayangan yang selalu diutamakan.", "Semua siswa berhak mendapat bimbingan adil tanpa ada anak emas.", 8),
        LiteraryEntry("id10", "Idiom", "Ungkapan", "Tutup usia", "Meninggal dunia.", "Sastrawan besar itu tutup usia di umur delapan puluh tahun.", 9),

        // PERIBAHASA
        LiteraryEntry("pb1", "Peribahasa", "Nasehat", "Bagai air di daun talas.", "Orang yang tidak tetap pendirian dan mudah terpengaruh.", "Tentukan pilihanmu dengan mantap, jangan bagai air di daun talas.", 7),
        LiteraryEntry("pb2", "Peribahasa", "Nasehat", "Rajin pangkal pandai, hemat pangkal kaya.", "Kerajinan membawa kecerdasan, hidup hemat membawa kecukupan.", "Pepatah rajin pangkal pandai selalu ditempel di sudut baca sekolah.", 7),
        LiteraryEntry("pb3", "Peribahasa", "Nasehat", "Tong kosong nyaring bunyinya.", "Orang yang sedikit ilmunya biasanya justru banyak bicara.", "Bersikaplah rendah hati agar tidak dicap tong kosong nyaring bunyinya.", 8),
        LiteraryEntry("pb4", "Peribahasa", "Nasehat", "Air tenang menghanyutkan.", "Orang yang pendiam biasanya memiliki kecerdasan atau kemampuan tinggi.", "Jangan remehkan Dimas, ia seperti air tenang menghanyutkan saat lomba esai.", 8),
        LiteraryEntry("pb5", "Peribahasa", "Nasehat", "Sambil menyelam minum air.", "Mengerjakan dua pekerjaan atau tujuan sekaligus dalam satu kesempatan.", "Ia mengikuti kemah pramuka sekaligus riset observasi, sambil menyelam minum air.", 7),
        LiteraryEntry("pb6", "Peribahasa", "Nasehat", "Bagai katak dalam tempurung.", "Orang yang sempit wawasan dan kurang pergaulan luas.", "Membaca buku membuat kita tidak bagai katak dalam tempurung.", 8),
        LiteraryEntry("pb7", "Peribahasa", "Nasehat", "Besar pasak daripada tiang.", "Pengeluaran lebih besar daripada pendapatan.", "Kelola uang saku dengan bijak agar tidak besar pasak daripada tiang.", 9),
        LiteraryEntry("pb8", "Peribahasa", "Nasehat", "Di mana bumi dipijak, di situ langit dijunjung.", "Wajib menghormati adat istiadat dan aturan tempat kita berada.", "Saat berkunjung ke daerah baru, ingat prinsip di mana bumi dipijak, di situ langit dijunjung.", 9),
        LiteraryEntry("pb9", "Peribahasa", "Nasehat", "Nasi sudah menjadi bubur.", "Perbuatan atau kesalahan sudah telanjur terjadi dan tak dapat diubah.", "Jangan hanya menyesal karena nasi sudah menjadi bubur, mari perbaiki langkah ke depan.", 8),
        LiteraryEntry("pb10", "Peribahasa", "Nasehat", "Sedikit demi sedikit, lama-lama menjadi bukit.", "Usaha kecil yang konsisten akan menghasilkan capaian besar.", "Menulis satu paragraf tiap hari sesuai pepatah sedikit demi sedikit lama-lama menjadi bukit.", 7)
    )

    fun loadAttempts(context: Context): List<LiteraryQuizAttempt> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ATTEMPTS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                LiteraryQuizAttempt(
                    id = o.optString("id"),
                    dateIso = o.optString("dateIso"),
                    categoryFilter = o.optString("categoryFilter", "Semua"),
                    score = o.optInt("score", 0),
                    total = o.optInt("total", 0)
                )
            }.sortedByDescending { it.dateIso }
        }.getOrDefault(emptyList())
    }

    fun saveAttempt(context: Context, attempt: LiteraryQuizAttempt): List<LiteraryQuizAttempt> {
        val updated = (listOf(attempt) + loadAttempts(context)).take(30)
        persistAttempts(context, updated)
        return updated
    }

    fun clearAttempts(context: Context) {
        persistAttempts(context, emptyList())
    }

    private fun persistAttempts(context: Context, items: List<LiteraryQuizAttempt>) {
        val arr = JSONArray()
        items.forEach { a ->
            arr.put(
                JSONObject()
                    .put("id", a.id)
                    .put("dateIso", a.dateIso)
                    .put("categoryFilter", a.categoryFilter)
                    .put("score", a.score)
                    .put("total", a.total)
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ATTEMPTS, arr.toString())
            .apply()
    }
}
