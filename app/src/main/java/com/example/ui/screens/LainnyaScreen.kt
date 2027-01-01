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
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.core.AppMetadata
import com.example.core.BackupSummary
import com.example.core.LocalBackupManager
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

@Composable
fun LainnyaScreen(
    userEmail: String?,
    userDisplayName: String?,
    profile: TeacherProfile?,
    devices: List<TeachingDevice>,
    journals: List<TeachingJournal>,
    students: List<StudentRecord>,
    assessments: List<AssessmentRecord>,
    onSaveStudent: (StudentRecord, () -> Unit) -> Unit,
    onDeleteStudent: (String) -> Unit,
    onSaveProfile: (TeacherProfile, Boolean) -> Unit,
    onShowReleaseHistory: () -> Unit,
    onSignOut: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var logoRevision by remember { mutableIntStateOf(0) }
    val leftLogoBmp = remember(logoRevision) { SchoolLogoStore.loadLogoBitmap(context, isLeft = true) }
    val rightLogoBmp = remember(logoRevision) { SchoolLogoStore.loadLogoBitmap(context, isLeft = false) }

    val leftLogoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && SchoolLogoStore.saveLogoFromUri(context, uri, isLeft = true)) {
            logoRevision += 1
            onNotify("Logo kiri (Pemda/Dinas) berhasil disimpan untuk kop PDF.")
        }
    }
    val rightLogoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && SchoolLogoStore.saveLogoFromUri(context, uri, isLeft = false)) {
            logoRevision += 1
            onNotify("Logo kanan (Sekolah) berhasil disimpan untuk kop PDF.")
        }
    }

    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }
    var pendingRestoreSummary by remember { mutableStateOf<BackupSummary?>(null) }
    var showArchiveSheet by remember { mutableStateOf(false) }
    var showExamAdminSheet by remember { mutableStateOf(false) }
    var showExamCardsSheet by remember { mutableStateOf(false) }
    var showMonthlyReportSheet by remember { mutableStateOf(false) }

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

    var teacherName by remember { mutableStateOf(profile?.teacherName.orEmpty()) }
    var teacherNip by remember { mutableStateOf(profile?.teacherNip.orEmpty()) }
    var schoolName by remember { mutableStateOf(profile?.schoolName.orEmpty()) }
    var schoolNpsn by remember { mutableStateOf(profile?.schoolNpsn.orEmpty()) }
    var schoolAddress by remember { mutableStateOf(profile?.schoolAddress.orEmpty()) }
    var cityName by remember { mutableStateOf(profile?.cityName.orEmpty()) }
    var principalName by remember { mutableStateOf(profile?.principalName.orEmpty()) }
    var principalNip by remember { mutableStateOf(profile?.principalNip.orEmpty()) }
    var academicYear by remember { mutableStateOf(profile?.academicYear?.ifBlank { "2026/2027" } ?: "2026/2027") }
    var semester by remember { mutableStateOf(profile?.semester?.ifBlank { "Genap" } ?: "Genap") }

    LaunchedEffect(profile) {
        if (profile != null) {
            teacherName = profile.teacherName
            teacherNip = profile.teacherNip
            schoolName = profile.schoolName
            schoolNpsn = profile.schoolNpsn
            schoolAddress = profile.schoolAddress
            cityName = profile.cityName
            principalName = profile.principalName
            principalNip = profile.principalNip
            academicYear = profile.academicYear.ifBlank { "2026/2027" }
            semester = profile.semester.ifBlank { "Genap" }
        } else if (teacherName.isBlank() && !userDisplayName.isNullOrBlank()) {
            teacherName = userDisplayName
        }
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text("Identitas Guru & Kop Sekolah", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Dipakai otomatis pada semua dokumen siap cetak PDF.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedTextField(
                        value = schoolName,
                        onValueChange = { schoolName = it },
                        label = { Text("Nama Sekolah (SMP/MTs)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_school_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = schoolNpsn,
                            onValueChange = { schoolNpsn = it },
                            label = { Text("NPSN") },
                            singleLine = true,
                            modifier = Modifier.weight(0.45f)
                        )
                        OutlinedTextField(
                            value = cityName,
                            onValueChange = { cityName = it },
                            label = { Text("Kota/Kabupaten") },
                            singleLine = true,
                            modifier = Modifier.weight(0.55f)
                        )
                    }
                    OutlinedTextField(
                        value = schoolAddress,
                        onValueChange = { schoolAddress = it },
                        label = { Text("Alamat Sekolah") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = academicYear,
                            onValueChange = { academicYear = it },
                            label = { Text("Tahun Pelajaran") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            ActiveSemesterOptions.forEach { s ->
                                FilterChip(
                                    selected = semester == s,
                                    onClick = { semester = s },
                                    label = { Text(s) }
                                )
                            }
                        }
                    }
                    HorizontalDivider()
                    OutlinedTextField(
                        value = teacherName,
                        onValueChange = { teacherName = it },
                        label = { Text("Nama Lengkap Guru") },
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
                    OutlinedTextField(
                        value = principalName,
                        onValueChange = { principalName = it },
                        label = { Text("Nama Kepala Sekolah") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = principalNip,
                        onValueChange = { principalNip = it },
                        label = { Text("NIP Kepala Sekolah") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSaveProfile(
                                TeacherProfile(
                                    teacherName = teacherName,
                                    teacherNip = teacherNip,
                                    schoolName = schoolName,
                                    schoolNpsn = schoolNpsn,
                                    schoolAddress = schoolAddress,
                                    cityName = cityName,
                                    principalName = principalName,
                                    principalNip = principalNip,
                                    academicYear = academicYear,
                                    semester = semester
                                ),
                                profile != null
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
                            Text("Logo Kop Surat PDF", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Pilih logo dari galeri (tanpa izin penyimpanan luas) untuk tampil di kop semua dokumen cetak.",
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
                            label = "Logo Kiri (Pemda)",
                            bitmap = leftLogoBmp,
                            onPick = {
                                leftLogoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onClear = {
                                SchoolLogoStore.clearLogo(context, isLeft = true)
                                logoRevision += 1
                                onNotify("Logo kiri dihapus.")
                            },
                            modifier = Modifier.weight(1f)
                        )
                        LogoSlotCard(
                            label = "Logo Kanan (Sekolah)",
                            bitmap = rightLogoBmp,
                            onPick = {
                                rightLogoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onClear = {
                                SchoolLogoStore.clearLogo(context, isLeft = false)
                                logoRevision += 1
                                onNotify("Logo kanan dihapus.")
                            },
                            modifier = Modifier.weight(1f)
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
                        onClick = { showMonthlyReportSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_monthly_principal_report_button")
                    ) {
                        Icon(Icons.Rounded.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Laporan Bulanan Kepsek (1-Klik PDF)")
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
