package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiAssistantRepository
import com.example.data.AssessmentRecord
import com.example.data.TeacherProfile
import com.example.print.Build22PdfExporter
import com.example.print.KktpTopicSummary
import kotlinx.coroutines.launch

/**
 * Analisis Ketercapaian KKTP & Generator Rencana Tindak Lanjut (RTL) AI (v2.26).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KktpRtlSheet(
    profile: TeacherProfile?,
    assessments: List<AssessmentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val aiRepo = remember { AiAssistantRepository() }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val groups = remember(assessments) {
        assessments.map { it.classGroup }.filter { it.isNotBlank() }.distinct().sorted()
    }
    var selectedGroup by remember { mutableStateOf("SEMUA") }
    var kktp by remember { mutableIntStateOf(75) }
    var rtlText by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }

    val filtered = remember(assessments, selectedGroup) {
        if (selectedGroup == "SEMUA") assessments else assessments.filter { it.classGroup == selectedGroup }
    }

    val topicSummaries = remember(filtered, kktp) {
        filtered.groupBy { it.title.ifBlank { it.assessmentType } }
            .map { (title, list) ->
                val avg = if (list.isEmpty()) 0 else list.map { it.score }.average().toInt()
                KktpTopicSummary(
                    title = title,
                    totalStudents = list.size,
                    passedCount = list.count { it.score >= kktp },
                    remedialCount = list.count { it.score < kktp },
                    enrichmentCount = list.count { it.score >= (kktp + 13).coerceAtMost(95) },
                    averageScore = avg
                )
            }
            .sortedBy { it.averageScore }
    }

    val studentAverages = remember(filtered) {
        filtered.groupBy { it.studentName.ifBlank { "Siswa" } }
            .map { (name, list) -> name to list.map { it.score }.average() }
    }
    val remedialNames = remember(studentAverages, kktp) {
        studentAverages.filter { it.second < kktp }.map { it.first }.sorted()
    }
    val enrichmentNames = remember(studentAverages, kktp) {
        studentAverages.filter { it.second >= (kktp + 13).coerceAtMost(95) }.map { it.first }.sorted()
    }

    fun buildStructuredDraft(): String = buildString {
        appendLine("1. Analisis Singkat Ketercapaian KKTP ($kktp):")
        val avgAll = if (filtered.isEmpty()) 0 else filtered.map { it.score }.average().toInt()
        appendLine("Rata-rata rombel $selectedGroup adalah $avgAll. Terdapat ${remedialNames.size} siswa perlu remedial dan ${enrichmentNames.size} siswa siap pengayaan dari ${studentAverages.size} siswa dinilai.")
        appendLine()
        appendLine("2. Strategi Remedial Terarah:")
        appendLine("Laksanakan bimbingan kelompok kecil selama 1–2 JP fokus pada indikator dengan nilai terendah, menggunakan latihan bertahap dan tes perbaikan (nilai akhir sesuai batas ketuntasan/MAX).")
        appendLine()
        appendLine("3. Strategi Pengayaan & Tantangan Literasi:")
        appendLine("Berikan tugas membaca kritis, penulisan teks multigenre, atau peran tutor sebaya bagi siswa melampaui KKTP +13.")
        appendLine()
        appendLine("4. Target Jadwal Evaluasi Ulang:")
        appendLine("Evaluasi ulang dilaksanakan 1 pekan setelah pendampingan dan dilaporkan pada rekap bulanan Kepala Sekolah.")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Analisis KKTP & RTL AI",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Identifikasi materi dan siswa di bawah KKTP secara otomatis, lalu susun Rencana Tindak Lanjut (RTL) dengan AI siap cetak PDF resmi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (groups.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedGroup == "SEMUA",
                        onClick = { selectedGroup = "SEMUA" },
                        label = { Text("Semua Kelas") }
                    )
                    groups.forEach { grp ->
                        FilterChip(
                            selected = selectedGroup == grp,
                            onClick = { selectedGroup = grp },
                            label = { Text(grp) }
                        )
                    }
                }
            }

            Text("Batas Nilai KKTP", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(70, 75, 78, 80).forEach { threshold ->
                    FilterChip(
                        selected = kktp == threshold,
                        onClick = { kktp = threshold },
                        label = { Text("$threshold") },
                        modifier = Modifier.testTag("kktp_threshold_$threshold")
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Ringkasan ${topicSummaries.size} Materi • ${remedialNames.size} Remedial • ${enrichmentNames.size} Pengayaan",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    if (topicSummaries.isEmpty()) {
                        Text(
                            text = "Belum ada data nilai untuk dianalisis. Input nilai di tab Nilai terlebih dahulu.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        topicSummaries.take(6).forEach { t ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = t.title.take(28),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "Rata2 ${t.averageScore} (${t.passedCount}/${t.totalStudents} tuntas)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (t.averageScore >= kktp) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (isGenerating) return@Button
                        if (filtered.isEmpty()) {
                            onNotify("Belum ada nilai untuk dianalisis.")
                            return@Button
                        }
                        isGenerating = true
                        val summary = topicSummaries.joinToString("\n") {
                            "- ${it.title}: rata-rata ${it.averageScore}, tuntas ${it.passedCount}/${it.totalStudents}, remedial ${it.remedialCount}"
                        }
                        scope.launch {
                            runCatching {
                                aiRepo.generateKktpRtlAnalysis(
                                    classGroup = if (selectedGroup == "SEMUA") "Semua Rombel" else selectedGroup,
                                    kktp = kktp,
                                    summaryLines = summary,
                                    remedialNames = remedialNames,
                                    enrichmentNames = enrichmentNames,
                                    onChunk = { rtlText = it }
                                )
                            }.onFailure {
                                rtlText = buildStructuredDraft()
                                onNotify("AI offline — draf RTL terstruktur dibuat otomatis dari data nilai.")
                            }
                            isGenerating = false
                        }
                    },
                    enabled = !isGenerating,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kktp_generate_ai_button")
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isGenerating) "Menyusun..." else "Susun RTL AI")
                }
                OutlinedButton(
                    onClick = {
                        rtlText = buildStructuredDraft()
                        onNotify("Draf RTL lokal dibuat.")
                    },
                    modifier = Modifier.testTag("kktp_draft_local_button")
                ) {
                    Text("Draf Cepat")
                }
            }

            OutlinedTextField(
                value = rtlText,
                onValueChange = { rtlText = it },
                label = { Text("Isi Rencana Tindak Lanjut (RTL) — Editabel") },
                minLines = 5,
                maxLines = 10,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp)
                    .testTag("kktp_rtl_textfield")
            )

            Button(
                onClick = {
                    if (filtered.isEmpty()) {
                        onNotify("Belum ada data nilai untuk dicetak.")
                        return@Button
                    }
                    Build22PdfExporter.printKktpRtlReportPdf(
                        context = context,
                        profile = profile,
                        classGroup = if (selectedGroup == "SEMUA") "Semua Rombel" else selectedGroup,
                        kktp = kktp,
                        topics = topicSummaries,
                        remedialList = remedialNames,
                        enrichmentList = enrichmentNames,
                        rtlText = rtlText.ifBlank { buildStructuredDraft() }
                    )
                    onNotify("Menyiapkan PDF Analisis KKTP & RTL...")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kktp_print_pdf_button")
            ) {
                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cetak Laporan KKTP & RTL (PDF A4)")
            }

            Spacer(modifier = Modifier.padding(bottom = 16.dp))
        }
    }
}
