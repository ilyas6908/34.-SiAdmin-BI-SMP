package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BahasaIndonesiaElements
import com.example.data.DeviceCategory
import com.example.data.DocumentStatus
import com.example.data.GradeLevels
import com.example.data.SemesterOptions
import com.example.data.TeacherProfile
import com.example.data.TeachingDevice
import com.example.data.gradeRoman
import com.example.print.PrintDocumentGenerator
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusPill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerangkatScreen(
    selectedGrade: Int,
    selectedCategory: String,
    profile: TeacherProfile?,
    devices: List<TeachingDevice>,
    onSelectGrade: (Int) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSaveDevice: (TeachingDevice, () -> Unit) -> Unit,
    onDeleteDevice: (String) -> Unit,
    onSeedTemplates: (Int) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val gradeDevices = remember(devices, selectedGrade) {
        devices.filter { it.grade == selectedGrade }
    }
    val filteredDevices = remember(gradeDevices, selectedCategory) {
        if (selectedCategory == "SEMUA") gradeDevices
        else gradeDevices.filter { it.category == selectedCategory }
    }

    var editingDevice by remember { mutableStateOf<TeachingDevice?>(null) }
    var viewingDevice by remember { mutableStateOf<TeachingDevice?>(null) }
    var pendingDelete by remember { mutableStateOf<TeachingDevice?>(null) }
    var showAiSheet by remember { mutableStateOf(false) }
    var showCalendarSheet by remember { mutableStateOf(false) }
    var showFlashcardSheet by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingDevice = TeachingDevice(
                        grade = selectedGrade,
                        category = if (selectedCategory == "SEMUA") DeviceCategory.MODUL_AJAR.name else selectedCategory,
                        semester = profile?.semester ?: "Ganjil",
                        code = "${selectedGrade}.${gradeDevices.size + 1}"
                    )
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_device_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Tambah perangkat ajar")
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWide = maxWidth >= 760.dp

            Column(modifier = Modifier.fillMaxSize()) {
                // Grouped Grade Tabs: Kelas 7 | Kelas 8 | Kelas 9
                PrimaryTabRow(
                    selectedTabIndex = GradeLevels.indexOf(selectedGrade).coerceAtLeast(0),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    GradeLevels.forEach { grade ->
                        val count = devices.count { it.grade == grade }
                        Tab(
                            selected = selectedGrade == grade,
                            onClick = { onSelectGrade(grade) },
                            modifier = Modifier.testTag("grade_tab_$grade"),
                            text = {
                                Text(
                                    text = "Kelas $grade ($count)",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (selectedGrade == grade) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }

                // Category filter chips + print bundle bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = selectedCategory == "SEMUA",
                        onClick = { onSelectCategory("SEMUA") },
                        label = { Text("Semua") },
                        modifier = Modifier.testTag("filter_cat_SEMUA")
                    )
                    DeviceCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat.name,
                            onClick = { onSelectCategory(cat.name) },
                            label = { Text(cat.shortLabel) },
                            modifier = Modifier.testTag("filter_cat_${cat.name}")
                        )
                    }
                }

                // Quick actions strip for current grade
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showAiSheet = true },
                        modifier = Modifier.testTag("open_ai_assistant_button"),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Asisten AI", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = { showCalendarSheet = true },
                        modifier = Modifier.testTag("open_calendar_jp_button"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("JP", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showFlashcardSheet = true },
                        modifier = Modifier.testTag("open_flashcard_ai_button"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Style, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Kartu", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onSeedTemplates(selectedGrade) },
                        modifier = Modifier.testTag("load_templates_button"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Text("Templat", maxLines = 1)
                    }
                    Button(
                        onClick = {
                            PrintDocumentGenerator.printGradeBundle(
                                context = context,
                                profile = profile,
                                grade = selectedGrade,
                                devices = filteredDevices.ifEmpty { gradeDevices }
                            )
                            onNotify("Menyiapkan bundel PDF Kelas $selectedGrade...")
                        },
                        enabled = gradeDevices.isNotEmpty(),
                        modifier = Modifier.testTag("print_bundle_button"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("PDF", maxLines = 1)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    LazyColumn(
                        modifier = Modifier.weight(if (isWide && viewingDevice != null) 0.52f else 1f),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (filteredDevices.isEmpty()) {
                            item {
                                EmptyStateView(
                                    icon = Icons.Rounded.MenuBook,
                                    title = "Perangkat Kelas $selectedGrade Masih Kosong",
                                    description = "Muat templat awal Kurikulum Merdeka Fase D (CP/ATP, Prota, Promes, Modul Ajar & Asesmen) atau tambah manual dengan tombol +.",
                                    primaryActionLabel = "Muat Templat Kelas $selectedGrade",
                                    onPrimaryAction = { onSeedTemplates(selectedGrade) }
                                )
                            }
                        } else {
                            items(filteredDevices, key = { it.id }) { device ->
                                DeviceCard(
                                    device = device,
                                    isSelected = viewingDevice?.id == device.id && isWide,
                                    onOpen = { viewingDevice = device },
                                    onEdit = { editingDevice = device },
                                    onPrint = {
                                        PrintDocumentGenerator.printSingleDevice(context, profile, device)
                                        onNotify("Menyiapkan cetak PDF: ${device.title}")
                                    },
                                    onDelete = { pendingDelete = device }
                                )
                            }
                        }
                    }

                    if (isWide && viewingDevice != null) {
                        Surface(
                            modifier = Modifier
                                .weight(0.48f)
                                .padding(end = 16.dp, bottom = 16.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            DeviceDetailContent(
                                device = viewingDevice!!,
                                onEdit = { editingDevice = viewingDevice },
                                onPrint = {
                                    PrintDocumentGenerator.printSingleDevice(context, profile, viewingDevice!!)
                                    onNotify("Menyiapkan cetak PDF...")
                                },
                                onClose = { viewingDevice = null }
                            )
                        }
                    }
                }
            }

            if (!isWide && viewingDevice != null) {
                ModalBottomSheet(
                    onDismissRequest = { viewingDevice = null },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ) {
                    DeviceDetailContent(
                        device = viewingDevice!!,
                        onEdit = {
                            editingDevice = viewingDevice
                            viewingDevice = null
                        },
                        onPrint = {
                            PrintDocumentGenerator.printSingleDevice(context, profile, viewingDevice!!)
                            onNotify("Menyiapkan cetak PDF...")
                        },
                        onClose = { viewingDevice = null }
                    )
                }
            }
        }
    }

    if (editingDevice != null) {
        DeviceEditorSheet(
            initial = editingDevice!!,
            onDismiss = { editingDevice = null },
            onSave = { updated ->
                onSaveDevice(updated) {
                    if (viewingDevice?.id == updated.id && updated.id.isNotBlank()) {
                        viewingDevice = updated
                    }
                    editingDevice = null
                }
            }
        )
    }

    if (pendingDelete != null) {
        ConfirmDeleteDialog(
            title = "Hapus Perangkat Ajar?",
            message = "Dokumen \"${pendingDelete!!.title}\" akan dihapus dari penyimpanan cloud Anda.",
            onConfirm = {
                val target = pendingDelete!!
                if (viewingDevice?.id == target.id) viewingDevice = null
                onDeleteDevice(target.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }

    if (showAiSheet) {
        AiAssistantSheet(
            initialGrade = selectedGrade,
            profile = profile,
            onSaveToDevices = onSaveDevice,
            onDismiss = { showAiSheet = false },
            onNotify = onNotify
        )
    }

    if (showCalendarSheet) {
        CalendarJpSheet(
            profile = profile,
            onDismiss = { showCalendarSheet = false },
            onNotify = onNotify
        )
    }

    if (showFlashcardSheet) {
        FlashcardSheet(
            defaultGrade = selectedGrade,
            profile = profile,
            onDismiss = { showFlashcardSheet = false },
            onNotify = onNotify
        )
    }
}

@Composable
private fun DeviceCard(
    device: TeachingDevice,
    isSelected: Boolean,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onPrint: () -> Unit,
    onDelete: () -> Unit
) {
    val category = DeviceCategory.fromRaw(device.category)
    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("device_card_${device.code.ifBlank { device.id }}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = category.shortLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (device.code.isNotBlank()) {
                    Text(
                        text = device.code,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                StatusPill(status = device.status)
            }
            Text(
                text = device.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${device.semester} • ${device.durationJp} JP • ${device.element.ifBlank { "Semua Elemen" }}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrint) {
                    Icon(
                        imageVector = Icons.Rounded.Print,
                        contentDescription = "Cetak ${device.title}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit ${device.title}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Hapus ${device.title}",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceDetailContent(
    device: TeachingDevice,
    onEdit: () -> Unit,
    onPrint: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${DeviceCategory.fromRaw(device.category).label} • Kelas ${gradeRoman(device.grade)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            StatusPill(status = device.status)
        }
        Text(text = device.title, style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Kode: ${device.code.ifBlank { "-" }}  |  Semester: ${device.semester}  |  Alokasi: ${device.durationJp} JP  |  Elemen: ${device.element}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        HorizontalDivider()
        if (device.objectives.isNotBlank()) {
            Text("Tujuan / Capaian Pembelajaran", style = MaterialTheme.typography.titleSmall)
            Text(device.objectives, style = MaterialTheme.typography.bodyMedium)
        }
        if (device.content.isNotBlank()) {
            Text("Uraian Materi & Langkah / Rubrik", style = MaterialTheme.typography.titleSmall)
            Text(device.content, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Sunting")
            }
            Button(
                onClick = onPrint,
                modifier = Modifier
                    .weight(1f)
                    .testTag("detail_print_device_button")
            ) {
                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cetak PDF")
            }
        }
        TextButton(onClick = onClose, modifier = Modifier.align(Alignment.End)) {
            Text("Tutup")
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeviceEditorSheet(
    initial: TeachingDevice,
    onDismiss: () -> Unit,
    onSave: (TeachingDevice) -> Unit
) {
    var grade by remember { mutableStateOf(initial.grade) }
    var category by remember { mutableStateOf(initial.category) }
    var semester by remember { mutableStateOf(initial.semester) }
    var code by remember { mutableStateOf(initial.code) }
    var title by remember { mutableStateOf(initial.title) }
    var element by remember { mutableStateOf(initial.element.ifBlank { "Semua Elemen" }) }
    var durationText by remember { mutableStateOf(initial.durationJp.toString()) }
    var objectives by remember { mutableStateOf(initial.objectives) }
    var content by remember { mutableStateOf(initial.content) }
    var status by remember { mutableStateOf(initial.status) }
    var titleError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initial.id.isBlank()) "Tambah Perangkat Ajar" else "Edit Perangkat Ajar",
                style = MaterialTheme.typography.headlineSmall
            )

            Text("Jenjang Kelas", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GradeLevels.forEach { g ->
                    FilterChip(
                        selected = grade == g,
                        onClick = { grade = g },
                        label = { Text("Kelas $g") }
                    )
                }
            }

            Text("Jenis Perangkat", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DeviceCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat.name,
                        onClick = { category = cat.name },
                        label = { Text(cat.shortLabel) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Kode") },
                    singleLine = true,
                    modifier = Modifier.weight(0.4f)
                )
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Alokasi JP") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.6f)
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (titleError && it.isNotBlank()) titleError = false
                },
                label = { Text("Judul Perangkat Ajar *") },
                isError = titleError,
                supportingText = if (titleError) ({ Text("Judul wajib diisi") }) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("device_title_input")
            )

            Text("Semester & Status", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SemesterOptions.forEach { s ->
                    FilterChip(
                        selected = semester == s,
                        onClick = { semester = s },
                        label = { Text(s) }
                    )
                }
                DocumentStatus.entries.forEach { st ->
                    FilterChip(
                        selected = status == st.name,
                        onClick = { status = st.name },
                        label = { Text(st.label) }
                    )
                }
            }

            Text("Elemen Bahasa Indonesia", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BahasaIndonesiaElements.forEach { el ->
                    FilterChip(
                        selected = element == el,
                        onClick = { element = el },
                        label = { Text(el) }
                    )
                }
            }

            OutlinedTextField(
                value = objectives,
                onValueChange = { objectives = it },
                label = { Text("Tujuan / Capaian Pembelajaran") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Uraian Materi, Langkah Pembelajaran / Rubrik") },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("Batal")
                }
                Button(
                    onClick = {
                        if (title.isBlank()) {
                            titleError = true
                            return@Button
                        }
                        onSave(
                            initial.copy(
                                grade = grade,
                                category = category,
                                semester = semester,
                                code = code,
                                title = title,
                                element = element,
                                durationJp = durationText.toIntOrNull() ?: 4,
                                objectives = objectives,
                                content = content,
                                status = status
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_device_button")
                ) {
                    Text("Simpan ke Cloud")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
