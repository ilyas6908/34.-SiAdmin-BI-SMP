package com.example.core

import android.content.Context
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.data.defaultClassGroupForGrade
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

data class ExamStudentRow(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String = "",
    val studentName: String,
    val answers: Map<Int, String> = emptyMap()
)

data class RemedialPlanEntry(
    val weakTopics: String = "",
    val remedialMethod: String = "",
    val remedialScore: Int? = null
)

data class EnrichmentPlanEntry(
    val activityType: String = "",
    val productOutput: String = "",
    val teacherNote: String = ""
)

data class ExamAnalysisSession(
    val id: String = UUID.randomUUID().toString(),
    val assessmentTitle: String = "Sumatif Akhir Semester (SAS) Ganjil",
    val assessmentType: String = "Sumatif Akhir Semester (SAS)",
    val subject: String = "Bahasa Indonesia",
    val grade: Int = 8,
    val classGroup: String = "VIII-A",
    val phase: String = "Fase D",
    val semester: String = "Ganjil",
    val academicYear: String = "2026/2027",
    val executionDateDisplay: String = DateTimeUtil.todayDisplayLong(),
    val kktp: Int = 75,
    val enrichmentMin: Int = 90,
    val questionCount: Int = 20,
    val answerKeys: Map<Int, String> = defaultAnswerKeys(20),
    val rows: List<ExamStudentRow> = emptyList(),
    val remedialPlans: Map<String, RemedialPlanEntry> = emptyMap(),
    val enrichmentPlans: Map<String, EnrichmentPlanEntry> = emptyMap(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class ComputedStudentResult(
    val row: ExamStudentRow,
    val correct: Int,
    val wrong: Int,
    val score: Int,
    val isTuntas: Boolean,
    val statusKktp: String, // TUNTAS / BELUM TUNTAS
    val followUp: String    // PENGAYAAN / TUNTAS / REMEDIAL
)

data class ComputedQuestionStat(
    val questionNumber: Int,
    val keyChoice: String,
    val correctCount: Int,
    val wrongCount: Int,
    val totalStudents: Int,
    val difficultyIndexP: Double,
    val difficultyCategory: String, // Mudah / Sedang / Sukar
    val percentCorrect: Int,
    val recommendation: String,     // Revisi (Mudah) / Dipakai / Revisi (Sukar)
    val discriminationIndex: Double = 0.0,
    val discriminationCategory: String = "-", // Sangat Baik / Baik / Cukup / Jelek
    val distractorCounts: Map<String, Int> = emptyMap(),
    val distractorPercents: Map<String, Int> = emptyMap()
)

data class ComputedRemedialRow(
    val studentRowId: String,
    val studentName: String,
    val initialScore: Int,
    val plan: RemedialPlanEntry,
    val finalScore: Int,
    val remark: String // TUNTAS / BELUM TUNTAS
)

data class ComputedEnrichmentRow(
    val studentRowId: String,
    val studentName: String,
    val score: Int,
    val plan: EnrichmentPlanEntry
)

data class ComputedExamSummary(
    val activeQuestions: Int,
    val studentCount: Int,
    val averageScore: Double,
    val maxScore: Int,
    val minScore: Int,
    val tuntasCount: Int,
    val remedialCount: Int,
    val pengayaanCount: Int,
    val classicalMasteryPercent: Double,
    val studentResults: List<ComputedStudentResult>,
    val questionStats: List<ComputedQuestionStat>,
    val remedialRows: List<ComputedRemedialRow>,
    val enrichmentRows: List<ComputedEnrichmentRow>
)

private val ExamChoices = listOf("A", "B", "C", "D")

fun defaultAnswerKeys(count: Int): Map<Int, String> =
    (1..count.coerceIn(1, 50)).associateWith { idx -> ExamChoices[(idx - 1) % 4] }

/**
 * Mesin perhitungan otomatis sesuai format Analisis Butir Soal, Remedial & Pengayaan Kurikulum Merdeka:
 * - Indeks Kesukaran P = B / JS (P > 0.70 Mudah, 0.30 < P <= 0.70 Sedang, P <= 0.30 Sukar)
 * - Rekomendasi Butir: Dipakai (Sedang), Revisi (Mudah), Revisi (Sukar)
 * - Remedial otomatis untuk Nilai < KKTP dengan Nilai Akhir = MAX(Nilai Awal, Nilai Remedial)
 * - Pengayaan otomatis untuk Nilai >= Batas Pengayaan
 */
object ExamAnalysisCalculator {

    fun compute(session: ExamAnalysisSession): ComputedExamSummary {
        val qCount = session.questionCount.coerceIn(1, 50)
        val kktp = session.kktp.coerceIn(0, 100)
        val enrichMin = session.enrichmentMin.coerceIn(kktp, 100)

        val studentResults = session.rows.map { row ->
            var correct = 0
            for (q in 1..qCount) {
                val key = session.answerKeys[q]?.uppercase(Locale.ROOT).orEmpty()
                val ans = row.answers[q]?.uppercase(Locale.ROOT).orEmpty()
                if (key.isNotEmpty() && ans == key) correct += 1
            }
            val wrong = qCount - correct
            val score = if (qCount > 0) ((correct * 100.0) / qCount).roundToInt() else 0
            val isTuntas = score >= kktp
            val followUp = when {
                score >= enrichMin -> "PENGAYAAN"
                isTuntas -> "TUNTAS"
                else -> "REMEDIAL"
            }
            ComputedStudentResult(
                row = row,
                correct = correct,
                wrong = wrong,
                score = score,
                isTuntas = isTuntas,
                statusKktp = if (isTuntas) "TUNTAS" else "BELUM TUNTAS",
                followUp = followUp
            )
        }

        val totalStudents = studentResults.size
        // Upper/lower groups for Daya Pembeda (DP): 27% when >= 10 students, else 50%
        val sortedByScore = studentResults.sortedByDescending { it.score }
        val groupSize = when {
            totalStudents < 2 -> 0
            totalStudents >= 10 -> (totalStudents * 0.27).roundToInt().coerceAtLeast(1)
            else -> (totalStudents / 2).coerceAtLeast(1)
        }
        val upperGroup = if (groupSize > 0) sortedByScore.take(groupSize) else emptyList()
        val lowerGroup = if (groupSize > 0) sortedByScore.takeLast(groupSize) else emptyList()

        val questionStats = (1..qCount).map { q ->
            val key = session.answerKeys[q]?.uppercase(Locale.ROOT).orEmpty().ifEmpty { "A" }
            val correctCount = if (totalStudents == 0) 0 else studentResults.count { sr ->
                sr.row.answers[q]?.uppercase(Locale.ROOT) == key
            }
            val wrongCount = (totalStudents - correctCount).coerceAtLeast(0)
            val p = if (totalStudents == 0) 0.0 else correctCount.toDouble() / totalStudents.toDouble()
            val category = when {
                totalStudents == 0 -> "-"
                p > 0.70 -> "Mudah"
                p > 0.30 -> "Sedang"
                else -> "Sukar"
            }
            val recommendation = when (category) {
                "Mudah" -> "Revisi (Mudah)"
                "Sedang" -> "Dipakai"
                "Sukar" -> "Revisi (Sukar)"
                else -> "-"
            }
            val percent = if (totalStudents == 0) 0 else (p * 100.0).roundToInt()

            val dp = if (groupSize > 0) {
                val bUpper = upperGroup.count { it.row.answers[q]?.uppercase(Locale.ROOT) == key }
                val bLower = lowerGroup.count { it.row.answers[q]?.uppercase(Locale.ROOT) == key }
                (bUpper - bLower).toDouble() / groupSize.toDouble()
            } else 0.0
            val dpCategory = when {
                groupSize == 0 -> "-"
                dp >= 0.70 -> "Sangat Baik"
                dp >= 0.40 -> "Baik"
                dp >= 0.20 -> "Cukup"
                else -> "Jelek"
            }

            val distCounts = ExamChoices.associateWith { ch ->
                studentResults.count { it.row.answers[q]?.uppercase(Locale.ROOT) == ch }
            }
            val distPcts = distCounts.mapValues { (_, cnt) ->
                if (totalStudents == 0) 0 else ((cnt * 100.0) / totalStudents).roundToInt()
            }

            ComputedQuestionStat(
                questionNumber = q,
                keyChoice = key,
                correctCount = correctCount,
                wrongCount = wrongCount,
                totalStudents = totalStudents,
                difficultyIndexP = p,
                difficultyCategory = category,
                percentCorrect = percent,
                recommendation = recommendation,
                discriminationIndex = dp,
                discriminationCategory = dpCategory,
                distractorCounts = distCounts,
                distractorPercents = distPcts
            )
        }

        val scores = studentResults.map { it.score }
        val avg = if (scores.isEmpty()) 0.0 else scores.average()
        val maxScore = scores.maxOrNull() ?: 0
        val minScore = scores.minOrNull() ?: 0
        val tuntasCount = studentResults.count { it.isTuntas }
        val remedialCount = studentResults.count { !it.isTuntas }
        val pengayaanCount = studentResults.count { it.followUp == "PENGAYAAN" }
        val classical = if (totalStudents == 0) 0.0 else (tuntasCount * 100.0) / totalStudents.toDouble()

        val remedialRows = studentResults
            .filter { !it.isTuntas }
            .map { sr ->
                val plan = session.remedialPlans[sr.row.id] ?: RemedialPlanEntry()
                val finalScore = plan.remedialScore?.let { max(sr.score, it.coerceIn(0, 100)) } ?: sr.score
                ComputedRemedialRow(
                    studentRowId = sr.row.id,
                    studentName = sr.row.studentName,
                    initialScore = sr.score,
                    plan = plan,
                    finalScore = finalScore,
                    remark = if (finalScore >= kktp) "TUNTAS" else "BELUM TUNTAS"
                )
            }

        val enrichmentRows = studentResults
            .filter { it.followUp == "PENGAYAAN" }
            .map { sr ->
                ComputedEnrichmentRow(
                    studentRowId = sr.row.id,
                    studentName = sr.row.studentName,
                    score = sr.score,
                    plan = session.enrichmentPlans[sr.row.id] ?: EnrichmentPlanEntry()
                )
            }

        return ComputedExamSummary(
            activeQuestions = qCount,
            studentCount = totalStudents,
            averageScore = avg,
            maxScore = maxScore,
            minScore = minScore,
            tuntasCount = tuntasCount,
            remedialCount = remedialCount,
            pengayaanCount = pengayaanCount,
            classicalMasteryPercent = classical,
            studentResults = studentResults,
            questionStats = questionStats,
            remedialRows = remedialRows,
            enrichmentRows = enrichmentRows
        )
    }

    fun exportCsv(session: ExamAnalysisSession, summary: ComputedExamSummary): String {
        val sb = StringBuilder()
        fun esc(s: String): String = "\"${s.replace("\"", "\"\"")}\""

        sb.appendLine("ANALISIS BUTIR SOAL, REMEDIAL & PENGAYAAN")
        sb.appendLine("Judul Asesmen,${esc(session.assessmentTitle)}")
        sb.appendLine("Kelas/Fase,${esc("${session.classGroup} / ${session.phase}")},Semester/TP,${esc("${session.semester} / ${session.academicYear}")}")
        sb.appendLine("KKTP,${session.kktp},Batas Pengayaan,${session.enrichmentMin},Jumlah Soal,${session.questionCount}")
        sb.appendLine()

        val qHeaders = (1..session.questionCount).joinToString(",") { "Q$it" }
        sb.appendLine("No,Nama Peserta Didik,$qHeaders,Benar,Salah,Nilai,Status KKTP,Tindak Lanjut")
        val keyLine = (1..session.questionCount).joinToString(",") { session.answerKeys[it].orEmpty() }
        sb.appendLine("-,KUNCI JAWABAN,$keyLine,${session.questionCount},0,100,KKTP: ${session.kktp},Otomatis")

        summary.studentResults.forEachIndexed { idx, sr ->
            val ansLine = (1..session.questionCount).joinToString(",") { sr.row.answers[it].orEmpty() }
            sb.appendLine("${idx + 1},${esc(sr.row.studentName)},$ansLine,${sr.correct},${sr.wrong},${sr.score},${sr.statusKktp},${sr.followUp}")
        }
        sb.appendLine()
        sb.appendLine("ANALISIS TINGKAT KESUKARAN, DAYA PEMBEDA & PENGECOH")
        sb.appendLine("No Soal,Kunci,Benar,Salah,Indeks P,Kategori,Persen Benar,Daya Pembeda (DP),Mutu DP,A (%),B (%),C (%),D (%),Rekomendasi")
        summary.questionStats.forEach { qs ->
            val pFmt = String.format(Locale.US, "%.2f", qs.difficultyIndexP)
            val dpFmt = String.format(Locale.US, "%.2f", qs.discriminationIndex)
            sb.appendLine(
                "${qs.questionNumber},${qs.keyChoice},${qs.correctCount},${qs.wrongCount},$pFmt,${qs.difficultyCategory},${qs.percentCorrect}%,$dpFmt,${qs.discriminationCategory}," +
                    "${qs.distractorPercents["A"] ?: 0}%,${qs.distractorPercents["B"] ?: 0}%,${qs.distractorPercents["C"] ?: 0}%,${qs.distractorPercents["D"] ?: 0}%,${esc(qs.recommendation)}"
            )
        }
        sb.appendLine()
        sb.appendLine("PROGRAM REMEDIAL")
        sb.appendLine("No,Nama Peserta Didik,Nilai Awal,TP/Materi Belum Dikuasai,Bentuk Remedial,Nilai Remedial,Nilai Akhir,Keterangan")
        summary.remedialRows.forEachIndexed { idx, rr ->
            sb.appendLine(
                "${idx + 1},${esc(rr.studentName)},${rr.initialScore},${esc(rr.plan.weakTopics)},${esc(rr.plan.remedialMethod)},${rr.plan.remedialScore ?: ""},${rr.finalScore},${rr.remark}"
            )
        }
        sb.appendLine()
        sb.appendLine("PROGRAM PENGAYAAN")
        sb.appendLine("No,Nama Peserta Didik,Nilai Asesmen,Bentuk Kegiatan,Produk/Hasil,Catatan Guru")
        summary.enrichmentRows.forEachIndexed { idx, er ->
            sb.appendLine(
                "${idx + 1},${esc(er.studentName)},${er.score},${esc(er.plan.activityType)},${esc(er.plan.productOutput)},${esc(er.plan.teacherNote)}"
            )
        }
        return sb.toString()
    }
}

