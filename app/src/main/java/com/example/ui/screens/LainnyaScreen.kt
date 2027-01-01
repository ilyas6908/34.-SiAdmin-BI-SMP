package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.core.AppMetadata
import com.example.data.ActiveSemesterOptions
import com.example.data.AssessmentRecord
import com.example.data.GradeLevels
import com.example.data.TeacherProfile
import com.example.data.TeachingDevice
import com.example.data.TeachingJournal
import com.example.print.PrintDocumentGenerator

@Composable
fun LainnyaScreen(
    userEmail: String?,
    userDisplayName: String?,
    profile: TeacherProfile?,
    devices: List<TeachingDevice>,
    journals: List<TeachingJournal>,
    assessments: List<AssessmentRecord>,
    onSaveProfile: (TeacherProfile, Boolean) -> Unit,
    onShowReleaseHistory: () -> Unit,
    onSignOut: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current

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

        // Salin & Bagikan Tautan Aplikasi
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
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text("Salin & Bagikan Tautan Aplikasi", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Bagikan tautan pratinjau aplikasi atau halaman web resmi kepada rekan guru.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Link Aplikasi (AI Studio Share)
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
                                text = "Tautan Aplikasi (Share)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = AppMetadata.SHARE_URL,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        copyLinkToClipboard(
                                            context = context,
                                            label = "Tautan SiAdmin BI SMP",
                                            text = AppMetadata.SHARE_URL
                                        )
                                        onNotify("Tautan aplikasi berhasil disalin.")
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("copy_share_url_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Salin Link")
                                }
                                OutlinedButton(
                                    onClick = {
                                        shareAppLinks(context)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("share_app_link_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Bagikan")
                                }
                            }
                        }
                    }

                    // Link GitHub Pages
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
                                text = "Halaman Web (GitHub Pages)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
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
                                    onNotify("Tautan GitHub Pages berhasil disalin.")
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
                                Text("Salin Link GitHub Pages")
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
}

private fun copyLinkToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun shareAppLinks(context: Context) {
    val shareMessage = buildString {
        appendLine("${AppMetadata.APP_NAME} — ${AppMetadata.versionBadgeText()}")
        appendLine("Program Administrasi Guru Bahasa Indonesia SMP (Kurikulum Merdeka)")
        appendLine()
        appendLine("Tautan Aplikasi: ${AppMetadata.SHARE_URL}")
        appendLine("Halaman Web: ${AppMetadata.GITHUB_PAGES_URL}")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, AppMetadata.APP_NAME)
        putExtra(Intent.EXTRA_TEXT, shareMessage)
    }
    context.startActivity(Intent.createChooser(intent, "Bagikan ${AppMetadata.APP_NAME}"))
}
