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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.DateTimeUtil
import com.example.core.ExamAdminStore
import com.example.core.ExamBeritaAcaraRecord
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.Build12PdfExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamAdminSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Berita Acara, 1 = Surat Tugas
    val classGroups = remember(students) {
        students.map { it.classGroup }.filter { it.isNotBlank() }.distinct().sorted()
    }
    var selectedClass by remember(classGroups) {
        mutableStateOf(classGroups.firstOrNull() ?: "VII-A")
    }
    val rombelStudents = remember(students, selectedClass) {
        students.filter { it.classGroup.equals(selectedClass, ignoreCase = true) }
    }

    var examType by remember { mutableStateOf("Sumatif Akhir Semester (SAS)") }
    var subjectName by remember { mutableStateOf("Bahasa Indonesia") }
    var roomName by remember { mutableStateOf("Ruang 01") }
    var dateDisplay by remember { mutableStateOf(DateTimeUtil.todayDisplayLong()) }
    var timeRange by remember { mutableStateOf("07.30 – 09.30 WIB") }
    var proctor1Name by remember { mutableStateOf(profile?.teacherName.orEmpty()) }
    var proctor1Nip by remember { mutableStateOf(profile?.teacherNip.orEmpty()) }
    var proctor2Name by remember { mutableStateOf("") }
    var proctor2Nip by remember { mutableStateOf("") }
    var expectedText by remember(rombelStudents.size) { mutableStateOf(rombelStudents.size.toString()) }
    var presentText by remember(rombelStudents.size) { mutableStateOf(rombelStudents.size.toString()) }
    var absentNotes by remember { mutableStateOf("") }
    var incidentNotes by remember { mutableStateOf("Pelaksanaan berjalan tertib, aman, dan lancar.") }

    var letterNumber by remember { mutableStateOf("") }
    var assigneeName by remember { mutableStateOf(profile?.teacherName.orEmpty()) }
    var assigneeNip by remember { mutableStateOf(profile?.teacherNip.orEmpty()) }
    var taskRole by remember { mutableStateOf("Pengawas Ruang Ujian") }
    var taskBasis by remember { mutableStateOf("Keputusan Kepala Sekolah tentang Pelaksanaan Ujian Semester") }

    var savedDocs by remember { mutableStateOf(ExamAdminStore.loadAll(context)) }

    fun buildRecord(): ExamBeritaAcaraRecord {
        val exp = expectedText.toIntOrNull() ?: rombelStudents.size
        val prs = presentText.toIntOrNull() ?: exp
        return ExamBeritaAcaraRecord(
            docType = if (activeTab == 0) "BERITA_ACARA" else "SURAT_TUGAS",
            letterNumber = letterNumber,
            examType = examType,
            subjectName = subjectName,
            classGroup = selectedClass,
            roomName = roomName,
            dateDisplay = dateDisplay,
            timeRange = timeRange,
            proctor1Name = proctor1Name,
            proctor1Nip = proctor1Nip,
            proctor2Name = proctor2Name,
            proctor2Nip = proctor2Nip,
            totalExpected = exp,
            totalPresent = prs,
            totalAbsent = (exp - prs).coerceAtLeast(0),
            absentNotes = absentNotes,
            incidentNotes = incidentNotes,
            assigneeName = assigneeName,
            assigneeNip = assigneeNip,
            taskRole = taskRole,
            taskBasis = taskBasis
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
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Assignment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("Berita Acara & Surat Tugas Ujian", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Dokumen resmi STS/SAS/SAT lengkap dengan daftar hadir peserta ujian.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            PrimaryTabRow(selectedTabIndex = activeTab) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Berita Acara", fontWeight = if (activeTab == 0) FontWeight.Bold else FontWeight.Medium) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Surat Tugas", fontWeight = if (activeTab == 1) FontWeight.Bold else FontWeight.Medium) }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Sumatif Tengah Semester (STS)", "Sumatif Akhir Semester (SAS)", "Sumatif Akhir Tahun (SAT)").forEach { label ->
                    FilterChip(selected = examType == label, onClick = { examType = label }, label = { Text(label.substringAfter("(").substringBefore(")")) })
                }
            }

            if (activeTab == 0) {
                if (classGroups.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        classGroups.forEach { rombel ->
                            FilterChip(selected = selectedClass == rombel, onClick = { selectedClass = rombel }, label = { Text(rombel) })
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = roomName, onValueChange = { roomName = it }, label = { Text("Ruang") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = timeRange, onValueChange = { timeRange = it }, label = { Text("Jam") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = dateDisplay, onValueChange = { dateDisplay = it }, label = { Text("Hari / Tanggal Ujian") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = expectedText,
                        onValueChange = { expectedText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Peserta") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = presentText,
                        onValueChange = { presentText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Hadir") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(value = proctor1Name, onValueChange = { proctor1Name = it }, label = { Text("Pengawas Ruang 1") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = proctor2Name, onValueChange = { proctor2Name = it }, label = { Text("Pengawas Ruang 2 (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = absentNotes, onValueChange = { absentNotes = it }, label = { Text("Nama / No. Absen Tidak Hadir") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = incidentNotes, onValueChange = { incidentNotes = it }, label = { Text("Catatan Kejadian Khusus") }, modifier = Modifier.fillMaxWidth())
            } else {
                OutlinedTextField(value = letterNumber, onValueChange = { letterNumber = it }, label = { Text("Nomor Surat Tugas") }, placeholder = { Text("Mis. 421.3/108/SMP/2027") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = assigneeName, onValueChange = { assigneeName = it }, label = { Text("Nama Guru / Petugas") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = assigneeNip, onValueChange = { assigneeNip = it }, label = { Text("NIP / NUPTK") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = taskRole, onValueChange = { taskRole = it }, label = { Text("Jabatan / Tugas") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = taskBasis, onValueChange = { taskBasis = it }, label = { Text("Dasar Surat") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = dateDisplay, onValueChange = { dateDisplay = it }, label = { Text("Tanggal") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = roomName, onValueChange = { roomName = it }, label = { Text("Tempat/Ruang") }, singleLine = true, modifier = Modifier.weight(1f))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        ExamAdminStore.save(context, buildRecord())
                        savedDocs = ExamAdminStore.loadAll(context)
                        onNotify("Draf dokumen ujian disimpan.")
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Simpan")
                }
                Button(
                    onClick = {
                        val rec = buildRecord()
                        ExamAdminStore.save(context, rec)
                        savedDocs = ExamAdminStore.loadAll(context)
                        if (activeTab == 0) {
                            Build12PdfExporter.printExamBeritaAcara(context, profile, rec, rombelStudents)
                            onNotify("Menyiapkan Berita Acara + Daftar Hadir PDF (2 hal.)...")
                        } else {
                            Build12PdfExporter.printExamSuratTugas(context, profile, rec)
                            onNotify("Menyiapkan cetak Surat Tugas PDF...")
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("print_exam_admin_pdf_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cetak PDF")
                }
            }

            if (savedDocs.isNotEmpty()) {
                HorizontalDivider()
                Text("Arsip Dokumen Ujian", style = MaterialTheme.typography.titleSmall)
                savedDocs.take(6).forEach { d ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (d.docType == "BERITA_ACARA") "Berita Acara • ${d.classGroup}" else "Surat Tugas • ${d.assigneeName}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Text("${d.examType} • ${d.dateDisplay}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = {
                                if (d.docType == "BERITA_ACARA") {
                                    Build12PdfExporter.printExamBeritaAcara(
                                        context,
                                        profile,
                                        d,
                                        students.filter { it.classGroup.equals(d.classGroup, ignoreCase = true) }
                                    )
                                } else {
                                    Build12PdfExporter.printExamSuratTugas(context, profile, d)
                                }
                            }) {
                                Icon(Icons.Rounded.Print, contentDescription = "Cetak arsip", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = {
                                ExamAdminStore.delete(context, d.id)
                                savedDocs = ExamAdminStore.loadAll(context)
                            }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
