package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.ERaporExportHelper
import com.example.core.ReportWeightStore
import com.example.data.AssessmentRecord
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.Build14PdfExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ERaporExportSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    assessments: List<AssessmentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val weightConfig = remember { ReportWeightStore.loadConfig(context) }
    val weightEntries = remember { ReportWeightStore.loadEntries(context) }

    val classGroups = remember(students) {
        listOf("Semua") + students.map { it.classGroup }.filter { it.isNotBlank() }.distinct().sorted()
    }
    var selectedClass by remember(classGroups) { mutableStateOf("Semua") }
    var useSemicolon by remember { mutableStateOf(true) }

    val rows = remember(students, assessments, weightConfig, weightEntries, selectedClass) {
        ERaporExportHelper.buildRows(
            students = students,
            assessments = assessments,
            weightConfig = weightConfig,
            weightEntries = weightEntries,
            classGroupFilter = selectedClass
        )
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val csv = ERaporExportHelper.toERaporCsv(
                    rows = rows,
                    schoolName = profile?.schoolName.orEmpty(),
                    academicYear = profile?.academicYear?.ifBlank { "2026/2027" } ?: "2026/2027",
                    semester = profile?.semester?.ifBlank { "Genap" } ?: "Genap",
                    kktp = weightConfig.kktp,
                    delimiter = if (useSemicolon) ";" else ","
                )
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csv.toByteArray(Charsets.UTF_8))
                    out.flush()
                }
            }.onSuccess {
                onNotify("Template e-Rapor berhasil diekspor (${rows.size} siswa).")
            }.onFailure { err ->
                onNotify("Gagal ekspor e-Rapor: ${err.localizedMessage ?: "kesalahan"}")
            }
        }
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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.TableChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("Ekspor Template e-Rapor", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Format kolom siap unggah ke e-Rapor SMP Kemendikdasmen (UTF-8 BOM untuk Excel).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text("Filter Rombel", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                classGroups.forEach { cg ->
                    FilterChip(
                        selected = selectedClass == cg,
                        onClick = { selectedClass = cg },
                        label = { Text(cg) }
                    )
                }
            }

            Text("Pemisah Kolom CSV", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = useSemicolon,
                    onClick = { useSemicolon = true },
                    label = { Text("Titik Koma (;) • Excel ID") }
                )
                FilterChip(
                    selected = !useSemicolon,
                    onClick = { useSemicolon = false },
                    label = { Text("Koma (,) • Standar") }
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Siap Ekspor: ${rows.size} siswa", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Sumber nilai: Bobot Rapor (jika ada) / Rata-rata Asesmen • KKTP ${weightConfig.kktp}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val slug = if (selectedClass == "Semua") "semua-kelas" else selectedClass.lowercase()
                        exportLauncher.launch("template-erapor-bi-$slug.csv")
                    },
                    enabled = rows.isNotEmpty(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("export_erapor_csv_button")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ekspor CSV")
                }
                OutlinedButton(
                    onClick = {
                        Build14PdfExporter.printERaporSummary(
                            context = context,
                            profile = profile,
                            rows = rows,
                            classLabel = selectedClass,
                            kktp = weightConfig.kktp
                        )
                        onNotify("Menyiapkan rekap e-Rapor Landscape A4...")
                    },
                    enabled = rows.isNotEmpty(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("print_erapor_pdf_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cetak PDF")
                }
            }

            HorizontalDivider()
            Text("Pratinjau Data (${minOf(rows.size, 8)} dari ${rows.size})", style = MaterialTheme.typography.titleSmall)
            if (rows.isEmpty()) {
                Text(
                    "Belum ada data siswa pada filter ini. Tambahkan siswa terlebih dahulu di tab Siswa.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                rows.take(8).forEach { r ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${r.no}. ${r.studentName} (${r.classGroup})",
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "NA ${r.finalScore} (${r.predicate})",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "NISN: ${r.nisn} • ${r.status}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = r.competencyDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}
