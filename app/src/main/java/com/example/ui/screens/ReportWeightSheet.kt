package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.ReportGradeEntry
import com.example.core.ReportWeightConfig
import com.example.core.ReportWeightStore
import com.example.data.AssessmentRecord
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.NextGenPdfExporter
import com.example.ui.theme.StatusReadyContainer
import com.example.ui.theme.StatusReadyGreen
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportWeightSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    assessments: List<AssessmentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var config by remember { mutableStateOf(ReportWeightStore.loadConfig(context)) }
    var entries by remember { mutableStateOf(ReportWeightStore.loadEntries(context)) }

    var fPctText by remember { mutableStateOf(config.formatifPercent.toString()) }
    var sPctText by remember { mutableStateOf(config.sumatifLmPercent.toString()) }
    var aPctText by remember { mutableStateOf(config.sasPercent.toString()) }
    var kktpText by remember { mutableStateOf(config.kktp.toString()) }

    var selectedStudentId by remember(students) { mutableStateOf(students.firstOrNull()?.id.orEmpty()) }
    var manualName by remember { mutableStateOf("") }
    var formScoreText by remember { mutableStateOf("80") }
    var sumLmScoreText by remember { mutableStateOf("82") }
    var sasScoreText by remember { mutableStateOf("85") }

    val computedRows = remember(entries, config) {
        entries.map { ReportWeightStore.compute(it, config) }
            .sortedByDescending { it.finalScore }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Bobot Nilai Akhir Rapor", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Hitung otomatis Formatif, Sumatif Lingkup Materi & SAS/SAT menjadi Nilai Akhir Rapor lengkap dengan predikat & ketuntasan KKTP.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = fPctText,
                    onValueChange = { fPctText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Form %") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = sPctText,
                    onValueChange = { sPctText = it.filter(Char::isDigit).take(3) },
                    label = { Text("SLM %") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = aPctText,
                    onValueChange = { aPctText = it.filter(Char::isDigit).take(3) },
                    label = { Text("SAS %") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = kktpText,
                    onValueChange = { kktpText = it.filter(Char::isDigit).take(3) },
                    label = { Text("KKTP") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        val updated = ReportWeightConfig(
                            formatifPercent = fPctText.toIntOrNull() ?: 30,
                            sumatifLmPercent = sPctText.toIntOrNull() ?: 40,
                            sasPercent = aPctText.toIntOrNull() ?: 30,
                            kktp = (kktpText.toIntOrNull() ?: 75).coerceIn(0, 100),
                            enrichmentMin = config.enrichmentMin
                        ).normalized()
                        config = updated
                        fPctText = updated.formatifPercent.toString()
                        sPctText = updated.sumatifLmPercent.toString()
                        aPctText = updated.sasPercent.toString()
                        ReportWeightStore.saveConfig(context, updated)
                        onNotify("Bobot nilai rapor disimpan (${updated.formatifPercent}/${updated.sumatifLmPercent}/${updated.sasPercent}%).")
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Simpan Bobot")
                }
                OutlinedButton(
                    onClick = {
                        if (assessments.isEmpty()) {
                            onNotify("Belum ada catatan nilai di tab Nilai untuk ditarik otomatis.")
                        } else {
                            val grouped = assessments.groupBy { it.studentName.trim().lowercase() }
                            var count = 0
                            grouped.values.forEach { list ->
                                val first = list.first()
                                val formList = list.filter { it.assessmentType.contains("Formatif", ignoreCase = true) || it.assessmentType.contains("Tugas", ignoreCase = true) }
                                val sumList = list.filter { it.assessmentType.contains("Sumatif", ignoreCase = true) && !it.assessmentType.contains("Akhir", ignoreCase = true) && !it.assessmentType.contains("SAS", ignoreCase = true) }
                                val sasList = list.filter { it.assessmentType.contains("Akhir", ignoreCase = true) || it.assessmentType.contains("SAS", ignoreCase = true) || it.assessmentType.contains("SAT", ignoreCase = true) }
                                val overallAvg = list.map { it.score }.average().roundToInt()
                                val entry = ReportGradeEntry(
                                    studentId = first.studentId,
                                    studentName = first.studentName,
                                    classGroup = first.classGroup,
                                    formatifScore = if (formList.isNotEmpty()) formList.map { it.score }.average().roundToInt() else overallAvg,
                                    sumatifLmScore = if (sumList.isNotEmpty()) sumList.map { it.score }.average().roundToInt() else overallAvg,
                                    sasScore = if (sasList.isNotEmpty()) sasList.map { it.score }.average().roundToInt() else overallAvg
                                )
                                ReportWeightStore.upsertEntry(context, entry)
                                count += 1
                            }
                            entries = ReportWeightStore.loadEntries(context)
                            onNotify("Berhasil menarik $count siswa dari rekap nilai.")
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sync_report_grades_button")
                ) {
                    Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tarik Nilai")
                }
            }

            HorizontalDivider()
            Text("Input / Perbarui Nilai Siswa", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

            if (students.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    students.forEach { st ->
                        FilterChip(
                            selected = selectedStudentId == st.id,
                            onClick = { selectedStudentId = st.id },
                            label = { Text("${st.fullName} (${st.classGroup})") }
                        )
                    }
                }
            } else {
                OutlinedTextField(
                    value = manualName,
                    onValueChange = { manualName = it },
                    label = { Text("Nama Peserta Didik") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = formScoreText,
                    onValueChange = { formScoreText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Formatif") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = sumLmScoreText,
                    onValueChange = { sumLmScoreText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Sumatif LM") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = sasScoreText,
                    onValueChange = { sasScoreText = it.filter(Char::isDigit).take(3) },
                    label = { Text("SAS/SAT") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = {
                    val chosen = students.firstOrNull { it.id == selectedStudentId }
                    val name = chosen?.fullName ?: manualName.trim()
                    if (name.isBlank()) {
                        onNotify("Pilih siswa atau ketik nama peserta didik terlebih dahulu.")
                    } else {
                        val entry = ReportGradeEntry(
                            studentId = chosen?.id.orEmpty(),
                            studentName = name,
                            classGroup = chosen?.classGroup ?: "VIII-A",
                            formatifScore = (formScoreText.toIntOrNull() ?: 80).coerceIn(0, 100),
                            sumatifLmScore = (sumLmScoreText.toIntOrNull() ?: 80).coerceIn(0, 100),
                            sasScore = (sasScoreText.toIntOrNull() ?: 80).coerceIn(0, 100)
                        )
                        ReportWeightStore.upsertEntry(context, entry)
                        entries = ReportWeightStore.loadEntries(context)
                        manualName = ""
                        onNotify("Nilai akhir rapor $name dihitung otomatis.")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_report_grade_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Hitung & Simpan Nilai Akhir")
            }

            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Hasil Perhitungan (${computedRows.size} siswa)", style = MaterialTheme.typography.titleSmall)
                OutlinedButton(
                    onClick = {
                        NextGenPdfExporter.printReportGradeLedger(context, profile, config, computedRows)
                        onNotify("Menyiapkan PDF Leger Nilai Akhir Rapor...")
                    },
                    enabled = computedRows.isNotEmpty(),
                    modifier = Modifier.testTag("print_report_ledger_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF")
                }
            }

            if (computedRows.isEmpty()) {
                Text(
                    "Belum ada data nilai rapor. Ketuk Tarik Nilai atau simpan nilai siswa di atas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                computedRows.forEach { row ->
                    val statusColor = when (row.status) {
                        "PENGAYAAN", "TUNTAS" -> StatusReadyGreen
                        else -> MaterialTheme.colorScheme.error
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (row.status == "BELUM TUNTAS") MaterialTheme.colorScheme.errorContainer else StatusReadyContainer
                            ) {
                                Text(
                                    text = "${row.finalScore}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = statusColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${row.entry.studentName} (${row.entry.classGroup})",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "F:${row.entry.formatifScore} • SLM:${row.entry.sumatifLmScore} • SAS:${row.entry.sasScore} • Predikat ${row.predicate} (${row.status})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    ReportWeightStore.deleteEntry(context, row.entry.id)
                                    entries = ReportWeightStore.loadEntries(context)
                                }
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Hapus nilai rapor",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
