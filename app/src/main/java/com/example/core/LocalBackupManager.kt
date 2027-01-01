package com.example.core

import android.content.Context
import android.util.Base64
import com.example.print.SchoolLogoStore
import org.json.JSONArray
import org.json.JSONObject

data class BackupSummary(
    val appVersion: String,
    val buildNumber: Int,
    val exportedAt: String,
    val scheduleCount: Int,
    val examSessionCount: Int,
    val questionBankCount: Int,
    val graduateObsCount: Int,
    val reportEntryCount: Int,
    val rubricCount: Int,
    val literacyCount: Int,
    val counselingCount: Int,
    val spinnerGroupCount: Int,
    val seatingChartCount: Int,
    val attendanceCount: Int,
    val taskChecklistCount: Int,
    val mindMapCount: Int,
    val scoreboardCount: Int,
    val parentMeetingCount: Int,
    val anbkAttemptCount: Int,
    val madingWorkCount: Int,
    val qrLogCount: Int,
    val literaryQuizCount: Int,
    val extraPeerCount: Int,
    val officialLetterCount: Int,
    val projectAgendaCount: Int,
    val achievementCount: Int,
    val hasCalendar: Boolean,
    val hasLeftLogo: Boolean,
    val hasRightLogo: Boolean
)

/**
 * Ekspor & Pulihkan cadangan seluruh data lokal perangkat dalam 1 berkas JSON
 * (tanpa izin penyimpanan luas; memakai Storage Access Framework Android).
 */
object LocalBackupManager {
    private const val BACKUP_SCHEMA = "siadmin_bi_smp_backup_v1"

    private data class PrefSpec(val prefsName: String, val keys: List<String>)

    private val specs = listOf(
        PrefSpec("siadmin_academic_calendar_prefs", listOf("ganjil_json", "genap_json")),
        PrefSpec("siadmin_question_bank_prefs", listOf("bank_items_json")),
        PrefSpec("siadmin_exam_analysis_prefs", listOf("sessions_json", "active_session_id")),
        PrefSpec("siadmin_graduate_profile_prefs", listOf("observations_json")),
        PrefSpec("siadmin_schedule_prefs", listOf("weekly_schedule_json")),
        PrefSpec("siadmin_item_analysis_prefs", listOf("analysis_json")),
        PrefSpec(ReportWeightStore.PREFS_NAME, listOf(ReportWeightStore.KEY_WEIGHTS, ReportWeightStore.KEY_ENTRIES)),
        PrefSpec(PerformanceRubricStore.PREFS_NAME, listOf(PerformanceRubricStore.KEY_RECORDS)),
        PrefSpec(ExamCountdownStore.PREFS_NAME, listOf(ExamCountdownStore.KEY_MILESTONES)),
        PrefSpec(FlashcardStore.PREFS_NAME, listOf(FlashcardStore.KEY_DECKS)),
        PrefSpec(LiteracyLogStore.PREFS_NAME, listOf(LiteracyLogStore.KEY_LOGS)),
        PrefSpec(BlueprintStore.PREFS_NAME, listOf(BlueprintStore.KEY_DOCS)),
        PrefSpec(SpinnerHistoryStore.PREFS_NAME, listOf(SpinnerHistoryStore.KEY_GROUPS, SpinnerHistoryStore.KEY_PICKS)),
        PrefSpec(SeatingChartStore.PREFS_NAME, listOf(SeatingChartStore.KEY_CHARTS)),
        PrefSpec(DailyAttendanceStore.PREFS_NAME, listOf(DailyAttendanceStore.KEY_ENTRIES)),
        PrefSpec(ExamAdminStore.PREFS_NAME, listOf(ExamAdminStore.KEY_DOCS)),
        PrefSpec(CounselingLogStore.PREFS_NAME, listOf(CounselingLogStore.KEY_LOGS)),
        PrefSpec(TaskChecklistStore.PREFS_NAME, listOf(TaskChecklistStore.KEY_TASKS)),
        PrefSpec(MindMapStore.PREFS_NAME, listOf(MindMapStore.KEY_DOCS)),
        PrefSpec(QuizScoreboardStore.PREFS_NAME, listOf(QuizScoreboardStore.KEY_SESSIONS)),
        PrefSpec(ParentMeetingStore.PREFS_NAME, listOf(ParentMeetingStore.KEY_RECORDS)),
        PrefSpec(AnbkLiteracyStore.PREFS_NAME, listOf(AnbkLiteracyStore.KEY_ATTEMPTS)),
        PrefSpec(MadingPortfolioStore.PREFS_NAME, listOf(MadingPortfolioStore.KEY_WORKS)),
        PrefSpec(QrCodeHelper.PREFS_NAME, listOf(QrCodeHelper.KEY_LOGS)),
        PrefSpec(DisplayPreferencesStore.PREFS_NAME, listOf(DisplayPreferencesStore.KEY_THEME_MODE, DisplayPreferencesStore.KEY_FONT_SCALE)),
        PrefSpec(LiteraryFigureStore.PREFS_NAME, listOf(LiteraryFigureStore.KEY_ATTEMPTS)),
        PrefSpec(ExtraPeerAssessmentStore.PREFS_NAME, listOf(ExtraPeerAssessmentStore.KEY_EXTRAS, ExtraPeerAssessmentStore.KEY_PEERS)),
        PrefSpec(OfficialLetterStore.PREFS_NAME, listOf(OfficialLetterStore.KEY_LETTERS)),
        PrefSpec(ProjectAgendaStore.PREFS_NAME, listOf(ProjectAgendaStore.KEY_ITEMS)),
        PrefSpec(AchievementStore.PREFS_NAME, listOf(AchievementStore.KEY_ITEMS)),
        PrefSpec(
            SchoolIdentity.PREFS_NAME,
            listOf(
                SchoolIdentity.KEY_GOV_NAME,
                SchoolIdentity.KEY_DEPT_NAME,
                SchoolIdentity.KEY_SCHOOL_NAME,
                SchoolIdentity.KEY_SCHOOL_NPSN,
                SchoolIdentity.KEY_SCHOOL_ADDRESS,
                SchoolIdentity.KEY_CITY_NAME,
                SchoolIdentity.KEY_ACADEMIC_YEAR,
                SchoolIdentity.KEY_SEMESTER,
                SchoolIdentity.KEY_PRINCIPAL_NAME,
                SchoolIdentity.KEY_PRINCIPAL_NIP,
                SchoolIdentity.KEY_TEACHER_NAME,
                SchoolIdentity.KEY_TEACHER_NIP
            )
        )
    )

