package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ComputedExamSummary
import com.example.core.DateTimeUtil
import com.example.core.EnrichmentPlanEntry
import com.example.core.ExamAnalysisCalculator
import com.example.core.ExamAnalysisSession
import com.example.core.ExamAnalysisStore
import com.example.core.ExamStudentRow
import com.example.core.QuestionBankStore
import com.example.core.RemedialPlanEntry
import com.example.core.defaultAnswerKeys
import com.example.data.GradeLevels
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.data.defaultClassGroupForGrade
import com.example.print.ExamAnalysisPdfExporter
import com.example.ui.theme.StatusReadyContainer
import com.example.ui.theme.StatusReadyGreen
import java.util.Locale

private val EditableFieldBg = Color(0xFFFFF8DC)
private val KeyRowHighlight = Color(0xFFFFF0B8)
private val EnrichBg = Color(0xFFDCEAF8)
private val EnrichFg = Color(0xFF1B4F72)
private val RemedialBg = Color(0xFFFADBD8)
private val RemedialFg = Color(0xFF96281B)

private val AnalysisChoices = listOf("", "A", "B", "C", "D")
private val KeyChoices = listOf("A", "B", "C", "D")
private val QuestionPresets = listOf(10, 15, 20, 25, 30)
private val AssessmentTypePresets = listOf(
    "Sumatif Akhir Semester (SAS)",
    "Sumatif Tengah Semester (STS)",
    "Sumatif Harian",
    "Asesmen Formatif"
)

