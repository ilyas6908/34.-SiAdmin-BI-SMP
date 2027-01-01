package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.core.DateTimeUtil
import com.example.core.ProjectAgendaItem
import com.example.core.ProjectAgendaStore
import com.example.data.TeacherProfile
import com.example.print.Build20PdfExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectAgendaSheet(
    profile: TeacherProfile?,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var items by remember { mutableStateOf(ProjectAgendaStore.loadAll(context)) }
    var gradeFilter by remember { mutableIntStateOf(0) } // 0 = Semua
    var showForm by remember { mutableStateOf(false) }

    var newTitle by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("Puisi") }
    var newGrade by remember { mutableIntStateOf(7) }
    var newClassGroup by remember { mutableStateOf("VII-A") }
    var newDueDate by remember { mutableStateOf(DateTimeUtil.todayIso()) }
    var newNotes by remember { mutableStateOf("") }

    val filtered = remember(items, gradeFilter) {
        if (gradeFilter == 0) items else items.filter { it.grade == gradeFilter }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Agenda Proyek & Tenggat Tugas",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Jadwal proyek Bahasa Indonesia per rombel siap cetak papan pengumuman.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showForm = !showForm },
                    modifier = Modifier.weight(1f).testTag("agenda_toggle_form_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (showForm) "Tutup Form" else "Tambah Proyek")
                }
                OutlinedButton(
                    onClick = {
                        val label = if (gradeFilter == 0) "Semua Kelas (VII–IX)" else "Kelas $gradeFilter"
                        Build20PdfExporter.printProjectAgendaPdf(context, profile, filtered, label)
                        onNotify("Menyiapkan papan pengumuman PDF...")
                    },
                    enabled = filtered.isNotEmpty(),
                    modifier = Modifier.weight(1f).testTag("agenda_print_pdf_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cetak Papan PDF")
                }
            }

            if (showForm) {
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
                            label = { Text("Judul Proyek") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("agenda_title_input")
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ProjectAgendaStore.categories.forEach { cat ->
                                FilterChip(
                                    selected = newCategory == cat,
                                    onClick = { newCategory = cat },
                                    label = { Text(cat) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(7, 8, 9).forEach { g ->
                                FilterChip(
                                    selected = newGrade == g,
                                    onClick = {
                                        newGrade = g
                                        newClassGroup = when (g) {
                                            7 -> "VII-A"
                                            8 -> "VIII-A"
                                            else -> "IX-A"
                                        }
                                    },
                                    label = { Text("Kls $g") }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newClassGroup,
                                onValueChange = { newClassGroup = it },
                                label = { Text("Rombel") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newDueDate,
                                onValueChange = { newDueDate = it },
                                label = { Text("Tenggat (YYYY-MM-DD)") },
                                singleLine = true,
                                modifier = Modifier.weight(1.3f)
                            )
                        }
                        OutlinedTextField(
                            value = newNotes,
                            onValueChange = { newNotes = it },
                            label = { Text("Instruksi Singkat") },
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                if (newTitle.isBlank()) {
                                    onNotify("Judul proyek wajib diisi.")
                                } else {
                                    items = ProjectAgendaStore.upsert(
                                        context,
                                        ProjectAgendaItem(
                                            title = newTitle.trim(),
                                            category = newCategory,
                                            grade = newGrade,
                                            classGroup = newClassGroup.trim().ifBlank { "VII-A" },
                                            dueDateIso = newDueDate.trim().ifBlank { DateTimeUtil.todayIso() },
                                            notes = newNotes.trim()
                                        )
                                    )
                                    newTitle = ""
                                    newNotes = ""
                                    showForm = false
                                    onNotify("Agenda proyek berhasil disimpan.")
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("agenda_save_button")
                        ) {
                            Text("Simpan Agenda Proyek")
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0 to "Semua", 7 to "Kls 7", 8 to "Kls 8", 9 to "Kls 9").forEach { (g, lbl) ->
                    FilterChip(
                        selected = gradeFilter == g,
                        onClick = { gradeFilter = g },
                        label = { Text(lbl) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp, max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    val done = item.status == "Selesai"
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    items = ProjectAgendaStore.toggleStatus(context, item.id)
                                }
                            ) {
                                Icon(
                                    imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = if (done) "Tandai aktif" else "Tandai selesai",
                                    tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                )
                                Text(
                                    text = "${item.category} • ${item.classGroup} • ${DateTimeUtil.formatIsoToDisplay(item.dueDateIso)} • ${item.badgeText()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
                                )
                                if (item.notes.isNotBlank()) {
                                    Text(
                                        text = item.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    items = ProjectAgendaStore.delete(context, item.id)
                                    onNotify("Agenda dihapus.")
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Hapus agenda",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.padding(bottom = 14.dp))
        }
    }
}
