package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Button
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
import androidx.compose.material.icons.rounded.Star
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.LiteracyLogEntry
import com.example.core.LiteracyLogStore
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.Build11PdfExporter
import com.example.ui.theme.StatusReadyContainer
import com.example.ui.theme.StatusReadyGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiteracyLogSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var logs by remember { mutableStateOf(LiteracyLogStore.loadAll(context)) }
    var selectedStudentId by remember(students) { mutableStateOf(students.firstOrNull()?.id.orEmpty()) }
    var manualName by remember { mutableStateOf("") }
    var bookTitle by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var pagesText by remember { mutableStateOf("20") }
    var stars by remember { mutableIntStateOf(4) }
    var summary by remember { mutableStateOf("") }

    val leaderboard = remember(logs) { LiteracyLogStore.leaderboard(logs).take(5) }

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
                Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Jurnal Baca & Literasi (GLS)", style = MaterialTheme.typography.headlineSmall)
            }
            Text(
                "Catat buku bacaan, jumlah halaman & ringkasan siswa untuk rekap Bintang Baca bulanan Gerakan Literasi Sekolah.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (students.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    students.forEach { st ->
                        FilterChip(
                            selected = selectedStudentId == st.id,
                            onClick = { selectedStudentId = st.id },
                            label = { Text("${st.fullName} (${st.classGroup})") }
                        )
                    }
                }
            } else {
                OutlinedTextField(
                    value = manualName,
                    onValueChange = { manualName = it },
                    label = { Text("Nama Siswa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = bookTitle,
                onValueChange = { bookTitle = it },
                label = { Text("Judul Buku / Bacaan") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Penulis") },
                    singleLine = true,
                    modifier = Modifier.weight(0.65f)
                )
                OutlinedTextField(
                    value = pagesText,
                    onValueChange = { pagesText = it.filter(Char::isDigit).take(4) },
                    label = { Text("Jml Hlm") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.35f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Bintang:", style = MaterialTheme.typography.labelLarge)
                (1..5).forEach { s ->
                    FilterChip(
                        selected = stars == s,
                        onClick = { stars = s },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(14.dp))
                                Text("$s")
                            }
                        }
                    )
                }
            }

            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                label = { Text("Ringkasan / Kesan Baca Singkat") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val chosen = students.firstOrNull { it.id == selectedStudentId }
                    val name = chosen?.fullName ?: manualName.trim()
                    if (name.isBlank() || bookTitle.isBlank()) {
                        onNotify("Lengkapi nama siswa dan judul buku terlebih dahulu.")
                    } else {
                        LiteracyLogStore.upsert(
                            context,
                            LiteracyLogEntry(
                                studentId = chosen?.id.orEmpty(),
                                studentName = name,
                                classGroup = chosen?.classGroup ?: "VIII-A",
                                bookTitle = bookTitle.trim(),
                                author = author.trim(),
                                pagesRead = (pagesText.toIntOrNull() ?: 10).coerceAtLeast(1),
                                starRating = stars,
                                summary = summary.trim()
                            )
                        )
                        logs = LiteracyLogStore.loadAll(context)
                        bookTitle = ""; author = ""; summary = ""
                        onNotify("Jurnal baca GLS $name berhasil dicatat.")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_gls_log_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Simpan Jurnal Baca")
            }

            if (leaderboard.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusReadyContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Bintang Baca Teraktif", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = StatusReadyGreen)
                        leaderboard.forEachIndexed { idx, item ->
                            Text(
                                "${idx + 1}. ${item.studentName} (${item.classGroup}) — ${item.bookCount} buku • ${item.totalPages} hlm • ${item.totalStars} ★",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusReadyGreen
                            )
                        }
                    }
                }
            }

            HorizontalDivider()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Riwayat GLS (${logs.size})", style = MaterialTheme.typography.titleSmall)
                OutlinedButton(
                    onClick = {
                        Build11PdfExporter.printLiteracyReport(context, profile, logs)
                        onNotify("Menyiapkan PDF Rekap Literasi GLS...")
                    },
                    enabled = logs.isNotEmpty(),
                    modifier = Modifier.testTag("print_gls_pdf_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF")
                }
            }

            logs.forEach { e ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${e.bookTitle} (${e.pagesRead} hlm • ${e.starRating} ★)", style = MaterialTheme.typography.titleSmall)
                            Text("${e.studentName} (${e.classGroup}) • ${e.dateDisplay}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (e.summary.isNotBlank()) Text(e.summary, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = {
                            LiteracyLogStore.delete(context, e.id)
                            logs = LiteracyLogStore.loadAll(context)
                        }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus log GLS", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
