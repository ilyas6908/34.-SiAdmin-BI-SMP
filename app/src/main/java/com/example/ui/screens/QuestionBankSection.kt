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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.sp
import com.example.core.BankQuestionItem
import com.example.core.QuestionBankStore
import com.example.data.GradeLevels
import com.example.data.TeacherProfile
import com.example.print.PrintDocumentGenerator
import com.example.print.SupervisionAndExamPdfExporter
import com.example.ui.theme.StatusReadyContainer
import com.example.ui.theme.StatusReadyGreen

@Composable
fun QuestionBankSection(
    profile: TeacherProfile?,
    defaultGrade: Int,
    refreshKey: Int,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var items by remember(refreshKey) { mutableStateOf(QuestionBankStore.loadAll(context)) }
    var gradeFilter by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showBlueprintSheet by remember { mutableStateOf(false) }

    val filtered = remember(items, gradeFilter) {
        if (gradeFilter == 0) items else items.filter { it.grade == gradeFilter }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(selected = gradeFilter == 0, onClick = { gradeFilter = 0 }, label = { Text("Semua (${items.size})") })
                GradeLevels.forEach { g ->
                    FilterChip(selected = gradeFilter == g, onClick = { gradeFilter = g }, label = { Text("Kls $g") })
                }
            }
        }
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                OutlinedButton(
                    onClick = { showAddDialog = true },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("bank_soal_add_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tambah", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { showBlueprintSheet = true },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("bank_soal_blueprint_ai_button")
                ) {
                    Icon(Icons.Rounded.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Kisi-Kisi", maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        val label = if (gradeFilter == 0) "Bahasa Indonesia SMP" else "Bahasa Indonesia Kelas $gradeFilter"
                        SupervisionAndExamPdfExporter.printRandomizedExamPackages(context, profile, filtered, label)
                        onNotify("Menyiapkan PDF Paket A, Paket B, LJK Kosong & Kunci...")
                    },
                    enabled = filtered.isNotEmpty(),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("bank_soal_shuffle_ab_button")
                ) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Paket A/B", maxLines = 1)
                }
                Button(
                    onClick = {
                        val label = if (gradeFilter == 0) "SEMUA KELAS (VII–IX)" else "KELAS $gradeFilter"
                        PrintDocumentGenerator.printQuestionBank(context, profile, filtered, label)
                        onNotify("Menyiapkan cetak PDF Bank Soal & Kisi-Kisi...")
                    },
                    enabled = filtered.isNotEmpty(),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("bank_soal_print_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF", maxLines = 1)
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Bank Soal masih kosong. Klik \"Simpan Soal 'Dipakai' ke Bank Soal\" di tab 2. Analisis PG atau tambah soal manual.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { q ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                    Text(
                                        "Kls ${q.grade} • ${q.difficultyLabel}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Surface(shape = RoundedCornerShape(6.dp), color = StatusReadyContainer) {
                                    Text(
                                        q.qualityStatus,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = StatusReadyGreen,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    QuestionBankStore.delete(context, q.id)
                                    items = QuestionBankStore.loadAll(context)
                                }
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus soal", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                        if (q.topic.isNotBlank()) {
                            Text(q.topic, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(q.questionText, style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Kunci: ${q.answerKey}" + if (q.sourceAssessment.isNotBlank()) " • Sumber: ${q.sourceAssessment}" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var grade by remember { mutableIntStateOf(defaultGrade) }
        var topic by remember { mutableStateOf("") }
        var qText by remember { mutableStateOf("") }
        var keyChoice by remember { mutableStateOf("A") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Tambah ke Bank Soal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GradeLevels.forEach { g ->
                            FilterChip(selected = grade == g, onClick = { grade = g }, label = { Text("Kls $g") })
                        }
                    }
                    OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Materi / Indikator") }, singleLine = true)
                    OutlinedTextField(value = qText, onValueChange = { qText = it }, label = { Text("Redaksi Soal") }, minLines = 3)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("A", "B", "C", "D").forEach { c ->
                            FilterChip(selected = keyChoice == c, onClick = { keyChoice = c }, label = { Text(c) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (qText.isNotBlank()) {
                            QuestionBankStore.upsert(
                                context,
                                BankQuestionItem(
                                    grade = grade,
                                    topic = topic.trim(),
                                    questionText = qText.trim(),
                                    options = listOf("Opsi A", "Opsi B", "Opsi C", "Opsi D"),
                                    answerKey = keyChoice
                                )
                            )
                            items = QuestionBankStore.loadAll(context)
                            showAddDialog = false
                            onNotify("Soal berhasil ditambahkan ke Bank Soal.")
                        }
                    }
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Batal") } }
        )
    }

    if (showBlueprintSheet) {
        BlueprintSheet(
            defaultGrade = if (gradeFilter in GradeLevels) gradeFilter else defaultGrade,
            profile = profile,
            onDismiss = { showBlueprintSheet = false },
            onNotify = onNotify
        )
    }
}
