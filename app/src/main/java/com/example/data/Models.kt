package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class DeviceCategory(val label: String, val shortLabel: String) {
    CP_ATP("CP & ATP", "CP/ATP"),
    PROTA("Program Tahunan", "Prota"),
    PROMES("Program Semester", "Promes"),
    MODUL_AJAR("Modul Ajar", "Modul"),
    ASESMEN("Asesmen & Rubrik", "Asesmen");

    companion object {
        fun fromRaw(raw: String): DeviceCategory =
            entries.firstOrNull { it.name == raw } ?: MODUL_AJAR
    }
}

enum class DocumentStatus(val label: String) {
    Draf("Draf"),
    Siap("Siap");

    companion object {
        fun fromRaw(raw: String): DocumentStatus =
            entries.firstOrNull { it.name == raw } ?: Draf
    }
}

enum class AssessmentType(val label: String) {
    Formatif("Formatif"),
    Sumatif("Sumatif"),
    STS("STS"),
    SAS("SAS");

    companion object {
        fun fromRaw(raw: String): AssessmentType =
            entries.firstOrNull { it.name == raw } ?: Formatif
    }
}

enum class AttendanceStatus(val label: String, val shortCode: String) {
    Hadir("Hadir", "H"),
    Sakit("Sakit", "S"),
    Izin("Izin", "I"),
    Alpha("Alpha", "A");

    companion object {
        fun fromRaw(raw: String): AttendanceStatus =
            entries.firstOrNull { it.name == raw } ?: Hadir
    }
}

val BahasaIndonesiaElements = listOf(
    "Semua Elemen",
    "Menyimak",
    "Membaca & Memirsa",
    "Berbicara & Mempresentasikan",
    "Menulis"
)

val SemesterOptions = listOf("Ganjil", "Genap", "Tahunan")
val ActiveSemesterOptions = listOf("Ganjil", "Genap")
val GradeLevels = listOf(7, 8, 9)

fun gradeRoman(grade: Int): String = when (grade) {
    7 -> "VII"
    8 -> "VIII"
    9 -> "IX"
    else -> grade.toString()
}

fun defaultClassGroupForGrade(grade: Int): String = "${gradeRoman(grade)}-A"

fun scorePredicate(score: Double): String = when {
    score >= 90 -> "A (Sangat Baik)"
    score >= 80 -> "B (Baik)"
    score >= 70 -> "C (Cukup)"
    else -> "D (Perlu Bimbingan)"
}

@Keep
@IgnoreExtraProperties
data class TeacherProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val governmentName: String = "PEMERINTAH KABUPATEN MOJOKERTO",
    val departmentName: String = "DINAS PENDIDIKAN",
    val teacherName: String = "ILYAS, S.Pd.",
    val teacherNip: String = "196908052007011026",
    val schoolName: String = "SMPN 1 GONDANG",
    val schoolNpsn: String = "20502646",
    val schoolAddress: String = "Jalan Raya Karangkuten, Kecamatan Gondang, Kabupaten Mojokerto 61372",
    val cityName: String = "Kabupaten Mojokerto",
    val principalName: String = "SUBAI, S.Pd.",
    val principalNip: String = "196812071997031003",
    val academicYear: String = "2026/2027",
    val semester: String = "Ganjil",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TeachingDevice(
    @DocumentId val id: String = "",
    val userId: String = "",
    val grade: Int = 7,
    val category: String = DeviceCategory.MODUL_AJAR.name,
    val semester: String = "Ganjil",
    val code: String = "",
    val title: String = "",
    val element: String = "Semua Elemen",
    val durationJp: Int = 4,
    val objectives: String = "",
    val content: String = "",
    val status: String = DocumentStatus.Draf.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TeachingJournal(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateIso: String = "",
    val grade: Int = 7,
    val classGroup: String = "VII-A",
    val lessonPeriod: String = "1-2",
    val topic: String = "",
    val activitySummary: String = "",
    val attendanceNotes: String = "",
    val reflection: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val nisn: String = "",
    val gender: String = "L",
    val grade: Int = 7,
    val classGroup: String = "VII-A",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AssessmentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val grade: Int = 7,
    val classGroup: String = "VII-A",
    val semester: String = "Genap",
    val assessmentType: String = AssessmentType.Formatif.name,
    val title: String = "",
    val score: Int = 0,
    val attendanceStatus: String = AttendanceStatus.Hadir.name,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
