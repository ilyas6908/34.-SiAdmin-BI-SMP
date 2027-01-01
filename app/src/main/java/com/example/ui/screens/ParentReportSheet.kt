package com.example.ui.screens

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContactMail
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.example.core.DateTimeUtil
import com.example.core.GraduateProfileStore
import com.example.core.LiteracyLogStore
import com.example.core.MasteryLevel
import com.example.data.AssessmentRecord
import com.example.data.AttendanceStatus
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.Build11PdfExporter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentReportSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    assessments: List<AssessmentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var isInvitation by remember { mutableStateOf(false) }
    var selectedStudentId by remember(students) { mutableStateOf(students.firstOrNull()?.id.orEmpty()) }
    var manualName by remember { mutableStateOf("") }
    var manualClass by remember { mutableStateOf("VIII-A") }
    var meetingDate by remember { mutableStateOf(DateTimeUtil.todayDisplayLong()) }
    var meetingTime by remember { mutableStateOf("08.30 – 10.00 WIB") }
    var teacherNote by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.ContactMail, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Surat & Laporan Wali Murid", style = MaterialTheme.typography.headlineSmall)
            }
            Text(
                "Cetak ringkasan perkembangan belajar, kehadiran, 8 Dimensi Lulusan & GLS, atau Surat Undangan resmi orang tua (PDF).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !isInvitation,
                    onClick = { isInvitation = false },
                    label = { Text("Laporan Belajar") }
                )
                FilterChip(
                    selected = isInvitation,
                    onClick = { isInvitation = true },
                    label = { Text("Surat Undangan") }
                )
            }

            if (students.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    students.forEach { st ->
                        FilterChip(
                            selected = selectedStudentId == st.id,
                            onClick = { selectedStudentId = st.id },
                            label = { Text("${st.fullName} (${st.classGroup})") }
                        )
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = manualName,
                        onValueChange = { manualName = it },
                        label = { Text("Nama Siswa") },
                        singleLine = true,
                        modifier = Modifier.weight(0.65f)
                    )
                    OutlinedTextField(
                        value = manualClass,
                        onValueChange = { manualClass = it },
                        label = { Text("Kelas") },
                        singleLine = true,
                        modifier = Modifier.weight(0.35f)
                    )
                }
            }

            if (isInvitation) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = meetingDate,
                        onValueChange = { meetingDate = it },
                        label = { Text("Tanggal Pertemuan") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = meetingTime,
                        onValueChange = { meetingTime = it },
                        label = { Text("Waktu") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            OutlinedTextField(
                value = teacherNote,
                onValueChange = { teacherNote = it },
                label = { Text("Catatan / Pesan Pendampingan Orang Tua") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val chosen = students.firstOrNull { it.id == selectedStudentId }
                    val name = chosen?.fullName ?: manualName.trim()
                    val cls = chosen?.classGroup ?: manualClass.trim().ifBlank { "VIII-A" }
                    if (name.isBlank()) {
                        onNotify("Pilih siswa atau isi nama siswa terlebih dahulu.")
                    } else {
                        val stAssess = assessments.filter { it.studentName.equals(name, ignoreCase = true) }
                        val avgTxt = if (stAssess.isEmpty()) "Belum ada catatan nilai" else
                            String.format(Locale.US, "Rata-rata %.1f (%d asesmen)", stAssess.map { it.score }.average(), stAssess.size)
                        val h = stAssess.count { AttendanceStatus.fromRaw(it.attendanceStatus) == AttendanceStatus.Hadir }
                        val s = stAssess.count { AttendanceStatus.fromRaw(it.attendanceStatus) == AttendanceStatus.Sakit }
                        val iz = stAssess.count { AttendanceStatus.fromRaw(it.attendanceStatus) == AttendanceStatus.Izin }
                        val a = stAssess.count { AttendanceStatus.fromRaw(it.attendanceStatus) == AttendanceStatus.Alpha }
                        val attSummary = if (stAssess.isEmpty()) "Belum tercatat" else "Hadir $h • Sakit $s • Izin $iz • Alpha $a"

                        val dims = GraduateProfileStore.loadAll(context).filter { it.studentName.equals(name, ignoreCase = true) }
                        val dimSummary = if (dims.isEmpty()) "" else "${dims.size} observasi (${dims.count { MasteryLevel.fromRaw(it.level) == MasteryLevel.SB }} SB)"

                        val gls = LiteracyLogStore.loadAll(context).filter { it.studentName.equals(name, ignoreCase = true) }
                        val glsSummary = if (gls.isEmpty()) "" else "${gls.size} buku • ${gls.sumOf { it.pagesRead }} halaman"

                        Build11PdfExporter.printParentLetter(
                            context = context,
                            profile = profile,
                            isInvitation = isInvitation,
                            studentName = name,
                            classGroup = cls,
                            avgScoreText = avgTxt,
                            attendanceSummary = attSummary,
                            dimensionSummary = dimSummary,
                            literacySummary = glsSummary,
                            meetingDateDisplay = meetingDate.trim(),
                            meetingTime = meetingTime.trim(),
                            teacherNote = teacherNote.trim()
                        )
                        onNotify("Menyiapkan PDF ${if (isInvitation) "Surat Undangan" else "Laporan Belajar"} untuk $name...")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("print_parent_letter_button")
            ) {
                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isInvitation) "Cetak Surat Undangan (PDF)" else "Cetak Laporan Belajar (PDF)")
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
