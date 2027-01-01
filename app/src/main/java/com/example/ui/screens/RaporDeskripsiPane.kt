package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.AssessmentRecord
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.data.scorePredicate
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GradeBadge
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import java.util.Locale

private const val TAG_RAPOR = "RaporDeskripsiPane"

@Composable
fun RaporDeskripsiPane(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    assessments: List<AssessmentRecord>,
    onOpenNilaiTab: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val aiRepo = remember { AiAssistantRepository() }

    val aiDescriptions = remember { mutableStateMapOf<String, String>() }
    val aiErrors = remember { mutableStateMapOf<String, String>() }
    var loadingStudentId by remember { mutableStateOf<String?>(null) }

    val studentSummaries = remember(students, assessments) {
        students.mapNotNull { st ->
            val recs = assessments.filter {
                it.studentId == st.id ||
                    (it.studentId.isBlank() && it.studentName.equals(st.fullName, ignoreCase = true))
            }
            if (recs.isEmpty()) return@mapNotNull null
            val avg = recs.map { it.score }.average()
            val best = recs.maxByOrNull { it.score }
            val lowest = recs.minByOrNull { it.score }
            StudentRaporSummary(
                student = st,
                count = recs.size,
                average = avg,
                best = best,
                lowest = lowest
            )
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (studentSummaries.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.Description,
                    title = "Belum Ada Deskripsi Rapor",
                    description = "Input minimal 1 nilai untuk siswa agar sistem dapat menyusun draf deskripsi capaian e-Rapor otomatis.",
                    primaryActionLabel = "Ke Tab Nilai",
                    onPrimaryAction = onOpenNilaiTab
                )
            }
        } else {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Draf deskripsi dihitung langsung dari nilai asli siswa. Ketuk \"Haluskan AI\" untuk menyusun narasi e-Rapor profesional menggunakan Gemini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            items(studentSummaries, key = { it.student.id }) { summary ->
                val st = summary.student
                val baseDraft = buildLocalRaporDraft(summary, profile?.semester ?: "Genap")
                val displayedText = aiDescriptions[st.id] ?: baseDraft
                val isLoading = loadingStudentId == st.id
                val errMsg = aiErrors[st.id]

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                            GradeBadge(grade = st.grade)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(st.fullName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${st.classGroup} • ${summary.count} nilai • ${scorePredicate(summary.average)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = String.format(Locale("id", "ID"), "%.1f", summary.average),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        HorizontalDivider()
                        Text(
                            text = displayedText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (errMsg != null) {
                            Text(
                                text = errMsg,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText("Deskripsi Rapor ${st.fullName}", displayedText))
                                    onNotify("Deskripsi rapor ${st.fullName} disalin.")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("rapor_copy_${st.id}")
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Salin")
                            }
                            Button(
                                onClick = {
                                    loadingStudentId = st.id
                                    aiErrors.remove(st.id)
                                    scope.launch {
                                        try {
                                            val result = aiRepo.streamRaporDescription(
                                                studentName = st.fullName,
                                                grade = st.grade,
                                                semester = profile?.semester ?: "Genap",
                                                averageScore = summary.average,
                                                strongestTitle = summary.best?.title,
                                                weakestTitle = summary.lowest?.takeIf { it.score < 80 }?.title,
                                                onChunk = { partial ->
                                                    aiDescriptions[st.id] = partial
                                                }
                                            )
                                            if (result.isNotBlank()) {
                                                aiDescriptions[st.id] = result
                                            }
                                        } catch (e: TimeoutCancellationException) {
                                            Log.e(TAG_RAPOR, "AI rapor timed out", e)
                                            aiErrors[st.id] = "Koneksi AI timeout. Coba lagi."
                                        } catch (e: CancellationException) {
                                            throw e
                                        } catch (e: Exception) {
                                            Log.e(TAG_RAPOR, "AI rapor failed", e)
                                            aiErrors[st.id] = e.localizedMessage ?: "Gagal memanggil AI."
                                        } finally {
                                            loadingStudentId = null
                                        }
                                    }
                                },
                                enabled = loadingStudentId == null,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("rapor_ai_${st.id}")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Menyusun...")
                                } else {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Haluskan AI")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class StudentRaporSummary(
    val student: StudentRecord,
    val count: Int,
    val average: Double,
    val best: AssessmentRecord?,
    val lowest: AssessmentRecord?
)

private fun buildLocalRaporDraft(summary: StudentRaporSummary, semester: String): String {
    val name = summary.student.fullName
    val avg = summary.average
    val bestTitle = summary.best?.title ?: "materi Bahasa Indonesia"
    val lowTitle = summary.lowest?.title

    val levelText = when {
        avg >= 90 -> "sangat baik dalam menguasai"
        avg >= 80 -> "baik dalam menguasai"
        avg >= 70 -> "cukup baik dalam memahami"
        else -> "memerlukan bimbingan lanjutan dalam memahami"
    }

    val growthText = if (lowTitle != null && summary.lowest.score < 80 && lowTitle != bestTitle) {
        " Perlu penguatan dan latihan tambahan pada materi $lowTitle."
    } else {
        " Pertahankan konsistensi dan keaktifan dalam pembelajaran Bahasa Indonesia."
    }
    return "Pada Semester $semester, $name menunjukkan penguasaan yang $levelText $bestTitle (rata-rata ${String.format(Locale("id", "ID"), "%.0f", avg)}).$growthText"
}
