package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.core.DateTimeUtil
import com.example.core.LiteraryEntry
import com.example.core.LiteraryFigureStore
import com.example.core.LiteraryQuizAttempt
import com.example.data.TeacherProfile
import com.example.print.Build18PdfExporter
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiteraryFigureSheet(
    profile: TeacherProfile?,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Bank, 1 = Kuis, 2 = Riwayat
    var categoryFilter by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }
    var attempts by remember { mutableStateOf(LiteraryFigureStore.loadAttempts(context)) }

    val filtered = remember(categoryFilter, searchQuery) {
        LiteraryFigureStore.entries.filter { e ->
            val catOk = categoryFilter == "Semua" || e.category == categoryFilter
            val q = searchQuery.trim().lowercase()
            val qOk = q.isEmpty() ||
                e.phrase.lowercase().contains(q) ||
                e.meaning.lowercase().contains(q) ||
                e.subtype.lowercase().contains(q)
            catOk && qOk
        }
    }

    // Quiz state
    var quizSeed by remember { mutableIntStateOf(0) }
    val quizPool = remember(categoryFilter, quizSeed) {
        val base = LiteraryFigureStore.entries.filter { categoryFilter == "Semua" || it.category == categoryFilter }
        base.shuffled().take(minOf(6, base.size))
    }
    var quizIndex by remember(categoryFilter, quizSeed) { mutableIntStateOf(0) }
    var quizScore by remember(categoryFilter, quizSeed) { mutableIntStateOf(0) }
    var selectedOption by remember(categoryFilter, quizSeed, quizIndex) { mutableStateOf<String?>(null) }
    var quizFinished by remember(categoryFilter, quizSeed) { mutableStateOf(false) }

    val currentItem = quizPool.getOrNull(quizIndex)
    val optionsForCurrent = remember(currentItem, quizSeed) {
        if (currentItem == null) emptyList()
        else {
            val distractors = LiteraryFigureStore.entries
                .filter { it.id != currentItem.id }
                .shuffled()
                .take(3)
                .map { it.meaning }
            (listOf(currentItem.meaning) + distractors).shuffled()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text("Bank Majas, Idiom & Peribahasa", style = MaterialTheme.typography.titleMedium)
                        Text("${LiteraryFigureStore.entries.size} koleksi tematik Fase D + Kuis Kilat", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                OutlinedButton(
                    onClick = {
                        Build18PdfExporter.printLiteraryWorksheetPdf(
                            context = context,
                            profile = profile,
                            categoryTitle = if (categoryFilter == "Semua") "Majas_Idiom_Peribahasa" else categoryFilter,
                            items = filtered
                        )
                        onNotify("Menyiapkan PDF Bank $categoryFilter...")
                    },
                    modifier = Modifier.testTag("literary_print_pdf_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF")
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LiteraryFigureStore.categories.forEach { cat ->
                    FilterChip(
                        selected = categoryFilter == cat,
                        onClick = { categoryFilter = cat },
                        label = { Text(cat) }
                    )
                }
            }

            TabRow(selectedTabIndex = activeTab) {
                Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Koleksi") })
                Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Kuis Kilat") })
                Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("Riwayat (${attempts.size})") })
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (activeTab) {
                    0 -> {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Cari majas, idiom, peribahasa, atau arti...") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("literary_search_input")
                        )
                        filtered.forEach { entry ->
                            LiteraryEntryCard(entry)
                        }
                        if (filtered.isEmpty()) {
                            Text("Tidak ada entri yang cocok dengan pencarian.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    1 -> {
                        if (quizFinished || currentItem == null) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(36.dp))
                                    Text("Kuis Selesai!", style = MaterialTheme.typography.titleLarge)
                                    val total = quizPool.size.coerceAtLeast(1)
                                    val nilai = ((quizScore.toDouble() / total) * 100.0).toInt()
                                    Text("Skor: $quizScore / $total ($nilai poin)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Button(onClick = { quizSeed += 1 }) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Ulangi Kuis Baru")
                                    }
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text("Soal ${quizIndex + 1} dari ${quizPool.size} • ${currentItem.category}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                        Text("Benar: $quizScore", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Text(currentItem.phrase, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("Apa makna ungkapan di atas?", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            optionsForCurrent.forEach { opt ->
                                val isChosen = selectedOption == opt
                                val isCorrect = opt == currentItem.meaning
                                val bg = when {
                                    selectedOption == null -> MaterialTheme.colorScheme.surface
                                    isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                                    isChosen -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = bg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = selectedOption == null) {
                                            selectedOption = opt
                                            if (opt == currentItem.meaning) quizScore += 1
                                        }
                                ) {
                                    Text(
                                        text = opt,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            if (selectedOption != null) {
                                Button(
                                    onClick = {
                                        if (quizIndex + 1 < quizPool.size) {
                                            quizIndex += 1
                                        } else {
                                            quizFinished = true
                                            attempts = LiteraryFigureStore.saveAttempt(
                                                context,
                                                LiteraryQuizAttempt(
                                                    id = UUID.randomUUID().toString(),
                                                    dateIso = DateTimeUtil.todayIso(),
                                                    categoryFilter = categoryFilter,
                                                    score = quizScore,
                                                    total = quizPool.size
                                                )
                                            )
                                            onNotify("Skor kuis majas/peribahasa tersimpan.")
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (quizIndex + 1 < quizPool.size) "Soal Berikutnya" else "Lihat Hasil Akhir")
                                }
                            }
                        }
                    }

                    2 -> {
                        if (attempts.isEmpty()) {
                            Text("Belum ada riwayat kuis. Mulai di tab Kuis Kilat.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            OutlinedButton(
                                onClick = {
                                    LiteraryFigureStore.clearAttempts(context)
                                    attempts = emptyList()
                                    onNotify("Riwayat kuis dibersihkan.")
                                },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Bersihkan Riwayat")
                            }
                            attempts.forEach { a ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Kategori: ${a.categoryFilter}", style = MaterialTheme.typography.titleSmall)
                                            Text(a.dateIso, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Rounded.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                                            Text("${a.score}/${a.total}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun LiteraryEntryCard(entry: LiteraryEntry) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("${entry.category} • ${entry.subtype}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                Text("Kelas ${entry.grade}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(entry.phrase, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Text("Arti: ${entry.meaning}", style = MaterialTheme.typography.bodySmall)
            Text("Contoh: ${entry.example}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
