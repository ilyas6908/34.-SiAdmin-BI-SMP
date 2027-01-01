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
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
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
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.core.DailyAttendanceEntry
import com.example.core.DailyAttendanceStore
import com.example.core.DateTimeUtil
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.Build12PdfExporter
import java.util.Calendar

private val monthNamesId = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyAttendanceSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val calNow = remember { Calendar.getInstance() }
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Input Harian, 1 = Rekap Bulanan
    val classGroups = remember(students) {
        students.map { it.classGroup }.filter { it.isNotBlank() }.distinct().sorted()
    }
    var selectedClass by remember(classGroups) {
        mutableStateOf(classGroups.firstOrNull() ?: "VII-A")
    }
    var year by remember { mutableIntStateOf(calNow.get(Calendar.YEAR)) }
    var month1 by remember { mutableIntStateOf(calNow.get(Calendar.MONTH) + 1) }
    var dayOfMonth by remember { mutableIntStateOf(calNow.get(Calendar.DAY_OF_MONTH)) }
    var refreshKey by remember { mutableIntStateOf(0) }

    val dateIso = remember(year, month1, dayOfMonth) {
        "%04d-%02d-%02d".format(year, month1, dayOfMonth)
    }
    val monthLabel = "${monthNamesId[(month1 - 1).coerceIn(0, 11)]} $year"
    val maxDaysInMonth = remember(year, month1) {
        Calendar.getInstance().apply { set(year, month1 - 1, 1) }
            .getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    LaunchedEffect(maxDaysInMonth) {
        if (dayOfMonth > maxDaysInMonth) dayOfMonth = maxDaysInMonth
    }

    val classStudents = remember(students, selectedClass) {
        students.filter { it.classGroup.equals(selectedClass, ignoreCase = true) }
            .ifEmpty { students }
            .sortedBy { it.fullName.lowercase() }
    }

    val allEntries = remember(refreshKey) { DailyAttendanceStore.loadAll(context) }

    val draftStatuses = remember(dateIso, selectedClass, refreshKey, classStudents) {
        val existingMap = allEntries
            .filter { it.dateIso == dateIso && it.classGroup.equals(selectedClass, ignoreCase = true) }
            .associateBy { it.studentId.ifBlank { it.studentName } }
        mutableStateMapOf<String, String>().apply {
            classStudents.forEach { st ->
                val key = st.id.ifBlank { st.fullName }
                put(key, existingMap[key]?.statusCode ?: "H")
            }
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
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Checklist, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("Presensi Harian & Rekap Bulanan", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Catat H/S/I/A cepat per pertemuan & cetak matriks bulanan PDF.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            PrimaryTabRow(selectedTabIndex = activeTab) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Input Harian", fontWeight = if (activeTab == 0) FontWeight.Bold else FontWeight.Medium) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Rekap Bulanan", fontWeight = if (activeTab == 1) FontWeight.Bold else FontWeight.Medium) }
                )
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

            // Month navigator
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = {
                        if (month1 == 1) { month1 = 12; year -= 1 } else month1 -= 1
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.NavigateBefore, contentDescription = "Bulan sebelumnya")
                    }
                    Text(monthLabel, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    IconButton(onClick = {
                        if (month1 == 12) { month1 = 1; year += 1 } else month1 += 1
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.NavigateNext, contentDescription = "Bulan berikutnya")
                    }
                }
            }

            if (activeTab == 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (1..maxDaysInMonth).forEach { d ->
                        FilterChip(
                            selected = dayOfMonth == d,
                            onClick = { dayOfMonth = d },
                            label = { Text("$d") }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Tanggal: ${DateTimeUtil.formatIsoToDisplay(dateIso)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedButton(
                        onClick = {
                            classStudents.forEach { st ->
                                draftStatuses[st.id.ifBlank { st.fullName }] = "H"
                            }
                            onNotify("Semua siswa ditandai Hadir.")
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Semua Hadir")
                    }
                }

                if (classStudents.isEmpty()) {
                    Text(
                        "Daftar siswa masih kosong. Tambahkan siswa terlebih dahulu di tab Siswa.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 18.dp)
                    )
                } else {
                    classStudents.forEach { st ->
                        val key = st.id.ifBlank { st.fullName }
                        val current = draftStatuses[key] ?: "H"
                        Surface(
                            shape = RoundedCornerShape(12.dp),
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
                                        Triple("H", "Hadir", Color(0xFF1E6F50)),
                                        Triple("S", "Sakit", Color(0xFF9C7A2C)),
                                        Triple("I", "Izin", Color(0xFF1B365D)),
                                        Triple("A", "Alpha", Color(0xFF8C2D25))
                                    ).forEach { (code, label, tint) ->
                                        FilterChip(
                                            selected = current == code,
                                            onClick = { draftStatuses[key] = code },
                                            label = {
                                                Text(
                                                    "$code",
                                                    fontWeight = if (current == code) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (current == code) tint else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val batch = classStudents.map { st ->
                                val key = st.id.ifBlank { st.fullName }
                                DailyAttendanceEntry(
                                    dateIso = dateIso,
                                    classGroup = selectedClass,
                                    studentId = st.id,
                                    studentName = st.fullName,
                                    statusCode = draftStatuses[key] ?: "H"
                                )
                            }
                            DailyAttendanceStore.saveDayBatch(context, dateIso, selectedClass, batch)
                            refreshKey += 1
                            onNotify("Presensi $selectedClass (${DateTimeUtil.formatIsoToDisplay(dateIso)}) tersimpan.")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_daily_attendance_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Simpan Presensi Hari Ini")
                    }
                }
            } else {
                val days = DailyAttendanceStore.recordedDaysInMonth(allEntries, selectedClass, year, month1)
                val rows = DailyAttendanceStore.buildMonthlySummary(
                    entries = allEntries,
                    studentKeys = classStudents.map { it.id to it.fullName },
                    classGroup = selectedClass,
                    year = year,
                    month1Based = month1
                )

                Text(
                    text = if (days.isEmpty()) "Belum ada pertemuan tercatat di $monthLabel."
                    else "Total ${days.size} pertemuan tercatat (${days.joinToString(", ")})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                rows.forEach { r ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(r.studentName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "H:${r.hadirCount}  •  S:${r.sakitCount}  •  I:${r.izinCount}  •  A:${r.alphaCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (r.percentHadir >= 80) Color(0xFFD9F0E6) else Color(0xFFF9E1DF)
                            ) {
                                Text(
                                    "${r.percentHadir}%",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (r.percentHadir >= 80) Color(0xFF1E6F50) else Color(0xFF8C2D25),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider()
                Button(
                    onClick = {
                        Build12PdfExporter.printMonthlyAttendance(
                            context = context,
                            profile = profile,
                            classGroup = selectedClass,
                            monthLabel = monthLabel,
                            days = days,
                            rows = rows
                        )
                        onNotify("Menyiapkan cetak rekap presensi bulanan PDF...")
                    },
                    enabled = rows.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("print_monthly_attendance_pdf_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cetak Rekap Bulanan PDF (Landscape)")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
