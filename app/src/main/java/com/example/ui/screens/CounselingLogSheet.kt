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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Psychology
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
import com.example.core.CounselingLogEntry
import com.example.core.CounselingLogStore
import com.example.core.DateTimeUtil
import com.example.core.GraduateDimension
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.Build12PdfExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounselingLogSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var logs by remember { mutableStateOf(CounselingLogStore.loadAll(context)) }
    var filterType by remember { mutableStateOf("Semua") }

    var selectedStudentName by remember(students) { mutableStateOf(students.firstOrNull()?.fullName.orEmpty()) }
    var selectedClassGroup by remember(students) { mutableStateOf(students.firstOrNull()?.classGroup ?: "VII-A") }
    var entryType by remember { mutableStateOf("Apresiasi") }
    var category by remember { mutableStateOf(CounselingLogStore.appreciationCategories.first()) }
    var dimensionLink by remember { mutableStateOf(GraduateDimension.KOMUNIKASI.shortLabel) }
    var description by remember { mutableStateOf("") }
    var followUp by remember { mutableStateOf("") }

    val filtered = remember(logs, filterType) {
        if (filterType == "Semua") logs else logs.filter { it.entryType == filterType }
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
                Icon(Icons.Rounded.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("Konseling & Apresiasi Siswa", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Catat apresiasi positif maupun pembinaan kedisiplinan terhubung 8 Dimensi Lulusan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFD9F0E6),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Apresiasi", style = MaterialTheme.typography.labelSmall, color = Color(0xFF1E6F50))
                        Text("${logs.count { it.entryType == "Apresiasi" }}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF1E6F50))
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF9E1DF),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Pembinaan", style = MaterialTheme.typography.labelSmall, color = Color(0xFF8C2D25))
                        Text("${logs.count { it.entryType != "Apresiasi" }}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF8C2D25))
                    }
                }
            }

            if (students.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    students.take(30).forEach { st ->
                        FilterChip(
                            selected = selectedStudentName == st.fullName,
                            onClick = {
                                selectedStudentName = st.fullName
                                selectedClassGroup = st.classGroup
                            },
                            label = { Text("${st.fullName} (${st.classGroup})") }
                        )
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = selectedStudentName, onValueChange = { selectedStudentName = it }, label = { Text("Nama Siswa") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = selectedClassGroup, onValueChange = { selectedClassGroup = it }, label = { Text("Rombel") }, singleLine = true, modifier = Modifier.width(100.dp))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = entryType == "Apresiasi",
                    onClick = {
                        entryType = "Apresiasi"
                        category = CounselingLogStore.appreciationCategories.first()
                    },
                    label = { Text("Apresiasi Positif") }
                )
                FilterChip(
                    selected = entryType == "Pembinaan",
                    onClick = {
                        entryType = "Pembinaan"
                        category = CounselingLogStore.coachingCategories.first()
                    },
                    label = { Text("Pembinaan / Konseling") }
                )
            }

            val categories = if (entryType == "Apresiasi") CounselingLogStore.appreciationCategories else CounselingLogStore.coachingCategories
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GraduateDimension.entries.forEach { dim ->
                    FilterChip(
                        selected = dimensionLink == dim.shortLabel,
                        onClick = { dimensionLink = dim.shortLabel },
                        label = { Text(dim.shortLabel) }
                    )
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Uraian Kejadian / Pencapaian *") },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("counseling_desc_input")
            )
            OutlinedTextField(
                value = followUp,
                onValueChange = { followUp = it },
                label = { Text("Tindak Lanjut Guru / Wali Kelas") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        if (selectedStudentName.isBlank() || description.isBlank()) {
                            onNotify("Isi nama siswa dan uraian catatan terlebih dahulu.")
                            return@Button
                        }
                        val item = CounselingLogEntry(
                            studentName = selectedStudentName.trim(),
                            classGroup = selectedClassGroup.trim().ifBlank { "VII-A" },
                            entryType = entryType,
                            category = category,
                            dimensionLink = dimensionLink,
                            description = description.trim(),
                            followUp = followUp.trim(),
                            dateDisplay = DateTimeUtil.todayDisplayLong(),
                            resolved = entryType == "Apresiasi"
                        )
                        CounselingLogStore.addOrUpdate(context, item)
                        logs = CounselingLogStore.loadAll(context)
                        description = ""
                        followUp = ""
                        onNotify("Catatan $entryType tersimpan.")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_counseling_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Simpan Catatan")
                }
                OutlinedButton(
                    onClick = {
                        Build12PdfExporter.printCounselingReport(context, profile, filtered)
                        onNotify("Menyiapkan cetak rekap konseling PDF...")
                    },
                    enabled = filtered.isNotEmpty()
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF")
                }
            }

            HorizontalDivider()
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Semua", "Apresiasi", "Pembinaan").forEach { ft ->
                    FilterChip(selected = filterType == ft, onClick = { filterType = ft }, label = { Text(ft) })
                }
            }

            filtered.forEach { e ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "${e.studentName} (${e.classGroup}) • ${e.entryType}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (e.entryType == "Apresiasi") Color(0xFF1E6F50) else Color(0xFF8C2D25)
                            )
                            Text("${e.category} • Dimensi: ${e.dimensionLink}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(e.description, style = MaterialTheme.typography.bodySmall)
                            if (e.followUp.isNotBlank()) {
                                Text("Tindak lanjut: ${e.followUp}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("${e.dateDisplay} • ${if (e.resolved) "Selesai" else "Dipantau"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column {
                            IconButton(onClick = {
                                CounselingLogStore.addOrUpdate(context, e.copy(resolved = !e.resolved))
                                logs = CounselingLogStore.loadAll(context)
                            }) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = "Tandai selesai",
                                    tint = if (e.resolved) Color(0xFF1E6F50) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = {
                                CounselingLogStore.delete(context, e.id)
                                logs = CounselingLogStore.loadAll(context)
                            }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus catatan", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
