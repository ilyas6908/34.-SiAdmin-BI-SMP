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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.NotificationsActive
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.DateTimeUtil
import com.example.core.IndonesianDays
import com.example.core.ScheduleEntry
import com.example.core.dayName
import com.example.core.todayScheduleDayOfWeek
import com.example.data.GradeLevels
import com.example.data.TeachingJournal
import com.example.data.defaultClassGroupForGrade

@Composable
fun TodayScheduleReminderCard(
    schedules: List<ScheduleEntry>,
    journals: List<TeachingJournal>,
    onQuickFillJournal: (ScheduleEntry) -> Unit,
    onManageSchedule: () -> Unit
) {
    val todayDay = remember { todayScheduleDayOfWeek() }
    val todayIso = remember { DateTimeUtil.todayIso() }
    val todayEntries = remember(schedules, todayDay) {
        schedules.filter { it.dayOfWeek == todayDay }
    }
    val loggedClassesToday = remember(journals, todayIso) {
        journals.filter { it.dateIso == todayIso }.map { it.classGroup.trim().lowercase() }.toSet()
    }
    val unloggedCount = todayEntries.count { it.classGroup.trim().lowercase() !in loggedClassesToday }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (unloggedCount > 0) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (unloggedCount > 0) MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (unloggedCount > 0) Icons.Rounded.NotificationsActive else Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = if (unloggedCount > 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (todayDay == 0) "Jadwal Mengajar (Hari Minggu)" else "Jadwal ${dayName(todayDay)}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = when {
                            schedules.isEmpty() -> "Atur jadwal mingguan agar pengingat jurnal otomatis tampil."
                            todayEntries.isEmpty() -> "Tidak ada jam mengajar hari ini."
                            unloggedCount > 0 -> "$unloggedCount kelas hari ini belum diisi jurnalnya."
                            else -> "Semua jurnal kelas hari ini sudah tercatat."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onManageSchedule,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("manage_schedule_button")
                ) {
                    Text("Jadwal")
                }
            }

            if (todayEntries.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                todayEntries.forEach { entry ->
                    val done = entry.classGroup.trim().lowercase() in loggedClassesToday
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kelas ${entry.classGroup} • Jam ${entry.lessonPeriod}" +
                                    if (entry.room.isNotBlank()) " (${entry.room})" else "",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = if (done) "Jurnal sudah terisi hari ini" else "Belum dicatat",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                            )
                        }
                        if (!done) {
                            Button(
                                onClick = { onQuickFillJournal(entry) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Isi Jurnal")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageScheduleSheet(
    schedules: List<ScheduleEntry>,
    onSaveAll: (List<ScheduleEntry>) -> Unit,
    onDismiss: () -> Unit
) {
    var dayOfWeek by remember { mutableIntStateOf(todayScheduleDayOfWeek().takeIf { it in 1..6 } ?: 1) }
    var grade by remember { mutableIntStateOf(7) }
    var classGroup by remember { mutableStateOf("VII-A") }
    var period by remember { mutableStateOf("1-2") }
    var room by remember { mutableStateOf("") }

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
            Text("Jadwal Mengajar Mingguan", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Simpan jadwal Bahasa Indonesia Anda untuk pengingat jurnal harian otomatis.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IndonesianDays.forEach { (num, label) ->
                    FilterChip(
                        selected = dayOfWeek == num,
                        onClick = { dayOfWeek = num },
                        label = { Text(label) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GradeLevels.forEach { g ->
                    FilterChip(
                        selected = grade == g,
                        onClick = {
                            grade = g
                            classGroup = defaultClassGroupForGrade(g)
                        },
                        label = { Text("Kls $g") }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = classGroup,
                    onValueChange = { classGroup = it },
                    label = { Text("Rombel") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = period,
                    onValueChange = { period = it },
                    label = { Text("Jam ke-") },
                    singleLine = true,
                    modifier = Modifier.weight(0.7f)
                )
                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Ruang") },
                    singleLine = true,
                    modifier = Modifier.weight(0.8f)
                )
            }

            Button(
                onClick = {
                    val newEntry = ScheduleEntry(
                        dayOfWeek = dayOfWeek,
                        grade = grade,
                        classGroup = classGroup.ifBlank { defaultClassGroupForGrade(grade) },
                        lessonPeriod = period.ifBlank { "1-2" },
                        room = room.trim()
                    )
                    onSaveAll((schedules + newEntry).sortedWith(compareBy({ it.dayOfWeek }, { it.lessonPeriod })))
                    room = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_schedule_entry_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tambah Jadwal")
            }

            if (schedules.isNotEmpty()) {
                HorizontalDivider()
                schedules.forEach { entry ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${dayName(entry.dayOfWeek)} • Kelas ${entry.classGroup}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Jam ke-${entry.lessonPeriod}" + if (entry.room.isNotBlank()) " • Ruang ${entry.room}" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { onSaveAll(schedules.filterNot { it.id == entry.id }) }
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Hapus jadwal",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
