package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderShared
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.DailyAttendanceStore
import com.example.core.ExtraPeerAssessmentStore
import com.example.core.GraduateProfileStore
import com.example.core.LiteracyLogStore
import com.example.core.MadingPortfolioStore
import com.example.core.ParentMeetingStore
import com.example.data.AssessmentRecord
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.Build20PdfExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentPortfolioSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    assessments: List<AssessmentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedId by remember(students) { mutableStateOf(students.firstOrNull()?.id ?: "") }
    val selected = students.firstOrNull { it.id == selectedId } ?: students.firstOrNull()

    val allAttendance = remember { DailyAttendanceStore.loadAll(context) }
    val allLiteracy = remember { LiteracyLogStore.loadAll(context) }
    val allMading = remember { MadingPortfolioStore.loadAll(context) }
    val allExtras = remember { ExtraPeerAssessmentStore.loadExtras(context) }
    val allPeers = remember { ExtraPeerAssessmentStore.loadPeers(context) }
    val allGraduate = remember { GraduateProfileStore.loadAll(context) }
    val allMeetings = remember { ParentMeetingStore.loadAll(context) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.FolderShared, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text(
                        text = "Bundel Portofolio Digital Siswa",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "1 klik menggabungkan seluruh rekam jejak semester siswa ke 1 berkas A4 PDF resmi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (selected == null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tambahkan data siswa terlebih dahulu di menu Nilai → Siswa agar dapat membuat bundel portofolio.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                Text("Pilih Siswa", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    students.forEach { st ->
                        FilterChip(
                            selected = st.id == selected.id,
                            onClick = { selectedId = st.id },
                            label = { Text("${st.fullName} (${st.classGroup})") }
                        )
                    }
                }

                val matchName = { s: String -> s.trim().equals(selected.fullName.trim(), ignoreCase = true) }
                val stAssessments = assessments.filter { it.studentId == selected.id || matchName(it.studentName) }
                val stAttendance = allAttendance.filter { it.studentId == selected.id || matchName(it.studentName) }
                val stLiteracy = allLiteracy.filter { it.studentId == selected.id || matchName(it.studentName) }
                val stMading = allMading.filter { matchName(it.authorName) }
                val stExtras = allExtras.filter { matchName(it.studentName) }
                val stPeers = allPeers.filter { matchName(it.targetName) }
                val stGraduate = allGraduate.filter { it.studentId == selected.id || matchName(it.studentName) }
                val stMeetings = allMeetings.filter { matchName(it.studentName) }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(selected.fullName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("NISN: ${selected.nisn.ifBlank { "-" }} • Kelas: ${selected.classGroup}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        SummaryRow("Rekap Nilai Akademik", "${stAssessments.size} asesmen")
                        SummaryRow("Presensi Harian", "${stAttendance.size} catatan hari")
                        SummaryRow("Literasi Sekolah (GLS)", "${stLiteracy.size} buku dibaca")
                        SummaryRow("Karya Mading", "${stMading.size} karya")
                        SummaryRow("Ekskul & Peer Assessment", "${stExtras.size} ekskul • ${stPeers.size} peer")
                        SummaryRow("8 Dimensi Profil Lulusan", "${stGraduate.size} observasi")
                        SummaryRow("Pertemuan Wali Murid", "${stMeetings.size} catatan")
                    }
                }

                Button(
                    onClick = {
                        Build20PdfExporter.printStudentPortfolioBundlePdf(
                            context = context,
                            profile = profile,
                            student = selected,
                            assessments = stAssessments,
                            attendance = stAttendance,
                            literacyLogs = stLiteracy,
                            madingWorks = stMading,
                            extras = stExtras,
                            peers = stPeers,
                            graduateObs = stGraduate,
                            meetings = stMeetings
                        )
                        onNotify("Menyiapkan bundel portofolio PDF untuk ${selected.fullName}...")
                    },
                    modifier = Modifier.fillMaxWidth().testTag("portfolio_print_bundle_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cetak Bundel Portofolio (1-Klik PDF)")
                }
            }
            Spacer(modifier = Modifier.padding(bottom = 16.dp))
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
    }
}
