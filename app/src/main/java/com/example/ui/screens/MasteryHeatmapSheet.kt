package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.ReportWeightStore
import com.example.data.AssessmentRecord
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.Build15PdfExporter

data class HeatmapCellDetail(
    val studentName: String,
    val classGroup: String,
    val topic: String,
    val score: Int?
)

/**
 * Dashboard Heatmap Progres Ketuntasan per Rombel & Tujuan Pembelajaran / Materi (v2.4).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasteryHeatmapSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    assessments: List<AssessmentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val kktp = remember { ReportWeightStore.loadConfig(context).kktp }
    val classGroups = remember(students, assessments) {
        (students.map { it.classGroup } + assessments.map { it.classGroup })
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }
    var selectedClass by remember { mutableStateOf(classGroups.firstOrNull() ?: "Semua") }
    var selectedCell by remember { mutableStateOf<HeatmapCellDetail?>(null) }

    val activeStudents = remember(students, assessments, selectedClass) {
        val base = if (selectedClass == "Semua") students else students.filter { it.classGroup.equals(selectedClass, true) }
        if (base.isNotEmpty()) base.sortedBy { it.fullName }
        else {
            val aBase = if (selectedClass == "Semua") assessments else assessments.filter { it.classGroup.equals(selectedClass, true) }
            aBase.map { StudentRecord(id = it.studentId.ifBlank { it.studentName }, fullName = it.studentName, grade = it.grade, classGroup = it.classGroup) }
                .distinctBy { it.fullName.lowercase() }
                .sortedBy { it.fullName }
        }
    }
    val activeAssessments = remember(assessments, selectedClass) {
        if (selectedClass == "Semua") assessments else assessments.filter { it.classGroup.equals(selectedClass, true) }
    }
    val topics = remember(activeAssessments) {
        activeAssessments.map { it.title.trim() }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val scoreMatrix = remember(activeStudents, activeAssessments, topics) {
        activeStudents.associate { st ->
            val stRecords = activeAssessments.filter {
                (it.studentId.isNotBlank() && it.studentId == st.id) || it.studentName.equals(st.fullName, ignoreCase = true)
            }
            st.id to topics.associateWith { tp ->
                val matches = stRecords.filter { it.title.trim().equals(tp, ignoreCase = true) }
                if (matches.isEmpty()) null else matches.maxOf { it.score }
            }
        }
    }
    val topicMasteryPct = remember(topics, activeStudents, scoreMatrix, kktp) {
        topics.associateWith { tp ->
            val vals = activeStudents.mapNotNull { st -> scoreMatrix[st.id]?.get(tp) }
            if (vals.isEmpty()) 0 else ((vals.count { it >= kktp } * 100f) / vals.size).toInt()
        }
    }
    val lowestTopic = remember(topicMasteryPct) {
        topicMasteryPct.minByOrNull { it.value }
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.GridOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text("Heatmap Ketuntasan TP / Rombel", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Peta panas capaian siswa per materi/TP (KKTP $kktp) untuk memetakan topik remedial klasikal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedClass == "Semua",
                    onClick = { selectedClass = "Semua" },
                    label = { Text("Semua") }
                )
                classGroups.forEach { cg ->
                    FilterChip(
                        selected = selectedClass == cg,
                        onClick = { selectedClass = cg },
                        label = { Text(cg) }
                    )
                }
            }

            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendChip("≥90 Pengayaan", Color(0xFF1E6F50))
                LegendChip("$kktp–89 Tuntas", Color(0xFF1B5E8A))
                LegendChip("<$kktp Remedial", Color(0xFFC0392B))
            }

            if (activeStudents.isEmpty() || topics.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Belum ada data nilai cukup untuk menampilkan heatmap pada filter \"$selectedClass\". Input nilai atau koreksi LJK terlebih dahulu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                if (lowestTopic != null && lowestTopic.value < 75) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFDECEA),
                        border = BorderStroke(1.dp, Color(0xFFE6A29B)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Prioritas Remedial Klasikal: \"${lowestTopic.key}\" (${lowestTopic.value}% tuntas).",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFF8E241C),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Horizontal scrollable matrix
                val nameColW = 116.dp
                val cellW = 62.dp
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                ) {
                    // Header Row
                    Row(modifier = Modifier.background(MaterialTheme.colorScheme.primary)) {
                        Box(
                            modifier = Modifier
                                .width(nameColW)
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Text(
                                "Nama Siswa",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        topics.forEach { tp ->
                            Box(
                                modifier = Modifier
                                    .width(cellW)
                                    .padding(horizontal = 4.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tp,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Student Rows
                    activeStudents.forEachIndexed { idx, st ->
                        val rowBg = if (idx % 2 == 0) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                        Row(modifier = Modifier.background(rowBg)) {
                            Box(
                                modifier = Modifier
                                    .width(nameColW)
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = st.fullName,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            topics.forEach { tp ->
                                val score = scoreMatrix[st.id]?.get(tp)
                                val (bg, fg) = when {
                                    score == null -> Color(0xFFF3F4F6) to Color(0xFF9CA3AF)
                                    score >= 90 -> Color(0xFFD6F0E4) to Color(0xFF13523A)
                                    score >= kktp -> Color(0xFFD7E9F7) to Color(0xFF144263)
                                    else -> Color(0xFFFBDCD9) to Color(0xFF93271D)
                                }
                                Box(
                                    modifier = Modifier
                                        .width(cellW)
                                        .height(36.dp)
                                        .padding(2.dp)
                                        .background(bg, RoundedCornerShape(6.dp))
                                        .clickable {
                                            selectedCell = HeatmapCellDetail(st.fullName, st.classGroup, tp, score)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = score?.toString() ?: "-",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = fg
                                    )
                                }
                            }
                        }
                    }

                    // Summary Row: % Ketuntasan per TP
                    Row(modifier = Modifier.background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f))) {
                        Box(
                            modifier = Modifier
                                .width(nameColW)
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Text(
                                "% Tuntas",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        topics.forEach { tp ->
                            val pct = topicMasteryPct[tp] ?: 0
                            Box(
                                modifier = Modifier
                                    .width(cellW)
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (pct >= 75) Color(0xFF13523A) else Color(0xFF93271D)
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        Build15PdfExporter.printMasteryHeatmapPdf(
                            context = context,
                            profile = profile,
                            classLabel = selectedClass,
                            kktp = kktp,
                            students = activeStudents,
                            topics = topics,
                            scoreMatrix = scoreMatrix
                        )
                        onNotify("Menyiapkan Heatmap Ketuntasan PDF Landscape...")
                    },
                    modifier = Modifier.fillMaxWidth().testTag("print_heatmap_pdf_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cetak Heatmap PDF (Landscape A4)")
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
        }
    }

    if (selectedCell != null) {
        val c = selectedCell!!
        val statusLabel = when {
            c.score == null -> "Belum ada nilai tercatat."
            c.score >= 90 -> "PENGAYAAN (Sangat Baik — berikan proyek HOTS/tutor sebaya)."
            c.score >= kktp -> "TUNTAS (Sudah melampaui KKTP $kktp)."
            else -> "REMEDIAL (Di bawah KKTP $kktp — perlu bimbingan/tes ulang)."
        }
        AlertDialog(
            onDismissRequest = { selectedCell = null },
            title = { Text(c.studentName) },
            text = {
                Text("Rombel: ${c.classGroup}\nMateri/TP: ${c.topic}\nNilai: ${c.score ?: "-"}\n\nStatus: $statusLabel")
            },
            confirmButton = {
                TextButton(onClick = { selectedCell = null }) { Text("Tutup") }
            }
        )
    }
}

@Composable
private fun LegendChip(label: String, dotColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(10.dp).background(dotColor, RoundedCornerShape(3.dp)))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
