package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.core.ExamCountdownStore
import com.example.core.ExamMilestone
import com.example.ui.theme.StatusReadyContainer
import com.example.ui.theme.StatusReadyGreen
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamCountdownSheet(
    onDismiss: () -> Unit,
    onChanged: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var items by remember { mutableStateOf(ExamCountdownStore.loadAll(context)) }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("SAS") }
    var targetDateIso by remember { mutableStateOf(DateTimeUtil.todayIso()) }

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
                Icon(Icons.Rounded.EventAvailable, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Jadwal Ujian & Tenggat Rapor", style = MaterialTheme.typography.headlineSmall)
            }
            Text(
                "Pantau hitung mundur STS/SAS/SAT serta daftar cek kesiapan naskah soal dan koreksi sebelum pembagian rapor.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("STS", "SAS", "SAT", "RAPOR", "HARIAN").forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Nama Agenda (mis. SAS Ganjil Bahasa Indonesia)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = {
                    val cal = Calendar.getInstance()
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            targetDateIso = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)
                        },
                        cal.get(Calendar.YEAR),
                        cal.get(Calendar.MONTH),
                        cal.get(Calendar.DAY_OF_MONTH)
                    ).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tanggal Target: ${DateTimeUtil.formatIsoToDisplay(targetDateIso)}")
            }

            Button(
                onClick = {
                    if (title.isBlank()) {
                        onNotify("Isi nama agenda ujian atau tenggat terlebih dahulu.")
                    } else {
                        ExamCountdownStore.upsert(
                            context,
                            ExamMilestone(
                                title = title.trim(),
                                category = category,
                                targetDateIso = targetDateIso
                            )
                        )
                        items = ExamCountdownStore.loadAll(context)
                        title = ""
                        onChanged()
                        onNotify("Agenda ujian berhasil ditambahkan.")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_exam_milestone_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tambah Jadwal & Checklist")
            }

            HorizontalDivider()
            items.forEach { m ->
                val pct = m.readinessPercent()
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (m.daysRemaining() in 0..7) MaterialTheme.colorScheme.errorContainer else StatusReadyContainer
                            ) {
                                Text(
                                    text = m.countdownBadge(),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (m.daysRemaining() in 0..7) MaterialTheme.colorScheme.error else StatusReadyGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${m.category} • ${m.title}", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${DateTimeUtil.formatIsoToDisplay(m.targetDateIso)} • Kesiapan $pct%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    ExamCountdownStore.delete(context, m.id)
                                    items = ExamCountdownStore.loadAll(context)
                                    onChanged()
                                }
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Hapus jadwal ujian",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { pct / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        m.checklist.forEachIndexed { idx, chk ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val updatedList = m.checklist.toMutableList()
                                        updatedList[idx] = chk.copy(done = !chk.done)
                                        ExamCountdownStore.upsert(context, m.copy(checklist = updatedList))
                                        items = ExamCountdownStore.loadAll(context)
                                        onChanged()
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = chk.done,
                                    onCheckedChange = { checked ->
                                        val updatedList = m.checklist.toMutableList()
                                        updatedList[idx] = chk.copy(done = checked)
                                        ExamCountdownStore.upsert(context, m.copy(checklist = updatedList))
                                        items = ExamCountdownStore.loadAll(context)
                                        onChanged()
                                    }
                                )
                                Text(chk.label, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
