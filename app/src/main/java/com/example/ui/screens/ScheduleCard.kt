package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.NotificationsOff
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
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.example.core.DateTimeUtil
import com.example.core.IndonesianDays
import com.example.core.ScheduleEntry
import com.example.core.ScheduleReminderScheduler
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
                            schedules.isEmpty() -> "Atur jadwal mingguan agar pengingat & notifikasi jurnal otomatis aktif."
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
                                text = "Kelas ${entry.classGroup} • ${entry.startTime} (Jam ${entry.lessonPeriod})" +
                                    if (entry.room.isNotBlank()) " — ${entry.room}" else "",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = (if (done) "Jurnal sudah terisi hari ini" else "Belum dicatat") +
                                    if (entry.reminderEnabled) " • 🔔 ${entry.reminderMinutesBefore} mnt sebelum" else "",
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
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var dayOfWeek by remember { mutableIntStateOf(todayScheduleDayOfWeek().takeIf { it in 1..6 } ?: 1) }
    var grade by remember { mutableIntStateOf(7) }
    var classGroup by remember { mutableStateOf("VII-A") }
    var period by remember { mutableStateOf("1-2") }
    var startTime by remember { mutableStateOf("07:00") }
    var room by remember { mutableStateOf("") }
    var reminderMinutes by remember { mutableIntStateOf(10) }
    var globalEnabled by remember { mutableStateOf(ScheduleReminderScheduler.isGlobalEnabled(context)) }
    var hasNotifPermission by remember { mutableStateOf(ScheduleReminderScheduler.hasNotificationPermission(context)) }

    val timePresets = remember { listOf("07:00", "08:20", "09:40", "11:00", "13:00") }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            ScheduleReminderScheduler.setGlobalEnabled(context, true)
            globalEnabled = true
            ScheduleReminderScheduler.scheduleAll(context, schedules)
            onNotify("Izin notifikasi diberikan. Pengingat jam mengajar aktif.")
        } else {
            onNotify("Izin notifikasi ditolak. Pengingat lokal belum dapat menampilkan banner.")
        }
    }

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
            Text("Jadwal & Pengingat Mengajar", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Simpan jadwal mingguan Bahasa Indonesia untuk notifikasi otomatis sebelum jam pelajaran dimulai.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Global notification switch + Test Notification
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (globalEnabled && hasNotifPermission) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Notifikasi Pengingat Lokal", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = when {
                                    !hasNotifPermission -> "Izin notifikasi belum aktif (Android 13+)."
                                    globalEnabled -> "Aktif sebelum jam mulai mengajar."
                                    else -> "Dinonaktifkan sementara."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = globalEnabled && hasNotifPermission,
                            onCheckedChange = { want ->
                                if (want && !hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    globalEnabled = want
                                    ScheduleReminderScheduler.setGlobalEnabled(context, want)
                                    onNotify(if (want) "Pengingat jadwal diaktifkan." else "Pengingat jadwal dimatikan.")
                                }
                            },
                            modifier = Modifier.testTag("toggle_schedule_notifications_switch")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Button(
                                onClick = { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Izinkan Notifikasi")
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    val sent = ScheduleReminderScheduler.showTestNotification(context, schedules.firstOrNull())
                                    onNotify(if (sent) "Notifikasi uji berhasil dikirim." else "Aktifkan izin notifikasi terlebih dahulu.")
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("test_schedule_notification_button")
                        ) {
                            Text("Uji Notifikasi")
                        }
                    }
                }
            }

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
                    modifier = Modifier.weight(0.95f)
                )
                OutlinedTextField(
                    value = period,
                    onValueChange = { period = it },
                    label = { Text("Jam ke-") },
                    singleLine = true,
                    modifier = Modifier.weight(0.65f)
                )
                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Ruang") },
                    singleLine = true,
                    modifier = Modifier.weight(0.75f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = startTime,
                    onValueChange = { raw -> startTime = raw.filter { it.isDigit() || it == ':' }.take(5) },
                    label = { Text("Jam Mulai (HH:mm)") },
                    singleLine = true,
                    modifier = Modifier.weight(0.46f)
                )
                Row(
                    modifier = Modifier
                        .weight(0.54f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    timePresets.forEach { t ->
                        FilterChip(
                            selected = startTime == t,
                            onClick = { startTime = t },
                            label = { Text(t) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ingatkan:", style = MaterialTheme.typography.labelLarge)
                listOf(5, 10, 15, 30).forEach { m ->
                    FilterChip(
                        selected = reminderMinutes == m,
                        onClick = { reminderMinutes = m },
                        label = { Text("$m mnt sblm") }
                    )
                }
            }

            Button(
                onClick = {
                    val normalizedTime = if (Regex("^\\d{2}:\\d{2}$").matches(startTime.trim())) startTime.trim() else "07:00"
                    val newEntry = ScheduleEntry(
                        dayOfWeek = dayOfWeek,
                        grade = grade,
                        classGroup = classGroup.ifBlank { defaultClassGroupForGrade(grade) },
                        lessonPeriod = period.ifBlank { "1-2" },
                        room = room.trim(),
                        startTime = normalizedTime,
                        reminderEnabled = true,
                        reminderMinutesBefore = reminderMinutes
                    )
                    val updated = (schedules + newEntry).sortedWith(compareBy({ it.dayOfWeek }, { it.startTime }, { it.lessonPeriod }))
                    onSaveAll(updated)
                    ScheduleReminderScheduler.scheduleAll(context, updated)
                    room = ""
                    onNotify("Jadwal ${newEntry.classGroup} ($normalizedTime) ditambahkan.")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_schedule_entry_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tambah Jadwal & Aktifkan Pengingat")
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
                                    text = "${dayName(entry.dayOfWeek)} • Kelas ${entry.classGroup} (${entry.startTime})",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Jam ke-${entry.lessonPeriod}" +
                                        (if (entry.room.isNotBlank()) " • Ruang ${entry.room}" else "") +
                                        if (entry.reminderEnabled) " • Pengingat ${entry.reminderMinutesBefore} mnt" else " • Pengingat nonaktif",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    val updated = schedules.map {
                                        if (it.id == entry.id) it.copy(reminderEnabled = !it.reminderEnabled) else it
                                    }
                                    onSaveAll(updated)
                                    ScheduleReminderScheduler.scheduleAll(context, updated)
                                }
                            ) {
                                Icon(
                                    imageVector = if (entry.reminderEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                    contentDescription = "Ubah pengingat jadwal",
                                    tint = if (entry.reminderEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    val updated = schedules.filterNot { it.id == entry.id }
                                    onSaveAll(updated)
                                    ScheduleReminderScheduler.scheduleAll(context, updated)
                                }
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
