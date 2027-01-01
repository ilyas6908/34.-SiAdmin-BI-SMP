package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.unit.dp
import com.example.core.CounselingLogStore
import com.example.core.ImportedPdfStore
import com.example.core.LiteracyLogStore
import com.example.core.MindMapStore
import com.example.core.ParentMeetingStore
import com.example.core.QuestionBankStore
import com.example.core.QuizScoreboardStore
import com.example.core.TaskChecklistStore
import com.example.data.AssessmentRecord
import com.example.data.StudentRecord
import com.example.data.TeachingDevice
import com.example.data.TeachingJournal

private data class SearchHit(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val targetTab: String // "perangkat", "jurnal", "nilai"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchSheet(
    devices: List<TeachingDevice>,
    journals: List<TeachingJournal>,
    students: List<StudentRecord>,
    assessments: List<AssessmentRecord>,
    onNavigate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val bankItems = remember { QuestionBankStore.loadAll(context) }
    val glsItems = remember { LiteracyLogStore.loadAll(context) }
    val counselingItems = remember { CounselingLogStore.loadAll(context) }
    val importedPdfs = remember { ImportedPdfStore.loadAll(context) }
    val mindMaps = remember { MindMapStore.loadAll(context) }
    val taskChecklists = remember { TaskChecklistStore.loadAll(context) }
    val scoreboards = remember { QuizScoreboardStore.loadAll(context) }
    val parentMeetings = remember { ParentMeetingStore.loadAll(context) }

    val hits = remember(query, devices, journals, students, assessments, bankItems, glsItems, counselingItems, importedPdfs, mindMaps, taskChecklists, scoreboards, parentMeetings) {
        val q = query.trim().lowercase()
        val out = mutableListOf<SearchHit>()
        if (q.isEmpty()) return@remember emptyList()

        students.filter { it.fullName.lowercase().contains(q) || it.classGroup.lowercase().contains(q) || it.nisn.contains(q) }
            .take(5).forEach { out.add(SearchHit("st_${it.id}", "Siswa", it.fullName, "${it.classGroup} • NISN ${it.nisn.ifBlank { "-" }}", "nilai")) }

        devices.filter { it.title.lowercase().contains(q) || it.category.lowercase().contains(q) }
            .take(5).forEach { out.add(SearchHit("dv_${it.id}", "Perangkat", it.title, "Kelas ${it.grade} • ${it.semester}", "perangkat")) }

        importedPdfs.filter { it.title.lowercase().contains(q) || it.originalFileName.lowercase().contains(q) || it.category.lowercase().contains(q) }
            .take(4).forEach { out.add(SearchHit("pdf_${it.id}", "PDF Asli", it.title, "Kelas ${it.grade} • ${ImportedPdfStore.formatBytes(it.fileSizeBytes)} • ${it.pageCount} hal.", "perangkat")) }

        mindMaps.filter { it.topic.lowercase().contains(q) || it.textType.lowercase().contains(q) || it.centralIdea.lowercase().contains(q) }
            .take(4).forEach { out.add(SearchHit("mm_${it.id}", "Mind Map", it.topic, "Kelas ${it.grade} • ${it.textType}", "perangkat")) }

        journals.filter { it.topic.lowercase().contains(q) || it.classGroup.lowercase().contains(q) }
            .take(5).forEach { out.add(SearchHit("jr_${it.id}", "Jurnal", it.topic, "${it.classGroup} • ${it.dateIso}", "jurnal")) }

        assessments.filter { it.studentName.lowercase().contains(q) || it.title.lowercase().contains(q) }
            .take(5).forEach { out.add(SearchHit("as_${it.id}", "Nilai", "${it.studentName} — ${it.score}", "${it.assessmentType}: ${it.title}", "nilai")) }

        taskChecklists.filter { it.title.lowercase().contains(q) || it.classGroup.lowercase().contains(q) || it.taskType.lowercase().contains(q) }
            .take(4).forEach { out.add(SearchHit("tk_${it.id}", "Tugas", it.title, "${it.classGroup} • ${it.taskType}", "nilai")) }

        scoreboards.filter { it.title.lowercase().contains(q) || it.classGroup.lowercase().contains(q) }
            .take(4).forEach { out.add(SearchHit("sb_${it.id}", "Skor Kuis", it.title, "${it.classGroup} • ${it.groups.size} kelompok", "nilai")) }

        parentMeetings.filter { it.studentName.lowercase().contains(q) || it.parentName.lowercase().contains(q) || it.topic.lowercase().contains(q) }
            .take(4).forEach { out.add(SearchHit("pm_${it.id}", "Wali Murid", it.studentName, "${it.meetingType} • ${it.parentName}", "nilai")) }

        bankItems.filter { it.questionText.lowercase().contains(q) || it.topic.lowercase().contains(q) }
            .take(4).forEach { out.add(SearchHit("bk_${it.id}", "Bank Soal", it.topic.ifBlank { "Butir Soal" }, "Kelas ${it.grade} • ${it.difficultyLabel}", "nilai")) }

        glsItems.filter { it.bookTitle.lowercase().contains(q) || it.studentName.lowercase().contains(q) }
            .take(4).forEach { out.add(SearchHit("gl_${it.id}", "GLS", it.bookTitle, "${it.studentName} (${it.classGroup})", "nilai")) }

        counselingItems.filter { it.studentName.lowercase().contains(q) || it.description.lowercase().contains(q) || it.category.lowercase().contains(q) }
            .take(4).forEach { out.add(SearchHit("cs_${it.id}", it.entryType, it.studentName, "${it.classGroup} • ${it.category}", "nilai")) }

        out
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Pencarian Cepat Lintas Modul", style = MaterialTheme.typography.headlineSmall)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text("Cari siswa, perangkat, jurnal, nilai, soal, GLS...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input")
            )
            if (query.isBlank()) {
                Text(
                    "Ketik kata kunci untuk langsung mencari lintas seluruh data aplikasi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 18.dp)
                )
            } else if (hits.isEmpty()) {
                Text(
                    "Tidak ditemukan hasil untuk \"$query\".",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 18.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .padding(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(hits, key = { it.id }) { hit ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onNavigate(hit.targetTab)
                                    onDismiss()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = hit.badge,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(hit.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    Text(hit.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
