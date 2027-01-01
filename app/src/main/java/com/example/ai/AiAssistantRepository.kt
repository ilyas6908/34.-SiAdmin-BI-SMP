package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiAssistantRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class AiContentMode(val label: String, val hint: String) {
    CONTOH_TEKS("Contoh Teks", "Mis. Teks Deskripsi Pantai/Gunung atau LHO Kantin Sekolah"),
    SOAL_PG("Soal PG & Uraian", "Mis. Teks Eksplanasi Bencana Alam atau Berita"),
    LKPD_RUBRIK("LKPD & Rubrik", "Mis. Menulis Pidato Persuasif atau Surat Pribadi"),
    PEMANTIK_MODUL("Pemantik & Langkah", "Mis. Cerita Fantasi atau Artikel Ilmiah Populer")
}

data class LjkScanResult(
    val detectedAnswers: Map<Int, String>,
    val note: String
)

data class EssayGradeResult(
    val suggestedScore: Int,
    val structureFeedback: String,
    val eydFeedback: String,
    val cohesionFeedback: String,
    val strengths: String,
    val improvementTips: String
)

data class GeneratedFlashcardItem(
    val front: String,
    val back: String
)

data class FlashcardDeckResult(
    val summary: String,
    val cards: List<GeneratedFlashcardItem>
)

data class GeneratedBlueprintRow(
    val number: Int,
    val cpTp: String,
    val material: String,
    val indicator: String,
    val cognitiveLevel: String,
    val questionType: String,
    val stem: String,
    val answerKey: String
)

data class GeneratedMindMapBranch(
    val title: String,
    val points: List<String>
)

data class GeneratedMindMapResult(
    val centralIdea: String,
    val branches: List<GeneratedMindMapBranch>
)

data class GeneratedQuickQuizItem(
    val questionType: String, // "PG" | "Uraian"
    val questionText: String,
    val options: List<String>,
    val answerKey: String,
    val difficultyLabel: String
)

data class GeneratedQuickQuizResult(
    val topic: String,
    val items: List<GeneratedQuickQuizItem>
)

/**
 * Repositori Gemini via Firebase AI Logic (tanpa API key).
 * Menggunakan gemini-4-hydrogen (LOW) dengan fallback otomatis ke gemini-3.5-flash-lite (MINIMAL).
 */
class AiAssistantRepository {

    private val systemPrompt = content {
        text(
            "Anda adalah asisten pendamping guru Bahasa Indonesia SMP di Indonesia (Kurikulum Merdeka Fase D: Kelas 7, 8, dan 9). " +
                "Gunakan bahasa Indonesia baku sesuai EYD V yang rapi, terstruktur, praktis, dan siap disalin ke perangkat ajar atau dokumen cetak."
        )
    }

