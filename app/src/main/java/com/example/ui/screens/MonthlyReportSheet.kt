package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.CounselingLogStore
import com.example.core.DailyAttendanceStore
import com.example.core.ParentMeetingStore
import com.example.core.ReportWeightStore
import com.example.data.AssessmentRecord
import com.example.data.TeacherProfile
import com.example.data.TeachingJournal
import com.example.print.Build15PdfExporter
import com.example.print.MonthlyPrincipalReportData
import java.util.Calendar
import java.util.Locale

/**
 * Laporan Kinerja Bulanan Guru untuk Kepala Sekolah (1-Klik PDF) — v2.5.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyReportSheet(
    profile: TeacherProfile?,
    journals: List<TeachingJournal>,
    assessments: List<AssessmentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val cal = remember { Calendar.getInstance() }
    var selectedMonth by remember { mutableIntStateOf(cal.get(Calendar.MONTH) + 1) } // 1..12
    var selectedYear by remember { mutableIntStateOf(cal.get(Calendar.YEAR)) }
    val monthNames = remember {
        listOf("Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember")
    }
    val attendanceAll = remember { DailyAttendanceStore.loadAll(context) }
    val counselingAll = remember { CounselingLogStore.loadAll(context) }
    val meetingsAll = remember { ParentMeetingStore.loadAll(context) }
    val kktp = remember { ReportWeightStore.loadConfig(context).kktp }

    val reportData = remember(selectedMonth, selectedYear, journals, assessments, attendanceAll, counselingAll, meetingsAll, kktp) {
        val prefix = DailyAttendanceStore.monthPrefix(selectedYear, selectedMonth)
        val monthJournals = journals.filter { it.dateIso.startsWith(prefix) }.sortedBy { it.dateIso }
        val estimatedJp = monthJournals.sumOf { estimateJpCount(it.lessonPeriod) }
        val monthAtt = attendanceAll.filter { it.dateIso.startsWith(prefix) }
        val avgScore = if (assessments.isEmpty()) 0.0 else assessments.map { it.score }.average()
        val masteryPct = if (assessments.isEmpty()) 0 else ((assessments.count { it.score >= kktp } * 100f) / assessments.size).toInt()
        val mLabel = monthNames.getOrElse(selectedMonth - 1) { "Bulan" }

        MonthlyPrincipalReportData(
            monthLabel = mLabel,
            year = selectedYear,
            journalCount = monthJournals.size,
            estimatedJp = estimatedJp,
            journals = monthJournals,
            hadirCount = monthAtt.count { it.statusCode == "H" },
            sakitCount = monthAtt.count { it.statusCode == "S" },
            izinCount = monthAtt.count { it.statusCode == "I" },
            alphaCount = monthAtt.count { it.statusCode == "A" },
            assessmentCount = assessments.size,
            averageScore = avgScore,
            masteryPct = masteryPct,
            kktp = kktp,
            counselingLogs = counselingAll,
            parentMeetings = meetingsAll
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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Assessment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text("Laporan Bulanan Kepala Sekolah", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Gabungan otomatis JP jurnal, presensi H/S/I/A, ketuntasan nilai, konseling & pertemuan wali murid.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(cal.get(Calendar.YEAR) - 1, cal.get(Calendar.YEAR), cal.get(Calendar.YEAR) + 1).forEach { y ->
                    FilterChip(
                        selected = selectedYear == y,
                        onClick = { selectedYear = y },
                        label = { Text(y.toString()) }
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                monthNames.forEachIndexed { idx, name ->
                    FilterChip(
                        selected = selectedMonth == idx + 1,
                        onClick = { selectedMonth = idx + 1 },
                        label = { Text(name.take(3)) }
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryBox(
                    title = "Jurnal Mengajar",
                    value = "${reportData.journalCount} Sesi",
                    subtitle = "Est. ${reportData.estimatedJp} JP",
                    modifier = Modifier.weight(1f)
                )
                SummaryBox(
                    title = "Presensi Bulan Ini",
                    value = "H:${reportData.hadirCount} A:${reportData.alphaCount}",
                    subtitle = "S:${reportData.sakitCount} • I:${reportData.izinCount}",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryBox(
                    title = "Rata-rata Nilai",
                    value = if (reportData.assessmentCount == 0) "-" else String.format(Locale("id", "ID"), "%.1f", reportData.averageScore),
                    subtitle = "Tuntas ${reportData.masteryPct}% (KKTP ${reportData.kktp})",
                    modifier = Modifier.weight(1f)
                )
                SummaryBox(
                    title = "Pendampingan",
                    value = "${reportData.counselingLogs.size} Log",
                    subtitle = "${reportData.parentMeetings.size} Wali Murid",
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = {
                    Build15PdfExporter.printMonthlyPrincipalReport(context, profile, reportData)
                    onNotify("Menyiapkan Laporan Bulanan ${reportData.monthLabel} ${reportData.year} (PDF)...")
                },
                modifier = Modifier.fillMaxWidth().testTag("print_monthly_principal_report_button")
            ) {
                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cetak Laporan Bulanan (PDF)")
            }
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}

@Composable
private fun SummaryBox(title: String, value: String, subtitle: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun estimateJpCount(periodText: String): Int {
    val nums = Regex("\\d+").findAll(periodText).mapNotNull { it.value.toIntOrNull() }.toList()
    return when {
        nums.size >= 2 && nums[1] >= nums[0] -> (nums[1] - nums[0] + 1).coerceIn(1, 6)
        nums.size == 1 -> 1
        else -> 2
    }
}