    fun exportBackupJson(context: Context): String {
        val root = JSONObject().apply {
            put("schema", BACKUP_SCHEMA)
            put("appName", AppMetadata.APP_NAME)
            put("versionName", AppMetadata.versionName)
            put("buildNumber", AppMetadata.buildNumber)
            put("exportedAt", DateTimeUtil.nowDownloadTimestamp())
        }

        val prefsObj = JSONObject()
        specs.forEach { spec ->
            val sp = context.getSharedPreferences(spec.prefsName, Context.MODE_PRIVATE)
            val bucket = JSONObject()
            spec.keys.forEach { key ->
                val value = sp.getString(key, null)
                if (value != null) bucket.put(key, value)
            }
            prefsObj.put(spec.prefsName, bucket)
        }
        root.put("prefs", prefsObj)

        val logosObj = JSONObject()
        val leftFile = SchoolLogoStore.leftLogoFile(context)
        if (leftFile.exists()) {
            runCatching {
                logosObj.put("leftPngBase64", Base64.encodeToString(leftFile.readBytes(), Base64.NO_WRAP))
            }
        }
        val rightFile = SchoolLogoStore.rightLogoFile(context)
        if (rightFile.exists()) {
            runCatching {
                logosObj.put("rightPngBase64", Base64.encodeToString(rightFile.readBytes(), Base64.NO_WRAP))
            }
        }
        root.put("logos", logosObj)
        return root.toString(2)
    }

