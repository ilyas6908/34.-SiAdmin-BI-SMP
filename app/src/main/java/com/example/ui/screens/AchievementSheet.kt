package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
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
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AchievementRecord
import com.example.core.AchievementStore
import com.example.core.DateTimeUtil
import com.example.data.TeacherProfile
import com.example.print.Build21PdfExporter
import com.example.print.Build22PdfExporter

/**
 * Rekap Prestasi & Sertifikat Kejuaraan Bahasa Indonesia (v2.22).
 * Foto piagam menggunakan Android Photo Picker (tanpa izin penyimpanan luas).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementSheet(
    profile: TeacherProfile?,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var items by remember { mutableStateOf(AchievementStore.loadAll(context)) }
    var showForm by remember { mutableStateOf(false) }

    var studentName by remember { mutableStateOf("") }
    var classGroup by remember { mutableStateOf("VIII-A") }
    var competitionName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(AchievementStore.categories.first()) }
    var rank by remember { mutableStateOf(AchievementStore.ranks.first()) }
    var level by remember { mutableStateOf("Kabupaten") }
    var dateIso by remember { mutableStateOf(DateTimeUtil.todayIso()) }
    var organizer by remember { mutableStateOf("") }
    var photoPath by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val saved = AchievementStore.saveCertificatePhoto(context, uri)
            if (saved.isNotBlank()) {
                photoPath = saved
                onNotify("Foto piagam/sertifikat berhasil dilampirkan.")
            } else {
                onNotify("Gagal memproses foto piagam.")
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Rekap Prestasi & Kejuaraan BI",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Catat juara FLS2N, puisi, cerpen, debat, pidato, atau literasi lengkap foto piagam dan laporan PDF resmi untuk Kepala Sekolah.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showForm = !showForm },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("achievement_toggle_form_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (showForm) "Tutup Form" else "Catat Prestasi")
                }
                OutlinedButton(
                    onClick = {
                        Build21PdfExporter.printAchievementReportPdf(context, profile, items)
                        onNotify("Menyiapkan PDF Rekap Prestasi Bahasa Indonesia...")
                    },
                    enabled = items.isNotEmpty(),
                    modifier = Modifier.testTag("achievement_print_pdf_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cetak PDF")
                }
            }
            OutlinedButton(
                onClick = {
                    Build22PdfExporter.printCertificateBatchPdf(context, profile, items)
                    onNotify("Menyiapkan Batch Piagam Penghargaan Landscape A4...")
                },
                enabled = items.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("achievement_print_batch_cert_button")
            ) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cetak Piagam Juara Batch (${items.size} Hal. Landscape A4)")
            }

            if (showForm) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = studentName,
                                onValueChange = { studentName = it },
                                label = { Text("Nama Siswa") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1.5f)
                                    .testTag("achievement_student_input")
                            )
                            OutlinedTextField(
                                value = classGroup,
                                onValueChange = { classGroup = it },
                                label = { Text("Kelas") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(0.9f)
                                    .testTag("achievement_class_input")
                            )
                        }
                        OutlinedTextField(
                            value = competitionName,
                            onValueChange = { competitionName = it },
                            label = { Text("Nama Lomba / Kejuaraan") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("achievement_competition_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = organizer,
                                onValueChange = { organizer = it },
                                label = { Text("Penyelenggara") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("achievement_organizer_input")
                            )
                            OutlinedTextField(
                                value = dateIso,
                                onValueChange = { dateIso = it },
                                label = { Text("Tgl (YYYY-MM-DD)") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("achievement_date_input")
                            )
                        }

                        Text("Kategori", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AchievementStore.categories.forEach { cat ->
                                FilterChip(
                                    selected = category == cat,
                                    onClick = { category = cat },
                                    label = { Text(cat) }
                                )
                            }
                        }

                        Text("Peringkat", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AchievementStore.ranks.forEach { r ->
                                FilterChip(
                                    selected = rank == r,
                                    onClick = { rank = r },
                                    label = { Text(r) }
                                )
                            }
                        }

                        Text("Tingkat", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AchievementStore.levels.forEach { lv ->
                                FilterChip(
                                    selected = level == lv,
                                    onClick = { level = lv },
                                    label = { Text(lv) }
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("achievement_pick_photo_button")
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (photoPath.isBlank()) "Lampirkan Foto Piagam (Opsional)" else "Foto Piagam Terlampir ✓ (Ganti)")
                        }

                        Button(
                            onClick = {
                                if (studentName.isBlank() || competitionName.isBlank()) {
                                    onNotify("Nama siswa dan nama lomba wajib diisi.")
                                    return@Button
                                }
                                val record = AchievementRecord(
                                    studentName = studentName.trim(),
                                    classGroup = classGroup.trim().ifBlank { "VIII-A" },
                                    competitionName = competitionName.trim(),
                                    category = category,
                                    rank = rank,
                                    level = level,
                                    dateIso = dateIso.trim().ifBlank { DateTimeUtil.todayIso() },
                                    organizer = organizer.trim(),
                                    photoPath = photoPath
                                )
                                items = AchievementStore.upsert(context, record)
                                studentName = ""
                                competitionName = ""
                                organizer = ""
                                photoPath = ""
                                showForm = false
                                onNotify("Prestasi ${record.studentName} tersimpan.")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("achievement_save_button")
                        ) {
                            Text("Simpan Prestasi")
                        }
                    }
                }
            }

            if (items.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Belum ada prestasi tercatat",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = "Tekan \"Catat Prestasi\" untuk menambahkan juara lomba Bahasa Indonesia siswa.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items, key = { it.id }) { a ->
                        val bmp = remember(a.photoPath) { AchievementStore.loadPhotoBitmap(a.photoPath) }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Foto piagam ${a.studentName}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.EmojiEvents,
                                            contentDescription = "Ikon piala prestasi",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${a.studentName} • ${a.classGroup}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "${a.rank} — ${a.competitionName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${a.category} • Tingkat ${a.level} • ${DateTimeUtil.formatIsoToDisplay(a.dateIso)}${if (a.organizer.isNotBlank()) " • ${a.organizer}" else ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        items = AchievementStore.delete(context, a.id)
                                        onNotify("Catatan prestasi dihapus.")
                                    },
                                    modifier = Modifier.testTag("achievement_delete_${a.id.take(6)}")
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Hapus prestasi ${a.studentName}",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.padding(bottom = 14.dp))
        }
    }
}
