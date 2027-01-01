package com.example.ui.screens

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import com.example.core.DateTimeUtil
import com.example.core.ScheduleEntry
import com.example.core.ScheduleStore
import com.example.data.GradeLevels
import com.example.data.TeacherProfile
import com.example.data.TeachingJournal
import com.example.data.defaultClassGroupForGrade
import com.example.print.PrintDocumentGenerator
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GradeBadge

@Composable
fun JurnalScreen(
    profile: TeacherProfile?,
    journals: List<TeachingJournal>,
    onSaveJournal: (TeachingJournal, () -> Unit) -> Unit,
    onDeleteJournal: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var gradeFilter by remember { mutableIntStateOf(0) } // 0 = Semua
    var editingJournal by remember { mutableStateOf<TeachingJournal?>(null) }
    var pendingDelete by remember { mutableStateOf<TeachingJournal?>(null) }
    var showScheduleSheet by remember { mutableStateOf(false) }
    var schedules by remember(context) { mutableStateOf(ScheduleStore.loadAll(context)) }
    LaunchedEffect(showScheduleSheet) {
        if (!showScheduleSheet) {
            schedules = ScheduleStore.loadAll(context)
        }
    }

    val filtered = remember(journals, gradeFilter) {
        if (gradeFilter == 0) journals else journals.filter { it.grade == gradeFilter }
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val g = if (gradeFilter in GradeLevels) gradeFilter else 7
                    editingJournal = TeachingJournal(
                        dateIso = DateTimeUtil.todayIso(),
                        grade = g,
                        classGroup = defaultClassGroupForGrade(g),
                        lessonPeriod = "1-2"
                    )
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_journal_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Tambah jurnal mengajar")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = gradeFilter == 0,
                        onClick = { gradeFilter = 0 },
                        label = { Text("Semua") }
                    )
                    GradeLevels.forEach { g ->
                        FilterChip(
                            selected = gradeFilter == g,
                            onClick = { gradeFilter = g },
                            label = { Text("Kls $g") }
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        val label = if (gradeFilter == 0) "SEMUA KELAS (VII–IX)" else "KELAS $gradeFilter"
                        PrintDocumentGenerator.printJournals(context, profile, filtered, label)
                        onNotify("Menyiapkan cetak jurnal mengajar PDF...")
                    },
                    enabled = filtered.isNotEmpty(),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("print_journals_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = "Cetak jurnal", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Cetak")
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    TodayScheduleReminderCard(
                        schedules = schedules,
                        journals = journals,
                        onQuickFillJournal = { entry ->
                            editingJournal = TeachingJournal(
                                dateIso = DateTimeUtil.todayIso(),
                                grade = entry.grade,
                                classGroup = entry.classGroup,
                                lessonPeriod = entry.lessonPeriod
                            )
                        },
                        onManageSchedule = { showScheduleSheet = true }
                    )
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Rounded.EditNote,
                            title = "Belum Ada Jurnal Mengajar",
                            description = "Catat pelaksanaan belajar mengajar Bahasa Indonesia tiap pertemuan untuk laporan dan supervisi kepala sekolah.",
                            primaryActionLabel = "Tulis Jurnal Pertama",
                            onPrimaryAction = {
                                val g = if (gradeFilter in GradeLevels) gradeFilter else 7
                                editingJournal = TeachingJournal(
                                    dateIso = DateTimeUtil.todayIso(),
                                    grade = g,
                                    classGroup = defaultClassGroupForGrade(g),
                                    lessonPeriod = "1-2"
                                )
                            }
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { journal ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    GradeBadge(grade = journal.grade)
                                    Text(
                                        text = journal.classGroup,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = "${DateTimeUtil.formatIsoToDisplay(journal.dateIso)} • Jam ${journal.lessonPeriod}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = journal.topic,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (journal.activitySummary.isNotBlank()) {
                                    Text(
                                        text = journal.activitySummary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (journal.attendanceNotes.isNotBlank()) {
                                    Text(
                                        text = "Absensi: ${journal.attendanceNotes}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                if (journal.reflection.isNotBlank()) {
                                    Text(
                                        text = "Refleksi: ${journal.reflection}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(onClick = { editingJournal = journal }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit jurnal", modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { pendingDelete = journal }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = "Hapus jurnal",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingJournal != null) {
        JournalEditorSheet(
            initial = editingJournal!!,
            onDismiss = { editingJournal = null },
            onSave = { updated ->
                onSaveJournal(updated) { editingJournal = null }
            },
            onNotify = onNotify
        )
    }

    if (pendingDelete != null) {
        ConfirmDeleteDialog(
            title = "Hapus Jurnal Mengajar?",
            message = "Catatan pertemuan \"${pendingDelete!!.topic}\" akan dihapus.",
            onConfirm = {
                onDeleteJournal(pendingDelete!!.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }

    if (showScheduleSheet) {
        ManageScheduleSheet(
            schedules = schedules,
            onSaveAll = { updated ->
                schedules = updated
                ScheduleStore.saveAll(context, updated)
            },
            onDismiss = { showScheduleSheet = false },
            onNotify = onNotify
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JournalEditorSheet(
    initial: TeachingJournal,
    onDismiss: () -> Unit,
    onSave: (TeachingJournal) -> Unit,
    onNotify: (String) -> Unit
) {
    var dateIso by remember { mutableStateOf(initial.dateIso.ifBlank { DateTimeUtil.todayIso() }) }
    var grade by remember { mutableIntStateOf(initial.grade) }
    var classGroup by remember { mutableStateOf(initial.classGroup) }
    var period by remember { mutableStateOf(initial.lessonPeriod) }
    var topic by remember { mutableStateOf(initial.topic) }
    var summary by remember { mutableStateOf(initial.activitySummary) }
    var attendance by remember { mutableStateOf(initial.attendanceNotes) }
    var reflection by remember { mutableStateOf(initial.reflection) }
    var topicError by remember { mutableStateOf(false) }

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
            Text(
                text = if (initial.id.isBlank()) "Tambah Jurnal Mengajar" else "Edit Jurnal Mengajar",
                style = MaterialTheme.typography.headlineSmall
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GradeLevels.forEach { g ->
                    FilterChip(
                        selected = grade == g,
                        onClick = {
                            grade = g
                            if (initial.id.isBlank()) classGroup = defaultClassGroupForGrade(g)
                        },
                        label = { Text("Kelas $g") }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = dateIso,
                    onValueChange = { dateIso = it },
                    label = { Text("Tanggal (yyyy-MM-dd)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = period,
                    onValueChange = { period = it },
                    label = { Text("Jam ke-") },
                    singleLine = true,
                    modifier = Modifier.weight(0.55f)
                )
            }

            OutlinedTextField(
                value = classGroup,
                onValueChange = { classGroup = it },
                label = { Text("Nama Rombel (mis. VII-A)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            val voiceTarget = remember { mutableStateOf("summary") }
            val speechLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) { res ->
                if (res.resultCode == Activity.RESULT_OK) {
                    val spoken = res.data
                        ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                        ?.firstOrNull()
                        ?.trim()
                        .orEmpty()
                    if (spoken.isNotEmpty()) {
                        when (voiceTarget.value) {
                            "topic" -> {
                                topic = if (topic.isBlank()) spoken else "$topic $spoken"
                                topicError = false
                            }
                            "reflection" -> reflection = if (reflection.isBlank()) spoken else "$reflection $spoken"
                            else -> summary = if (summary.isBlank()) spoken else "$summary $spoken"
                        }
                    }
                }
            }
            fun launchDictation(targetField: String, promptText: String) {
                voiceTarget.value = targetField
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
                    putExtra(RecognizerIntent.EXTRA_PROMPT, promptText)
                }
                try {
                    speechLauncher.launch(intent)
                } catch (_: ActivityNotFoundException) {
                    onNotify("Fitur dikte suara belum tersedia pada perangkat ini.")
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = { launchDictation("topic", "Sebutkan materi pokok / TP hari ini...") },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("journal_voice_topic_button")
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Dikte Materi")
                }
                OutlinedButton(
                    onClick = { launchDictation("summary", "Ceritakan ringkasan kegiatan belajar...") },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("journal_voice_summary_button")
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Dikte Kegiatan")
                }
                OutlinedButton(
                    onClick = { launchDictation("reflection", "Sebutkan refleksi & tindak lanjut...") },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("journal_voice_reflection_button")
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Dikte Refleksi")
                }
            }

            OutlinedTextField(
                value = topic,
                onValueChange = {
                    topic = it
                    if (topicError && it.isNotBlank()) topicError = false
                },
                label = { Text("Materi Pokok / TP *") },
                isError = topicError,
                supportingText = if (topicError) ({ Text("Materi wajib diisi") }) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("journal_topic_input")
            )
            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                label = { Text("Ringkasan Kegiatan Pembelajaran") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = attendance,
                onValueChange = { attendance = it },
                label = { Text("Catatan Ketidakhadiran (mis. S: 1, I: 0, A: 0)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = reflection,
                onValueChange = { reflection = it },
                label = { Text("Refleksi & Tindak Lanjut") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Batal") }
                Button(
                    onClick = {
                        if (topic.isBlank()) {
                            topicError = true
                            return@Button
                        }
                        onSave(
                            initial.copy(
                                dateIso = dateIso,
                                grade = grade,
                                classGroup = classGroup.ifBlank { defaultClassGroupForGrade(grade) },
                                lessonPeriod = period,
                                topic = topic,
                                activitySummary = summary,
                                attendanceNotes = attendance,
                                reflection = reflection
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_journal_button")
                ) {
                    Text("Simpan Jurnal")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
