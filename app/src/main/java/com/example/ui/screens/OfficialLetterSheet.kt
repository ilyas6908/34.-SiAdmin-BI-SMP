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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.DateTimeUtil
import com.example.core.OfficialLetterRecord
import com.example.core.OfficialLetterStore
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.Build18PdfExporter
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficialLetterSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var letters by remember { mutableStateOf(OfficialLetterStore.loadAll(context)) }
    var letterType by remember { mutableStateOf("Aktif") }
    var letterNumber by remember {
        mutableStateOf(OfficialLetterStore.suggestLetterNumber("Aktif", letters.size))
    }
    var studentName by remember { mutableStateOf(students.firstOrNull()?.fullName.orEmpty()) }
    var nisn by remember { mutableStateOf(students.firstOrNull()?.nisn.orEmpty()) }
    var classGroup by remember { mutableStateOf(students.firstOrNull()?.classGroup ?: "VIII-A") }
    var purpose by remember { mutableStateOf("administrasi beasiswa / keperluan sekolah") }
    var eventDate by remember { mutableStateOf(DateTimeUtil.todayDisplayLong()) }
    var eventPlace by remember { mutableStateOf("Kabupaten Mojokerto") }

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
                Icon(Icons.Rounded.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("Generator Surat Resmi Siswa PDF", style = MaterialTheme.typography.titleMedium)
                    Text("Keterangan Aktif, Lomba FLS2N/OSN & Dispensasi berkop resmi", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OfficialLetterStore.letterTypes.forEach { t ->
                    FilterChip(
                        selected = letterType == t,
                        onClick = {
                            letterType = t
                            letterNumber = OfficialLetterStore.suggestLetterNumber(t, letters.size)
                            purpose = when (t) {
                                "Lomba" -> "Lomba Baca Puisi / Literasi Tingkat Kabupaten"
                                "Dispensasi" -> "Pemusatan Latihan & Kegiatan Lomba Siswa"
                                else -> "administrasi beasiswa / keperluan sekolah"
                            }
                        },
                        label = {
                            Text(
                                when (t) {
                                    "Aktif" -> "Keterangan Aktif"
                                    "Lomba" -> "Tugas Lomba"
                                    else -> "Dispensasi"
                                }
                            )
                        }
                    )
                }
            }

            OutlinedTextField(value = letterNumber, onValueChange = { letterNumber = it }, label = { Text("Nomor Surat") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = studentName, onValueChange = { studentName = it }, label = { Text("Nama Siswa") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("letter_student_name"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = nisn, onValueChange = { nisn = it }, label = { Text("NISN") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = classGroup, onValueChange = { classGroup = it }, label = { Text("Kelas") }, singleLine = true, modifier = Modifier.weight(0.7f))
            }
            OutlinedTextField(value = purpose, onValueChange = { purpose = it }, label = { Text("Keperluan / Nama Kegiatan") }, modifier = Modifier.fillMaxWidth())
            if (letterType != "Aktif") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = eventDate, onValueChange = { eventDate = it }, label = { Text("Tanggal Kegiatan") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = eventPlace, onValueChange = { eventPlace = it }, label = { Text("Tempat") }, singleLine = true, modifier = Modifier.weight(1f))
                }
            }

            Button(
                onClick = {
                    if (studentName.isBlank()) {
                        onNotify("Isi nama siswa terlebih dahulu.")
                        return@Button
                    }
                    val rec = OfficialLetterRecord(
                        id = UUID.randomUUID().toString(),
                        letterType = letterType,
                        letterNumber = letterNumber.trim(),
                        studentName = studentName.trim(),
                        nisn = nisn.trim(),
                        classGroup = classGroup.trim().ifBlank { "VIII-A" },
                        eventOrPurpose = purpose.trim(),
                        eventDate = eventDate.trim(),
                        eventPlace = eventPlace.trim(),
                        issuedDateIso = DateTimeUtil.todayIso()
                    )
                    letters = OfficialLetterStore.save(context, rec)
                    letterNumber = OfficialLetterStore.suggestLetterNumber(letterType, letters.size)
                    Build18PdfExporter.printOfficialLetterPdf(context, profile, rec)
                    onNotify("Surat tersimpan & menyiapkan cetak PDF resmi...")
                },
                modifier = Modifier.fillMaxWidth().testTag("generate_official_letter_pdf_button")
            ) {
                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Simpan & Cetak Surat PDF Resmi")
            }

            if (letters.isNotEmpty()) {
                Text("Riwayat Surat (${letters.size})", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                letters.forEach { rec ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${rec.letterType} — ${rec.studentName} (${rec.classGroup})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${rec.letterNumber} • ${rec.issuedDateIso}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OutlinedButton(
                                onClick = {
                                    Build18PdfExporter.printOfficialLetterPdf(context, profile, rec)
                                    onNotify("Mencetak ulang surat ${rec.studentName}...")
                                }
                            ) {
                                Text("PDF")
                            }
                            IconButton(onClick = { letters = OfficialLetterStore.delete(context, rec.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus riwayat surat")
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
