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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AssessmentRecord
import com.example.data.AttendanceStatus
import com.example.ui.theme.StatusReadyGreen
import java.util.Locale

private val ChartColorSakit = Color(0xFFC4922B)
private val ChartColorIzin = Color(0xFF3E6BA8)
private val ChartColorAlpha = Color(0xFFB3261E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressAnalyticsSheet(
    assessments: List<AssessmentRecord>,
    kktp: Int = 75,
    onDismiss: () -> Unit
) {
    val byClass = remember(assessments) {
        assessments
            .groupBy { it.classGroup.ifBlank { "Kls ${it.grade}" } }
            .toSortedMap()
            .map { (group, list) ->
                Triple(group, list.map { it.score }.average(), list.count { it.score >= kktp } * 100 / list.size)
            }
    }

    val total = assessments.size.coerceAtLeast(1)
    val hadir = assessments.count { it.attendanceStatus == AttendanceStatus.Hadir.name }
    val sakit = assessments.count { it.attendanceStatus == AttendanceStatus.Sakit.name }
    val izin = assessments.count { it.attendanceStatus == AttendanceStatus.Izin.name }
    val alpha = assessments.count { it.attendanceStatus == AttendanceStatus.Alpha.name }

    val primaryColor = MaterialTheme.colorScheme.primary
    val kktpLineColor = MaterialTheme.colorScheme.error
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Rekap Kehadiran & Grafik Progres", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Ringkasan perkembangan rata-rata nilai per rombel terhadap garis KKTP ($kktp) dan persentase kehadiran siswa.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (assessments.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Belum ada data nilai & kehadiran. Input nilai di tab Nilai atau Scan LJK AI terlebih dahulu.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                // Bar Chart: Average score per rombel vs KKTP line
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Rata-Rata Nilai per Rombel", style = MaterialTheme.typography.titleSmall)
                            Text("Garis merah = KKTP $kktp", fontSize = 10.sp, color = kktpLineColor)
                        }

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        ) {
                            val w = size.width
                            val h = size.height
                            val count = byClass.size.coerceAtLeast(1)
                            val slotW = w / count
                            val barW = (slotW * 0.56f).coerceAtMost(64f)

                            // Horizontal guide lines (50, 75/KKTP, 100)
                            val kktpY = h * (1f - (kktp.coerceIn(0, 100) / 100f))
                            drawLine(
                                color = kktpLineColor,
                                start = Offset(0f, kktpY),
                                end = Offset(w, kktpY),
                                strokeWidth = 2.5f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                            )

                            byClass.forEachIndexed { idx, (_, avg, _) ->
                                val cx = idx * slotW + slotW / 2f
                                val barH = (h * (avg.toFloat().coerceIn(0f, 100f) / 100f)).coerceAtLeast(6f)
                                drawRoundRect(
                                    color = trackColor,
                                    topLeft = Offset(cx - barW / 2f, 0f),
                                    size = Size(barW, h),
                                    cornerRadius = CornerRadius(10f, 10f)
                                )
                                drawRoundRect(
                                    color = if (avg >= kktp) StatusReadyGreen else primaryColor,
                                    topLeft = Offset(cx - barW / 2f, h - barH),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(10f, 10f)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            byClass.forEach { (group, avg, masteryPct) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(group, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text(
                                        String.format(Locale("id", "ID"), "%.1f", avg),
                                        fontSize = 11.sp,
                                        color = if (avg >= kktp) StatusReadyGreen else MaterialTheme.colorScheme.error
                                    )
                                    Text("Tuntas $masteryPct%", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                // Attendance Breakdown
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Rekap Kehadiran (${assessments.size} catatan asesmen)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        AttendanceBar("Hadir (H)", hadir, total, StatusReadyGreen)
                        AttendanceBar("Sakit (S)", sakit, total, ChartColorSakit)
                        AttendanceBar("Izin (I)", izin, total, ChartColorIzin)
                        AttendanceBar("Alpha (A)", alpha, total, ChartColorAlpha)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun AttendanceBar(label: String, count: Int, total: Int, barColor: Color) {
    val pct = ((count * 100.0) / total.coerceAtLeast(1)).toInt()
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            Text("$count catatan ($pct%)", style = MaterialTheme.typography.bodySmall, color = barColor, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { (count.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f) },
            color = barColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        )
    }
}
