package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ContactMail
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Grading
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.CsvHelper
import com.example.data.ActiveSemesterOptions
import com.example.data.AssessmentRecord
import com.example.data.AssessmentType
import com.example.data.AttendanceStatus
import com.example.data.GradeLevels
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.data.defaultClassGroupForGrade
import com.example.data.scorePredicate
import com.example.print.PrintDocumentGenerator
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GradeBadge
import java.util.Locale

@Composable
fun NilaiScreen(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    assessments: List<AssessmentRecord>,
    onSaveStudent: (StudentRecord, () -> Unit) -> Unit,
    onDeleteStudent: (String) -> Unit,
    onImportStudents: (List<StudentRecord>) -> Unit,
    onSaveAssessment: (AssessmentRecord, () -> Unit) -> Unit,
    onDeleteAssessment: (String) -> Unit,
    onNotify: (String) -> Unit,
    pendingSubTab: Int? = null,
    pendingAction: String? = null,
    onNavigationConsumed: () -> Unit = {},
    devices: List<com.example.data.TeachingDevice> = emptyList(),
    journals: List<com.example.data.TeachingJournal> = emptyList(),
    onOpenJurnal: () -> Unit = {}
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Nilai, 1 = Siswa, 2 = LJK, 3 = Analisis, 4 = Rapor
    var gradeFilter by remember { mutableIntStateOf(0) }
    var analysisRefreshKey by remember { mutableIntStateOf(0) }

    var editingStudent by remember { mutableStateOf<StudentRecord?>(null) }
    var editingAssessment by remember { mutableStateOf<AssessmentRecord?>(null) }
    var pendingDeleteStudent by remember { mutableStateOf<StudentRecord?>(null) }
    var pendingDeleteAssessment by remember { mutableStateOf<AssessmentRecord?>(null) }
    var showEssaySheet by remember { mutableStateOf(false) }
    var showAnalyticsSheet by remember { mutableStateOf(false) }
    var showGraduateSheet by remember { mutableStateOf(false) }
    var showReportWeightSheet by remember { mutableStateOf(false) }
    var showRubricSheet by remember { mutableStateOf(false) }
    var showCertificateSheet by remember { mutableStateOf(false) }
    var showTrendSheet by remember { mutableStateOf(false) }
    var showParentSheet by remember { mutableStateOf(false) }
    var showLiteracySheet by remember { mutableStateOf(false) }
    var showSpinnerSheet by remember { mutableStateOf(false) }
    var showSeatingSheet by remember { mutableStateOf(false) }
    var showAttendanceSheet by remember { mutableStateOf(false) }
    var showCounselingSheet by remember { mutableStateOf(false) }
    var showTaskSheet by remember { mutableStateOf(false) }
    var showTimerDialog by remember { mutableStateOf(false) }
    var showERaporSheet by remember { mutableStateOf(false) }
    var showScoreboardSheet by remember { mutableStateOf(false) }
    var showMeetingSheet by remember { mutableStateOf(false) }
    var showHeatmapSheet by remember { mutableStateOf(false) }
    var showAnbkSheet by remember { mutableStateOf(false) }
    var showMadingSheet by remember { mutableStateOf(false) }
    var showQrSheet by remember { mutableStateOf(false) }
    var showJpProgressSheet by remember { mutableStateOf(false) }
    var showLiterarySheet by remember { mutableStateOf(false) }
    var showExtraPeerSheet by remember { mutableStateOf(false) }
    var showLetterSheet by remember { mutableStateOf(false) }
    var showKoreksiLjkEmbedded by remember { mutableStateOf(false) }
    var showLjkTemplateSheet by remember { mutableStateOf(false) }
    var showProjectAgendaSheet by remember { mutableStateOf(false) }
    var showPortfolioSheet by remember { mutableStateOf(false) }
    var showExamRoomSheet by remember { mutableStateOf(false) }
    var showAchievementSheet by remember { mutableStateOf(false) }
    var showKktpRtlSheet by remember { mutableStateOf(false) }
    var showAllToolsSheet by remember { mutableStateOf(false) }

    LaunchedEffect(pendingSubTab, pendingAction) {
        if (pendingSubTab != null || pendingAction != null) {
            pendingSubTab?.let { target ->
                if (target == 3) analysisRefreshKey += 1
                activeTab = target.coerceIn(0, 4)
            }
            when (pendingAction) {
                "tasks" -> showTaskSheet = true
                "scoreboard" -> showScoreboardSheet = true
                "meeting" -> showMeetingSheet = true
                "gls" -> showLiteracySheet = true
                "counseling" -> showCounselingSheet = true
                "heatmap" -> showHeatmapSheet = true
            }
            onNavigationConsumed()
        }
    }

    val filteredStudents = remember(students, gradeFilter) {
        if (gradeFilter == 0) students else students.filter { it.grade == gradeFilter }
    }
    val filteredAssessments = remember(assessments, gradeFilter) {
        if (gradeFilter == 0) assessments else assessments.filter { it.grade == gradeFilter }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            try {
                val csv = CsvHelper.exportAssessmentsCsv(filteredAssessments)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csv.toByteArray(Charsets.UTF_8))
                }
                onNotify("Rekap nilai berhasil diekspor ke CSV.")
            } catch (e: Exception) {
                onNotify("Gagal mengekspor CSV: ${e.localizedMessage ?: "terjadi kesalahan"}")
            }
        }
    }

    val importCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                val parsed = CsvHelper.parseStudentsCsv(content, fallbackGrade = if (gradeFilter in GradeLevels) gradeFilter else 7)
                if (parsed.isEmpty()) {
                    onNotify("File CSV kosong atau format kolom belum sesuai (Nama, NISN, JK, Kelas, Rombel).")
                } else {
                    onImportStudents(parsed)
                }
            } catch (e: Exception) {
                onNotify("Gagal membaca file CSV: ${e.localizedMessage ?: "terjadi kesalahan"}")
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (activeTab == 0 || activeTab == 1) {
                FloatingActionButton(
                    onClick = {
                        val g = if (gradeFilter in GradeLevels) gradeFilter else 7
                        if (activeTab == 0) {
                            if (students.isEmpty()) {
                                onNotify("Tambahkan daftar siswa terlebih dahulu di tab Siswa.")
                                activeTab = 1
                                editingStudent = StudentRecord(grade = g, classGroup = defaultClassGroupForGrade(g))
                            } else {
                                val first = filteredStudents.firstOrNull() ?: students.first()
                                editingAssessment = AssessmentRecord(
                                    studentId = first.id,
                                    studentName = first.fullName,
                                    grade = first.grade,
                                    classGroup = first.classGroup,
                                    semester = profile?.semester ?: "Genap",
                                    score = 80
                                )
                            }
                        } else {
                            editingStudent = StudentRecord(grade = g, classGroup = defaultClassGroupForGrade(g))
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("nilai_fab")
                ) {
                    Icon(
                        imageVector = if (activeTab == 0) Icons.Rounded.Add else Icons.Rounded.PersonAdd,
                        contentDescription = if (activeTab == 0) "Input nilai siswa" else "Tambah siswa"
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(
                selectedTabIndex = activeTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Nilai", maxLines = 1, softWrap = false, fontSize = androidx.compose.ui.unit.TextUnit(12f, androidx.compose.ui.unit.TextUnitType.Sp), fontWeight = if (activeTab == 0) FontWeight.Bold else FontWeight.Medium) },
                    modifier = Modifier.testTag("nilai_tab_rekap")
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Siswa", maxLines = 1, softWrap = false, fontSize = androidx.compose.ui.unit.TextUnit(12f, androidx.compose.ui.unit.TextUnitType.Sp), fontWeight = if (activeTab == 1) FontWeight.Bold else FontWeight.Medium) },
                    modifier = Modifier.testTag("nilai_tab_siswa")
                )
                Tab(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    text = { Text("LJK", maxLines = 1, softWrap = false, fontSize = androidx.compose.ui.unit.TextUnit(12f, androidx.compose.ui.unit.TextUnitType.Sp), fontWeight = if (activeTab == 2) FontWeight.Bold else FontWeight.Medium) },
                    modifier = Modifier.testTag("nilai_tab_ljk")
                )
                Tab(
                    selected = activeTab == 3,
                    onClick = {
                        analysisRefreshKey += 1
                        activeTab = 3
                    },
                    text = { Text("Analisis", maxLines = 1, softWrap = false, fontSize = androidx.compose.ui.unit.TextUnit(11.5f, androidx.compose.ui.unit.TextUnitType.Sp), fontWeight = if (activeTab == 3) FontWeight.Bold else FontWeight.Medium) },
                    modifier = Modifier.testTag("nilai_tab_analisis")
                )
                Tab(
                    selected = activeTab == 4,
                    onClick = { activeTab = 4 },
                    text = { Text("Rapor", maxLines = 1, softWrap = false, fontSize = androidx.compose.ui.unit.TextUnit(12f, androidx.compose.ui.unit.TextUnitType.Sp), fontWeight = if (activeTab == 4) FontWeight.Bold else FontWeight.Medium) },
                    modifier = Modifier.testTag("nilai_tab_rapor")
                )
            }

            if (activeTab == 0 || activeTab == 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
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
                }
            }

            when (activeTab) {
                0 -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showAllToolsSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_all_nilai_tools_button")
                        ) {
                            Icon(Icons.Rounded.Apps, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Semua Alat", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showHeatmapSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_heatmap_button")
                        ) {
                            Icon(Icons.Rounded.GridOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Heatmap", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showEssaySheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_essay_ai_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Esai AI", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showAnalyticsSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_progress_chart_button")
                        ) {
                            Icon(Icons.Rounded.BarChart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Grafik", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showGraduateSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_8_dimensi_button")
                        ) {
                            Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("8 Dimensi", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showReportWeightSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_report_weight_button")
                        ) {
                            Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Bobot Rapor", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showRubricSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_rubric_button")
                        ) {
                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Rubrik", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showCertificateSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_certificate_button")
                        ) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Piagam", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showTrendSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_semester_trend_button")
                        ) {
                            Icon(Icons.Rounded.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Tren", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showParentSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_parent_report_button")
                        ) {
                            Icon(Icons.Rounded.ContactMail, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Ortu", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showLiteracySheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_gls_literacy_button")
                        ) {
                            Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("GLS", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showSpinnerSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_spinner_group_button")
                        ) {
                            Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Spinner", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showSeatingSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_seating_chart_button")
                        ) {
                            Icon(Icons.Rounded.EventSeat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Denah", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showAttendanceSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_daily_attendance_button")
                        ) {
                            Icon(Icons.Rounded.Checklist, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Presensi", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showCounselingSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_counseling_log_button")
                        ) {
                            Icon(Icons.Rounded.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Konseling", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showTaskSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_task_checklist_button")
                        ) {
                            Icon(Icons.Rounded.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Cek Tugas", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showTimerDialog = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_class_timer_button")
                        ) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Timer", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showERaporSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_erapor_export_button")
                        ) {
                            Icon(Icons.Rounded.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("e-Rapor", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showScoreboardSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_scoreboard_button")
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Skor Kuis", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showMeetingSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("open_parent_meeting_button")
                        ) {
                            Icon(Icons.Rounded.Handshake, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("TTD Wali", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                exportCsvLauncher.launch("rekap-nilai-siadmin-bi-smp.csv")
                            },
                            enabled = filteredAssessments.isNotEmpty(),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("export_csv_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("CSV", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val label = if (gradeFilter == 0) "SEMUA KELAS (VII–IX)" else "KELAS $gradeFilter"
                                PrintDocumentGenerator.printAssessments(context, profile, filteredAssessments, label)
                                onNotify("Menyiapkan cetak rekap nilai PDF...")
                            },
                            enabled = filteredAssessments.isNotEmpty(),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("print_assessments_button")
                        ) {
                            Icon(Icons.Rounded.Print, contentDescription = "Cetak nilai", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("PDF", maxLines = 1)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (filteredAssessments.isEmpty()) {
                            item {
                                EmptyStateView(
                                    icon = Icons.Rounded.Grading,
                                    title = "Belum Ada Catatan Nilai",
                                    description = "Tambahkan siswa atau impor CSV, lalu input nilai manual atau gunakan tab Koreksi LJK.",
                                    primaryActionLabel = if (students.isEmpty()) "Tambah Siswa" else "Input Nilai Pertama",
                                    onPrimaryAction = {
                                        val g = if (gradeFilter in GradeLevels) gradeFilter else 7
                                        if (students.isEmpty()) {
                                            activeTab = 1
                                            editingStudent = StudentRecord(grade = g, classGroup = defaultClassGroupForGrade(g))
                                        } else {
                                            val first = filteredStudents.firstOrNull() ?: students.first()
                                            editingAssessment = AssessmentRecord(
                                                studentId = first.id,
                                                studentName = first.fullName,
                                                grade = first.grade,
                                                classGroup = first.classGroup,
                                                semester = profile?.semester ?: "Genap",
                                                score = 80
                                            )
                                        }
                                    }
                                )
                            }
                        } else {
                            item {
                                val avg = filteredAssessments.map { it.score }.average()
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Rata-rata Nilai", style = MaterialTheme.typography.labelMedium)
                                            Text(scorePredicate(avg), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                        Text(
                                            text = String.format(Locale("id", "ID"), "%.1f", avg),
                                            style = MaterialTheme.typography.headlineLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                            items(filteredAssessments, key = { it.id }) { rec ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Column(
                                                verticalArrangement = Arrangement.Center,
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = rec.score.toString(),
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                                Text(
                                                    text = AttendanceStatus.fromRaw(rec.attendanceStatus).shortCode,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(rec.studentName, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = "${rec.assessmentType}: ${rec.title}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "${rec.classGroup} • ${rec.semester} • ${rec.attendanceStatus}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { editingAssessment = rec }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Edit nilai", modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { pendingDeleteAssessment = rec }) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = "Hapus nilai",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                importCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain"))
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("import_csv_students_button")
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Impor CSV", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showSpinnerSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("siswa_spinner_button")
                        ) {
                            Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Spinner & Kelompok", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showSeatingSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("siswa_seating_button")
                        ) {
                            Icon(Icons.Rounded.EventSeat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Denah Duduk", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showAttendanceSheet = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("siswa_attendance_button")
                        ) {
                            Icon(Icons.Rounded.Checklist, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Presensi", maxLines = 1)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (filteredStudents.isEmpty()) {
                            item {
                                EmptyStateView(
                                    icon = Icons.Rounded.Groups,
                                    title = "Daftar Siswa Kosong",
                                    description = "Tambahkan nama siswa per rombel (VII-A, VIII-A, IX-A) atau impor massal dari file CSV.",
                                    primaryActionLabel = "Tambah Siswa Pertama",
                                    onPrimaryAction = {
                                        val g = if (gradeFilter in GradeLevels) gradeFilter else 7
                                        editingStudent = StudentRecord(grade = g, classGroup = defaultClassGroupForGrade(g))
                                    }
                                )
                            }
                        } else {
                            items(filteredStudents, key = { it.id }) { st ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        GradeBadge(grade = st.grade)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(st.fullName, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = "${st.classGroup} • ${if (st.gender == "P") "Perempuan" else "Laki-laki"}" +
                                                    if (st.nisn.isNotBlank()) " • NISN: ${st.nisn}" else "",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { editingStudent = st }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Edit siswa", modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { pendingDeleteStudent = st }) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = "Hapus siswa",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    LjkGraderPane(
                        profile = profile,
                        students = filteredStudents.ifEmpty { students },
                        onSaveAssessment = onSaveAssessment,
                        onAddFirstStudent = {
                            activeTab = 1
                            editingStudent = StudentRecord(grade = 7, classGroup = "VII-A")
                        },
                        onOpenAnalysisTab = {
                            analysisRefreshKey += 1
                            activeTab = 3
                        },
                        onNotify = onNotify,
                        onOpenPrecisionLjk = { showKoreksiLjkEmbedded = true }
                    )
                }

                3 -> {
                    ExamAnalysisPane(
                        profile = profile,
                        students = students,
                        refreshKey = analysisRefreshKey,
                        onNotify = onNotify
                    )
                }

                4 -> {
                    RaporDeskripsiPane(
                        profile = profile,
                        students = students,
                        assessments = assessments,
                        onOpenNilaiTab = { activeTab = 0 },
                        onNotify = onNotify
                    )
                }
            }
        }
    }

    if (editingStudent != null) {
        StudentEditorSheet(
            initial = editingStudent!!,
            onDismiss = { editingStudent = null },
            onSave = { updated -> onSaveStudent(updated) { editingStudent = null } }
        )
    }

    if (editingAssessment != null) {
        AssessmentEditorSheet(
            initial = editingAssessment!!,
            students = students,
            onDismiss = { editingAssessment = null },
            onSave = { updated -> onSaveAssessment(updated) { editingAssessment = null } }
        )
    }

    if (pendingDeleteStudent != null) {
        ConfirmDeleteDialog(
            title = "Hapus Data Siswa?",
            message = "Siswa \"${pendingDeleteStudent!!.fullName}\" akan dihapus dari daftar rombel.",
            onConfirm = {
                onDeleteStudent(pendingDeleteStudent!!.id)
                pendingDeleteStudent = null
            },
            onDismiss = { pendingDeleteStudent = null }
        )
    }

    if (pendingDeleteAssessment != null) {
        ConfirmDeleteDialog(
            title = "Hapus Catatan Nilai?",
            message = "Nilai \"${pendingDeleteAssessment!!.title}\" milik ${pendingDeleteAssessment!!.studentName} akan dihapus.",
            onConfirm = {
                onDeleteAssessment(pendingDeleteAssessment!!.id)
                pendingDeleteAssessment = null
            },
            onDismiss = { pendingDeleteAssessment = null }
        )
    }

    if (showEssaySheet) {
        EssayGraderSheet(
            profile = profile,
            students = filteredStudents.ifEmpty { students },
            onSaveAssessment = onSaveAssessment,
            onDismiss = { showEssaySheet = false },
            onNotify = onNotify
        )
    }

    if (showAnalyticsSheet) {
        ProgressAnalyticsSheet(
            assessments = filteredAssessments,
            kktp = 75,
            onDismiss = { showAnalyticsSheet = false }
        )
    }

    if (showGraduateSheet) {
        GraduateProfileSheet(
            profile = profile,
            students = filteredStudents.ifEmpty { students },
            onDismiss = { showGraduateSheet = false },
            onNotify = onNotify
        )
    }

    if (showReportWeightSheet) {
        ReportWeightSheet(
            profile = profile,
            students = filteredStudents.ifEmpty { students },
            assessments = filteredAssessments.ifEmpty { assessments },
            onDismiss = { showReportWeightSheet = false },
            onNotify = onNotify
        )
    }

    if (showRubricSheet) {
        PerformanceRubricSheet(
            profile = profile,
            students = filteredStudents.ifEmpty { students },
            onDismiss = { showRubricSheet = false },
            onNotify = onNotify
        )
    }

    if (showCertificateSheet) {
        CertificateSheet(
            profile = profile,
            students = filteredStudents.ifEmpty { students },
            onDismiss = { showCertificateSheet = false },
            onNotify = onNotify
        )
    }

    if (showTrendSheet) {
        SemesterTrendSheet(
            profile = profile,
            assessments = assessments,
            onDismiss = { showTrendSheet = false },
            onNotify = onNotify
        )
    }

    if (showParentSheet) {
        ParentReportSheet(
            profile = profile,
            students = filteredStudents.ifEmpty { students },
            assessments = assessments,
            onDismiss = { showParentSheet = false },
            onNotify = onNotify
        )
    }

    if (showLiteracySheet) {
        LiteracyLogSheet(
            profile = profile,
            students = filteredStudents.ifEmpty { students },
            onDismiss = { showLiteracySheet = false },
            onNotify = onNotify
        )
    }

    if (showSpinnerSheet) {
        SpinnerGroupSheet(
            profile = profile,
            students = students,
            onDismiss = { showSpinnerSheet = false },
            onNotify = onNotify
        )
    }

    if (showSeatingSheet) {
        SeatingChartSheet(
            profile = profile,
            students = students,
            onDismiss = { showSeatingSheet = false },
            onNotify = onNotify
        )
    }

    if (showAttendanceSheet) {
        DailyAttendanceSheet(
            profile = profile,
            students = students,
            onDismiss = { showAttendanceSheet = false },
            onNotify = onNotify
        )
    }

    if (showCounselingSheet) {
        CounselingLogSheet(
            profile = profile,
            students = students,
            onDismiss = { showCounselingSheet = false },
            onNotify = onNotify
        )
    }

    if (showTaskSheet) {
        TaskChecklistSheet(
            profile = profile,
            students = students,
            onDismiss = { showTaskSheet = false },
            onNotify = onNotify
        )
    }

    if (showTimerDialog) {
        ClassTimerDialog(
            onDismiss = { showTimerDialog = false }
        )
    }

    if (showERaporSheet) {
        ERaporExportSheet(
            profile = profile,
            students = students,
            assessments = assessments,
            onDismiss = { showERaporSheet = false },
            onNotify = onNotify
        )
    }

    if (showScoreboardSheet) {
        QuizScoreboardSheet(
            profile = profile,
            onDismiss = { showScoreboardSheet = false },
            onNotify = onNotify
        )
    }

    if (showMeetingSheet) {
        ParentMeetingSheet(
            profile = profile,
            students = students,
            onDismiss = { showMeetingSheet = false },
            onNotify = onNotify
        )
    }

    if (showHeatmapSheet) {
        MasteryHeatmapSheet(
            profile = profile,
            students = students,
            assessments = assessments,
            onDismiss = { showHeatmapSheet = false },
            onNotify = onNotify
        )
    }

    if (showAnbkSheet) {
        AnbkTryoutSheet(
            profile = profile,
            onDismiss = { showAnbkSheet = false },
            onNotify = onNotify
        )
    }

    if (showMadingSheet) {
        MadingPortfolioSheet(
            profile = profile,
            onDismiss = { showMadingSheet = false },
            onNotify = onNotify
        )
    }

    if (showQrSheet) {
        QrAttendanceSheet(
            profile = profile,
            students = students,
            onDismiss = { showQrSheet = false },
            onNotify = onNotify
        )
    }

    if (showJpProgressSheet) {
        JpProgressDashboardSheet(
            profile = profile,
            devices = devices,
            journals = journals,
            onOpenJurnal = {
                showJpProgressSheet = false
                onOpenJurnal()
            },
            onDismiss = { showJpProgressSheet = false },
            onNotify = onNotify
        )
    }

    if (showLiterarySheet) {
        LiteraryFigureSheet(
            profile = profile,
            onDismiss = { showLiterarySheet = false },
            onNotify = onNotify
        )
    }

    if (showExtraPeerSheet) {
        ExtraPeerAssessmentSheet(
            profile = profile,
            students = students,
            onDismiss = { showExtraPeerSheet = false },
            onNotify = onNotify
        )
    }

    if (showLetterSheet) {
        OfficialLetterSheet(
            profile = profile,
            students = students,
            onDismiss = { showLetterSheet = false },
            onNotify = onNotify
        )
    }

    if (showKoreksiLjkEmbedded) {
        KoreksiLjkEmbeddedSheet(
            profile = profile,
            onDismiss = { showKoreksiLjkEmbedded = false },
            onNotify = onNotify,
            existingAssessments = assessments,
            students = students,
            onSaveAssessment = onSaveAssessment
        )
    }

    if (showLjkTemplateSheet) {
        LjkTemplateSheet(
            profile = profile,
            onDismiss = { showLjkTemplateSheet = false },
            onNotify = onNotify
        )
    }

    if (showProjectAgendaSheet) {
        ProjectAgendaSheet(
            profile = profile,
            onDismiss = { showProjectAgendaSheet = false },
            onNotify = onNotify
        )
    }

    if (showPortfolioSheet) {
        StudentPortfolioSheet(
            profile = profile,
            students = students,
            assessments = assessments,
            onDismiss = { showPortfolioSheet = false },
            onNotify = onNotify
        )
    }

    if (showExamRoomSheet) {
        ExamSeatingRoomSheet(
            profile = profile,
            students = students,
            onDismiss = { showExamRoomSheet = false },
            onNotify = onNotify
        )
    }

    if (showAchievementSheet) {
        AchievementSheet(
            profile = profile,
            onDismiss = { showAchievementSheet = false },
            onNotify = onNotify
        )
    }

    if (showKktpRtlSheet) {
        KktpRtlSheet(
            profile = profile,
            assessments = assessments,
            onDismiss = { showKktpRtlSheet = false },
            onNotify = onNotify
        )
    }

    if (showAllToolsSheet) {
        NilaiAllToolsSheet(
            onDismiss = { showAllToolsSheet = false },
            onSelectTool = { key ->
                showAllToolsSheet = false
                when (key) {
                    "ljk_presisi" -> showKoreksiLjkEmbedded = true
                    "ljk_template" -> showLjkTemplateSheet = true
                    "agenda_proyek" -> showProjectAgendaSheet = true
                    "portofolio_siswa" -> showPortfolioSheet = true
                    "label_meja" -> showExamRoomSheet = true
                    "prestasi_bi" -> showAchievementSheet = true
                    "kktp_rtl" -> showKktpRtlSheet = true
                    "heatmap" -> showHeatmapSheet = true
                    "jp_progress" -> showJpProgressSheet = true
                    "anbk" -> showAnbkSheet = true
                    "majas" -> showLiterarySheet = true
                    "ekskul_peer" -> showExtraPeerSheet = true
                    "surat_resmi" -> showLetterSheet = true
                    "mading" -> showMadingSheet = true
                    "qr" -> showQrSheet = true
                    "essay" -> showEssaySheet = true
                    "analytics" -> showAnalyticsSheet = true
                    "dimensi" -> showGraduateSheet = true
                    "bobot" -> showReportWeightSheet = true
                    "rubrik" -> showRubricSheet = true
                    "piagam" -> showCertificateSheet = true
                    "tren" -> showTrendSheet = true
                    "ortu" -> showParentSheet = true
                    "gls" -> showLiteracySheet = true
                    "spinner" -> showSpinnerSheet = true
                    "denah" -> showSeatingSheet = true
                    "presensi" -> showAttendanceSheet = true
                    "konseling" -> showCounselingSheet = true
                    "tugas" -> showTaskSheet = true
                    "timer" -> showTimerDialog = true
                    "erapor" -> showERaporSheet = true
                    "skor" -> showScoreboardSheet = true
                    "meeting" -> showMeetingSheet = true
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NilaiAllToolsSheet(
    onDismiss: () -> Unit,
    onSelectTool: (String) -> Unit
) {
    val sections = remember {
        listOf(
            "Penilaian & Rapor" to listOf(
                Triple("ljk_presisi", "Koreksi LJK Presisi", "Mesin LJK by Ilyas + impor ke cloud"),
                Triple("ljk_template", "Template LJK BI", "PG 20/30/40 + Uraian (A4/F4 PDF)"),
                Triple("portofolio_siswa", "Portofolio Semester", "1-klik bundel PDF per siswa"),
                Triple("agenda_proyek", "Agenda Proyek BI", "Tenggat tugas rombel + papan PDF"),
                Triple("kktp_rtl", "Analisis KKTP & RTL AI", "Peta remedial/pengayaan + RTL PDF"),
                Triple("heatmap", "Heatmap TP / Rombel", "Peta panas ketuntasan per materi"),
                Triple("jp_progress", "Progres Prota/Promes", "Realisasi JP jurnal vs target"),
                Triple("anbk", "Tryout ANBK HOTS", "Stimulus panjang, timer & PDF"),
                Triple("erapor", "Ekspor e-Rapor", "CSV/Excel & PDF Landscape"),
                Triple("bobot", "Bobot Nilai Rapor", "Hitung NA & cetak leger"),
                Triple("essay", "Koreksi Esai AI", "Foto tulisan + EYD V"),
                Triple("rubrik", "Rubrik Unjuk Kerja", "Pidato, diskusi & drama"),
                Triple("analytics", "Grafik Progres", "Diagram batang & kehadiran"),
                Triple("tren", "Tren Semester", "Ganjil vs Genap & 8 Dimensi")
            ),
            "Aktivitas & Kelas" to listOf(
                Triple("label_meja", "Label Meja & Denah", "12 kartu/hal. A4 + denah pengawas"),
                Triple("qr", "Kartu QR & Pindai", "Presensi & validasi ruang ujian"),
                Triple("spinner", "Spinner & Kelompok", "Acak nama & bagi kelompok"),
                Triple("skor", "Papan Skor Kuis", "Poin kelompok live + PDF"),
                Triple("denah", "Denah Duduk", "Acak/tukar kursi & cetak"),
                Triple("presensi", "Presensi Harian", "Input H/S/I/A & rekap bulanan"),
                Triple("tugas", "Cek Kelengkapan Tugas", "LKPD, proyek & remedi"),
                Triple("timer", "Timer Kelas", "Hitung mundur kuis/ujian")
            ),
            "Karakter, Literasi & Wali Murid" to listOf(
                Triple("prestasi_bi", "Rekap Prestasi BI", "Juara lomba + foto piagam PDF"),
                Triple("majas", "Majas, Idiom & Peribahasa", "Koleksi tematik + kuis kilat"),
                Triple("ekskul_peer", "Ekskul & Peer Assessment", "Nilai ekskul & antar-teman"),
                Triple("surat_resmi", "Surat Resmi Siswa PDF", "Aktif, lomba & dispensasi"),
                Triple("mading", "Portofolio Mading", "Karya siswa & piagam penulis"),
                Triple("dimensi", "8 Dimensi Lulusan", "Observasi Kemendikdasmen"),
                Triple("piagam", "Piagam Apresiasi", "Sertifikat emas Landscape A4"),
                Triple("gls", "Jurnal Literasi (GLS)", "Bintang baca siswa"),
                Triple("konseling", "Konseling & Apresiasi", "Catatan kedisiplinan"),
                Triple("ortu", "Laporan Perkembangan", "Surat & ringkasan ortu"),
                Triple("meeting", "TTD Wali Murid", "Berita acara + tanda tangan")
            )
        )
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
            Text("Semua Alat Nilai & Kelas", style = MaterialTheme.typography.headlineSmall)
            sections.forEach { (heading, itemsList) ->
                Text(heading, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                itemsList.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { (key, title, sub) ->
                            Surface(
                                onClick = { onSelectTool(key) },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                                    Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudentEditorSheet(
    initial: StudentRecord,
    onDismiss: () -> Unit,
    onSave: (StudentRecord) -> Unit
) {
    var fullName by remember { mutableStateOf(initial.fullName) }
    var nisn by remember { mutableStateOf(initial.nisn) }
    var gender by remember { mutableStateOf(initial.gender) }
    var grade by remember { mutableIntStateOf(initial.grade) }
    var classGroup by remember { mutableStateOf(initial.classGroup) }
    var nameError by remember { mutableStateOf(false) }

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
                text = if (initial.id.isBlank()) "Tambah Siswa" else "Edit Data Siswa",
                style = MaterialTheme.typography.headlineSmall
            )
            OutlinedTextField(
                value = fullName,
                onValueChange = {
                    fullName = it
                    if (nameError && it.isNotBlank()) nameError = false
                },
                label = { Text("Nama Lengkap Siswa *") },
                isError = nameError,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("student_name_input")
            )
            OutlinedTextField(
                value = nisn,
                onValueChange = { nisn = it },
                label = { Text("NIS / NISN") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = gender == "L", onClick = { gender = "L" }, label = { Text("Laki-laki") })
                FilterChip(selected = gender == "P", onClick = { gender = "P" }, label = { Text("Perempuan") })
            }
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
            OutlinedTextField(
                value = classGroup,
                onValueChange = { classGroup = it },
                label = { Text("Rombel (mis. VII-A)") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Batal") }
                Button(
                    onClick = {
                        if (fullName.isBlank()) {
                            nameError = true
                            return@Button
                        }
                        onSave(
                            initial.copy(
                                fullName = fullName,
                                nisn = nisn,
                                gender = gender,
                                grade = grade,
                                classGroup = classGroup.ifBlank { defaultClassGroupForGrade(grade) }
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_student_button")
                ) {
                    Text("Simpan Siswa")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AssessmentEditorSheet(
    initial: AssessmentRecord,
    students: List<StudentRecord>,
    onDismiss: () -> Unit,
    onSave: (AssessmentRecord) -> Unit
) {
    var selectedStudentId by remember { mutableStateOf(initial.studentId) }
    var studentName by remember { mutableStateOf(initial.studentName) }
    var grade by remember { mutableIntStateOf(initial.grade) }
    var classGroup by remember { mutableStateOf(initial.classGroup) }
    var semester by remember { mutableStateOf(initial.semester) }
    var type by remember { mutableStateOf(initial.assessmentType) }
    var title by remember { mutableStateOf(initial.title) }
    var scoreText by remember { mutableStateOf(initial.score.toString()) }
    var attendance by remember { mutableStateOf(initial.attendanceStatus) }
    var notes by remember { mutableStateOf(initial.notes) }
    var titleError by remember { mutableStateOf(false) }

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
                text = if (initial.id.isBlank()) "Input Nilai & Kehadiran" else "Edit Nilai & Kehadiran",
                style = MaterialTheme.typography.headlineSmall
            )

            Text("Pilih Siswa", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                students.forEach { st ->
                    FilterChip(
                        selected = selectedStudentId == st.id,
                        onClick = {
                            selectedStudentId = st.id
                            studentName = st.fullName
                            grade = st.grade
                            classGroup = st.classGroup
                        },
                        label = { Text("${st.fullName} (${st.classGroup})") }
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssessmentType.entries.forEach { t ->
                    FilterChip(selected = type == t.name, onClick = { type = t.name }, label = { Text(t.label) })
                }
                ActiveSemesterOptions.forEach { s ->
                    FilterChip(selected = semester == s, onClick = { semester = s }, label = { Text(s) })
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (titleError && it.isNotBlank()) titleError = false
                },
                label = { Text("Judul Tugas / Lingkup Materi *") },
                isError = titleError,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("assessment_title_input")
            )

            OutlinedTextField(
                value = scoreText,
                onValueChange = { scoreText = it.filter(Char::isDigit).take(3) },
                label = { Text("Nilai (0–100)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Status Kehadiran", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AttendanceStatus.entries.forEach { st ->
                    FilterChip(
                        selected = attendance == st.name,
                        onClick = { attendance = st.name },
                        label = { Text(st.label) }
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Catatan Guru") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Batal") }
                Button(
                    onClick = {
                        if (title.isBlank()) {
                            titleError = true
                            return@Button
                        }
                        onSave(
                            initial.copy(
                                studentId = selectedStudentId,
                                studentName = studentName,
                                grade = grade,
                                classGroup = classGroup,
                                semester = semester,
                                assessmentType = type,
                                title = title,
                                score = (scoreText.toIntOrNull() ?: 0).coerceIn(0, 100),
                                attendanceStatus = attendance,
                                notes = notes
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_assessment_button")
                ) {
                    Text("Simpan Nilai")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
