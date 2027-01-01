package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Grading
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.GroupWork
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AppMetadata
import com.example.core.DateTimeUtil
import com.example.core.ExamCountdownStore
import com.example.core.ImportedPdfStore
import com.example.data.AssessmentRecord
import com.example.data.GradeLevels
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.data.TeachingDevice
import com.example.data.TeachingJournal
import com.example.data.gradeRoman
import com.example.print.PrintDocumentGenerator
import com.example.ui.components.GradeBadge
import com.example.ui.components.StatMetricCard
import com.example.ui.theme.InkBlue
import com.example.ui.theme.InkBlueDeep

@Composable
fun HomeScreen(
    teacherEmail: String?,
    profile: TeacherProfile?,
    devices: List<TeachingDevice>,
    journals: List<TeachingJournal>,
    students: List<StudentRecord>,
    assessments: List<AssessmentRecord>,
    onOpenGradePerangkat: (Int) -> Unit,
    onOpenJurnal: () -> Unit,
    onOpenNilai: () -> Unit,
    onOpenProfileSettings: () -> Unit,
    onSeedAllPrompt: (Int) -> Unit,
    onNotify: (String) -> Unit,
    onSaveAssessment: (AssessmentRecord, () -> Unit) -> Unit = { _, done -> done() }
) {
    val context = LocalContext.current
    val bannerPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_academic) else null
    val teacherDisplay = profile?.teacherName?.takeIf { it.isNotBlank() }
        ?: teacherEmail?.substringBefore("@")?.replaceFirstChar { it.uppercase() }
        ?: "Bapak/Ibu Guru"
    val schoolDisplay = profile?.schoolName?.takeIf { it.isNotBlank() }
        ?: "Lengkapi identitas sekolah di menu Lainnya"
    val semesterDisplay = "Semester ${profile?.semester ?: "Genap"} • TA ${profile?.academicYear ?: "2026/2027"}"

    val readyCount = devices.count { it.status == "Siap" }
    val avgScore = if (assessments.isNotEmpty()) assessments.map { it.score }.average() else 0.0
    var showCountdownSheet by remember { mutableStateOf(false) }
    var showSpinnerSheet by remember { mutableStateOf(false) }
    var showSeatingSheet by remember { mutableStateOf(false) }
    var showAttendanceSheet by remember { mutableStateOf(false) }
    var showCounselingSheet by remember { mutableStateOf(false) }
    var showTimerDialog by remember { mutableStateOf(false) }
    var showTaskSheet by remember { mutableStateOf(false) }
    var showMindMapSheet by remember { mutableStateOf(false) }
    var showScoreboardSheet by remember { mutableStateOf(false) }
    var showMeetingSheet by remember { mutableStateOf(false) }
    var showLanguageRefSheet by remember { mutableStateOf(false) }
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
    val allImportedPdfs = remember(devices.size) { ImportedPdfStore.loadAll(context) }
    var countdownRev by remember { mutableIntStateOf(0) }
    val upcomingMilestone = remember(countdownRev) {
        ExamCountdownStore.loadAll(context)
            .sortedBy { it.targetDateIso }
            .firstOrNull { it.daysRemaining() >= 0 }
            ?: ExamCountdownStore.loadAll(context).firstOrNull()
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = InkBlueDeep,
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box {
                    AsyncImage(
                        model = R.drawable.img_hero_academic,
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        placeholder = bannerPreview,
                        error = bannerPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 8.2f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        InkBlueDeep.copy(alpha = 0.96f),
                                        InkBlue.copy(alpha = 0.84f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(0.72f)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = "Tersinkronisasi ke cloud",
                                tint = Color(0xFFE6C875),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Sinkron Multi-Perangkat Aktif",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFF6EBD0)
                            )
                        }
                        Text(
                            text = "${DateTimeUtil.greetingForHour()},\n$teacherDisplay",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFFFAF6EE),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$schoolDisplay\n$semesterDisplay",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFAF6EE).copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (profile == null || profile.schoolName.isBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Lengkapi Kop Surat & Identitas Guru",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Dipakai otomatis pada header dan tanda tangan semua dokumen cetak PDF.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Button(
                            onClick = onOpenProfileSettings,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("home_setup_profile_button")
                        ) {
                            Text("Atur")
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showCountdownSheet = true }
                    .testTag("home_exam_countdown_card")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = upcomingMilestone?.countdownBadge() ?: "Jadwal",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = upcomingMilestone?.let { "${it.category} • ${it.title}" } ?: "Jadwal Ujian & Tenggat Rapor",
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = upcomingMilestone?.let {
                                "${DateTimeUtil.formatIsoToDisplay(it.targetDateIso)} • Kesiapan ${it.readinessPercent()}%"
                            } ?: "Ketuk untuk mengatur hitung mundur ujian & rapor",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.EventAvailable,
                        contentDescription = "Buka jadwal ujian",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Alat Kelas Cepat",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showKoreksiLjkEmbedded = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_ljk_presisi_button")
                    ) {
                        Icon(Icons.Rounded.DocumentScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("LJK Presisi", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showLjkTemplateSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_ljk_tpl_button")
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Template LJK", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showProjectAgendaSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_agenda_button")
                    ) {
                        Icon(Icons.Rounded.TaskAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Agenda Proyek", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showPortfolioSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_portfolio_button")
                    ) {
                        Icon(Icons.Rounded.FolderShared, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Portofolio", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showExamRoomSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_desk_labels_button")
                    ) {
                        Icon(Icons.Rounded.EventSeat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Label Meja", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showAchievementSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_achievement_button")
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Prestasi BI", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showKktpRtlSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_kktp_rtl_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("KKTP & RTL", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showSpinnerSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_spinner_button")
                    ) {
                        Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Spinner & Kelompok", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showSeatingSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_seating_button")
                    ) {
                        Icon(Icons.Rounded.EventSeat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Denah Duduk", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showAttendanceSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_attendance_button")
                    ) {
                        Icon(Icons.Rounded.Checklist, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Presensi", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showCounselingSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_counseling_button")
                    ) {
                        Icon(Icons.Rounded.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Konseling", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showTimerDialog = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_timer_button")
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Timer", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showTaskSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_tasks_button")
                    ) {
                        Icon(Icons.Rounded.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cek Tugas", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showMindMapSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_mindmap_button")
                    ) {
                        Icon(Icons.Rounded.AccountTree, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Mind Map", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showScoreboardSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_scoreboard_button")
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Skor Kuis", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showMeetingSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_parent_meeting_button")
                    ) {
                        Icon(Icons.Rounded.Handshake, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("TTD Wali", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showLanguageRefSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_langref_button")
                    ) {
                        Icon(Icons.Rounded.Spellcheck, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("KBBI/EYD", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showHeatmapSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_heatmap_button")
                    ) {
                        Icon(Icons.Rounded.GridOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Heatmap", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showAnbkSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_anbk_button")
                    ) {
                        Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ANBK", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showMadingSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_mading_button")
                    ) {
                        Icon(Icons.Rounded.Newspaper, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Mading", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showQrSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_qr_button")
                    ) {
                        Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("QR", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showJpProgressSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_jp_progress_button")
                    ) {
                        Icon(Icons.Rounded.Insights, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Progres JP", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showLiterarySheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_literary_button")
                    ) {
                        Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Majas", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showExtraPeerSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_extra_peer_button")
                    ) {
                        Icon(Icons.Rounded.GroupWork, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ekskul", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showLetterSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_official_letter_button")
                    ) {
                        Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Surat Resmi", maxLines = 1)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard(
                    title = "Perangkat Ajar",
                    value = devices.size.toString(),
                    subtitle = "$readyCount dokumen siap",
                    icon = Icons.Rounded.MenuBook,
                    accentColor = MaterialTheme.colorScheme.primary,
                    onClick = { onOpenGradePerangkat(7) },
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    title = "Jurnal Mengajar",
                    value = journals.size.toString(),
                    subtitle = "Pertemuan tercatat",
                    icon = Icons.Rounded.EditNote,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    onClick = onOpenJurnal,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard(
                    title = "Siswa Terdaftar",
                    value = students.size.toString(),
                    subtitle = "Lintas Kelas 7–9",
                    icon = Icons.Rounded.Groups,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    onClick = onOpenNilai,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    title = "Rata-rata Nilai",
                    value = if (assessments.isEmpty()) "-" else String.format(java.util.Locale("id", "ID"), "%.1f", avgScore),
                    subtitle = "${assessments.size} catatan nilai",
                    icon = Icons.Rounded.Grading,
                    accentColor = MaterialTheme.colorScheme.primary,
                    onClick = onOpenNilai,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                text = "Perangkat Ajar per Jenjang Kelas",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GradeLevels.forEach { grade ->
                    val gradeDocs = devices.filter { it.grade == grade }
                    val gradePdfCount = allImportedPdfs.count { it.grade == grade }
                    val gradeReady = gradeDocs.count { it.status == "Siap" }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenGradePerangkat(grade) }
                            .testTag("home_grade_${grade}_card"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = gradeRoman(grade),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Kelas $grade Bahasa Indonesia",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = when {
                                        gradeDocs.isEmpty() && gradePdfCount == 0 -> "Belum ada perangkat • Ketuk untuk isi"
                                        gradePdfCount > 0 -> "${gradeDocs.size} perangkat • $gradePdfCount PDF asli • $gradeReady siap cetak"
                                        else -> "${gradeDocs.size} perangkat • $gradeReady siap cetak"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (gradeDocs.isEmpty()) {
                                OutlinedButton(
                                    onClick = { onSeedAllPrompt(grade) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("seed_grade_${grade}_button")
                                ) {
                                    Text("Templat", style = MaterialTheme.typography.labelLarge)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        PrintDocumentGenerator.printGradeBundle(context, profile, grade, gradeDocs)
                                        onNotify("Menyiapkan bundel cetak Kelas $grade...")
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("print_grade_${grade}_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Print,
                                        contentDescription = "Cetak bundel Kelas $grade",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Cetak", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Jurnal Mengajar Terbaru",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Lihat semua",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable(onClick = onOpenJurnal)
                        .padding(horizontal = 6.dp, vertical = 8.dp)
                )
            }
            if (journals.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Belum ada jurnal mengajar. Catat pertemuan hari ini dari menu Jurnal.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    journals.take(3).forEach { j ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenJurnal)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GradeBadge(grade = j.grade)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = j.topic,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${DateTimeUtil.formatIsoToDisplay(j.dateIso)} • ${j.classGroup} • Jam ke-${j.lessonPeriod}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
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
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Saran Pengembangan Berikutnya",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    AppMetadata.developmentSuggestions.take(2).forEach { tip ->
                        Text(
                            text = "• ${tip.targetVersion} — ${tip.title}: ${tip.description}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showCountdownSheet) {
        ExamCountdownSheet(
            onDismiss = { showCountdownSheet = false },
            onChanged = { countdownRev += 1 },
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

    if (showTimerDialog) {
        ClassTimerDialog(
            onDismiss = { showTimerDialog = false }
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

    if (showMindMapSheet) {
        MindMapSheet(
            defaultGrade = 7,
            profile = profile,
            onDismiss = { showMindMapSheet = false },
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

    if (showLanguageRefSheet) {
        LanguageReferenceSheet(
            defaultGrade = 7,
            onDismiss = { showLanguageRefSheet = false },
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
}
