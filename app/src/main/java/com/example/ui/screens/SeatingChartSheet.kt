package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SortByAlpha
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.DateTimeUtil
import com.example.core.SeatingChartPlan
import com.example.core.SeatingChartStore
import com.example.core.SeatingSlot
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.Build12PdfExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeatingChartSheet(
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
    val classStudents = remember(students, selectedClass) {
        students.filter { it.classGroup.equals(selectedClass, ignoreCase = true) }
            .ifEmpty { students }
    }

    var savedPlan by remember(selectedClass) {
        mutableStateOf(SeatingChartStore.getForClass(context, selectedClass))
    }
    var rows by remember { mutableIntStateOf(savedPlan?.rows ?: 5) }
    var cols by remember { mutableIntStateOf(savedPlan?.cols ?: 6) }
    var label by remember { mutableStateOf(savedPlan?.label ?: "Denah Ujian / Reguler") }
    var slots by remember {
        mutableStateOf(
            savedPlan?.slots?.takeIf { it.isNotEmpty() }
                ?: classStudents.take(rows * cols).mapIndexed { i, st ->
                    SeatingSlot(i, st.fullName, st.gender)
                }
        )
    }
    var selectedSwapIndex by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(selectedClass) {
        val loaded = SeatingChartStore.getForClass(context, selectedClass)
        savedPlan = loaded
        val nextRows = loaded?.rows ?: 5
        val nextCols = loaded?.cols ?: 6
        rows = nextRows
        cols = nextCols
        label = loaded?.label ?: "Denah Ujian / Reguler"
        slots = loaded?.slots?.takeIf { it.isNotEmpty() }
            ?: classStudents.take(nextRows * nextCols).mapIndexed { i, st ->
                SeatingSlot(i, st.fullName, st.gender)
            }
        selectedSwapIndex = null
    }

    fun rebuildSlots(ordered: List<StudentRecord>) {
        val total = rows * cols
        slots = ordered.take(total).mapIndexed { i, st ->
            SeatingSlot(seatIndex = i, studentName = st.fullName, gender = st.gender)
        }
        selectedSwapIndex = null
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.EventSeat, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("Pengacak Tempat Duduk & Denah", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Ketuk 2 kursi untuk menukar posisi manual, lalu simpan atau cetak Landscape A4.",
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
                            onClick = { selectedClass = rombel; selectedSwapIndex = null },
                            label = { Text(rombel) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("Judul Denah (mis. Denah SAS Ganjil / Reguler)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { if (rows > 2) rows -= 1 }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Kurangi baris")
                        }
                        Text("$rows Baris", style = MaterialTheme.typography.labelLarge)
                        IconButton(onClick = { if (rows < 8) rows += 1 }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Tambah baris")
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { if (cols > 2) cols -= 1 }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Kurangi kolom")
                        }
                        Text("$cols Kolom", style = MaterialTheme.typography.labelLarge)
                        IconButton(onClick = { if (cols < 8) cols += 1 }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Tambah kolom")
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (classStudents.isEmpty()) { onNotify("Daftar siswa masih kosong."); return@OutlinedButton }
                        rebuildSlots(classStudents.shuffled())
                        onNotify("Posisi duduk diacak otomatis.")
                    },
                    modifier = Modifier.testTag("seating_shuffle_button")
                ) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Acak Bebas")
                }
                OutlinedButton(
                    onClick = {
                        if (classStudents.isEmpty()) { onNotify("Daftar siswa masih kosong."); return@OutlinedButton }
                        val boys = classStudents.filter { it.gender != "P" }.shuffled().toMutableList()
                        val girls = classStudents.filter { it.gender == "P" }.shuffled().toMutableList()
                        val alt = mutableListOf<StudentRecord>()
                        while (boys.isNotEmpty() || girls.isNotEmpty()) {
                            if (boys.isNotEmpty()) alt.add(boys.removeAt(0))
                            if (girls.isNotEmpty()) alt.add(girls.removeAt(0))
                        }
                        rebuildSlots(alt)
                        onNotify("Posisi diacak berselang-seling L/P.")
                    }
                ) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Acak L/P")
                }
                OutlinedButton(
                    onClick = {
                        if (classStudents.isEmpty()) { onNotify("Daftar siswa masih kosong."); return@OutlinedButton }
                        rebuildSlots(classStudents.sortedBy { it.fullName.lowercase() })
                        onNotify("Posisi diurutkan sesuai abjad.")
                    }
                ) {
                    Icon(Icons.Rounded.SortByAlpha, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Urut Abjad")
                }
            }

            // Papan Tulis & Grid Denah Interaktif
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                "MEJA GURU",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp))
                                .padding(vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "PAPAN TULIS",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    val slotMap = slots.associateBy { it.seatIndex }.toMutableMap()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (r in 0 until rows) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for (c in 0 until cols) {
                                        val idx = r * cols + c
                                        val slot = slotMap[idx]
                                        val isPicked = selectedSwapIndex == idx
                                        val bg = when {
                                            isPicked -> MaterialTheme.colorScheme.secondaryContainer
                                            slot == null || slot.studentName.isBlank() -> MaterialTheme.colorScheme.surface
                                            slot.gender == "P" -> Color(0xFFF8E6EE)
                                            else -> Color(0xFFE3EDF8)
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = bg,
                                            border = BorderStroke(
                                                if (isPicked) 2.dp else 1.dp,
                                                if (isPicked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                                            ),
                                            modifier = Modifier
                                                .width(84.dp)
                                                .heightIn(min = 50.dp)
                                                .clickable {
                                                    val first = selectedSwapIndex
                                                    if (first == null) {
                                                        selectedSwapIndex = idx
                                                    } else if (first == idx) {
                                                        selectedSwapIndex = null
                                                    } else {
                                                        val s1 = slotMap[first]
                                                        val s2 = slotMap[idx]
                                                        val nextMap = slotMap.toMutableMap()
                                                        if (s2 != null) nextMap[first] = s2.copy(seatIndex = first) else nextMap.remove(first)
                                                        if (s1 != null) nextMap[idx] = s1.copy(seatIndex = idx) else nextMap.remove(idx)
                                                        slots = nextMap.values.sortedBy { it.seatIndex }
                                                        selectedSwapIndex = null
                                                    }
                                                }
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(6.dp),
                                                verticalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "#${idx + 1}" + if (slot != null) " • ${slot.gender}" else "",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = slot?.studentName?.ifBlank { "-" } ?: "-",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Start
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val plan = SeatingChartPlan(
                            classGroup = selectedClass,
                            rows = rows,
                            cols = cols,
                            label = label.ifBlank { "Denah Reguler" },
                            updatedDisplay = DateTimeUtil.nowDownloadTimestamp(),
                            slots = slots
                        )
                        SeatingChartStore.savePlan(context, plan)
                        savedPlan = plan
                        onNotify("Denah kelas $selectedClass berhasil disimpan.")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_seating_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Simpan")
                }
                Button(
                    onClick = {
                        val plan = SeatingChartPlan(
                            classGroup = selectedClass,
                            rows = rows,
                            cols = cols,
                            label = label.ifBlank { "Denah Reguler" },
                            updatedDisplay = DateTimeUtil.nowDownloadTimestamp(),
                            slots = slots
                        )
                        SeatingChartStore.savePlan(context, plan)
                        Build12PdfExporter.printSeatingChart(context, profile, plan)
                        onNotify("Menyiapkan cetak denah PDF (Landscape A4)...")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("print_seating_pdf_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cetak PDF")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
