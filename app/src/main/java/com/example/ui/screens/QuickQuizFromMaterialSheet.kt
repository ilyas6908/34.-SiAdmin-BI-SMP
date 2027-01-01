package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AiAssistantRepository
import com.example.ai.GeneratedQuickQuizResult
import com.example.core.BankQuestionItem
import com.example.core.ImportedPdfDevice
import com.example.core.ImportedPdfStore
import com.example.core.QuestionBankStore
import com.example.data.GradeLevels
import com.example.data.TeacherProfile
import com.example.print.Build14PdfExporter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickQuizFromMaterialSheet(
    defaultGrade: Int,
    profile: TeacherProfile?,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val aiRepo = remember { AiAssistantRepository() }
    val allPdfs = remember { ImportedPdfStore.loadAll(context) }

    var grade by remember { mutableIntStateOf(defaultGrade.coerceIn(7, 9)) }
    var sourceText by remember { mutableStateOf("") }
    var selectedPdf by remember { mutableStateOf<ImportedPdfDevice?>(null) }
    var selectedPage by remember { mutableIntStateOf(1) }
    var pgCount by remember { mutableIntStateOf(4) }
    var essayCount by remember { mutableIntStateOf(1) }
    var isGenerating by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<GeneratedQuickQuizResult?>(null) }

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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("Generator Soal Cepat (AI)", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Buat soal PG & uraian langsung dari paragraf bacaan atau halaman PDF perangkat asli.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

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

            if (allPdfs.isNotEmpty()) {
                Text("Lampirkan Halaman PDF Asli (Opsional)", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedPdf == null,
                        onClick = { selectedPdf = null },
                        label = { Text("Tanpa PDF") }
                    )
                    allPdfs.forEach { pdf ->
                        FilterChip(
                            selected = selectedPdf?.id == pdf.id,
                            onClick = {
                                selectedPdf = pdf
                                grade = pdf.grade
                                selectedPage = 1
                            },
                            leadingIcon = { Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(pdf.title.take(18), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }
                selectedPdf?.let { pdf ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Halaman sumber (1–${pdf.pageCount}):",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = { if (selectedPage > 1) selectedPage -= 1 },
                            enabled = selectedPage > 1
                        ) { Text("-") }
                        Text("Hal. $selectedPage", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        OutlinedButton(
                            onClick = { if (selectedPage < pdf.pageCount) selectedPage += 1 },
                            enabled = selectedPage < pdf.pageCount
                        ) { Text("+") }
                    }
                }
            }

            OutlinedTextField(
                value = sourceText,
                onValueChange = { sourceText = it },
                label = { Text("Tempel Materi / Paragraf Bacaan (opsional jika memilih PDF)") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_quiz_material_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("PG:", style = MaterialTheme.typography.labelLarge)
                    listOf(3, 4, 5).forEach { n ->
                        FilterChip(selected = pgCount == n, onClick = { pgCount = n }, label = { Text("$n") })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Uraian:", style = MaterialTheme.typography.labelLarge)
                    listOf(0, 1, 2).forEach { n ->
                        FilterChip(selected = essayCount == n, onClick = { essayCount = n }, label = { Text("$n") })
                    }
                }
            }

            Button(
                onClick = {
                    if (sourceText.isBlank() && selectedPdf == null) {
                        errorMsg = "Tempel materi bacaan atau pilih 1 halaman PDF asli terlebih dahulu."
                        return@Button
                    }
                    errorMsg = null
                    isGenerating = true
                    scope.launch {
                        var pageBmp: Bitmap? = null
                        try {
                            selectedPdf?.let { pdf ->
                                pageBmp = withContext(Dispatchers.IO) {
                                    val file = ImportedPdfStore.resolveFile(context, pdf)
                                    if (!file.exists()) return@withContext null
                                    ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                                        PdfRenderer(pfd).use { renderer ->
                                            val safeIdx = (selectedPage - 1).coerceIn(0, renderer.pageCount - 1)
                                            renderer.openPage(safeIdx).use { pg ->
                                                val targetW = (pg.width * 1.8f).toInt().coerceIn(720, 1400)
                                                val targetH = ((pg.height.toFloat() / pg.width.coerceAtLeast(1)) * targetW)
                                                    .toInt().coerceIn(720, 1980)
                                                Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888).also { bmp ->
                                                    bmp.eraseColor(AndroidColor.WHITE)
                                                    pg.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            val generated = aiRepo.generateQuickQuizFromMaterial(
                                grade = grade,
                                sourceText = sourceText,
                                pageBitmap = pageBmp,
                                pgCount = pgCount,
                                essayCount = essayCount
                            )
                            result = generated
                            onNotify("Berhasil menyusun ${generated.items.size} butir soal dari materi.")
                        } catch (e: CancellationException) {
                            if (e is TimeoutCancellationException) {
                                errorMsg = "Koneksi AI habis waktu. Coba kurangi panjang teks dan ulangi."
                            } else throw e
                        } catch (e: Exception) {
                            errorMsg = e.localizedMessage ?: "Gagal menyusun soal via AI."
                        } finally {
                            pageBmp?.let { if (!it.isRecycled) it.recycle() }
                            isGenerating = false
                        }
                    }
                },
                enabled = !isGenerating,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("generate_quick_quiz_button")
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Menyusun Soal AI...")
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Buat Paket Soal Cepat (AI)")
                }
            }

            errorMsg?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            result?.let { quiz ->
                HorizontalDivider()
                Text("Hasil: ${quiz.topic} (${quiz.items.size} butir)", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            quiz.items.forEach { q ->
                                QuestionBankStore.upsert(
                                    context,
                                    BankQuestionItem(
                                        grade = grade,
                                        topic = quiz.topic,
                                        questionText = q.questionText,
                                        options = q.options,
                                        answerKey = q.answerKey,
                                        difficultyLabel = q.difficultyLabel,
                                        qualityStatus = "Dipakai",
                                        sourceAssessment = "AI Materi Cepat"
                                    )
                                )
                            }
                            onNotify("${quiz.items.size} soal disimpan ke Bank Soal.")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Simpan Bank")
                    }
                    Button(
                        onClick = {
                            Build14PdfExporter.printQuickQuiz(context, profile, grade, quiz)
                            onNotify("Menyiapkan cetak soal + kunci jawaban PDF...")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("print_quick_quiz_button")
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cetak PDF")
                    }
                }

                val letters = listOf("A", "B", "C", "D")
                quiz.items.forEachIndexed { idx, item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${idx + 1}. [${item.questionType} • ${item.difficultyLabel}] ${item.questionText}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            item.options.forEachIndexed { oi, opt ->
                                Text(
                                    text = "${letters.getOrElse(oi) { "-" }}. $opt",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "Kunci: ${item.answerKey}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}
