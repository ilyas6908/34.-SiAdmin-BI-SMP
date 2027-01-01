package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Print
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.DateTimeUtil
import com.example.core.TaskChecklistItem
import com.example.core.TaskChecklistStore
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.Build13PdfExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskChecklistSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val classGroups = remember(students) {
        students.map { it.classGroup }.filter { it.isNotBlank() }.distinct().sorted()
    }
    var selectedClass by remember(classGroups) {
        mutableStateOf(classGroups.firstOrNull() ?: "VII-A")
    }
    var allTasks by remember { mutableStateOf(TaskChecklistStore.loadAll(context)) }
    var activeTaskId by remember { mutableStateOf(allTasks.firstOrNull()?.id) }

    var newTitle by remember { mutableStateOf("") }
    var newType by remember { mutableStateOf("LKPD") }
    var newDue by remember { mutableStateOf(DateTimeUtil.todayDisplayLong()) }

    val classStudents = remember(students, selectedClass) {
        students.filter { it.classGroup.equals(selectedClass, ignoreCase = true) }
            .ifEmpty { students }
            .sortedBy { it.fullName.lowercase() }
    }
    val classTasks = remember(allTasks, selectedClass) {
        allTasks.filter { it.classGroup.equals(selectedClass, ignoreCase = true) }
    }
    val activeTask = remember(classTasks, activeTaskId) {
        classTasks.firstOrNull { it.id == activeTaskId } ?: classTasks.firstOrNull()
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
                Icon(Icons.Rounded.FactCheck, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("Cek Kelengkapan Tugas & Tagihan", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Pantau pengumpulan LKPD, proyek, tugas harian & remedi per rombel.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (classGroups.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    classGroups.forEach { rombel ->
                        FilterChip(
                            selected = selectedClass == rombel,
                            onClick = { selectedClass = rombel },
                            label = { Text(rombel) }
                        )
                    }
                }
            }

            // Form tambah tugas baru
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Judul Tugas Baru (mis. LKPD 1 Teks Deskripsi)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("task_checklist_title_input")
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("LKPD", "Proyek", "Harian", "Remedi").forEach { t ->
                            FilterChip(selected = newType == t, onClick = { newType = t }, label = { Text(t) })
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newDue,
                            onValueChange = { newDue = it },
                            label = { Text("Tenggat") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (newTitle.isBlank()) {
                                    onNotify("Isi judul tugas terlebih dahulu.")
                                    return@Button
                                }
                                val item = TaskChecklistItem(
                                    classGroup = selectedClass,
                                    title = newTitle.trim(),
                                    taskType = newType,
                                    dueDisplay = newDue.trim()
                                )
                                TaskChecklistStore.upsert(context, item)
                                allTasks = TaskChecklistStore.loadAll(context)
                                activeTaskId = item.id
                                newTitle = ""
                                onNotify("Daftar cek tugas dibuat.")
                            },
                            modifier = Modifier.testTag("add_task_checklist_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Buat")
                        }
                    }
                }
            }

            if (classTasks.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    classTasks.forEach { t ->
                        FilterChip(
                            selected = activeTask?.id == t.id,
                            onClick = { activeTaskId = t.id },
                            label = { Text("${t.taskType}: ${t.title.take(18)}") }
                        )
                    }
                }
            }

            if (activeTask != null) {
                val keys = classStudents.map { it.id.ifBlank { it.fullName } }
                val pct = activeTask.completionPercent(keys)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activeTask.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(
                            "${activeTask.taskType} • Tenggat ${activeTask.dueDisplay.ifBlank { "-" }} • Tuntas $pct%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = {
                        TaskChecklistStore.delete(context, activeTask.id)
                        allTasks = TaskChecklistStore.loadAll(context)
                        activeTaskId = allTasks.firstOrNull()?.id
                        onNotify("Tugas dihapus.")
                    }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus tugas", tint = MaterialTheme.colorScheme.error)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            val updatedMap = activeTask.statusByStudent.toMutableMap()
                            classStudents.forEach { st ->
                                updatedMap[st.id.ifBlank { st.fullName }] = "SELESAI"
                            }
                            val updated = activeTask.copy(statusByStudent = updatedMap)
                            TaskChecklistStore.upsert(context, updated)
                            allTasks = TaskChecklistStore.loadAll(context)
                            onNotify("Semua siswa ditandai Selesai.")
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Semua Selesai")
                    }
                    Button(
                        onClick = {
                            Build13PdfExporter.printTaskChecklist(context, profile, activeTask, classStudents)
                            onNotify("Menyiapkan cetak PDF cek kelengkapan tugas...")
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("print_task_checklist_pdf_button")
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cetak PDF")
                    }
                }

                HorizontalDivider()
                if (classStudents.isEmpty()) {
                    Text(
                        "Belum ada siswa di rombel ini. Tambahkan siswa terlebih dahulu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    classStudents.forEach { st ->
                        val key = st.id.ifBlank { st.fullName }
                        val cur = activeTask.statusByStudent[key] ?: "BELUM"
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(st.fullName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(
                                        Triple("SELESAI", "Selesai", Color(0xFF1E6F50)),
                                        Triple("TERLAMBAT", "Terlambat", Color(0xFF9C7A2C)),
                                        Triple("BELUM", "Belum", Color(0xFF8C2D25))
                                    ).forEach { (code, label, tint) ->
                                        FilterChip(
                                            selected = cur == code,
                                            onClick = {
                                                val map = activeTask.statusByStudent.toMutableMap()
                                                map[key] = code
                                                TaskChecklistStore.upsert(context, activeTask.copy(statusByStudent = map))
                                                allTasks = TaskChecklistStore.loadAll(context)
                                            },
                                            label = {
                                                Text(
                                                    label,
                                                    fontWeight = if (cur == code) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (cur == code) tint else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
