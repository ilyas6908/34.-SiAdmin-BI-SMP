package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.PhotoLibrary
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ai.AiAssistantRepository
import com.example.ai.EssayGradeResult
import com.example.data.AssessmentRecord
import com.example.data.AssessmentType
import com.example.data.AttendanceStatus
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.data.scorePredicate
import com.example.ui.theme.StatusReadyContainer
import com.example.ui.theme.StatusReadyGreen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG_ESSAY = "EssayGraderSheet"

private val EssayTextTypePresets = listOf(
    "Teks Deskripsi",
    "Cerita Fantasi",
    "Teks Prosedur",
    "Teks Berita",
    "Laporan Hasil Observasi",
    "Teks Eksplanasi",
    "Pidato Persuasif",
    "Esai Argumentasi"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EssayGraderSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    onSaveAssessment: (AssessmentRecord, () -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val aiRepo = remember { AiAssistantRepository() }

    var selectedStudentId by remember(students) { mutableStateOf(students.firstOrNull()?.id.orEmpty()) }
    val selectedStudent = students.firstOrNull { it.id == selectedStudentId } ?: students.firstOrNull()
    var textType by remember { mutableStateOf("Teks Deskripsi") }
    var kktp by remember { mutableIntStateOf(75) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<EssayGradeResult?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            photoUri = uri
            result = null
            errorMsg = null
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("Koreksi Esai & Karya Tulis (AI)", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Periksa struktur teks, EYD V, kohesi paragraf & skor rubrik dari foto tugas siswa.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (students.isNotEmpty()) {
                Text("Pilih Siswa", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    students.forEach { st ->
                        FilterChip(
                            selected = selectedStudent?.id == st.id,
                            onClick = { selectedStudentId = st.id },
                            label = { Text("${st.fullName} (${st.classGroup})") }
                        )
                    }
                }
            }

            Text("Jenis Teks Bahasa Indonesia", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EssayTextTypePresets.forEach { preset ->
                    FilterChip(
                        selected = textType == preset,
                        onClick = { textType = preset },
                        label = { Text(preset) }
                    )
                }
            }

            OutlinedTextField(
                value = textType,
                onValueChange = { textType = it },
                label = { Text("Jenis / Judul Tugas Menulis") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (photoUri != null) {
                AsyncImage(
                    model = photoUri,
                    contentDescription = "Foto tugas esai siswa",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(12.dp))
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("essay_pick_photo_button")
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (photoUri == null) "Pilih Foto Tugas" else "Ganti Foto")
                }
                Button(
                    onClick = {
                        val targetUri = photoUri ?: return@Button
                        isAnalyzing = true
                        errorMsg = null
                        result = null
                        scope.launch {
                            var bmp: Bitmap? = null
                            try {
                                bmp = withContext(Dispatchers.IO) {
                                    decodeScaledEssayBitmap(context, targetUri, maxDim = 1024)
                                }
                                if (bmp == null) {
                                    errorMsg = "Gagal membaca foto tugas siswa."
                                    return@launch
                                }
                                result = aiRepo.gradeEssayPhoto(
                                    bitmap = bmp,
                                    grade = selectedStudent?.grade ?: 8,
                                    textType = textType.ifBlank { "Esai Bahasa Indonesia" },
                                    kktp = kktp
                                )
                            } catch (e: TimeoutCancellationException) {
                                Log.e(TAG_ESSAY, "Essay grading timed out", e)
                                errorMsg = "Analisis melebihi batas waktu. Coba lagi."
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                Log.e(TAG_ESSAY, "Essay grading failed", e)
                                errorMsg = e.localizedMessage ?: "Gagal memeriksa esai dengan AI."
                            } finally {
                                bmp?.recycle()
                                isAnalyzing = false
                            }
                        }
                    },
                    enabled = photoUri != null && !isAnalyzing,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("essay_grade_ai_button")
                ) {
                    if (isAnalyzing) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Memeriksa...")
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Nilai via AI")
                    }
                }
            }

            errorMsg?.let { err ->
                Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            result?.let { res ->
                HorizontalDivider()
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StatusReadyContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Saran Skor Rubrik", style = MaterialTheme.typography.labelLarge)
                                Text(scorePredicate(res.suggestedScore.toDouble()), style = MaterialTheme.typography.bodySmall, color = StatusReadyGreen)
                            }
                            Text(
                                text = "${res.suggestedScore}",
                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        FeedbackRow("Struktur Teks", res.structureFeedback)
                        FeedbackRow("Ejaan (EYD V)", res.eydFeedback)
                        FeedbackRow("Kohesi & Diksi", res.cohesionFeedback)
                        FeedbackRow("Kelebihan", res.strengths)
                        FeedbackRow("Saran Perbaikan", res.improvementTips)

                        if (selectedStudent != null) {
                            Button(
                                onClick = {
                                    val note = "Esai $textType — EYD V: ${res.eydFeedback.take(120)} | Saran: ${res.improvementTips.take(120)}"
                                    onSaveAssessment(
                                        AssessmentRecord(
                                            studentId = selectedStudent.id,
                                            studentName = selectedStudent.fullName,
                                            grade = selectedStudent.grade,
                                            classGroup = selectedStudent.classGroup,
                                            semester = profile?.semester ?: "Genap",
                                            assessmentType = AssessmentType.Formatif.name,
                                            title = "Esai: ${textType.ifBlank { "Karya Tulis" }}",
                                            score = res.suggestedScore,
                                            attendanceStatus = AttendanceStatus.Hadir.name,
                                            notes = note
                                        )
                                    ) {
                                        onNotify("Nilai esai ${selectedStudent.fullName} (${res.suggestedScore}) disimpan.")
                                        onDismiss()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("essay_save_score_button")
                            ) {
                                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Simpan Nilai (${res.suggestedScore}) ke Rekap")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun FeedbackRow(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
    }
}

private fun decodeScaledEssayBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
    val raw = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return null
    val scale = minOf(1f, maxDim.toFloat() / maxOf(raw.width, raw.height).coerceAtLeast(1))
    val w = (raw.width * scale).toInt().coerceAtLeast(1)
    val h = (raw.height * scale).toInt().coerceAtLeast(1)
    val scaled = Bitmap.createScaledBitmap(raw, w, h, true)
    if (scaled !== raw) raw.recycle()
    return scaled
}
