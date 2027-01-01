package com.example.core

import com.example.data.AssessmentRecord
import com.example.data.GradeLevels
import com.example.data.StudentRecord

/**
 * Helper impor & ekspor CSV tanpa izin penyimpanan luas (menggunakan Storage Access Framework).
 */
object CsvHelper {

    private fun escapeCsv(value: String): String {
        val clean = value.replace("\r", " ").replace("\n", " ")
        return if (clean.contains(",") || clean.contains("\"") || clean.contains(";")) {
            "\"${clean.replace("\"", "\"\"")}\""
        } else {
            clean
        }
    }

    fun exportAssessmentsCsv(records: List<AssessmentRecord>): String {
        val sb = StringBuilder()
        sb.appendLine("No,Nama Siswa,Kelas,Rombel,Semester,Jenis Asesmen,Judul,Nilai,Kehadiran,Catatan")
        records.forEachIndexed { index, r ->
            sb.appendLine(
                listOf(
                    (index + 1).toString(),
                    escapeCsv(r.studentName),
                    r.grade.toString(),
                    escapeCsv(r.classGroup),
                    escapeCsv(r.semester),
                    escapeCsv(r.assessmentType),
                    escapeCsv(r.title),
                    r.score.toString(),
                    escapeCsv(r.attendanceStatus),
                    escapeCsv(r.notes)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    fun exportStudentsTemplateCsv(): String {
        return buildString {
            appendLine("Nama Lengkap,NISN,JK,Kelas,Rombel")
            appendLine("Contoh Siswa Satu,0091234567,L,7,VII-A")
            appendLine("Contoh Siswa Dua,0091234568,P,7,VII-A")
        }
    }

    /**
     * Membaca file CSV daftar siswa.
     * Format kolom: Nama Lengkap, NISN (opsional), JK (L/P, opsional), Kelas (7/8/9, opsional), Rombel (opsional)
     */
    fun parseStudentsCsv(rawCsv: String, fallbackGrade: Int = 7): List<StudentRecord> {
        val lines = rawCsv.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toList()
        if (lines.isEmpty()) return emptyList()

        val result = mutableListOf<StudentRecord>()
        lines.forEachIndexed { idx, line ->
            val delimiter = if (line.count { it == ';' } > line.count { it == ',' }) ';' else ','
            val cols = splitCsvLine(line, delimiter).map { it.trim().trim('"') }
            if (cols.isEmpty()) return@forEachIndexed
            val firstLower = cols[0].lowercase()
            if (idx == 0 && (firstLower.contains("nama") || firstLower == "name")) {
                return@forEachIndexed
            }
            val fullName = cols[0].take(120)
            if (fullName.isBlank()) return@forEachIndexed
            val nisn = cols.getOrNull(1).orEmpty().take(30)
            val genderRaw = cols.getOrNull(2).orEmpty().uppercase()
            val gender = if (genderRaw.startsWith("P")) "P" else "L"
            val gradeRaw = cols.getOrNull(3)?.filter(Char::isDigit)?.toIntOrNull()
            val grade = if (gradeRaw != null && gradeRaw in GradeLevels) gradeRaw else fallbackGrade
            val roman = when (grade) {
                7 -> "VII"
                8 -> "VIII"
                9 -> "IX"
                else -> "VII"
            }
            val classGroup = cols.getOrNull(4)?.takeIf { it.isNotBlank() }?.take(30) ?: "$roman-A"
            result.add(
                StudentRecord(
                    fullName = fullName,
                    nisn = nisn,
                    gender = gender,
                    grade = grade,
                    classGroup = classGroup
                )
            )
        }
        return result
    }

    private fun splitCsvLine(line: String, delimiter: Char): List<String> {
        val out = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        current.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                ch == delimiter && !inQuotes -> {
                    out.add(current.toString())
                    current.clear()
                }
                else -> current.append(ch)
            }
            i++
        }
        out.add(current.toString())
        return out
    }
}
