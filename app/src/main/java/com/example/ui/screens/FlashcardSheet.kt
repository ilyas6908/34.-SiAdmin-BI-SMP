package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Style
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
import com.example.core.FlashcardDeck
import com.example.core.FlashcardStore
import com.example.core.StudyFlashcard
import com.example.data.GradeLevels
import com.example.data.TeacherProfile
import com.example.print.TrendAndFlashcardPdfExporter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardSheet(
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
    var decks by remember { mutableStateOf(FlashcardStore.loadAll(context)) }
    val flippedMap = remember { mutableStateMapOf<String, Boolean>() }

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
                Icon(Icons.Rounded.Style, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Kartu Belajar & Ringkasan AI", style = MaterialTheme.typography.headlineSmall)
            }
            Text(
                "Ubah materi Bahasa Indonesia Kelas 7–9 menjadi kartu kilat dua sisi (flashcard) dan ringkasan inti siap cetak PDF.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GradeLevels.forEach { g ->
                    FilterChip(
                        selected = grade == g,
                        onClick = { grade = g },
                        label = { Text("Kelas $g") }
                    )
                }
            }

            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text("Topik Materi (mis. Teks Eksplanasi / Pidato Persuasif)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMsg != null) {
                Text(
                    text = errorMsg.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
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
                                repo.generateFlashcards(grade = grade, topic = cleaned, cardCount = 6)
                            }.onSuccess { result ->
                                val deck = FlashcardDeck(
                                    grade = grade,
                                    topic = cleaned,
                                    summary = result.summary,
                                    cards = result.cards.map { c ->
                                        StudyFlashcard(
                                            grade = grade,
                                            topic = cleaned,
                                            frontText = c.front,
                                            backText = c.back
                                        )
                                    }
                                )
                                FlashcardStore.upsert(context, deck)
                                decks = FlashcardStore.loadAll(context)
                                topic = ""
                                onNotify("${deck.cards.size} kartu belajar \"$cleaned\" berhasil dibuat.")
                            }.onFailure { e ->
                                errorMsg = "Gagal membuat kartu belajar AI: ${e.localizedMessage ?: "periksa koneksi internet"}"
                            }
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("generate_flashcards_ai_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isLoading) "Menyusun Kartu AI..." else "Buat 6 Kartu Belajar AI")
            }

            HorizontalDivider()
            if (decks.isEmpty()) {
                Text(
                    "Belum ada dek kartu belajar tersimpan. Masukkan topik di atas untuk membuat secara otomatis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                decks.forEach { deck ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Kelas ${deck.grade} • ${deck.topic}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${deck.cards.size} kartu • Ketuk kartu untuk balik", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                OutlinedButton(
                                    onClick = {
                                        TrendAndFlashcardPdfExporter.printFlashcardDeck(context, profile, deck)
                                        onNotify("Menyiapkan PDF Kartu Belajar siap gunting...")
                                    }
                                ) {
                                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("PDF")
                                }
                                IconButton(
                                    onClick = {
                                        FlashcardStore.delete(context, deck.id)
                                        decks = FlashcardStore.loadAll(context)
                                    }
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus dek", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (deck.summary.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = deck.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                            deck.cards.forEachIndexed { idx, card ->
                                val isFlipped = flippedMap[card.id] == true
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isFlipped) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { flippedMap[card.id] = !isFlipped }
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = if (isFlipped) "Kartu #${idx + 1} • Jawaban" else "Kartu #${idx + 1} • Pertanyaan",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = if (isFlipped) card.backText else card.frontText,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
