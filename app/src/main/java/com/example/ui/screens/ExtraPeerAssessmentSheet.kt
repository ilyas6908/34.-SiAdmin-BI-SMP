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
import androidx.compose.material.icons.rounded.GroupWork
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.DateTimeUtil
import com.example.core.ExtraPeerAssessmentStore
import com.example.core.ExtracurricularGrade
import com.example.core.PeerAssessmentRecord
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.Build18PdfExporter
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtraPeerAssessmentSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Ekskul, 1 = Antar-Teman
    var extras by remember { mutableStateOf(ExtraPeerAssessmentStore.loadExtras(context)) }
    var peers by remember { mutableStateOf(ExtraPeerAssessmentStore.loadPeers(context)) }

    // Form Ekskul
    var exStudent by remember { mutableStateOf(students.firstOrNull()?.fullName.orEmpty()) }
    var exClass by remember { mutableStateOf(students.firstOrNull()?.classGroup ?: "VII-A") }
    var exActivity by remember { mutableStateOf(ExtraPeerAssessmentStore.defaultActivities.first()) }
    var exPredicate by remember { mutableStateOf("Sangat Baik") }
    var exNote by remember { mutableStateOf("Aktif dan disiplin mengikuti latihan mingguan.") }

    // Form Peer Assessment
    var peerTopic by remember { mutableStateOf("Presentasi Teks Diskusi") }
    var peerClass by remember { mutableStateOf(students.firstOrNull()?.classGroup ?: "VIII-A") }
    var evaluator by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var teamwork by remember { mutableIntStateOf(3) }
    var communication by remember { mutableIntStateOf(3) }
    var contribution by remember { mutableIntStateOf(3) }
    var feedback by remember { mutableStateOf("Mendukung diskusi kelompok dengan baik.") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.GroupWork, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text("Ekstrakurikuler & Peer Assessment", style = MaterialTheme.typography.titleMedium)
                        Text("Catatan nilai ekskul & penilaian antar-teman", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                OutlinedButton(
                    onClick = {
                        Build18PdfExporter.printExtraPeerReportPdf(context, profile, extras, peers)
                        onNotify("Menyiapkan PDF Ekskul & Penilaian Antar-Teman...")
                    },
                    modifier = Modifier.testTag("extra_peer_pdf_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF")
                }
            }

            TabRow(selectedTabIndex = activeTab) {
                Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Ekskul (${extras.size})") })
                Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Antar-Teman (${peers.size})") })
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (activeTab == 0) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Tambah Nilai Ekstrakurikuler", style = MaterialTheme.typography.titleSmall)
                            OutlinedTextField(
                                value = exStudent,
                                onValueChange = { exStudent = it },
                                label = { Text("Nama Siswa") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = exClass,
                                onValueChange = { exClass = it },
                                label = { Text("Kelas / Rombel") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ExtraPeerAssessmentStore.defaultActivities.forEach { act ->
                                    FilterChip(
                                        selected = exActivity == act,
                                        onClick = { exActivity = act },
                                        label = { Text(act) }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ExtraPeerAssessmentStore.predicateOptions.forEach { pred ->
                                    FilterChip(
                                        selected = exPredicate == pred,
                                        onClick = { exPredicate = pred },
                                        label = { Text(pred) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = exNote,
                                onValueChange = { exNote = it },
                                label = { Text("Deskripsi Rapor Ekskul") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (exStudent.isBlank()) {
                                        onNotify("Isi nama siswa terlebih dahulu.")
                                        return@Button
                                    }
                                    extras = ExtraPeerAssessmentStore.saveExtra(
                                        context,
                                        ExtracurricularGrade(
                                            id = UUID.randomUUID().toString(),
                                            studentName = exStudent.trim(),
                                            classGroup = exClass.trim().ifBlank { "VII-A" },
                                            activityName = exActivity,
                                            predicate = exPredicate,
                                            note = exNote.trim(),
                                            updatedAt = DateTimeUtil.todayIso()
                                        )
                                    )
                                    exStudent = ""
                                    onNotify("Nilai ekstrakurikuler tersimpan.")
                                },
                                modifier = Modifier.fillMaxWidth().testTag("save_extra_grade_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Simpan Nilai Ekskul")
                            }
                        }
                    }

                    extras.forEach { e ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${e.studentName} (${e.classGroup})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${e.activityName} • ${e.predicate}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                    Text(e.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { extras = ExtraPeerAssessmentStore.deleteExtra(context, e.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus nilai ekskul")
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Input Penilaian Antar-Teman (Skala 1–4)", style = MaterialTheme.typography.titleSmall)
                            OutlinedTextField(value = peerTopic, onValueChange = { peerTopic = it }, label = { Text("Topik Tugas / Diskusi") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = peerClass, onValueChange = { peerClass = it }, label = { Text("Kelas / Rombel") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(value = evaluator, onValueChange = { evaluator = it }, label = { Text("Penilai") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Yang Dinilai") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            ScoreSelectorRow("Kerja Sama", teamwork) { teamwork = it }
                            ScoreSelectorRow("Komunikasi", communication) { communication = it }
                            ScoreSelectorRow("Kontribusi", contribution) { contribution = it }
                            val previewScore = (((teamwork + communication + contribution) / 12.0) * 100.0).toInt()
                            Text("Pratinjau Skor Akhir: $previewScore / 100", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                            OutlinedTextField(value = feedback, onValueChange = { feedback = it }, label = { Text("Umpan Balik Positif") }, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    if (target.isBlank()) {
                                        onNotify("Isi nama siswa yang dinilai.")
                                        return@Button
                                    }
                                    peers = ExtraPeerAssessmentStore.savePeer(
                                        context,
                                        PeerAssessmentRecord(
                                            id = UUID.randomUUID().toString(),
                                            topic = peerTopic.trim().ifBlank { "Diskusi Kelompok" },
                                            classGroup = peerClass.trim().ifBlank { "VIII-A" },
                                            evaluatorName = evaluator.trim().ifBlank { "Teman Sekelompok" },
                                            targetName = target.trim(),
                                            teamwork = teamwork,
                                            communication = communication,
                                            contribution = contribution,
                                            feedback = feedback.trim(),
                                            dateIso = DateTimeUtil.todayIso()
                                        )
                                    )
                                    target = ""
                                    onNotify("Penilaian antar-teman tersimpan.")
                                },
                                modifier = Modifier.fillMaxWidth().testTag("save_peer_assessment_button")
                            ) {
                                Text("Simpan Penilaian")
                            }
                        }
                    }

                    peers.forEach { p ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${p.targetName} (${p.classGroup}) • ${p.finalScore}/100", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${p.topic} • Penilai: ${p.evaluatorName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    Text("Kerjasama:${p.teamwork} Kom:${p.communication} Kontr:${p.contribution} — ${p.feedback}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { peers = ExtraPeerAssessmentStore.deletePeer(context, p.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus penilaian")
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun ScoreSelectorRow(label: String, selected: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..4).forEach { v ->
                FilterChip(
                    selected = selected == v,
                    onClick = { onSelect(v) },
                    label = { Text("$v") }
                )
            }
        }
    }
}