    private fun createTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryTextModel by lazy {
        createTextModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackTextModel by lazy {
        createTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val ljkSchema = Schema.obj(
        properties = mapOf(
            "answers" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "number" to Schema.integer(description = "Nomor soal dimulai dari 1"),
                        "choice" to Schema.string(description = "Pilihan A, B, C, D, atau kosong jika tidak terbaca")
                    )
                ),
                description = "Daftar jawaban siswa yang terdeteksi dari foto LJK"
            ),
            "note" to Schema.string(description = "Catatan singkat keterbacaan foto dalam bahasa Indonesia")
        )
    )

    private fun createLjkModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = ljkSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryLjkModel by lazy {
        createLjkModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackLjkModel by lazy {
        createLjkModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val essaySchema = Schema.obj(
        properties = mapOf(
            "suggestedScore" to Schema.integer(description = "Skor penilaian objektif 0 sampai 100"),
            "structureFeedback" to Schema.string(description = "Evaluasi kelengkapan struktur teks sesuai jenis teks Bahasa Indonesia"),
            "eydFeedback" to Schema.string(description = "Temuan kesalahan ejaan/tanda baca berdasarkan EYD V"),
            "cohesionFeedback" to Schema.string(description = "Kualitas kohesi, koherensi paragraf, dan diksi"),
            "strengths" to Schema.string(description = "Kelebihan utama tulisan siswa"),
            "improvementTips" to Schema.string(description = "Saran perbaikan konkret untuk siswa")
        )
    )

    private fun createEssayModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = essaySchema
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryEssayModel by lazy {
        createEssayModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackEssayModel by lazy {
        createEssayModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val flashcardSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "Ringkasan materi inti 2-3 kalimat padat sesuai EYD V"),
            "cards" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "front" to Schema.string(description = "Sisi depan kartu: istilah, konsep, atau pertanyaan singkat"),
                        "back" to Schema.string(description = "Sisi belakang kartu: penjelasan ringkas atau contoh kalimat")
                    )
                ),
                description = "Daftar 6 kartu belajar (flashcard) Bahasa Indonesia"
            )
        )
    )

    private fun createFlashcardModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = flashcardSchema
                maxOutputTokens = 3072
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryFlashcardModel by lazy {
        createFlashcardModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackFlashcardModel by lazy {
        createFlashcardModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val blueprintSchema = Schema.obj(
        properties = mapOf(
            "rows" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "number" to Schema.integer(description = "Nomor soal dimulai dari 1"),
                        "cpTp" to Schema.string(description = "Rumusan singkat CP atau TP Kurikulum Merdeka Fase D"),
                        "material" to Schema.string(description = "Topik atau materi pokok Bahasa Indonesia"),
                        "indicator" to Schema.string(description = "Indikator soal operasional"),
                        "cognitiveLevel" to Schema.string(description = "Level kognitif Taksonomi Bloom C1 sampai C6"),
                        "questionType" to Schema.string(description = "Bentuk soal: PG atau Uraian"),
                        "stem" to Schema.string(description = "Rumusan singkat butir/stem soal lengkap"),
                        "answerKey" to Schema.string(description = "Kunci jawaban ringkas")
                    )
                ),
                description = "Daftar baris kisi-kisi & kartu soal resmi"
            )
        )
    )

    private fun createBlueprintModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = blueprintSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryBlueprintModel by lazy {
        createBlueprintModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackBlueprintModel by lazy {
        createBlueprintModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val mindMapSchema = Schema.obj(
        properties = mapOf(
            "centralIdea" to Schema.string(description = "Gagasan utama atau fokus topik teks dalam 1 kalimat ringkas"),
            "branches" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Nama cabang/bagian struktur teks (mis. Identifikasi, Deskripsi Bagian, Penutup)"),
                        "points" to Schema.array(
                            items = Schema.string(description = "Poin rincian atau pertanyaan pemandu singkat"),
                            description = "3 sampai 4 poin rincian singkat"
                        )
                    )
                ),
                description = "4 cabang utama peta pikiran dan kerangka teks"
            )
        )
    )

    private fun createMindMapModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = mindMapSchema
                maxOutputTokens = 3072
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryMindMapModel by lazy {
        createMindMapModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackMindMapModel by lazy {
        createMindMapModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val quickQuizSchema = Schema.obj(
        properties = mapOf(
            "topic" to Schema.string(description = "Judul topik ringkas dari materi bacaan"),
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "questionType" to Schema.string(description = "PG atau Uraian"),
                        "questionText" to Schema.string(description = "Stem pertanyaan lengkap sesuai EYD V"),
                        "options" to Schema.array(
                            items = Schema.string(description = "Pilihan jawaban A, B, C, atau D tanpa awalan huruf"),
                            description = "4 pilihan jawaban jika PG, atau array kosong jika Uraian"
                        ),
                        "answerKey" to Schema.string(description = "Huruf A/B/C/D untuk PG atau pedoman jawaban ringkas untuk Uraian"),
                        "difficultyLabel" to Schema.string(description = "Mudah, Sedang, atau Sukar")
                    )
                ),
                description = "Daftar soal hasil ekstraksi dari materi/PDF"
            )
        )
    )

    private fun createQuickQuizModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quickQuizSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryQuickQuizModel by lazy {
        createQuickQuizModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackQuickQuizModel by lazy {
        createQuickQuizModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamTeachingContent(
        grade: Int,
        mode: AiContentMode,
        topic: String,
        onChunk: (String) -> Unit
    ): String {
        val prompt = when (mode) {
            AiContentMode.CONTOH_TEKS ->
                "Buatkan 1 contoh teks Bahasa Indonesia SMP Kelas $grade bertopik \"$topic\" lengkap dengan judul, identifikasi struktur teks, dan 3 catatan kebahasaan (EYD V / diksi) yang mudah dijelaskan kepada siswa."
            AiContentMode.SOAL_PG ->
                "Buatkan 5 soal pilihan ganda (A, B, C, D) dan 2 soal uraian HOTS untuk Bahasa Indonesia SMP Kelas $grade bertopik \"$topic\", lengkap dengan kunci jawaban di bagian akhir."
            AiContentMode.LKPD_RUBRIK ->
                "Buatkan draf LKPD (Lembar Kerja Peserta Didik) ringkas untuk Bahasa Indonesia SMP Kelas $grade bertopik \"$topic\" beserta rubrik penilaian skala 1–4 (sangat baik hingga perlu bimbingan)."
            AiContentMode.PEMANTIK_MODUL ->
                "Buatkan 3 pertanyaan pemantik, tujuan pembelajaran (TP), langkah inti pembelajaran berdiferensiasi (1–2 JP), dan kalimat refleksi siswa untuk Bahasa Indonesia SMP Kelas $grade bertopik \"$topic\"."
        }

        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun streamRaporDescription(
        studentName: String,
        grade: Int,
        semester: String,
        averageScore: Double,
        strongestTitle: String?,
        weakestTitle: String?,
        onChunk: (String) -> Unit
    ): String {
        val strengthPart = strongestTitle?.let { "Capaian tertinggi pada \"$it\"." }.orEmpty()
        val growthPart = weakestTitle?.let { "Perlu penguatan lebih lanjut pada \"$it\"." }.orEmpty()
        val prompt = "Tuliskan 1 paragraf deskripsi capaian kompetensi rapor Kurikulum Merdeka (maksimal 2 kalimat, langsung siap tempel ke e-Rapor, tanpa pembuka/penutup) untuk mata pelajaran Bahasa Indonesia SMP Kelas $grade Semester $semester atas nama $studentName dengan nilai rata-rata ${"%.0f".format(averageScore)}. $strengthPart $growthPart"

        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun scanLjkPhoto(
        bitmap: Bitmap,
        questionCount: Int
    ): LjkScanResult {
        val promptContent = content {
            image(bitmap)
            text(
                "Analisis foto Lembar Jawaban Komputer (LJK) atau lembar jawaban pilihan ganda ini untuk nomor 1 sampai $questionCount. " +
                    "Deteksi jawaban siswa yang paling jelas dihitamkan/disilang/dilingkari (A, B, C, atau D). " +
                    "Jika nomor tidak terlihat atau kosong, isi choice dengan string kosong \"\"."
            )
        }

        val jsonText = runWithFallback(primaryLjkModel, fallbackLjkModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Respons deteksi LJK kosong dari model AI.")
        }

        val json = JSONObject(jsonText)
        val answersArray = json.optJSONArray("answers")
        val map = mutableMapOf<Int, String>()
        if (answersArray != null) {
            for (i in 0 until answersArray.length()) {
                val obj = answersArray.optJSONObject(i) ?: continue
                val num = obj.optInt("number", -1)
                val choice = obj.optString("choice", "").trim().uppercase()
                if (num in 1..questionCount && choice in listOf("A", "B", "C", "D")) {
                    map[num] = choice
                }
            }
        }
        val note = json.optString("note", "Pemindaian selesai.")
        return LjkScanResult(detectedAnswers = map, note = note)
    }

    suspend fun gradeEssayPhoto(
        bitmap: Bitmap,
        grade: Int,
        textType: String,
        kktp: Int
    ): EssayGradeResult {
        val promptContent = content {
            image(bitmap)
            text(
                "Periksa foto karya tulis/esai Bahasa Indonesia siswa SMP Kelas $grade untuk jenis teks \"$textType\" (KKTP $kktp). " +
                    "Berikan skor objektif 0-100 serta ulasan singkat dan konstruktif dalam bahasa Indonesia mengenai struktur teks, ejaan EYD V, kohesi paragraf, kelebihan, dan saran perbaikan."
            )
        }

        val jsonText = runWithFallback(primaryEssayModel, fallbackEssayModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Respons koreksi esai kosong dari model AI.")
        }

        val json = JSONObject(jsonText)
        return EssayGradeResult(
            suggestedScore = json.optInt("suggestedScore", kktp).coerceIn(0, 100),
            structureFeedback = json.optString("structureFeedback", "-"),
            eydFeedback = json.optString("eydFeedback", "-"),
            cohesionFeedback = json.optString("cohesionFeedback", "-"),
            strengths = json.optString("strengths", "-"),
            improvementTips = json.optString("improvementTips", "-")
        )
    }

    suspend fun generateFlashcards(
        grade: Int,
        topic: String,
        cardCount: Int = 6
    ): FlashcardDeckResult {
        val prompt = "Buatkan ringkasan materi inti (2-3 kalimat) serta $cardCount kartu belajar (flashcard) dua sisi untuk siswa Bahasa Indonesia SMP Kelas $grade bertopik \"$topic\". Sisi depan berisi istilah/pertanyaan pemantik, sisi belakang berisi jawaban ringkas beserta contoh konkret sesuai EYD V."
        val jsonText = runWithFallback(primaryFlashcardModel, fallbackFlashcardModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonText.isBlank()) {
            throw IllegalStateException("Respons kartu belajar kosong dari model AI.")
        }
        val json = JSONObject(jsonText)
        val arr = json.optJSONArray("cards")
        val list = mutableListOf<GeneratedFlashcardItem>()
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val f = obj.optString("front").trim()
                val b = obj.optString("back").trim()
                if (f.isNotBlank() && b.isNotBlank()) {
                    list.add(GeneratedFlashcardItem(front = f, back = b))
                }
            }
        }
        return FlashcardDeckResult(
            summary = json.optString("summary", "Ringkasan materi $topic Kelas $grade."),
            cards = list
        )
    }

    suspend fun generateQuestionBlueprint(
        grade: Int,
        topic: String,
        questionCount: Int = 5
    ): List<GeneratedBlueprintRow> {
        val prompt = "Susun $questionCount baris Kisi-Kisi & Kartu Soal resmi Bahasa Indonesia SMP Kelas $grade (Kurikulum Merdeka Fase D) bertopik \"$topic\". Variasikan level kognitif dari C2 hingga C5/C6, sertakan CP/TP ringkas, materi, indikator soal, bentuk soal (PG/Uraian), rumusan soal, dan kunci jawaban sesuai EYD V."
        val jsonText = runWithFallback(primaryBlueprintModel, fallbackBlueprintModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonText.isBlank()) {
            throw IllegalStateException("Respons kisi-kisi kosong dari model AI.")
        }
        val json = JSONObject(jsonText)
        val arr = json.optJSONArray("rows") ?: return emptyList()
        val out = mutableListOf<GeneratedBlueprintRow>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                GeneratedBlueprintRow(
                    number = o.optInt("number", i + 1),
                    cpTp = o.optString("cpTp", "-"),
                    material = o.optString("material", topic),
                    indicator = o.optString("indicator", "-"),
                    cognitiveLevel = o.optString("cognitiveLevel", "C3"),
                    questionType = o.optString("questionType", "PG"),
                    stem = o.optString("stem", "-"),
                    answerKey = o.optString("answerKey", "-")
                )
            )
        }
        return out
    }

    suspend fun generateMindMap(
        grade: Int,
        textType: String,
        topic: String
    ): GeneratedMindMapResult {
        val prompt = "Susun Peta Pikiran (Mind Map) dan kerangka menulis untuk siswa Bahasa Indonesia SMP Kelas $grade pada jenis teks \"$textType\" dengan topik \"$topic\". " +
            "Buat 1 gagasan utama dan 4 cabang utama sesuai struktur teks Kurikulum Merdeka (masing-masing berisi 3-4 poin singkat atau pertanyaan pemandu menulis sesuai EYD V)."
        val jsonText = runWithFallback(primaryMindMapModel, fallbackMindMapModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonText.isBlank()) {
            throw IllegalStateException("Respons peta pikiran kosong dari model AI.")
        }
        val json = JSONObject(jsonText)
        val brArr = json.optJSONArray("branches")
        val branches = mutableListOf<GeneratedMindMapBranch>()
        if (brArr != null) {
            for (i in 0 until brArr.length()) {
                val obj = brArr.optJSONObject(i) ?: continue
                val ptsArr = obj.optJSONArray("points")
                val pts = mutableListOf<String>()
                if (ptsArr != null) {
                    for (pi in 0 until ptsArr.length()) {
                        val pt = ptsArr.optString(pi).trim()
                        if (pt.isNotBlank()) pts.add(pt)
                    }
                }
                val title = obj.optString("title").trim()
                if (title.isNotBlank()) {
                    branches.add(GeneratedMindMapBranch(title = title, points = pts))
                }
            }
        }
        return GeneratedMindMapResult(
            centralIdea = json.optString("centralIdea", "$textType: $topic").trim(),
            branches = branches
        )
    }

    suspend fun generateQuickQuizFromMaterial(
        grade: Int,
        sourceText: String,
        pageBitmap: Bitmap? = null,
        pgCount: Int = 4,
        essayCount: Int = 1
    ): GeneratedQuickQuizResult {
        val instruction = "Berdasarkan materi Bahasa Indonesia SMP Kelas $grade berikut " +
            "(baik dari teks yang ditempel maupun halaman PDF terlampir jika ada), buatkan tepat $pgCount soal pilihan ganda (PG dengan 4 opsi tanpa awalan huruf A./B./C./D.) " +
            "dan $essayCount soal uraian HOTS yang kontekstual, sesuai EYD V, beserta kunci jawaban dan label tingkat kesukaran (Mudah/Sedang/Sukar)."
        val promptContent = content {
            if (pageBitmap != null) image(pageBitmap)
            text(
                buildString {
                    append(instruction)
                    if (sourceText.isNotBlank()) {
                        append("\n\nMateri Bacaan:\n")
                        append(sourceText.trim().take(6000))
                    }
                }
            )
        }
        val jsonText = runWithFallback(primaryQuickQuizModel, fallbackQuickQuizModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonText.isBlank()) {
            throw IllegalStateException("Respons generator soal cepat kosong dari model AI.")
        }
        val json = JSONObject(jsonText)
        val arr = json.optJSONArray("items") ?: return GeneratedQuickQuizResult(
            topic = json.optString("topic", "Materi Kelas $grade"),
            items = emptyList()
        )
        val out = mutableListOf<GeneratedQuickQuizItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val qType = if (o.optString("questionType").contains("uraian", ignoreCase = true)) "Uraian" else "PG"
            val optsArr = o.optJSONArray("options")
            val opts = mutableListOf<String>()
            if (optsArr != null) {
                for (oi in 0 until optsArr.length()) {
                    val v = optsArr.optString(oi).trim()
                    if (v.isNotBlank()) opts.add(v)
                }
            }
            val qText = o.optString("questionText").trim()
            if (qText.isNotBlank()) {
                out.add(
                    GeneratedQuickQuizItem(
                        questionType = qType,
                        questionText = qText,
                        options = if (qType == "PG") opts.take(4) else emptyList(),
                        answerKey = o.optString("answerKey", if (qType == "PG") "A" else "-").trim(),
                        difficultyLabel = o.optString("difficultyLabel", "Sedang").trim().ifBlank { "Sedang" }
                    )
                )
            }
        }
        return GeneratedQuickQuizResult(
            topic = json.optString("topic", "Materi Kelas $grade").trim().ifBlank { "Materi Kelas $grade" },
            items = out
        )
    }

    suspend fun checkEydSentence(
        inputText: String,
        onChunk: (String) -> Unit
    ): String {
        val prompt = "Periksa teks/kalimat bahasa Indonesia berikut sesuai kaidah EYD V dan KBBI terbaru. " +
            "Tampilkan dengan format singkat dan rapi:\n" +
            "1. Versi Perbaikan Baku:\n" +
            "2. Poin Koreksi (ejaan, kata baku, huruf kapital, atau tanda baca):\n" +
            "3. Status Singkat (Sudah Baku / Perlu Revisi Ringan / Perlu Revisi):\n\n" +
            "Teks:\n\"${inputText.trim().take(2000)}\""

        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun generateKktpRtlAnalysis(
        classGroup: String,
        kktp: Int,
        summaryLines: String,
        remedialNames: List<String>,
        enrichmentNames: List<String>,
        onChunk: (String) -> Unit
    ): String {
        val prompt = buildString {
            appendLine("Anda adalah konsultan kurikulum Bahasa Indonesia SMP (Kurikulum Merdeka Fase D).")
            appendLine("Susun Rencana Tindak Lanjut (RTL) ringkas, praktis, dan siap tempel ke laporan Kepala Sekolah untuk rombel $classGroup dengan KKTP = $kktp.")
            appendLine()
            appendLine("Ringkasan capaian per materi/asesmen:")
            appendLine(summaryLines.ifBlank { "Belum ada rincian." })
            appendLine()
            appendLine("Siswa perlu remedial (${remedialNames.size}): ${remedialNames.take(15).joinToString(", ").ifBlank { "Nihil" }}")
            appendLine("Siswa siap pengayaan (${enrichmentNames.size}): ${enrichmentNames.take(15).joinToString(", ").ifBlank { "Nihil" }}")
            appendLine()
            appendLine("Format keluaran (Bahasa Indonesia baku, ringkas, tanpa tabel markdown):")
            appendLine("1. Analisis Singkat Ketercapaian KKTP")
            appendLine("2. Strategi Remedial Terarah (metode, durasi, instrumen ulang)")
            appendLine("3. Strategi Pengayaan & Tantangan Literasi")
            appendLine("4. Target Jadwal Evaluasi Ulang")
        }
        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }
}