/**
 * Penyimpanan lokal JSON untuk sesi Analisis Butir Soal, Remedial & Pengayaan.
 * Terintegrasi langsung dengan LjkGraderPane sehingga setiap koreksi LJK otomatis masuk ke tabel analisis.
 */
object ExamAnalysisStore {
    private const val PREFS_NAME = "siadmin_exam_analysis_prefs"
    private const val KEY_SESSIONS = "sessions_json"
    private const val KEY_ACTIVE_ID = "active_session_id"

    fun loadSessions(context: Context): List<ExamAnalysisSession> {
        val raw = prefs(context).getString(KEY_SESSIONS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i -> decodeSession(arr.optJSONObject(i)) }
        }.getOrDefault(emptyList())
    }

    fun getOrCreateActiveSession(
        context: Context,
        profile: TeacherProfile?,
        defaultGrade: Int = 8
    ): ExamAnalysisSession {
        val sessions = loadSessions(context)
        val activeId = prefs(context).getString(KEY_ACTIVE_ID, null)
        val found = sessions.firstOrNull { it.id == activeId } ?: sessions.firstOrNull()
        if (found != null) return found

        val fresh = ExamAnalysisSession(
            grade = defaultGrade,
            classGroup = defaultClassGroupForGrade(defaultGrade),
            semester = profile?.semester?.takeIf { it.isNotBlank() } ?: "Ganjil",
            academicYear = profile?.academicYear?.takeIf { it.isNotBlank() } ?: "2026/2027",
            executionDateDisplay = DateTimeUtil.todayDisplayLong()
        )
        saveSession(context, fresh, setAsActive = true)
        return fresh
    }

    fun saveSession(context: Context, session: ExamAnalysisSession, setAsActive: Boolean = true) {
        val updated = session.copy(updatedAtMillis = System.currentTimeMillis())
        val existing = loadSessions(context).toMutableList()
        val idx = existing.indexOfFirst { it.id == updated.id }
        if (idx >= 0) {
            existing[idx] = updated
        } else {
            existing.add(0, updated)
        }
        persist(context, existing, if (setAsActive) updated.id else prefs(context).getString(KEY_ACTIVE_ID, updated.id))
    }

    fun deleteSession(context: Context, sessionId: String) {
        val remaining = loadSessions(context).filterNot { it.id == sessionId }
        persist(context, remaining, remaining.firstOrNull()?.id)
    }

    fun setActiveSession(context: Context, sessionId: String) {
        prefs(context).edit().putString(KEY_ACTIVE_ID, sessionId).apply()
    }

    /**
     * Sinkronisasi otomatis dari tab Koreksi LJK ke sesi Analisis Butir Soal aktif.
     */
    fun upsertStudentAttempt(
        context: Context,
        profile: TeacherProfile?,
        student: StudentRecord,
        assessmentTitle: String,
        assessmentType: String,
        questionCount: Int,
        answerKeys: Map<Int, String>,
        studentAnswers: Map<Int, String>
    ): ExamAnalysisSession {
        val sessions = loadSessions(context)
        val matched = sessions.firstOrNull {
            it.assessmentTitle.equals(assessmentTitle.trim(), ignoreCase = true) &&
                it.classGroup.equals(student.classGroup, ignoreCase = true)
        }
        val base = matched ?: ExamAnalysisSession(
            assessmentTitle = assessmentTitle.trim().ifBlank { "Asesmen Pilihan Ganda" },
            assessmentType = assessmentType,
            grade = student.grade,
            classGroup = student.classGroup.ifBlank { defaultClassGroupForGrade(student.grade) },
            semester = profile?.semester?.takeIf { it.isNotBlank() } ?: "Ganjil",
            academicYear = profile?.academicYear?.takeIf { it.isNotBlank() } ?: "2026/2027",
            executionDateDisplay = DateTimeUtil.todayDisplayLong(),
            questionCount = questionCount.coerceIn(1, 50),
            answerKeys = (1..questionCount.coerceIn(1, 50)).associateWith { q ->
                answerKeys[q]?.uppercase(Locale.ROOT) ?: "A"
            }
        )

        val cleanedKeys = base.answerKeys.toMutableMap()
        for (q in 1..questionCount.coerceIn(1, 50)) {
            answerKeys[q]?.uppercase(Locale.ROOT)?.let { cleanedKeys[q] = it }
        }
        val cleanedAns = studentAnswers
            .filterKeys { it in 1..questionCount }
            .mapValues { it.value.uppercase(Locale.ROOT) }

        val mutableRows = base.rows.toMutableList()
        val rowIdx = mutableRows.indexOfFirst {
            (student.id.isNotBlank() && it.studentId == student.id) ||
                it.studentName.equals(student.fullName, ignoreCase = true)
        }
        if (rowIdx >= 0) {
            mutableRows[rowIdx] = mutableRows[rowIdx].copy(
                studentId = student.id,
                studentName = student.fullName,
                answers = cleanedAns
            )
        } else {
            mutableRows.add(
                ExamStudentRow(
                    studentId = student.id,
                    studentName = student.fullName,
                    answers = cleanedAns
                )
            )
        }

        val updated = base.copy(
            questionCount = questionCount.coerceIn(1, 50),
            answerKeys = cleanedKeys,
            rows = mutableRows
        )
        saveSession(context, updated, setAsActive = true)
        return updated
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun persist(context: Context, list: List<ExamAnalysisSession>, activeId: String?) {
        val arr = JSONArray()
        list.forEach { arr.put(encodeSession(it)) }
        prefs(context).edit()
            .putString(KEY_SESSIONS, arr.toString())
            .putString(KEY_ACTIVE_ID, activeId)
            .apply()
    }

    private fun encodeSession(s: ExamAnalysisSession): JSONObject = JSONObject().apply {
        put("id", s.id)
        put("title", s.assessmentTitle)
        put("type", s.assessmentType)
        put("subject", s.subject)
        put("grade", s.grade)
        put("classGroup", s.classGroup)
        put("phase", s.phase)
        put("semester", s.semester)
        put("academicYear", s.academicYear)
        put("execDate", s.executionDateDisplay)
        put("kktp", s.kktp)
        put("enrichmentMin", s.enrichmentMin)
        put("questionCount", s.questionCount)
        put("updatedAt", s.updatedAtMillis)
        put("keys", JSONObject().apply {
            s.answerKeys.forEach { (k, v) -> put(k.toString(), v) }
        })
        put("rows", JSONArray().apply {
            s.rows.forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id)
                    put("studentId", r.studentId)
                    put("studentName", r.studentName)
                    put("answers", JSONObject().apply {
                        r.answers.forEach { (k, v) -> put(k.toString(), v) }
                    })
                })
            }
        })
        put("remedial", JSONObject().apply {
            s.remedialPlans.forEach { (id, p) ->
                put(id, JSONObject().apply {
                    put("weakTopics", p.weakTopics)
                    put("method", p.remedialMethod)
                    if (p.remedialScore != null) put("score", p.remedialScore)
                })
            }
        })
        put("enrichment", JSONObject().apply {
            s.enrichmentPlans.forEach { (id, p) ->
                put(id, JSONObject().apply {
                    put("activity", p.activityType)
                    put("product", p.productOutput)
                    put("note", p.teacherNote)
                })
            }
        })
    }

    private fun decodeSession(obj: JSONObject?): ExamAnalysisSession? {
        if (obj == null) return null
        val qCount = obj.optInt("questionCount", 20).coerceIn(1, 50)
        val keysObj = obj.optJSONObject("keys")
        val keys = mutableMapOf<Int, String>()
        keysObj?.keys()?.forEach { k ->
            k.toIntOrNull()?.let { qNum -> keys[qNum] = keysObj.optString(k, "A") }
        }
        val rowsArr = obj.optJSONArray("rows") ?: JSONArray()
        val rows = (0 until rowsArr.length()).mapNotNull { i ->
            val r = rowsArr.optJSONObject(i) ?: return@mapNotNull null
            val ansObj = r.optJSONObject("answers")
            val ans = mutableMapOf<Int, String>()
            ansObj?.keys()?.forEach { k ->
                k.toIntOrNull()?.let { qNum ->
                    val v = ansObj.optString(k, "")
                    if (v.isNotBlank()) ans[qNum] = v
                }
            }
            ExamStudentRow(
                id = r.optString("id").ifBlank { UUID.randomUUID().toString() },
                studentId = r.optString("studentId"),
                studentName = r.optString("studentName"),
                answers = ans
            )
        }
        val remObj = obj.optJSONObject("remedial")
        val remMap = mutableMapOf<String, RemedialPlanEntry>()
        remObj?.keys()?.forEach { id ->
            val p = remObj.optJSONObject(id) ?: return@forEach
            remMap[id] = RemedialPlanEntry(
                weakTopics = p.optString("weakTopics"),
                remedialMethod = p.optString("method"),
                remedialScore = if (p.has("score")) p.optInt("score") else null
            )
        }
        val enrObj = obj.optJSONObject("enrichment")
        val enrMap = mutableMapOf<String, EnrichmentPlanEntry>()
        enrObj?.keys()?.forEach { id ->
            val p = enrObj.optJSONObject(id) ?: return@forEach
            enrMap[id] = EnrichmentPlanEntry(
                activityType = p.optString("activity"),
                productOutput = p.optString("product"),
                teacherNote = p.optString("note")
            )
        }
        return ExamAnalysisSession(
            id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
            assessmentTitle = obj.optString("title", "Asesmen Pilihan Ganda"),
            assessmentType = obj.optString("type", "Sumatif Akhir Semester (SAS)"),
            subject = obj.optString("subject", "Bahasa Indonesia"),
            grade = obj.optInt("grade", 8),
            classGroup = obj.optString("classGroup", "VIII-A"),
            phase = obj.optString("phase", "Fase D"),
            semester = obj.optString("semester", "Ganjil"),
            academicYear = obj.optString("academicYear", "2026/2027"),
            executionDateDisplay = obj.optString("execDate", DateTimeUtil.todayDisplayLong()),
            kktp = obj.optInt("kktp", 75),
            enrichmentMin = obj.optInt("enrichmentMin", 90),
            questionCount = qCount,
            answerKeys = if (keys.isEmpty()) defaultAnswerKeys(qCount) else keys,
            rows = rows,
            remedialPlans = remMap,
            enrichmentPlans = enrMap,
            updatedAtMillis = obj.optLong("updatedAt", System.currentTimeMillis())
        )
    }
}
