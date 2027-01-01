package com.example.core

import com.example.data.AssessmentRecord
import com.example.data.StudentRecord
import kotlin.math.roundToInt

data class ERaporRow(
    val no: Int,
    val nisn: String,
    val studentName: String,
    val classGroup: String,
    val finalScore: Int,
    val predicate: String,
    val status: String,
    val competencyDescription: String
)

/**
 * Penyusun baris & ekspor CSV ber-BOM UTF-8 yang siap dibuka di Microsoft Excel
 * dan selaras dengan struktur unggah nilai akhir e-Rapor SMP Kemendikdasmen.
 */
object ERaporExportHelper {

    fun buildRows(
        students: List<StudentRecord>,
        assessments: List<AssessmentRecord>,
        weightConfig: ReportWeightConfig,
        weightEntries: List<ReportGradeEntry>,
        classGroupFilter: String
    ): List<ERaporRow> {
        val filteredStudents = students
            .filter { classGroupFilter == "Semua" || it.classGroup.equals(classGroupFilter, ignoreCase = true) }
            .sortedWith(compareBy({ it.classGroup }, { it.fullName.lowercase() }))

        return filteredStudents.mapIndexed { idx, st ->
            val matchedWeight = weightEntries.firstOrNull {
                (st.id.isNotBlank() && it.studentId == st.id) ||
                    (it.studentName.equals(st.fullName, ignoreCase = true) &&
                        it.classGroup.equals(st.classGroup, ignoreCase = true))
            }
            val studentAssessments = assessments.filter {
                (st.id.isNotBlank() && it.studentId == st.id) ||
                    it.studentName.equals(st.fullName, ignoreCase = true)
            }

            val finalScore = when {
                matchedWeight != null -> ReportWeightStore.compute(matchedWeight, weightConfig).finalScore
                studentAssessments.isNotEmpty() -> studentAssessments.map { it.score }.average().roundToInt().coerceIn(0, 100)
                else -> 0
            }
            val predicate = when {
                finalScore >= 90 -> "A"
                finalScore >= 80 -> "B"
                finalScore >= weightConfig.kktp -> "C"
                finalScore > 0 -> "D"
                else -> "-"
            }
            val status = when {
                finalScore == 0 -> "Belum Ada Nilai"
                finalScore >= weightConfig.enrichmentMin -> "Pengayaan"
                finalScore >= weightConfig.kktp -> "Tuntas"
                else -> "Remedial"
            }

            val strongest = studentAssessments.maxByOrNull { it.score }?.title?.takeIf { it.isNotBlank() }
            val weakest = studentAssessments.minByOrNull { it.score }?.title?.takeIf { it.isNotBlank() }

            val description = when {
                finalScore == 0 -> "Belum tersedia data asesmen Bahasa Indonesia pada periode ini."
                finalScore >= 90 -> "Menunjukkan penguasaan sangat baik pada capaian Bahasa Indonesia" +
                    (strongest?.let { " khususnya materi $it" } ?: "") +
                    " dan siap mengikuti pengayaan literasi."
                finalScore >= weightConfig.kktp -> "Menunjukkan penguasaan baik pada materi Bahasa Indonesia" +
                    (strongest?.let { " terutama $it" } ?: "") +
                    (if (weakest != null && weakest != strongest) ", namun masih dapat ditingkatkan pada $weakest." else ".")
                else -> "Memerlukan bimbingan terarah dan latihan lanjutan pada capaian Bahasa Indonesia" +
                    (weakest?.let { " terutama materi $it" } ?: "") +
                    " agar mencapai KKTP (${weightConfig.kktp})."
            }

            ERaporRow(
                no = idx + 1,
                nisn = st.nisn.ifBlank { "-" },
                studentName = st.fullName,
                classGroup = st.classGroup,
                finalScore = finalScore,
                predicate = predicate,
                status = status,
                competencyDescription = description
            )
        }
    }

    /**
     * Hasilkan teks CSV dengan UTF-8 BOM + pemisah ';' agar langsung terpisah rapi di Excel Indonesia.
     */
    fun toERaporCsv(
        rows: List<ERaporRow>,
        schoolName: String,
        academicYear: String,
        semester: String,
        kktp: Int,
        delimiter: String = ";"
    ): String {
        fun esc(raw: String): String {
            val cleaned = raw.replace("\r", " ").replace("\n", " ").trim()
            return if (cleaned.contains(delimiter) || cleaned.contains('"')) {
                "\"${cleaned.replace("\"", "\"\"")}\""
            } else cleaned
        }

        val sb = StringBuilder()
        sb.append('\uFEFF') // UTF-8 BOM for Microsoft Excel
        sb.append("TEMPLATE REKAP NILAI e-RAPOR BAHASA INDONESIA SMP").append('\n')
        sb.append("Satuan Pendidikan").append(delimiter).append(esc(schoolName.ifBlank { "-" })).append('\n')
        sb.append("Tahun Pelajaran / Semester").append(delimiter).append(esc("$academicYear / $semester")).append('\n')
        sb.append("KKTP").append(delimiter).append(kktp).append("\n\n")
        sb.append(
            listOf(
                "No",
                "NISN",
                "Nama Peserta Didik",
                "Rombel",
                "Nilai Akhir",
                "Predikat",
                "Status KKTP",
                "Deskripsi Capaian Kompetensi (Siap Tempel e-Rapor)"
            ).joinToString(delimiter)
        ).append('\n')
        rows.forEach { r ->
            sb.append(
                listOf(
                    r.no.toString(),
                    esc(r.nisn),
                    esc(r.studentName),
                    esc(r.classGroup),
                    r.finalScore.toString(),
                    esc(r.predicate),
                    esc(r.status),
                    esc(r.competencyDescription)
                ).joinToString(delimiter)
            ).append('\n')
        }
        return sb.toString()
    }
}
