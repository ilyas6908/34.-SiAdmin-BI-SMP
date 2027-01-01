package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AcademicCalendarStore
import com.example.data.ActiveSemesterOptions
import com.example.data.TeacherProfile
import com.example.data.TeachingDevice
import com.example.data.TeachingJournal
import com.example.print.Build17PdfExporter
import com.example.print.JpRombelRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JpProgressDashboardSheet(
    profile: TeacherProfile?,
    devices: List<TeachingDevice>,
    journals: List<TeachingJournal>,
    onOpenJurnal: () -> Unit,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedSemester by remember {
        mutableStateOf(profile?.semester?.takeIf { it in ActiveSemesterOptions } ?: "Ganjil")
    }

    val calendarConfig = remember(selectedSemester) {
        AcademicCalendarStore.load(context, selectedSemester)
    }
    val targetPerRombelJp = calendarConfig.effectiveJp.coerceAtLeast(1)
    val plannedDeviceJp = remember(devices, selectedSemester) {
        devices.filter {
            it.semester.equals(selectedSemester, true) || it.semester.equals("Tahunan", true)
        }.sumOf { it.durationJp.coerceAtLeast(0) }
    }

    val rows = remember(journals, targetPerRombelJp) {
        journals
            .filter { it.classGroup.isNotBlank() }
            .groupBy { it.classGroup.trim().uppercase() }
            .map { (rombel, list) ->
                val grade = list.firstOrNull()?.grade ?: 7
                val realized = list.sumOf { parseJpFromPeriod(it.lessonPeriod) }
                JpRombelRow(
                    grade = grade,
                    classGroup = rombel,
                    targetJp = targetPerRombelJp,
                    realizedJp = realized,
                    journalCount = list.size
                )
            }
            .sortedWith(compareBy({ it.grade }, { it.classGroup }))
    }

    val lagging = rows.filter { it.percent < 50 }
    val totalRealized = rows.sumOf { it.realizedJp }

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
                Icon(Icons.Rounded.Insights, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text("Progres Prota/Promes vs JP", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Pantau realisasi JP jurnal harian dibanding target kalender efektif per rombel.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActiveSemesterOptions.forEach { sem ->
                    FilterChip(selected = selectedSemester == sem, onClick = { selectedSemester = sem }, label = { Text("Semester $sem") })
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f), modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("$targetPerRombelJp JP", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Target/Rombel (${calendarConfig.effectiveWeeks} mgg)", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f), modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("$plannedDeviceJp JP", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Perangkat Terdaftar", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("$totalRealized JP", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Realisasi Jurnal", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            if (lagging.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Text(
                            "Perlu perhatian: ${lagging.joinToString(", ") { "${it.classGroup} (${it.percent}%)" }} masih di bawah 50% target JP semester.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            if (rows.isEmpty()) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Belum ada jurnal mengajar tercatat. Isi jurnal harian agar progres JP per rombel tampil otomatis.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                rows.forEach { r ->
                    val color = when {
                        r.percent >= 80 -> Color(0xFF1E6F50)
                        r.percent >= 50 -> Color(0xFFB06C0C)
                        else -> MaterialTheme.colorScheme.error
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${r.classGroup} (Kelas ${r.grade})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${r.percent}% • ${r.realizedJp}/${r.targetJp} JP", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = color)
                            }
                            LinearProgressIndicator(
                                progress = { (r.percent / 100f).coerceIn(0f, 1f) },
                                color = color,
                                modifier = Modifier.fillMaxWidth().height(8.dp)
                            )
                            Text("${r.journalCount} pertemuan tercatat di jurnal harian", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { onDismiss(); onOpenJurnal() },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Isi Jurnal")
                }
                Button(
                    onClick = {
                        Build17PdfExporter.printJpProgressReportPdf(
                            context = context,
                            profile = profile,
                            semesterLabel = selectedSemester,
                            targetSemesterJp = targetPerRombelJp,
                            plannedDeviceJp = plannedDeviceJp,
                            rows = rows
                        )
                        onNotify("Menyiapkan Laporan Progres JP Landscape A4...")
                    },
                    modifier = Modifier.weight(1f).testTag("print_jp_progress_pdf_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cetak PDF")
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun parseJpFromPeriod(raw: String): Int {
    val nums = Regex("\\d+").findAll(raw).mapNotNull { it.value.toIntOrNull() }.toList()
    return when {
        nums.isEmpty() -> 2
        nums.size == 1 -> 1
        else -> (nums.last() - nums.first() + 1).coerceIn(1, 8)
    }
}