    fun inspectBackup(jsonText: String): BackupSummary? {
        return runCatching {
            val root = JSONObject(jsonText)
            if (root.optString("schema") != BACKUP_SCHEMA) return null
            val prefsObj = root.optJSONObject("prefs") ?: return null
            val logosObj = root.optJSONObject("logos") ?: JSONObject()

            fun arrayCount(prefsName: String, key: String): Int {
                val raw = prefsObj.optJSONObject(prefsName)?.optString(key, "") ?: ""
                if (raw.isBlank()) return 0
                return runCatching { JSONArray(raw).length() }.getOrDefault(0)
            }

            val calObj = prefsObj.optJSONObject("siadmin_academic_calendar_prefs")
            val hasCal = !calObj?.optString("ganjil_json").isNullOrBlank() ||
                !calObj?.optString("genap_json").isNullOrBlank()

            BackupSummary(
                appVersion = root.optString("versionName", "-"),
                buildNumber = root.optInt("buildNumber", 0),
                exportedAt = root.optString("exportedAt", "-"),
                scheduleCount = arrayCount("siadmin_schedule_prefs", "weekly_schedule_json"),
                examSessionCount = arrayCount("siadmin_exam_analysis_prefs", "sessions_json"),
                questionBankCount = arrayCount("siadmin_question_bank_prefs", "bank_items_json"),
                graduateObsCount = arrayCount("siadmin_graduate_profile_prefs", "observations_json"),
                reportEntryCount = arrayCount(ReportWeightStore.PREFS_NAME, ReportWeightStore.KEY_ENTRIES),
                rubricCount = arrayCount(PerformanceRubricStore.PREFS_NAME, PerformanceRubricStore.KEY_RECORDS),
                literacyCount = arrayCount(LiteracyLogStore.PREFS_NAME, LiteracyLogStore.KEY_LOGS),
                counselingCount = arrayCount(CounselingLogStore.PREFS_NAME, CounselingLogStore.KEY_LOGS),
                spinnerGroupCount = arrayCount(SpinnerHistoryStore.PREFS_NAME, SpinnerHistoryStore.KEY_GROUPS),
                seatingChartCount = arrayCount(SeatingChartStore.PREFS_NAME, SeatingChartStore.KEY_CHARTS),
                attendanceCount = arrayCount(DailyAttendanceStore.PREFS_NAME, DailyAttendanceStore.KEY_ENTRIES),
                taskChecklistCount = arrayCount(TaskChecklistStore.PREFS_NAME, TaskChecklistStore.KEY_TASKS),
                mindMapCount = arrayCount(MindMapStore.PREFS_NAME, MindMapStore.KEY_DOCS),
                scoreboardCount = arrayCount(QuizScoreboardStore.PREFS_NAME, QuizScoreboardStore.KEY_SESSIONS),
                parentMeetingCount = arrayCount(ParentMeetingStore.PREFS_NAME, ParentMeetingStore.KEY_RECORDS),
                anbkAttemptCount = arrayCount(AnbkLiteracyStore.PREFS_NAME, AnbkLiteracyStore.KEY_ATTEMPTS),
                madingWorkCount = arrayCount(MadingPortfolioStore.PREFS_NAME, MadingPortfolioStore.KEY_WORKS),
                qrLogCount = arrayCount(QrCodeHelper.PREFS_NAME, QrCodeHelper.KEY_LOGS),
                literaryQuizCount = arrayCount(LiteraryFigureStore.PREFS_NAME, LiteraryFigureStore.KEY_ATTEMPTS),
                extraPeerCount = arrayCount(ExtraPeerAssessmentStore.PREFS_NAME, ExtraPeerAssessmentStore.KEY_EXTRAS) +
                    arrayCount(ExtraPeerAssessmentStore.PREFS_NAME, ExtraPeerAssessmentStore.KEY_PEERS),
                officialLetterCount = arrayCount(OfficialLetterStore.PREFS_NAME, OfficialLetterStore.KEY_LETTERS),
                projectAgendaCount = arrayCount(ProjectAgendaStore.PREFS_NAME, ProjectAgendaStore.KEY_ITEMS),
                achievementCount = arrayCount(AchievementStore.PREFS_NAME, AchievementStore.KEY_ITEMS),
                hasCalendar = hasCal,
                hasLeftLogo = !logosObj.optString("leftPngBase64").isNullOrBlank(),
                hasRightLogo = !logosObj.optString("rightPngBase64").isNullOrBlank()
            )
        }.getOrNull()
    }

    fun restoreBackupJson(context: Context, jsonText: String): Boolean {
        return runCatching {
            val root = JSONObject(jsonText)
            if (root.optString("schema") != BACKUP_SCHEMA) return false
            val prefsObj = root.optJSONObject("prefs") ?: return false

            specs.forEach { spec ->
                val bucket = prefsObj.optJSONObject(spec.prefsName) ?: return@forEach
                val editor = context.getSharedPreferences(spec.prefsName, Context.MODE_PRIVATE).edit()
                spec.keys.forEach { key ->
                    if (bucket.has(key) && !bucket.isNull(key)) {
                        editor.putString(key, bucket.optString(key))
                    }
                }
                editor.apply()
            }

            val logosObj = root.optJSONObject("logos")
            val leftB64 = logosObj?.optString("leftPngBase64").orEmpty()
            if (leftB64.isNotBlank()) {
                runCatching {
                    val bytes = Base64.decode(leftB64, Base64.DEFAULT)
                    SchoolLogoStore.leftLogoFile(context).writeBytes(bytes)
                }
            }
            val rightB64 = logosObj?.optString("rightPngBase64").orEmpty()
            if (rightB64.isNotBlank()) {
                runCatching {
                    val bytes = Base64.decode(rightB64, Base64.DEFAULT)
                    SchoolLogoStore.rightLogoFile(context).writeBytes(bytes)
                }
            }
            true
        }.getOrDefault(false)
    }
}
