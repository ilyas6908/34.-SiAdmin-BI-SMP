package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.GraduateProfileStore
import com.example.core.MasteryLevel
import com.example.data.AssessmentRecord
import com.example.data.AttendanceStatus
import com.example.data.TeacherProfile
import com.example.print.TrendAndFlashcardPdfExporter
import com.example.ui.theme.StatusReadyGreen
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SemesterTrendSheet(
    profile: TeacherProfile?,
    assessments: List<AssessmentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val ganjil = remember(assessments) { assessments.filter { it.semester.equals("Ganjil", ignoreCase = true) } }
    val genap = remember(assessments) { assessments.filter { it.semester.equals("Genap", ignoreCase = true) } }

    val ganjilAvg = remember(ganjil) { if (ganjil.isEmpty()) 0.0 else ganjil.map { it.score }.average() }
    val genapAvg = remember(genap) { if (genap.isEmpty()) 0.0 else genap.map { it.score }.average() }

    val ganjilAttendPct = remember(ganjil) {
        if (ganjil.isEmpty()) 0 else (ganjil.count { AttendanceStatus.fromRaw(it.attendanceStatus) == AttendanceStatus.Hadir } * 100) / ganjil.size
    }
    val genapAttendPct = remember(genap) {
        if (genap.isEmpty()) 0 else (genap.count { AttendanceStatus.fromRaw(it.attendanceStatus) == AttendanceStatus.Hadir } * 100) / genap.size
    }

    val dimCounts = remember {
        val all = GraduateProfileStore.loadAll(context)
        MasteryLevel.entries.associateWith { lvl -> all.count { MasteryLevel.fromRaw(it.level) == lvl } }
    }
    val totalObs = dimCounts.values.sum().coerceAtLeast(1)

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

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
                Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = primaryColor)
                Text("Tren Lintas Semester", style = MaterialTheme.typography.headlineSmall)
            }
            Text(
                "Bandingkan rata-rata nilai, kehadiran siswa, serta sebaran capaian 8 Dimensi Profil Lulusan antara Semester Ganjil dan Genap.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Rata-rata Nilai & Kehadiran (%)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        val h = size.height - 16f
                        val groupW = size.width / 2f
                        val barW = (groupW * 0.24f).coerceAtMost(56f)

                        fun drawPair(groupIdx: Int, valA: Float, valB: Float) {
                            val cx = groupIdx * groupW + groupW / 2f
                            val hA = (valA.coerceIn(0f, 100f) / 100f) * h
                            val hB = (valB.coerceIn(0f, 100f) / 100f) * h
                            drawRoundRect(
                                color = primaryColor,
                                topLeft = Offset(cx - barW - 6f, h - hA + 8f),
                                size = Size(barW, hA),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                            drawRoundRect(
                                color = secondaryColor,
                                topLeft = Offset(cx + 6f, h - hB + 8f),
                                size = Size(barW, hB),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                        drawPair(0, ganjilAvg.toFloat(), genapAvg.toFloat())
                        drawPair(1, ganjilAttendPct.toFloat(), genapAttendPct.toFloat())
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        Text("Rata Nilai", style = MaterialTheme.typography.labelMedium)
                        Text("Kehadiran (%)", style = MaterialTheme.typography.labelMedium)
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "Ganjil: ${String.format(Locale.US, "%.1f", ganjilAvg)} • Hadir $ganjilAttendPct% (${ganjil.size})",
                            style = MaterialTheme.typography.bodySmall,
                            color = primaryColor
                        )
                        Text(
                            "Genap: ${String.format(Locale.US, "%.1f", genapAvg)} • Hadir $genapAttendPct% (${genap.size})",
                            style = MaterialTheme.typography.bodySmall,
                            color = secondaryColor
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Sebaran 8 Dimensi Profil Lulusan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    MasteryLevel.entries.forEach { lvl ->
                        val cnt = dimCounts[lvl] ?: 0
                        val frac = cnt.toFloat() / totalObs.toFloat()
                        val col = when (lvl) {
                            MasteryLevel.SB -> StatusReadyGreen
                            MasteryLevel.BSH -> primaryColor
                            MasteryLevel.MB -> secondaryColor
                            MasteryLevel.BB -> Color(0xFFB3261E)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${lvl.code} • ${lvl.label}", style = MaterialTheme.typography.bodySmall)
                            Text("$cnt data", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = { frac },
                            color = col,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Button(
                onClick = {
                    TrendAndFlashcardPdfExporter.printSemesterTrendReport(
                        context = context,
                        profile = profile,
                        ganjilAvg = ganjilAvg,
                        genapAvg = genapAvg,
                        ganjilAttendancePct = ganjilAttendPct,
                        genapAttendancePct = genapAttendPct,
                        ganjilCount = ganjil.size,
                        genapCount = genap.size,
                        dimensionLevelCounts = dimCounts
                    )
                    onNotify("Menyiapkan PDF Laporan Tren Lintas Semester...")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("print_trend_report_button")
            ) {
                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cetak Laporan Tren (PDF)")
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
