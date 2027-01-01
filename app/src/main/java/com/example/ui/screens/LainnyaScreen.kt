package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.unit.sp
import com.example.core.AppFontScale
import com.example.core.AppMetadata
import com.example.core.AppThemeMode
import com.example.core.BackupSummary
import com.example.core.DisplayPreferencesStore
import com.example.core.LocalBackupManager
import com.example.core.SchoolIdentity
import com.example.print.SchoolLogoStore
import com.example.data.ActiveSemesterOptions
import com.example.data.AssessmentRecord
import com.example.data.GradeLevels
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.data.TeachingDevice
import com.example.data.TeachingJournal
import com.example.print.PrintDocumentGenerator
import com.example.print.SupervisionAndExamPdfExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LainnyaScreen(
    userEmail: String?,
    userDisplayName: String?,
    profile: TeacherProfile?,
    profileExistsAlready: Boolean = profile != null,
    devices: List<TeachingDevice>,
    journals: List<TeachingJournal>,
    students: List<StudentRecord>,
    assessments: List<AssessmentRecord>,
    onSaveStudent: (StudentRecord, () -> Unit) -> Unit,
    onDeleteStudent: (String) -> Unit,
    onSaveProfile: (TeacherProfile, Boolean) -> Unit,
    onShowReleaseHistory: () -> Unit,
    onSignOut: () -> Unit,
    onNotify: (String) -> Unit,
    onOpenJurnal: () -> Unit = {},
    onSaveAssessment: (AssessmentRecord, () -> Unit) -> Unit = { _, done -> done() }
) {
    val context = LocalContext.current
    var logoRevision by remember { mutableIntStateOf(0) }
    val leftLogoBmp = remember(logoRevision) { SchoolLogoStore.loadLogoBitmap(context, isLeft = true) }
    val rightLogoBmp = remember(logoRevision) { SchoolLogoStore.loadLogoBitmap(context, isLeft = false) }

    val leftLogoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && SchoolLogoStore.saveLogoFromUri(context, uri, isLeft = true)) {
            logoRevision += 1
            onNotify("Logo Kabupaten (kiri) berhasil disimpan untuk kop PDF.")
        }
    }
    val rightLogoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && SchoolLogoStore.saveLogoFromUri(context, uri, isLeft = false)) {
            logoRevision += 1
            onNotify("Logo Sekolah (kanan) berhasil disimpan untuk kop PDF.")
        }
    }

    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }
    var pendingRestoreSummary by remember { mutableStateOf<BackupSummary?>(null) }
    var showArchiveSheet by remember { mutableStateOf(false) }
    var showExamAdminSheet by remember { mutableStateOf(false) }
    var showExamCardsSheet by remember { mutableStateOf(false) }
    var showMonthlyReportSheet by remember { mutableStateOf(false) }
    var showQrSheet by remember { mutableStateOf(false) }
    var showJpProgressSheet by remember { mutableStateOf(false) }
    var showLetterSheet by remember { mutableStateOf(false) }
    var showKoreksiLjkEmbedded by remember { mutableStateOf(false) }
    var showLjkTemplateSheet by remember { mutableStateOf(false) }
    var showProjectAgendaSheet by remember { mutableStateOf(false) }
    var showPortfolioSheet by remember { mutableStateOf(false) }
    var showExamRoomSheet by remember { mutableStateOf(false) }
    var showAchievementSheet by remember { mutableStateOf(false) }
    var showKktpRtlSheet by remember { mutableStateOf(false) }
    val displaySettings by DisplayPreferencesStore.state.collectAsState()

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val json = LocalBackupManager.exportBackupJson(context)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                onNotify("Cadangan lokal berhasil diekspor ke file JSON.")
            }.onFailure { e ->
                onNotify("Gagal mengekspor cadangan: ${e.localizedMessage ?: "kesalahan"}")
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
            }.getOrDefault("")
            val summary = LocalBackupManager.inspectBackup(content)
            if (summary == null) {
                onNotify("Berkas JSON tidak valid atau bukan cadangan SiAdmin BI SMP.")
            } else {
                pendingRestoreJson = content
                pendingRestoreSummary = summary
            }
        }
    }

    val initialEff = remember(profile, context) { SchoolIdentity.effective(profile, context) }
    var governmentName by remember { mutableStateOf(initialEff.governmentName) }
    var departmentName by remember { mutableStateOf(initialEff.departmentName) }
    var teacherName by remember { mutableStateOf(initialEff.teacherName) }
    var teacherNip by remember { mutableStateOf(initialEff.teacherNip) }
    var schoolName by remember { mutableStateOf(initialEff.schoolName) }
    var schoolNpsn by remember { mutableStateOf(initialEff.schoolNpsn) }
    var schoolAddress by remember { mutableStateOf(initialEff.schoolAddress) }
    var cityName by remember { mutableStateOf(initialEff.cityName) }
    var principalName by remember { mutableStateOf(initialEff.principalName) }
    var principalNip by remember { mutableStateOf(initialEff.principalNip) }
    var academicYear by remember { mutableStateOf(initialEff.academicYear) }
    var semester by remember { mutableStateOf(initialEff.semester) }
    var semesterExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(profile) {
        val eff = SchoolIdentity.effective(profile, context)
        governmentName = eff.governmentName
        departmentName = eff.departmentName
        teacherName = eff.teacherName
        teacherNip = eff.teacherNip
        schoolName = eff.schoolName
        schoolNpsn = eff.schoolNpsn
        schoolAddress = eff.schoolAddress
        cityName = eff.cityName
        principalName = eff.principalName
        principalNip = eff.principalNip
        academicYear = eff.academicYear
        semester = eff.semester
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Account & Multi-Device Sync Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountCircle,
                        contentDescription = "Akun Google guru",
                        tint = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(44.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userDisplayName?.takeIf { it.isNotBlank() } ?: "Akun Guru",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = userEmail ?: "-",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Sinkronisasi Cloud Aktif Multi-Perangkat",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            )
                        }
                    }
                }
            }
        }

        // Display Preferences (Mode Gelap/Terang/Sistem & Ukuran Font Bacaan)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("Tampilan & Ukuran Teks", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Default Gelap (Baku) agar seragam di semua ponsel, tablet & web GitHub.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text("Mode Tema", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = displaySettings.themeMode == mode,
                                onClick = {
                                    DisplayPreferencesStore.setThemeMode(context, mode)
                                    onNotify("Mode tema diubah ke ${mode.label}.")
                                },
                                label = { Text(mode.label) },
                                modifier = Modifier.testTag("theme_mode_${mode.id.lowercase()}")
                            )
                        }
                    }
                    Text("Ukuran Font Bacaan", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppFontScale.entries.forEach { sc ->
                            FilterChip(
                                selected = displaySettings.fontScale == sc,
                                onClick = {
                                    DisplayPreferencesStore.setFontScale(context, sc)
                                    onNotify("Ukuran teks diubah ke ${sc.label}.")
                                },
                                label = { Text(sc.label) },
                                modifier = Modifier.testTag("font_scale_${sc.id.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // Identity & School Form (for Print Letterhead)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Identitas Sekolah & Kop Surat", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Dipakai otomatis pada footer & seluruh dokumen PDF.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = {
                                val def = SchoolIdentity.defaultProfile()
                                governmentName = def.governmentName
                                departmentName = def.departmentName
                                schoolName = def.schoolName
                                schoolNpsn = def.schoolNpsn
                                schoolAddress = def.schoolAddress
                                cityName = def.cityName
                                academicYear = def.academicYear
                                semester = def.semester
                                principalName = def.principalName
                                principalNip = def.principalNip
                                teacherName = def.teacherName
                                teacherNip = def.teacherNip
                                onNotify("Identitas dikembalikan ke default SMPN 1 Gondang.")
                            },
                            modifier = Modifier.testTag("reset_default_school_identity_button")
                        ) {
                            Text("Default")
                        }
                    }

                    // Live Official Letterhead Preview
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (leftLogoBmp != null) {
                                Image(
                                    bitmap = leftLogoBmp.asImageBitmap(),
                                    contentDescription = "Pratinjau Logo Kabupaten",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(34.dp)
                                )
                            } else {
                                Icon(
                                    Icons.Rounded.Image,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = governmentName.ifBlank { SchoolIdentity.DEFAULT_GOVERNMENT_NAME }.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = departmentName.ifBlank { SchoolIdentity.DEFAULT_DEPARTMENT_NAME }.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = schoolName.ifBlank { SchoolIdentity.DEFAULT_SCHOOL_NAME }.uppercase(),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${schoolAddress.ifBlank { SchoolIdentity.DEFAULT_SCHOOL_ADDRESS }} • NPSN: ${schoolNpsn.ifBlank { SchoolIdentity.DEFAULT_SCHOOL_NPSN }}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.8.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Semester $semester • TP ${academicYear.ifBlank { SchoolIdentity.DEFAULT_ACADEMIC_YEAR }}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.secondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                            if (rightLogoBmp != null) {
                                Image(
                                    bitmap = rightLogoBmp.asImageBitmap(),
                                    contentDescription = "Pratinjau Logo Sekolah",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(34.dp)
                                )
                            } else {
                                Icon(
                                    Icons.Rounded.Image,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = governmentName,
                        onValueChange = { governmentName = it },
                        label = { Text("1. Pemerintah Daerah / Instansi") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_government_input")
                    )
                    OutlinedTextField(
                        value = departmentName,
                        onValueChange = { departmentName = it },
                        label = { Text("2. Dinas / Naungan") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_department_input")
                    )
                    OutlinedTextField(
                        value = schoolName,
                        onValueChange = { schoolName = it },
                        label = { Text("3. Nama Sekolah") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_school_input")
                    )
                    OutlinedTextField(
                        value = schoolAddress,
                        onValueChange = { schoolAddress = it },
                        label = { Text("4. Alamat Lengkap Sekolah") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_address_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = schoolNpsn,
                            onValueChange = { schoolNpsn = it },
                            label = { Text("5. NPSN") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(0.45f)
                                .testTag("profile_npsn_input")
                        )
                        OutlinedTextField(
                            value = cityName,
                            onValueChange = { cityName = it },
                            label = { Text("Kota/Kabupaten TTD") },
                            singleLine = true,
                            modifier = Modifier.weight(0.55f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = academicYear,
                            onValueChange = { academicYear = it },
                            label = { Text("6. Tahun Pelajaran") },
                            placeholder = { Text("2026/2027") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_academic_year_input")
                        )
                        ExposedDropdownMenuBox(
                            expanded = semesterExpanded,
                            onExpandedChange = { semesterExpanded = !semesterExpanded },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_semester_dropdown")
                        ) {
                            OutlinedTextField(
                                value = semester,
                                onValueChange = {},
                                readOnly = true,
                                singleLine = true,
                                label = { Text("7. Semester") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = semesterExpanded)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(
                                expanded = semesterExpanded,
                                onDismissRequest = { semesterExpanded = false }
                            ) {
                                ActiveSemesterOptions.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            semester = option
                                            semesterExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider()
                    OutlinedTextField(
                        value = principalName,
                        onValueChange = { principalName = it },
                        label = { Text("8. Nama Kepala Sekolah") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_principal_input")
                    )
                    OutlinedTextField(
                        value = principalNip,
                        onValueChange = { principalNip = it },
                        label = { Text("NIP Kepala Sekolah") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = teacherName,
                        onValueChange = { teacherName = it },
                        label = { Text("9. Nama Guru") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_teacher_input")
                    )
                    OutlinedTextField(
                        value = teacherNip,
                        onValueChange = { teacherNip = it },
                        label = { Text("NIP / NUPTK Guru") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSaveProfile(
                                TeacherProfile(
                                    governmentName = governmentName.trim().ifBlank { SchoolIdentity.DEFAULT_GOVERNMENT_NAME },
                                    departmentName = departmentName.trim().ifBlank { SchoolIdentity.DEFAULT_DEPARTMENT_NAME },
                                    teacherName = teacherName.trim().ifBlank { SchoolIdentity.DEFAULT_TEACHER_NAME },
                                    teacherNip = teacherNip.trim().ifBlank { SchoolIdentity.DEFAULT_TEACHER_NIP },
                                    schoolName = schoolName.trim().ifBlank { SchoolIdentity.DEFAULT_SCHOOL_NAME },
                                    schoolNpsn = schoolNpsn.trim().ifBlank { SchoolIdentity.DEFAULT_SCHOOL_NPSN },
                                    schoolAddress = schoolAddress.trim().ifBlank { SchoolIdentity.DEFAULT_SCHOOL_ADDRESS },
                                    cityName = cityName.trim().ifBlank { SchoolIdentity.DEFAULT_CITY_NAME },
                                    principalName = principalName.trim().ifBlank { SchoolIdentity.DEFAULT_PRINCIPAL_NAME },
                                    principalNip = principalNip.trim().ifBlank { SchoolIdentity.DEFAULT_PRINCIPAL_NIP },
                                    academicYear = academicYear.trim().ifBlank { SchoolIdentity.DEFAULT_ACADEMIC_YEAR },
                                    semester = if (semester in ActiveSemesterOptions) semester else SchoolIdentity.DEFAULT_SEMESTER
                                ),
                                profileExistsAlready
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_profile_button")
                    ) {
                        Text("Simpan Identitas ke Cloud")
                    }
                }
            }
        }

        // Logo Kop Surat PDF (Kiri Pemda & Kanan Sekolah)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("10. Logo Kop Surat PDF (Bisa Diubah)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Masukkan atau ubah Logo Kabupaten (kiri) dan Logo Sekolah (kanan) via galeri tanpa izin penyimpanan luas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LogoSlotCard(
                            label = "Logo Kabupaten (Kiri)",
                            bitmap = leftLogoBmp,
                            onPick = {
                                leftLogoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onClear = {
                                SchoolLogoStore.clearLogo(context, isLeft = true)
                                logoRevision += 1
                                onNotify("Logo Kabupaten (kiri) dihapus.")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pick_left_logo_card")
                        )
                        LogoSlotCard(
                            label = "Logo Sekolah (Kanan)",
                            bitmap = rightLogoBmp,
                            onPick = {
                                rightLogoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onClear = {
                                SchoolLogoStore.clearLogo(context, isLeft = false)
                                logoRevision += 1
                                onNotify("Logo Sekolah (kanan) dihapus.")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pick_right_logo_card")
                        )
                    }
                }
            }
        }

        // Print Center (Bundel Siap Cetak PDF)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Print,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text("Pusat Cetak PDF Resmi", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Footer wajib di tiap halaman: ${AppMetadata.footerCopyrightText()} & waktu unduh.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Button(
                        onClick = {
                            SupervisionAndExamPdfExporter.printSupervisionBundle(
                                context = context,
                                profile = profile,
                                devices = devices,
                                journals = journals,
                                assessments = assessments
                            )
                            onNotify("Menyiapkan Bundel Supervisi Kepala Sekolah (1 Klik PDF)...")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("print_supervision_bundle_button")
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Bundel Supervisi Kepsek (1 Klik PDF)")
                    }
                    OutlinedButton(
                        onClick = { showExamAdminSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_exam_admin_button")
                    ) {
                        Icon(Icons.Rounded.Assignment, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Berita Acara & Surat Tugas Ujian (PDF)")
                    }
                    OutlinedButton(
                        onClick = { showExamCardsSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_exam_cards_button")
                    ) {
                        Icon(Icons.Rounded.Badge, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Kartu Peserta Ujian STS/SAS/SAT (PDF)")
                    }
                    OutlinedButton(
                        onClick = { showQrSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_qr_attendance_cards_button")
                    ) {
                        Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Kartu QR Presensi & Validasi Ujian (PDF)")
                    }
                    OutlinedButton(
                        onClick = { showMonthlyReportSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_monthly_principal_report_button")
                    ) {
                        Icon(Icons.Rounded.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Laporan Bulanan Kepsek (1-Klik PDF)")
                    }
                    OutlinedButton(
                        onClick = { showJpProgressSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_jp_progress_dashboard_button")
                    ) {
                        Icon(Icons.Rounded.Insights, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Dashboard Progres Prota/Promes vs JP")
                    }
                    OutlinedButton(
                        onClick = { showLetterSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_official_letter_button")
                    ) {
                        Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Surat Keterangan Aktif, Lomba & Dispensasi (PDF)")
                    }
                    OutlinedButton(
                        onClick = { showKoreksiLjkEmbedded = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lainnya_open_ljk_presisi_button")
                    ) {
                        Icon(Icons.Rounded.DocumentScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Mesin Koreksi LJK Presisi (by Ilyas)")
                    }
                    OutlinedButton(
                        onClick = { showLjkTemplateSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lainnya_open_ljk_tpl_button")
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Template LJK BI 20/30/40 PG + Esai (A4/F4)")
                    }
                    OutlinedButton(
                        onClick = { showProjectAgendaSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lainnya_open_agenda_button")
                    ) {
                        Icon(Icons.Rounded.TaskAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Kalender Agenda Proyek & Tenggat Tugas (PDF)")
                    }
                    OutlinedButton(
                        onClick = { showPortfolioSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lainnya_open_portfolio_button")
                    ) {
                        Icon(Icons.Rounded.FolderShared, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Bundel Portofolio Digital Siswa (1-Klik PDF)")
                    }
                    OutlinedButton(
                        onClick = { showExamRoomSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lainnya_open_desk_labels_button")
                    ) {
                        Icon(Icons.Rounded.EventSeat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Label Nama Meja & Denah Ruang Ujian (PDF)")
                    }
                    OutlinedButton(
                        onClick = { showAchievementSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lainnya_open_achievement_button")
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Rekap Prestasi & Kejuaraan BI (PDF)")
                    }
                    OutlinedButton(
                        onClick = { showKktpRtlSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lainnya_open_kktp_rtl_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Analisis KKTP & Rencana Tindak Lanjut (AI/PDF)")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GradeLevels.forEach { g ->
                            val list = devices.filter { it.grade == g }
                            OutlinedButton(
                                onClick = {
                                    PrintDocumentGenerator.printGradeBundle(context, profile, g, list)
                                    onNotify("Menyiapkan bundel PDF Kelas $g...")
                                },
                                enabled = list.isNotEmpty(),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Bundel Kls $g", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                PrintDocumentGenerator.printJournals(context, profile, journals, "SEMUA KELAS (VII–IX)")
                                onNotify("Menyiapkan cetak jurnal mengajar...")
                            },
                            enabled = journals.isNotEmpty(),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cetak Jurnal")
                        }
                        OutlinedButton(
                            onClick = {
                                PrintDocumentGenerator.printAssessments(context, profile, assessments, "SEMUA KELAS (VII–IX)")
                                onNotify("Menyiapkan cetak rekap nilai...")
                            },
                            enabled = assessments.isNotEmpty(),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cetak Nilai")
                        }
                    }
                }
            }
        }

        // Cadangan & Pulihkan Data Lokal (1 File JSON)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Backup,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text("Cadangan Data Lokal (JSON)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Simpan/pulihkan Jadwal, Logo Kop, Kalender JP, Analisis, Bank Soal, 8 Dimensi, Bobot, Rubrik, Spinner, Denah, Presensi, Tugas, Mind Map, Skor & TTD Wali. (File PDF asli disimpan terpisah tanpa kompresi.)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                exportBackupLauncher.launch("cadangan-siadmin-bi-smp-v${AppMetadata.versionName}.json")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_local_backup_button")
                        ) {
                            Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ekspor JSON")
                        }
                        OutlinedButton(
                            onClick = {
                                importBackupLauncher.launch(arrayOf("application/json", "text/plain"))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_local_backup_button")
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pulihkan")
                        }
                    }
                    HorizontalDivider()
                    OutlinedButton(
                        onClick = { showArchiveSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_archive_promote_button")
                    ) {
                        Icon(Icons.Rounded.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Arsip Tahun Pelajaran & Kenaikan Kelas")
                    }
                }
            }
        }

        // Halaman Web Resmi (GitHub Pages)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text("Halaman Web Resmi", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Tautan dokumentasi web aplikasi di GitHub Pages.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = AppMetadata.GITHUB_PAGES_URL,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = {
                                    copyLinkToClipboard(
                                        context = context,
                                        label = "Tautan Web SiAdmin BI SMP",
                                        text = AppMetadata.GITHUB_PAGES_URL
                                    )
                                    onNotify("Tautan web berhasil disalin.")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("copy_github_url_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Salin Link Halaman Web")
                            }
                        }
                    }
                }
            }
        }

        // PAKETAPLIKASI.MD Standard & Version History
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onShowReleaseHistory)
                    .testTag("lainnya_release_history_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Standar ${AppMetadata.PACKAGE_STANDARD_NAME}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${AppMetadata.versionBadgeText()} • Ketuk untuk riwayat build & format footer",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Saran Pengembangan Aplikasi (Roadmap)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text("Saran Pengembangan Aplikasi", style = MaterialTheme.typography.titleMedium)
                    }
                    AppMetadata.developmentSuggestions.forEach { tip ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${tip.targetVersion} • ${tip.title}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = tip.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sign Out
        item {
            OutlinedButton(
                onClick = onSignOut,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Keluar dari Akun Google")
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (pendingRestoreJson != null && pendingRestoreSummary != null) {
        val sum = pendingRestoreSummary!!
        AlertDialog(
            onDismissRequest = {
                pendingRestoreJson = null
                pendingRestoreSummary = null
            },
            title = { Text("Pulihkan Cadangan Data?") },
            text = {
                Text(
                    "Versi berkas: v${sum.appVersion} (Build ${sum.buildNumber})\n" +
                        "Tanggal ekspor: ${sum.exportedAt}\n\n" +
                        "• Jadwal mengajar: ${sum.scheduleCount}\n" +
                        "• Sesi analisis soal: ${sum.examSessionCount}\n" +
                        "• Bank soal: ${sum.questionBankCount}\n" +
                        "• Observasi 8 Dimensi: ${sum.graduateObsCount}\n" +
                        "• Nilai akhir rapor: ${sum.reportEntryCount}\n" +
                        "• Rubrik unjuk kerja: ${sum.rubricCount}\n" +
                        "• Jurnal Literasi (GLS): ${sum.literacyCount}\n" +
                        "• Log Konseling: ${sum.counselingCount}\n" +
                        "• Riwayat Kelompok Spinner: ${sum.spinnerGroupCount}\n" +
                        "• Denah Duduk: ${sum.seatingChartCount}\n" +
                        "• Entri Presensi Harian: ${sum.attendanceCount}\n" +
                        "• Daftar Cek Tugas: ${sum.taskChecklistCount}\n" +
                        "• Peta Pikiran (Mind Map): ${sum.mindMapCount}\n" +
                        "• Papan Skor Kuis: ${sum.scoreboardCount}\n" +
                        "• Berita Acara Wali Murid: ${sum.parentMeetingCount}\n" +
                        "• Riwayat Tryout ANBK: ${sum.anbkAttemptCount}\n" +
                        "• Karya Mading Literasi: ${sum.madingWorkCount}\n" +
                        "• Log Pindai QR: ${sum.qrLogCount}\n" +
                        "• Riwayat Kuis Majas: ${sum.literaryQuizCount}\n" +
                        "• Nilai Ekskul & Antar-Teman: ${sum.extraPeerCount}\n" +
                        "• Arsip Surat Resmi: ${sum.officialLetterCount}\n" +
                        "• Kalender JP: ${if (sum.hasCalendar) "Ada" else "Kosong"}\n" +
                        "• Logo Kop PDF: ${(if (sum.hasLeftLogo) 1 else 0) + (if (sum.hasRightLogo) 1 else 0)} file"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ok = LocalBackupManager.restoreBackupJson(context, pendingRestoreJson!!)
                        if (ok) {
                            logoRevision += 1
                            onNotify("Data cadangan berhasil dipulihkan ke perangkat ini.")
                        } else {
                            onNotify("Gagal memulihkan berkas cadangan.")
                        }
                        pendingRestoreJson = null
                        pendingRestoreSummary = null
                    }
                ) {
                    Text("Pulihkan")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingRestoreJson = null
                        pendingRestoreSummary = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }

    if (showArchiveSheet) {
        ArchivePromoteSheet(
            profile = profile,
            devices = devices,
            journals = journals,
            students = students,
            assessments = assessments,
            onSaveStudent = onSaveStudent,
            onDeleteStudent = onDeleteStudent,
            onDismiss = { showArchiveSheet = false },
            onNotify = onNotify
        )
    }

    if (showExamAdminSheet) {
        ExamAdminSheet(
            profile = profile,
            students = students,
            onDismiss = { showExamAdminSheet = false },
            onNotify = onNotify
        )
    }

    if (showExamCardsSheet) {
        ExamCardsSheet(
            profile = profile,
            students = students,
            onDismiss = { showExamCardsSheet = false },
            onNotify = onNotify
        )
    }

    if (showMonthlyReportSheet) {
        MonthlyReportSheet(
            profile = profile,
            journals = journals,
            assessments = assessments,
            onDismiss = { showMonthlyReportSheet = false },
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

private fun copyLinkToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}

@Composable
private fun LogoSlotCard(
    label: String,
    bitmap: android.graphics.Bitmap?,
    onPick: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(52.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Image,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(36.dp)
                )
            }
            Text(label, style = MaterialTheme.typography.labelSmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = onPick,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(if (bitmap == null) "Pilih" else "Ganti", style = MaterialTheme.typography.labelSmall)
                }
                if (bitmap != null) {
                    IconButton(onClick = onClear) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus $label",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
