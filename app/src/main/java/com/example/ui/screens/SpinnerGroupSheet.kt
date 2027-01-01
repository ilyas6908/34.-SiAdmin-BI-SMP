package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.DateTimeUtil
import com.example.core.SpinnerHistoryStore
import com.example.core.SpinnerPickEntry
import com.example.core.StudentGroupBatch
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.Build12PdfExporter
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val wheelPalette = listOf(
    Color(0xFF1B365D),
    Color(0xFF9C7A2C),
    Color(0xFF2B6F63),
    Color(0xFF7D3C4A),
    Color(0xFF3E5E8A),
    Color(0xFFB48A3E),
    Color(0xFF476A55),
    Color(0xFF5D466E)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpinnerGroupSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Spinner Roda, 1 = Pembagi Kelompok
    val classGroups = remember(students) {
        students.map { it.classGroup }.filter { it.isNotBlank() }.distinct().sorted()
    }
    var selectedClass by remember(classGroups) {
        mutableStateOf(classGroups.firstOrNull() ?: "Semua")
    }
    var taskTitle by remember { mutableStateOf("") }
    var customNamesText by remember { mutableStateOf("") }

    val baseStudents = remember(students, selectedClass) {
        if (selectedClass == "Semua" || classGroups.isEmpty()) students
        else students.filter { it.classGroup.equals(selectedClass, ignoreCase = true) }
    }

    val excludedNames = remember { mutableStateListOf<String>() }
    var excludePicked by remember { mutableStateOf(true) }

    val poolNames = remember(baseStudents, customNamesText, excludedNames.size, excludePicked) {
        val rawNames = if (baseStudents.isNotEmpty()) {
            baseStudents.map { it.fullName.trim() }
        } else {
            customNamesText.split(",", "\n").map { it.trim() }
        }.filter { it.isNotBlank() }.distinct()
        if (excludePicked) rawNames.filterNot { excludedNames.contains(it) } else rawNames
    }

    val rotationAnim = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var lastWinner by remember { mutableStateOf<String?>(null) }
    var pickHistory by remember { mutableStateOf(SpinnerHistoryStore.loadPicks(context)) }
    var groupBatches by remember { mutableStateOf(SpinnerHistoryStore.loadGroupBatches(context)) }

    // Pembagi kelompok state
    var groupCount by remember { mutableIntStateOf(4) }
    var balanceGender by remember { mutableStateOf(true) }
    var generatedGroups by remember { mutableStateOf<List<List<String>>>(emptyList()) }

    fun spinWheel() {
        if (isSpinning || poolNames.isEmpty()) return
        isSpinning = true
        lastWinner = null
        scope.launch {
            val extraTurns = 5 + Random.nextInt(3)
            val randomAngle = Random.nextFloat() * 360f
            val target = rotationAnim.value + extraTurns * 360f + randomAngle
            rotationAnim.animateTo(
                targetValue = target,
                animationSpec = tween(
                    durationMillis = 3600,
                    easing = CubicBezierEasing(0.12f, 0.85f, 0.18f, 1.0f)
                )
            )
            val sweep = 360f / poolNames.size
            val localAngle = ((270f - (rotationAnim.value % 360f)) % 360f + 360f) % 360f
            val winIdx = (localAngle / sweep).toInt().coerceIn(0, poolNames.lastIndex)
            val winner = poolNames[winIdx]
            lastWinner = winner
            val entry = SpinnerPickEntry(
                studentName = winner,
                classGroup = selectedClass,
                taskTitle = taskTitle.ifBlank { "Giliran / Tanya Jawab" },
                pickedAtDisplay = DateTimeUtil.nowDownloadTimestamp()
            )
            SpinnerHistoryStore.addPick(context, entry)
            pickHistory = SpinnerHistoryStore.loadPicks(context)
            if (excludePicked) excludedNames.add(winner)
            isSpinning = false
        }
    }

    fun randomizeGroups() {
        val members: List<StudentRecord> = if (baseStudents.isNotEmpty()) {
            baseStudents
        } else {
            customNamesText.split(",", "\n").map { it.trim() }.filter { it.isNotBlank() }
                .map { StudentRecord(fullName = it, classGroup = selectedClass, gender = "L") }
        }
        if (members.isEmpty()) {
            onNotify("Tambahkan daftar siswa atau ketik nama manual terlebih dahulu.")
            return
        }
        val safeCount = groupCount.coerceIn(2, minOf(8, members.size))
        val buckets = List(safeCount) { mutableListOf<String>() }
        if (balanceGender && baseStudents.isNotEmpty()) {
            val boys = members.filter { it.gender != "P" }.shuffled()
            val girls = members.filter { it.gender == "P" }.shuffled()
            val ordered = boys + girls
            ordered.forEachIndexed { i, st ->
                buckets[i % safeCount].add(st.fullName)
            }
        } else {
            members.shuffled().forEachIndexed { i, st ->
                buckets[i % safeCount].add(st.fullName)
            }
        }
        generatedGroups = buckets.map { it.toList() }
        onNotify("Berhasil membagi ${members.size} siswa ke dalam $safeCount kelompok.")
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
                Icon(Icons.Rounded.Casino, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("Spinner & Pembagi Kelompok", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Acak nama siswa atau bentuk kelompok tugas secara adil & menyenangkan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            PrimaryTabRow(selectedTabIndex = activeTab) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Roda Spinner", fontWeight = if (activeTab == 0) FontWeight.Bold else FontWeight.Medium) },
                    modifier = Modifier.testTag("spinner_tab_wheel")
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Bagi Kelompok", fontWeight = if (activeTab == 1) FontWeight.Bold else FontWeight.Medium) },
                    modifier = Modifier.testTag("spinner_tab_groups")
                )
            }

            if (classGroups.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedClass == "Semua",
                        onClick = {
                            selectedClass = "Semua"
                            excludedNames.clear()
                        },
                        label = { Text("Semua (${students.size})") }
                    )
                    classGroups.forEach { rombel ->
                        val cnt = students.count { it.classGroup == rombel }
                        FilterChip(
                            selected = selectedClass == rombel,
                            onClick = {
                                selectedClass = rombel
                                excludedNames.clear()
                            },
                            label = { Text("$rombel ($cnt)") }
                        )
                    }
                }
            } else {
                OutlinedTextField(
                    value = customNamesText,
                    onValueChange = { customNamesText = it },
                    label = { Text("Daftar Nama (pisahkan koma / baris baru)") },
                    placeholder = { Text("Contoh: Aisyah, Budi, Citra, Dimas, Eka, Farhan") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = taskTitle,
                onValueChange = { taskTitle = it },
                label = { Text("Nama Tugas / Kegiatan (opsional)") },
                placeholder = { Text("Mis. Presentasi Teks Deskripsi / Baca Puisi") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("spinner_task_input")
            )

            if (activeTab == 0) {
                // Wheel Area
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (poolNames.isEmpty()) {
                            Text(
                                text = if (excludedNames.isNotEmpty())
                                    "Semua nama sudah terpilih! Tekan Reset untuk memulai putaran baru."
                                else
                                    "Tambahkan siswa di tab Siswa atau ketik nama manual di atas.",
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 26.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.84f)
                                    .aspectRatio(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                SpinnerWheelCanvas(
                                    names = poolNames,
                                    rotationDegrees = rotationAnim.value,
                                    modifier = Modifier.fillMaxSize()
                                )
                                // Pointer needle at top (12 o'clock)
                                Canvas(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .size(width = 30.dp, height = 28.dp)
                                ) {
                                    val path = Path().apply {
                                        moveTo(size.width / 2f, size.height)
                                        lineTo(2f, 2f)
                                        lineTo(size.width - 2f, 2f)
                                        close()
                                    }
                                    drawPath(path, color = Color(0xFFD4B15C))
                                    drawPath(path, color = Color(0xFF12243F), style = Stroke(width = 2.5f))
                                }
                                // Center spin button
                                Surface(
                                    onClick = { spinWheel() },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    border = BorderStroke(3.dp, Color(0xFFE6C875)),
                                    modifier = Modifier
                                        .size(64.dp)
                                        .shadow(6.dp, CircleShape)
                                        .testTag("spinner_center_spin_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (isSpinning) "..." else "PUTAR",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFFFAF6EE)
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = lastWinner != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "TERPILIH",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = lastWinner.orEmpty(),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        textAlign = TextAlign.Center
                                    )
                                    if (taskTitle.isNotBlank()) {
                                        Text(
                                            text = taskTitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = excludePicked,
                                onCheckedChange = { excludePicked = it }
                            )
                            Text(
                                text = "Hapus nama terpilih agar tidak terulang (sisa ${poolNames.size})",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { excludePicked = !excludePicked }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { spinWheel() },
                                enabled = !isSpinning && poolNames.isNotEmpty(),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("spinner_run_button")
                            ) {
                                Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isSpinning) "Memutar..." else "Putar Roda")
                            }
                            OutlinedButton(
                                onClick = {
                                    excludedNames.clear()
                                    lastWinner = null
                                    onNotify("Daftar putaran direset.")
                                },
                                modifier = Modifier.testTag("spinner_reset_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Reset putaran", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset")
                            }
                        }
                    }
                }

                if (pickHistory.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Riwayat Terpilih Terbaru", style = MaterialTheme.typography.titleSmall)
                        OutlinedButton(
                            onClick = {
                                SpinnerHistoryStore.clearPicks(context)
                                pickHistory = emptyList()
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Bersihkan", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    pickHistory.take(6).forEachIndexed { idx, entry ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("${idx + 1}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.studentName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                                    Text(
                                        "${entry.classGroup} • ${entry.taskTitle} • ${entry.pickedAtDisplay}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Pembagi Kelompok
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Jumlah Kelompok", style = MaterialTheme.typography.titleSmall)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconButton(
                                    onClick = { if (groupCount > 2) groupCount -= 1 },
                                    modifier = Modifier.testTag("group_count_minus")
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Kurangi kelompok")
                                }
                                Text(
                                    "$groupCount",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(
                                    onClick = { if (groupCount < 8) groupCount += 1 },
                                    modifier = Modifier.testTag("group_count_plus")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Tambah kelompok")
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = balanceGender,
                                onCheckedChange = { balanceGender = it }
                            )
                            Text(
                                "Campur Laki-laki & Perempuan secara merata",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.clickable { balanceGender = !balanceGender }
                            )
                        }
                        Button(
                            onClick = { randomizeGroups() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("generate_groups_button")
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Acak Pembagian Kelompok")
                        }
                    }
                }

                if (generatedGroups.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val batch = StudentGroupBatch(
                                    taskTitle = taskTitle.ifBlank { "Tugas Kelompok Bahasa Indonesia" },
                                    classGroup = selectedClass,
                                    createdDisplay = DateTimeUtil.nowDownloadTimestamp(),
                                    groups = generatedGroups
                                )
                                SpinnerHistoryStore.saveGroupBatch(context, batch)
                                groupBatches = SpinnerHistoryStore.loadGroupBatches(context)
                                onNotify("Daftar kelompok disimpan ke riwayat.")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simpan")
                        }
                        Button(
                            onClick = {
                                val batch = StudentGroupBatch(
                                    taskTitle = taskTitle.ifBlank { "Tugas Kelompok Bahasa Indonesia" },
                                    classGroup = selectedClass,
                                    createdDisplay = DateTimeUtil.nowDownloadTimestamp(),
                                    groups = generatedGroups
                                )
                                Build12PdfExporter.printStudentGroups(context, profile, batch)
                                onNotify("Menyiapkan cetak PDF daftar kelompok...")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("print_groups_pdf_button")
                        ) {
                            Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cetak PDF")
                        }
                    }

                    generatedGroups.forEachIndexed { idx, members ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .background(wheelPalette[idx % wheelPalette.size], CircleShape)
                                    )
                                    Text(
                                        "Kelompok ${idx + 1} (${members.size} siswa)",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    members.mapIndexed { mi, name -> "${mi + 1}. $name" }.joinToString("  •  "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                if (groupBatches.isNotEmpty()) {
                    HorizontalDivider()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("Arsip Kelompok Tersimpan", style = MaterialTheme.typography.titleSmall)
                    }
                    groupBatches.take(5).forEach { b ->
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
                                    Text(b.taskTitle, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${b.classGroup} • ${b.groups.size} kelompok • ${b.createdDisplay}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { Build12PdfExporter.printStudentGroups(context, profile, b) }) {
                                    Icon(Icons.Rounded.Print, contentDescription = "Cetak kelompok", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = {
                                    SpinnerHistoryStore.deleteGroupBatch(context, b.id)
                                    groupBatches = SpinnerHistoryStore.loadGroupBatches(context)
                                }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus arsip", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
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

@Composable
private fun SpinnerWheelCanvas(
    names: List<String>,
    rotationDegrees: Float,
    modifier: Modifier = Modifier
) {
    val labelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
    }

    Canvas(modifier = modifier) {
        val diameter = minOf(size.width, size.height) - 10f
        val radius = diameter / 2f
        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
        val sweep = 360f / names.size.coerceAtLeast(1)

        rotate(degrees = rotationDegrees, pivot = center) {
            names.forEachIndexed { idx, rawName ->
                val startAngle = idx * sweep
                val wedgeColor = wheelPalette[idx % wheelPalette.size]
                drawArc(
                    color = wedgeColor,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = topLeft,
                    size = Size(diameter, diameter)
                )
                drawArc(
                    color = Color(0xFFF6EBD0).copy(alpha = 0.85f),
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = 2.5f)
                )

                // Draw crisp radial label inside slice
                val midAngleDeg = startAngle + sweep / 2f
                val fontPx = when {
                    names.size <= 6 -> 26f
                    names.size <= 12 -> 21f
                    names.size <= 20 -> 16f
                    else -> 12f
                }
                labelPaint.textSize = fontPx
                labelPaint.color = android.graphics.Color.WHITE
                val maxChars = when {
                    names.size <= 8 -> 14
                    names.size <= 16 -> 11
                    else -> 8
                }
                val shortName = if (rawName.length > maxChars) rawName.take(maxChars - 1) + "…" else rawName

                drawContext.canvas.nativeCanvas.save()
                drawContext.canvas.nativeCanvas.translate(center.x, center.y)
                drawContext.canvas.nativeCanvas.rotate(midAngleDeg)
                drawContext.canvas.nativeCanvas.drawText(
                    shortName,
                    radius - 16f,
                    fontPx * 0.34f,
                    labelPaint
                )
                drawContext.canvas.nativeCanvas.restore()
            }
        }

        // Outer gold border ring
        drawCircle(
            color = Color(0xFFE6C875),
            radius = radius,
            center = center,
            style = Stroke(width = 6f)
        )
        drawCircle(
            color = Color(0xFF12243F),
            radius = radius + 3f,
            center = center,
            style = Stroke(width = 2f)
        )
        // Small decorative rim dots
        val dotCount = names.size.coerceAtMost(24)
        for (d in 0 until dotCount) {
            val rad = Math.toRadians((d * 360.0 / dotCount) + rotationDegrees)
            val dx = center.x + (radius * cos(rad)).toFloat()
            val dy = center.y + (radius * sin(rad)).toFloat()
            drawCircle(
                color = Color.White,
                radius = 3.2f,
                center = Offset(dx, dy)
            )
        }
    }
}