@Composable
fun ExamAnalysisPane(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    refreshKey: Int,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var session by remember(refreshKey) {
        mutableStateOf(ExamAnalysisStore.getOrCreateActiveSession(context, profile))
    }
    var sessionsList by remember(refreshKey, session.id) {
        mutableStateOf(ExamAnalysisStore.loadSessions(context))
    }
    var subTab by remember { mutableIntStateOf(0) } // 0=Identitas, 1=Analisis PG, 2=Remedial, 3=Pengayaan, 4=Bank Soal
    var bankRefreshKey by remember { mutableIntStateOf(0) }
    var showAddStudentDialog by remember { mutableStateOf(false) }
    var newStudentName by remember { mutableStateOf("") }

    fun updateSession(updated: ExamAnalysisSession) {
        session = updated
        ExamAnalysisStore.saveSession(context, updated, setAsActive = true)
        sessionsList = ExamAnalysisStore.loadSessions(context)
    }

    val summary = remember(session) { ExamAnalysisCalculator.compute(session) }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            try {
                val csv = ExamAnalysisCalculator.exportCsv(session, summary)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csv.toByteArray(Charsets.UTF_8))
                }
                onNotify("Analisis butir soal, remedial & pengayaan diekspor ke CSV.")
            } catch (e: Exception) {
                onNotify("Gagal ekspor CSV: ${e.localizedMessage ?: "terjadi kesalahan"}")
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Action Bar: Print Full 5-page PDF & Export CSV
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    ExamAnalysisPdfExporter.printFullReport(context, profile, session)
                    onNotify("Menyiapkan cetak PDF Analisis Soal, Remedial & Pengayaan...")
                },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(1.25f)
                    .testTag("analysis_print_pdf_button")
            ) {
                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cetak PDF Lengkap", maxLines = 1, fontSize = 12.sp)
            }
            OutlinedButton(
                onClick = {
                    val safeName = session.classGroup.lowercase(Locale.ROOT).replace(" ", "-")
                    exportCsvLauncher.launch("analisis-butir-soal-$safeName.csv")
                },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(0.95f)
                    .testTag("analysis_export_csv_button")
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Ekspor CSV", maxLines = 1, fontSize = 12.sp)
            }
        }

        // 4 Sheet Selector Chips matching the 4 PDF sheets
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                0 to "1. Identitas",
                1 to "2. Analisis PG",
                2 to "3. Remedial (${summary.remedialRows.size})",
                3 to "4. Pengayaan (${summary.enrichmentRows.size})",
                4 to "5. Bank Soal"
            ).forEach { (idx, label) ->
                FilterChip(
                    selected = subTab == idx,
                    onClick = { subTab = idx },
                    label = { Text(label, maxLines = 1, fontSize = 12.sp) },
                    modifier = Modifier.testTag("analysis_subtab_$idx")
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        when (subTab) {
            0 -> IdentityAndSummarySection(
                session = session,
                sessions = sessionsList,
                summary = summary,
                rosterStudents = students,
                onSelectSession = { chosen ->
                    session = chosen
                    ExamAnalysisStore.setActiveSession(context, chosen.id)
                },
                onCreateNewSession = {
                    val fresh = ExamAnalysisSession(
                        assessmentTitle = "Asesmen Baru Kelas ${session.classGroup}",
                        grade = session.grade,
                        classGroup = session.classGroup,
                        semester = profile?.semester?.takeIf { it.isNotBlank() } ?: session.semester,
                        academicYear = profile?.academicYear?.takeIf { it.isNotBlank() } ?: session.academicYear,
                        executionDateDisplay = DateTimeUtil.todayDisplayLong(),
                        kktp = session.kktp,
                        enrichmentMin = session.enrichmentMin,
                        questionCount = session.questionCount,
                        answerKeys = defaultAnswerKeys(session.questionCount)
                    )
                    updateSession(fresh)
                    onNotify("Sesi analisis baru dibuat.")
                },
                onDeleteCurrentSession = if (sessionsList.size > 1) {
                    {
                        ExamAnalysisStore.deleteSession(context, session.id)
                        sessionsList = ExamAnalysisStore.loadSessions(context)
                        session = ExamAnalysisStore.getOrCreateActiveSession(context, profile)
                        onNotify("Sesi analisis dihapus.")
                    }
                } else null,
                onUpdate = ::updateSession,
                onFillFromRoster = {
                    val matching = students.filter { it.grade == session.grade }
                        .ifEmpty { students }
                    if (matching.isEmpty()) {
                        onNotify("Belum ada daftar siswa. Tambahkan di tab Siswa terlebih dahulu.")
                    } else {
                        val existingById = session.rows.associateBy { it.studentId }
                        val merged = matching.map { st ->
                            existingById[st.id] ?: ExamStudentRow(
                                studentId = st.id,
                                studentName = st.fullName
                            )
                        }
                        updateSession(session.copy(rows = merged))
                        onNotify("${merged.size} siswa dimuat ke tabel Analisis PG.")
                    }
                }
            )

            1 -> AnalysisMatrixSection(
                session = session,
                summary = summary,
                onUpdate = ::updateSession,
                onSaveAcceptedToBank = {
                    val accepted = summary.questionStats.filter { it.recommendation == "Dipakai" }
                    if (accepted.isEmpty()) {
                        onNotify("Belum ada soal berlabel 'Dipakai' (Indeks P sedang: 0,31–0,70).")
                    } else {
                        val added = QuestionBankStore.importFromAnalysis(context, session, accepted)
                        bankRefreshKey += 1
                        onNotify("$added soal berlabel 'Dipakai' disimpan ke 5. Bank Soal.")
                    }
                },
                onRequestAddRow = {
                    newStudentName = ""
                    showAddStudentDialog = true
                }
            )

            2 -> RemedialSection(
                session = session,
                summary = summary,
                onUpdatePlan = { rowId, entry ->
                    val next = session.remedialPlans.toMutableMap().apply { put(rowId, entry) }
                    updateSession(session.copy(remedialPlans = next))
                }
            )

            3 -> EnrichmentSection(
                session = session,
                summary = summary,
                onUpdatePlan = { rowId, entry ->
                    val next = session.enrichmentPlans.toMutableMap().apply { put(rowId, entry) }
                    updateSession(session.copy(enrichmentPlans = next))
                }
            )

            4 -> QuestionBankSection(
                profile = profile,
                defaultGrade = session.grade,
                refreshKey = bankRefreshKey,
                onNotify = onNotify
            )
        }
    }

    if (showAddStudentDialog) {
        AlertDialog(
            onDismissRequest = { showAddStudentDialog = false },
            title = { Text("Tambah Peserta Didik") },
            text = {
                OutlinedTextField(
                    value = newStudentName,
                    onValueChange = { newStudentName = it },
                    label = { Text("Nama Lengkap Siswa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = newStudentName.trim()
                        if (trimmed.isNotEmpty()) {
                            updateSession(
                                session.copy(
                                    rows = session.rows + ExamStudentRow(studentName = trimmed)
                                )
                            )
                            showAddStudentDialog = false
                        }
                    }
                ) { Text("Tambah") }
            },
            dismissButton = {
                TextButton(onClick = { showAddStudentDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun IdentityAndSummarySection(
    session: ExamAnalysisSession,
    sessions: List<ExamAnalysisSession>,
    summary: ComputedExamSummary,
    rosterStudents: List<StudentRecord>,
    onSelectSession: (ExamAnalysisSession) -> Unit,
    onCreateNewSession: () -> Unit,
    onDeleteCurrentSession: (() -> Unit)?,
    onUpdate: (ExamAnalysisSession) -> Unit,
    onFillFromRoster: () -> Unit
) {
    val editableColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = EditableFieldBg,
        unfocusedContainerColor = EditableFieldBg
    )

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Session switcher
        if (sessions.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Pilih Sesi Analisis", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick = onCreateNewSession) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sesi Baru")
                            }
                            if (onDeleteCurrentSession != null) {
                                IconButton(onClick = onDeleteCurrentSession) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Hapus sesi",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        sessions.forEach { item ->
                            FilterChip(
                                selected = item.id == session.id,
                                onClick = { onSelectSession(item) },
                                label = {
                                    Text(
                                        "${item.classGroup} • ${item.assessmentTitle.take(20)}",
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        // B. Ringkasan Hasil Kelas Otomatis
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "B. Ringkasan Hasil Kelas (Otomatis)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    val pctFmt = String.format(Locale("id", "ID"), "%.1f%%", summary.classicalMasteryPercent)
                    val avgFmt = String.format(Locale("id", "ID"), "%.1f", summary.averageScore)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryTile("Ketuntasan", if (summary.studentCount > 0) pctFmt else "-", StatusReadyContainer, StatusReadyGreen, Modifier.weight(1f))
                        SummaryTile("Rata-Rata", if (summary.studentCount > 0) avgFmt else "-", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                        SummaryTile("Tertinggi", if (summary.studentCount > 0) "${summary.maxScore}" else "-", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                        SummaryTile("Terendah", if (summary.studentCount > 0) "${summary.minScore}" else "-", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryTile("Tuntas", "${summary.tuntasCount}", StatusReadyContainer, StatusReadyGreen, Modifier.weight(1f))
                        SummaryTile("Remedial", "${summary.remedialCount}", RemedialBg, RemedialFg, Modifier.weight(1f))
                        SummaryTile("Pengayaan", "${summary.pengayaanCount}", EnrichBg, EnrichFg, Modifier.weight(1f))
                        SummaryTile("Siswa", "${summary.studentCount}", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                    }
                }
            }
        }

        // A. Identitas & Pengaturan (editable yellow tint)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "A. Identitas & Pengaturan (Kolom Kuning Dapat Diubah)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = session.assessmentTitle,
                        onValueChange = { onUpdate(session.copy(assessmentTitle = it)) },
                        label = { Text("Judul Asesmen") },
                        singleLine = true,
                        colors = editableColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AssessmentTypePresets.forEach { preset ->
                            FilterChip(
                                selected = session.assessmentType == preset,
                                onClick = { onUpdate(session.copy(assessmentType = preset)) },
                                label = { Text(preset, maxLines = 1, fontSize = 11.sp) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GradeLevels.forEach { g ->
                            FilterChip(
                                selected = session.grade == g,
                                onClick = {
                                    onUpdate(
                                        session.copy(
                                            grade = g,
                                            classGroup = defaultClassGroupForGrade(g)
                                        )
                                    )
                                },
                                label = { Text("Kls $g") }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = session.classGroup,
                            onValueChange = { onUpdate(session.copy(classGroup = it)) },
                            label = { Text("Rombel") },
                            singleLine = true,
                            colors = editableColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = session.executionDateDisplay,
                            onValueChange = { onUpdate(session.copy(executionDateDisplay = it)) },
                            label = { Text("Tanggal Pelaksanaan") },
                            singleLine = true,
                            colors = editableColors,
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = session.kktp.toString(),
                            onValueChange = { raw ->
                                val v = raw.filter(Char::isDigit).take(3).toIntOrNull() ?: 0
                                onUpdate(session.copy(kktp = v.coerceIn(0, 100)))
                            },
                            label = { Text("KKTP (Tuntas)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = editableColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = session.enrichmentMin.toString(),
                            onValueChange = { raw ->
                                val v = raw.filter(Char::isDigit).take(3).toIntOrNull() ?: 0
                                onUpdate(session.copy(enrichmentMin = v.coerceIn(0, 100)))
                            },
                            label = { Text("Batas Pengayaan") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = editableColors,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text("Jumlah Soal PG Aktif", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuestionPresets.forEach { cnt ->
                            FilterChip(
                                selected = session.questionCount == cnt,
                                onClick = {
                                    val newKeys = session.answerKeys.toMutableMap()
                                    for (q in 1..cnt) {
                                        if (!newKeys.containsKey(q)) newKeys[q] = KeyChoices[(q - 1) % 4]
                                    }
                                    onUpdate(session.copy(questionCount = cnt, answerKeys = newKeys))
                                },
                                label = { Text("$cnt Soal") }
                            )
                        }
                    }

                    HorizontalDivider()
                    OutlinedButton(
                        onClick = onFillFromRoster,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Muat Daftar Siswa (${rosterStudents.size} terdaftar)")
                    }
                    Text(
                        text = "Tip: Setiap kali hasil Scan LJK AI disimpan pada judul & rombel yang sama, jawaban siswa otomatis masuk ke tabel Analisis PG, Remedial, dan Pengayaan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryTile(
    label: String,
    value: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = fg, maxLines = 1)
            Text(label, fontSize = 10.sp, color = fg.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AnalysisMatrixSection(
    session: ExamAnalysisSession,
    summary: ComputedExamSummary,
    onUpdate: (ExamAnalysisSession) -> Unit,
    onSaveAcceptedToBank: () -> Unit,
    onRequestAddRow: () -> Unit
) {
    val hScroll = rememberScrollState()
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val nameColW = 136.dp
    val qColW = 48.dp
    val metricW = 54.dp
    val statusW = 94.dp

    LazyColumn(
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Ketuk kotak A/B/C/D untuk mengubah Kunci atau Jawaban",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onRequestAddRow) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Siswa")
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.horizontalScroll(hScroll)) {
                    // Header row
                    Row(
                        modifier = Modifier.background(primaryColor),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MatrixCell("No", 36.dp, 36.dp, Color.Transparent, Color.White, bold = true)
                        MatrixCell("Nama Peserta Didik", nameColW, 36.dp, Color.Transparent, Color.White, bold = true, alignLeft = true)
                        for (q in 1..session.questionCount) {
                            MatrixCell(q.toString(), qColW, 36.dp, Color.Transparent, Color.White, bold = true)
                        }
                        MatrixCell("B", metricW, 36.dp, Color.Transparent, Color.White, bold = true)
                        MatrixCell("S", metricW, 36.dp, Color.Transparent, Color.White, bold = true)
                        MatrixCell("Nilai", metricW, 36.dp, Color.Transparent, Color.White, bold = true)
                        MatrixCell("Status KKTP", statusW, 36.dp, Color.Transparent, Color.White, bold = true)
                        MatrixCell("Tindak Lanjut", statusW, 36.dp, Color.Transparent, Color.White, bold = true)
                        MatrixCell("Aksi", 48.dp, 36.dp, Color.Transparent, Color.White, bold = true)
                    }

                    // Kunci Jawaban row (tappable yellow)
                    Row(
                        modifier = Modifier
                            .background(KeyRowHighlight)
                            .border(0.5.dp, borderColor),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MatrixCell("★", 36.dp, 48.dp, Color.Transparent, primaryColor, bold = true)
                        MatrixCell("KUNCI JAWABAN", nameColW, 48.dp, Color.Transparent, primaryColor, bold = true, alignLeft = true)
                        for (q in 1..session.questionCount) {
                            val current = session.answerKeys[q] ?: "A"
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(width = qColW, height = 48.dp)
                                    .border(0.5.dp, borderColor)
                                    .clickable {
                                        val nextIdx = (KeyChoices.indexOf(current) + 1) % KeyChoices.size
                                        val updatedKeys = session.answerKeys.toMutableMap().apply {
                                            put(q, KeyChoices[nextIdx])
                                        }
                                        onUpdate(session.copy(answerKeys = updatedKeys))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(current, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = primaryColor)
                            }
                        }
                        MatrixCell("${session.questionCount}", metricW, 48.dp, Color.Transparent, primaryColor, bold = true)
                        MatrixCell("-", metricW, 48.dp, Color.Transparent, primaryColor, bold = true)
                        MatrixCell("100", metricW, 48.dp, Color.Transparent, primaryColor, bold = true)
                        MatrixCell("KKTP ${session.kktp}", statusW, 48.dp, Color.Transparent, primaryColor, bold = true)
                        MatrixCell("Otomatis", statusW, 48.dp, Color.Transparent, primaryColor, bold = true)
                        MatrixCell("", 48.dp, 48.dp, Color.Transparent, primaryColor)
                    }

                    // Student rows
                    summary.studentResults.forEachIndexed { idx, sr ->
                        val rowBg = if (idx % 2 == 1) Color(0xFFFAF8F3) else Color.White
                        Row(
                            modifier = Modifier
                                .background(rowBg)
                                .border(0.5.dp, borderColor),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MatrixCell((idx + 1).toString(), 36.dp, 48.dp, Color.Transparent, MaterialTheme.colorScheme.onSurface)
                            MatrixCell(sr.row.studentName, nameColW, 48.dp, Color.Transparent, MaterialTheme.colorScheme.onSurface, alignLeft = true)
                            for (q in 1..session.questionCount) {
                                val current = sr.row.answers[q].orEmpty()
                                val key = session.answerKeys[q].orEmpty()
                                val cellBg = when {
                                    current.isEmpty() -> Color.Transparent
                                    current == key -> StatusReadyContainer.copy(alpha = 0.5f)
                                    else -> RemedialBg.copy(alpha = 0.6f)
                                }
                                val cellFg = if (current.isNotEmpty() && current != key) RemedialFg else MaterialTheme.colorScheme.onSurface
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(width = qColW, height = 48.dp)
                                        .background(cellBg)
                                        .border(0.5.dp, borderColor)
                                        .clickable {
                                            val nextIdx = (AnalysisChoices.indexOf(current) + 1) % AnalysisChoices.size
                                            val nextVal = AnalysisChoices[nextIdx]
                                            val nextAnswers = sr.row.answers.toMutableMap().apply {
                                                if (nextVal.isEmpty()) remove(q) else put(q, nextVal)
                                            }
                                            val nextRows = session.rows.map { r ->
                                                if (r.id == sr.row.id) r.copy(answers = nextAnswers) else r
                                            }
                                            onUpdate(session.copy(rows = nextRows))
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(current.ifEmpty { "·" }, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = cellFg)
                                }
                            }
                            MatrixCell(sr.correct.toString(), metricW, 48.dp, Color.Transparent, MaterialTheme.colorScheme.onSurface)
                            MatrixCell(sr.wrong.toString(), metricW, 48.dp, Color.Transparent, MaterialTheme.colorScheme.onSurface)
                            MatrixCell(sr.score.toString(), metricW, 48.dp, Color.Transparent, primaryColor, bold = true)
                            MatrixCell(
                                sr.statusKktp, statusW, 48.dp,
                                if (sr.isTuntas) StatusReadyContainer else RemedialBg,
                                if (sr.isTuntas) StatusReadyGreen else RemedialFg,
                                bold = true
                            )
                            val flBg = when (sr.followUp) { "PENGAYAAN" -> EnrichBg; "TUNTAS" -> StatusReadyContainer; else -> RemedialBg }
                            val flFg = when (sr.followUp) { "PENGAYAAN" -> EnrichFg; "TUNTAS" -> StatusReadyGreen; else -> RemedialFg }
                            MatrixCell(sr.followUp, statusW, 48.dp, flBg, flFg, bold = true)
                            IconButton(
                                onClick = {
                                    onUpdate(session.copy(rows = session.rows.filterNot { it.id == sr.row.id }))
                                }
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Hapus baris ${sr.row.studentName}",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Bottom Question Statistics Rows
                    val stats = summary.questionStats
                    StatRowLine("Jml Benar", session.questionCount, nameColW, qColW, borderColor) { q -> stats[q - 1].correctCount.toString() }
                    StatRowLine("Jml Salah", session.questionCount, nameColW, qColW, borderColor) { q -> stats[q - 1].wrongCount.toString() }
                    StatRowLine("Indeks Kesukaran (P)", session.questionCount, nameColW, qColW, borderColor) { q ->
                        String.format(Locale.US, "%.2f", stats[q - 1].difficultyIndexP)
                    }
                    StatRowLine("Tingkat Kesukaran", session.questionCount, nameColW, qColW, borderColor) { q -> stats[q - 1].difficultyCategory }
                    StatRowLine("Daya Pembeda (DP)", session.questionCount, nameColW, qColW, borderColor) { q ->
                        String.format(Locale.US, "%.2f", stats[q - 1].discriminationIndex)
                    }
                    StatRowLine("Mutu DP", session.questionCount, nameColW, qColW, borderColor) { q -> stats[q - 1].discriminationCategory }
                    StatRowLine("Persentase Benar", session.questionCount, nameColW, qColW, borderColor) { q -> "${stats[q - 1].percentCorrect}%" }
                    StatRowLine("Rekomendasi", session.questionCount, nameColW, qColW, borderColor, highlightReco = true) { q ->
                        when (stats[q - 1].difficultyCategory) {
                            "Sedang" -> "Pakai"
                            "Mudah" -> "Rev-M"
                            "Sukar" -> "Rev-S"
                            else -> "-"
                        }
                    }
                }
            }
        }
        item {
            OutlinedButton(
                onClick = onSaveAcceptedToBank,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analysis_save_bank_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Simpan Soal 'Dipakai' ke 5. Bank Soal")
            }
        }
        if (summary.studentCount > 0) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "Sebaran Opsi & Efektivitas Pengecoh (A/B/C/D)",
                            style = MaterialTheme.typography.titleSmall,
                            color = primaryColor
                        )
                        Text(
                            "Pengecoh dianggap efektif bila dipilih ≥ 5% siswa.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        summary.questionStats.forEach { qs ->
                            val distText = KeyChoices.joinToString("   ") { ch ->
                                val pct = qs.distractorPercents[ch] ?: 0
                                val tag = if (ch == qs.keyChoice) "*" else ""
                                "$ch$tag:$pct%"
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("No. ${qs.questionNumber} (Kunci ${qs.keyChoice})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(distText, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
        item {
            Text(
                text = "Indeks P = Benar/JS (P>0,70 Mudah • 0,31–0,70 Sedang/Pakai • P≤0,30 Sukar). DP = (Atas−Bawah)/n (≥0,70 Sangat Baik • ≥0,40 Baik • ≥0,20 Cukup • <0,20 Jelek).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun StatRowLine(
    title: String,
    questionCount: Int,
    nameColW: androidx.compose.ui.unit.Dp,
    qColW: androidx.compose.ui.unit.Dp,
    borderColor: Color,
    highlightReco: Boolean = false,
    valueForQ: (Int) -> String
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .background(Color(0xFFEEF2F8))
            .border(0.5.dp, borderColor),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MatrixCell("", 36.dp, 32.dp, Color.Transparent, Color.Transparent)
        MatrixCell(title, nameColW, 32.dp, Color.Transparent, primaryColor, bold = true, alignLeft = true)
        for (q in 1..questionCount) {
            val txt = valueForQ(q)
            val fg = when {
                highlightReco && (txt == "Rev-M" || txt == "Rev-S") -> RemedialFg
                highlightReco && txt == "Pakai" -> StatusReadyGreen
                else -> textColor
            }
            Box(
                modifier = Modifier
                    .size(width = qColW, height = 32.dp)
                    .border(0.5.dp, borderColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = txt,
                    fontSize = 10.sp,
                    fontWeight = if (highlightReco) FontWeight.Bold else FontWeight.Medium,
                    color = fg,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MatrixCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    bg: Color,
    fg: Color,
    bold: Boolean = false,
    alignLeft: Boolean = false
) {
    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .background(bg)
            .padding(horizontal = 5.dp),
        contentAlignment = if (alignLeft) Alignment.CenterStart else Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (alignLeft) TextAlign.Start else TextAlign.Center
        )
    }
}

@Composable
private fun RemedialSection(
    session: ExamAnalysisSession,
    summary: ComputedExamSummary,
    onUpdatePlan: (String, RemedialPlanEntry) -> Unit
) {
    val yellowColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = EditableFieldBg,
        unfocusedContainerColor = EditableFieldBg
    )

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Otomatis menampilkan siswa dengan Nilai < KKTP (${session.kktp}). Nilai Akhir = MAX(Nilai Awal, Nilai Remedial).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (summary.remedialRows.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StatusReadyContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (summary.studentCount == 0)
                            "Belum ada data jawaban siswa. Isi di tab Analisis PG atau simpan hasil dari tab LJK."
                        else
                            "Seluruh peserta didik telah mencapai KKTP (${session.kktp}). Tidak ada siswa remedial.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StatusReadyGreen,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(summary.remedialRows, key = { it.studentRowId }) { rr ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rr.studentName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Nilai Awal: ${rr.initialScore}  •  Nilai Akhir: ${rr.finalScore}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (rr.remark == "TUNTAS") StatusReadyContainer else RemedialBg
                            ) {
                                Text(
                                    text = rr.remark,
                                    color = if (rr.remark == "TUNTAS") StatusReadyGreen else RemedialFg,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        OutlinedTextField(
                            value = rr.plan.weakTopics,
                            onValueChange = { onUpdatePlan(rr.studentRowId, rr.plan.copy(weakTopics = it)) },
                            label = { Text("TP / Materi yang Belum Dikuasai") },
                            colors = yellowColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = rr.plan.remedialMethod,
                                onValueChange = { onUpdatePlan(rr.studentRowId, rr.plan.copy(remedialMethod = it)) },
                                label = { Text("Bentuk Remedial") },
                                placeholder = { Text("Tutor / Bimbingan") },
                                colors = yellowColors,
                                modifier = Modifier.weight(1.4f)
                            )
                            OutlinedTextField(
                                value = rr.plan.remedialScore?.toString().orEmpty(),
                                onValueChange = { raw ->
                                    val digits = raw.filter(Char::isDigit).take(3)
                                    val parsed = if (digits.isEmpty()) null else digits.toInt().coerceIn(0, 100)
                                    onUpdatePlan(rr.studentRowId, rr.plan.copy(remedialScore = parsed))
                                },
                                label = { Text("Nilai Rem.") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                colors = yellowColors,
                                modifier = Modifier.weight(0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EnrichmentSection(
    session: ExamAnalysisSession,
    summary: ComputedExamSummary,
    onUpdatePlan: (String, EnrichmentPlanEntry) -> Unit
) {
    val yellowColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = EditableFieldBg,
        unfocusedContainerColor = EditableFieldBg
    )

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Otomatis menampilkan siswa dengan Nilai ≥ Batas Pengayaan (${session.enrichmentMin}).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (summary.enrichmentRows.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (summary.studentCount == 0)
                            "Belum ada data jawaban siswa. Isi di tab Analisis PG atau simpan hasil dari tab LJK."
                        else
                            "Belum ada siswa mencapai Batas Pengayaan (${session.enrichmentMin}).",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(summary.enrichmentRows, key = { it.studentRowId }) { er ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(er.studentName, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Surface(shape = RoundedCornerShape(8.dp), color = EnrichBg) {
                                Text(
                                    text = "Nilai ${er.score}",
                                    color = EnrichFg,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        OutlinedTextField(
                            value = er.plan.activityType,
                            onValueChange = { onUpdatePlan(er.studentRowId, er.plan.copy(activityType = it)) },
                            label = { Text("Bentuk Kegiatan (Proyek / HOTS / Tutor Sebaya)") },
                            colors = yellowColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = er.plan.productOutput,
                            onValueChange = { onUpdatePlan(er.studentRowId, er.plan.copy(productOutput = it)) },
                            label = { Text("Produk / Hasil Pengayaan") },
                            colors = yellowColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = er.plan.teacherNote,
                            onValueChange = { onUpdatePlan(er.studentRowId, er.plan.copy(teacherNote = it)) },
                            label = { Text("Catatan / Apresiasi Guru") },
                            colors = yellowColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
