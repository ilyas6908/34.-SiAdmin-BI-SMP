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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.RecordVoiceOver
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.PerformanceRubricRecord
import com.example.core.PerformanceRubricStore
import com.example.core.RubricTemplateType
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.NextGenPdfExporter
import com.example.ui.theme.StatusReadyContainer
import com.example.ui.theme.StatusReadyGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerformanceRubricSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var records by remember { mutableStateOf(PerformanceRubricStore.loadAll(context)) }
    var selectedTemplate by remember { mutableStateOf(RubricTemplateType.PIDATO) }
    var selectedStudentId by remember(students) { mutableStateOf(students.firstOrNull()?.id.orEmpty()) }
    var manualName by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("") }

    val levels = remember(selectedTemplate) {
        mutableStateMapOf<String, Int>().apply {
            selectedTemplate.criteria.forEach { put(it.key, 3) }
        }
    }

    val previewScore = remember(selectedTemplate, levels.toMap()) {
        val sum = selectedTemplate.criteria.sumOf { levels[it.key] ?: 3 }
        val max = selectedTemplate.criteria.size * 4
        if (max > 0) Math.round((sum * 100f) / max) else 0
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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Rubrik Unjuk Kerja", style = MaterialTheme.typography.headlineSmall)
            }
            Text(
                "Template penilaian praktik berbicara & menyimak Bahasa Indonesia SMP (Pidato, Diskusi, Drama) dengan skor otomatis skala 100.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RubricTemplateType.entries.forEach { tmpl ->
                    FilterChip(
                        selected = selectedTemplate == tmpl,
                        onClick = { selectedTemplate = tmpl },
                        label = { Text(tmpl.shortLabel) },
                        modifier = Modifier.testTag("rubric_tmpl_${tmpl.name.lowercase()}")
                    )
                }
            }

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

            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text("Topik / Judul (${selectedTemplate.shortLabel})") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            selectedTemplate.criteria.forEach { crit ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(crit.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(crit.guide, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            (1..4).forEach { lvl ->
                                FilterChip(
                                    selected = (levels[crit.key] ?: 3) == lvl,
                                    onClick = { levels[crit.key] = lvl },
                                    label = { Text(PerformanceRubricStore.levelLabel(lvl)) }
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StatusReadyContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Perkiraan Skor Otomatis", style = MaterialTheme.typography.labelLarge, color = StatusReadyGreen)
                    Text("$previewScore / 100", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = StatusReadyGreen)
                }
            }

            OutlinedTextField(
                value = feedback,
                onValueChange = { feedback = it },
                label = { Text("Umpan Balik Guru untuk Siswa") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val chosen = students.firstOrNull { it.id == selectedStudentId }
                    val name = chosen?.fullName ?: manualName.trim()
                    if (name.isBlank()) {
                        onNotify("Pilih siswa atau ketik nama siswa terlebih dahulu.")
                    } else {
                        val rec = PerformanceRubricRecord(
                            studentId = chosen?.id.orEmpty(),
                            studentName = name,
                            classGroup = chosen?.classGroup ?: "VIII-A",
                            templateType = selectedTemplate.name,
                            topic = topic.trim(),
                            levels = levels.toMap(),
                            feedback = feedback.trim()
                        )
                        PerformanceRubricStore.upsert(context, rec)
                        records = PerformanceRubricStore.loadAll(context)
                        topic = ""
                        feedback = ""
                        manualName = ""
                        onNotify("Rubrik ${selectedTemplate.shortLabel} untuk $name tersimpan (Skor ${rec.computedScore()}).")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_rubric_record_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Simpan Penilaian Rubrik")
            }

            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Riwayat Rubrik (${records.size})", style = MaterialTheme.typography.titleSmall)
                OutlinedButton(
                    onClick = {
                        NextGenPdfExporter.printPerformanceRubric(context, profile, records)
                        onNotify("Menyiapkan PDF Rekap Rubrik Unjuk Kerja...")
                    },
                    enabled = records.isNotEmpty(),
                    modifier = Modifier.testTag("print_rubric_pdf_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF")
                }
            }

            records.forEach { rec ->
                val tmpl = RubricTemplateType.fromRaw(rec.templateType)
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${rec.studentName} (${rec.classGroup})", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${tmpl.shortLabel} • Skor ${rec.computedScore()} (${rec.predicate()})${if (rec.topic.isNotBlank()) " • ${rec.topic}" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (rec.feedback.isNotBlank()) {
                                Text(rec.feedback, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(
                            onClick = {
                                PerformanceRubricStore.delete(context, rec.id)
                                records = PerformanceRubricStore.loadAll(context)
                            }
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Hapus rubrik",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
