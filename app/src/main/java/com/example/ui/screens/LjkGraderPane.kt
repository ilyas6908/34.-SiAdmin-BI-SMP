package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AssessmentRecord
import com.example.data.AssessmentType
import com.example.data.AttendanceStatus
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.data.scorePredicate
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.StatusReadyContainer
import com.example.ui.theme.StatusReadyGreen

private val AnswerChoices = listOf("A", "B", "C", "D")
private val QuestionCountOptions = listOf(5, 10, 15, 20, 25, 30)

@Composable
fun LjkGraderPane(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    onSaveAssessment: (AssessmentRecord, () -> Unit) -> Unit,
    onAddFirstStudent: () -> Unit,
    onNotify: (String) -> Unit
) {
    if (students.isEmpty()) {
        LazyColumn(contentPadding = PaddingValues(16.dp)) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.DocumentScanner,
                    title = "Tambahkan Siswa Terlebih Dahulu",
                    description = "Agar hasil koreksi LJK langsung tersimpan ke Rekap Nilai siswa, tambahkan minimal 1 siswa (atau impor dari CSV).",
                    primaryActionLabel = "Tambah Siswa",
                    onPrimaryAction = onAddFirstStudent
                )
            }
        }
        return
    }

    var selectedStudentId by remember(students) { mutableStateOf(students.first().id) }
    val selectedStudent = students.firstOrNull { it.id == selectedStudentId } ?: students.first()

    var title by remember { mutableStateOf("UH Pilihan Ganda Bahasa Indonesia") }
    var assessmentType by remember { mutableStateOf(AssessmentType.Sumatif.name) }
    var questionCount by remember { mutableIntStateOf(10) }
    var editingModeKey by remember { mutableStateOf(false) } // false = Jawaban Siswa, true = Kunci Jawaban
    var ljkPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val answerKeys = remember {
        mutableStateMapOf<Int, String>().apply {
            for (i in 1..30) put(i, AnswerChoices[(i - 1) % 4])
        }
    }
    val studentAnswers = remember { mutableStateMapOf<Int, String>() }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            ljkPhotoUri = uri
            onNotify("Foto LJK dimuat untuk dicocokkan dengan kunci jawaban.")
        }
    }

    val correctCount = (1..questionCount).count { q ->
        val ans = studentAnswers[q]
        ans != null && ans == answerKeys[q]
    }
    val answeredCount = (1..questionCount).count { studentAnswers[it] != null }
    val computedScore = if (questionCount > 0) ((correctCount * 100.0) / questionCount).toInt() else 0

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Photo Reference Card (Zero-Permission Android Photo Picker)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DocumentScanner,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Koreksi LJK & Kunci Jawaban", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Pilih foto lembar jawaban (opsional), periksa bulatan, lalu simpan nilai langsung ke cloud.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (ljkPhotoUri != null) {
                        AsyncImage(
                            model = ljkPhotoUri,
                            contentDescription = "Foto lembar jawaban siswa",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ljk_pick_photo_button")
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (ljkPhotoUri == null) "Pilih Foto LJK" else "Ganti Foto LJK")
                        }
                        OutlinedButton(
                            onClick = {
                                studentAnswers.clear()
                                onNotify("Jawaban siswa dikosongkan.")
                            },
                            modifier = Modifier.testTag("ljk_reset_button")
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset jawaban", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset")
                        }
                    }
                }
            }
        }

        // Student, Title & Score Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Pilih Siswa", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        students.forEach { st ->
                            FilterChip(
                                selected = selectedStudent.id == st.id,
                                onClick = { selectedStudentId = st.id },
                                label = { Text("${st.fullName} (${st.classGroup})") }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Judul Penilaian LJK") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuestionCountOptions.forEach { cnt ->
                            FilterChip(
                                selected = questionCount == cnt,
                                onClick = { questionCount = cnt },
                                label = { Text("$cnt Soal") }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AssessmentType.entries.forEach { t ->
                            FilterChip(
                                selected = assessmentType == t.name,
                                onClick = { assessmentType = t.name },
                                label = { Text(t.label) }
                            )
                        }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Benar $correctCount / $questionCount (Terisi $answeredCount)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = scorePredicate(computedScore.toDouble()),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = computedScore.toString(),
                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onSaveAssessment(
                                AssessmentRecord(
                                    studentId = selectedStudent.id,
                                    studentName = selectedStudent.fullName,
                                    grade = selectedStudent.grade,
                                    classGroup = selectedStudent.classGroup,
                                    semester = profile?.semester ?: "Genap",
                                    assessmentType = assessmentType,
                                    title = title.ifBlank { "Koreksi LJK" },
                                    score = computedScore,
                                    attendanceStatus = AttendanceStatus.Hadir.name,
                                    notes = "Koreksi LJK: $correctCount benar dari $questionCount soal."
                                )
                            ) {
                                studentAnswers.clear()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ljk_save_score_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Simpan Nilai (${computedScore}) ke Cloud")
                    }
                }
            }
        }

        // Toggle Answer Key vs Student Sheet
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !editingModeKey,
                    onClick = { editingModeKey = false },
                    label = { Text("Input Jawaban Siswa") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = editingModeKey,
                    onClick = { editingModeKey = true },
                    label = { Text("Atur Kunci Jawaban") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Bubble Grid
        items(questionCount) { idx ->
            val qNum = idx + 1
            val currentKey = answerKeys[qNum] ?: "A"
            val currentAns = studentAnswers[qNum]
            val isCorrect = currentAns != null && currentAns == currentKey

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = when {
                    editingModeKey -> MaterialTheme.colorScheme.surface
                    isCorrect -> StatusReadyContainer.copy(alpha = 0.55f)
                    currentAns != null -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                    else -> MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "$qNum.",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.width(28.dp)
                    )
                    AnswerChoices.forEach { choice ->
                        val selected = if (editingModeKey) currentKey == choice else currentAns == choice
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (editingModeKey) answerKeys[qNum] = choice
                                else studentAnswers[qNum] = choice
                            },
                            label = { Text(choice) }
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    if (!editingModeKey && currentAns != null) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = if (isCorrect) "Benar" else "Salah",
                            tint = if (isCorrect) StatusReadyGreen else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
