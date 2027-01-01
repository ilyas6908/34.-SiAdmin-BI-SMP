package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiAssistantRepository
import com.example.core.BlueprintStore
import com.example.core.QuestionBlueprintDoc
import com.example.core.QuestionBlueprintRow
import com.example.data.GradeLevels
import com.example.data.TeacherProfile
import com.example.print.Build11PdfExporter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlueprintSheet(
    defaultGrade: Int,
    profile: TeacherProfile?,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { AiAssistantRepository() }

    var grade by remember { mutableIntStateOf(defaultGrade) }
    var topic by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var docs by remember { mutableStateOf(BlueprintStore.loadAll(context)) }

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
                Icon(Icons.Rounded.TableChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Generator Kisi-Kisi & Kartu Soal AI", style = MaterialTheme.typography.headlineSmall)
            }
            Text(
                "Susun tabel kisi-kisi resmi (CP/TP, Materi, Indikator, Level Kognitif C1–C6, Bentuk, Stem & Kunci) siap cetak Landscape A4.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GradeLevels.forEach { g ->
                    FilterChip(selected = grade == g, onClick = { grade = g }, label = { Text("Kelas $g") })
                }
            }

            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text("Topik / Lingkup Materi (mis. Teks Berita / Puisi Rakyat)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMsg != null) {
                Text(errorMsg.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    val cleaned = topic.trim()
                    if (cleaned.isBlank()) {
                        onNotify("Masukkan topik materi terlebih dahulu.")
                    } else {
                        isLoading = true
                        errorMsg = null
                        scope.launch {
                            runCatching {
                                repo.generateQuestionBlueprint(grade = grade, topic = cleaned, questionCount = 5)
                            }.onSuccess { rows ->
                                val doc = QuestionBlueprintDoc(
                                    grade = grade,
                                    title = cleaned,
                                    rows = rows.map { r ->
                                        QuestionBlueprintRow(
                                            number = r.number,
                                            cpTp = r.cpTp,
                                            material = r.material,
                                            indicator = r.indicator,
                                            cognitiveLevel = r.cognitiveLevel,
                                            questionType = r.questionType,
                                            stem = r.stem,
                                            answerKey = r.answerKey
                                        )
                                    }
                                )
                                BlueprintStore.upsert(context, doc)
                                docs = BlueprintStore.loadAll(context)
                                topic = ""
                                onNotify("Kisi-kisi \"${doc.title}\" (${doc.rows.size} butir) berhasil disusun.")
                            }.onFailure { e ->
                                errorMsg = "Gagal membuat kisi-kisi AI: ${e.localizedMessage ?: "periksa koneksi internet"}"
                            }
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("generate_blueprint_ai_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isLoading) "Menyusun Kisi-Kisi..." else "Buat Kisi-Kisi Otomatis AI")
            }

            HorizontalDivider()
            if (docs.isEmpty()) {
                Text(
                    "Belum ada kisi-kisi tersimpan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                docs.forEach { doc ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Kelas ${doc.grade} • ${doc.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${doc.rows.size} baris • ${doc.createdAtDisplay}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                OutlinedButton(
                                    onClick = {
                                        Build11PdfExporter.printQuestionBlueprint(context, profile, doc)
                                        onNotify("Menyiapkan PDF Kisi-Kisi Landscape A4...")
                                    }
                                ) {
                                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("PDF")
                                }
                                IconButton(
                                    onClick = {
                                        BlueprintStore.delete(context, doc.id)
                                        docs = BlueprintStore.loadAll(context)
                                    }
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus kisi-kisi", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                            doc.rows.take(3).forEach { r ->
                                Text(
                                    "${r.number}. [${r.cognitiveLevel} • ${r.questionType}] ${r.indicator}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
