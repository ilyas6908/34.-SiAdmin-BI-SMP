package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import com.example.core.LanguageReferenceBank
import com.example.data.GradeLevels
import kotlinx.coroutines.launch

/**
 * Bank Teks Bacaan Autentik Kelas 7–9, Kamus Kata Baku/Tidak Baku (KBBI), Kaidah EYD V, & Cek Kalimat AI (v2.3).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageReferenceSheet(
    defaultGrade: Int = 7,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val aiRepo = remember { AiAssistantRepository() }

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Bank Teks, 1 = Kata Baku, 2 = EYD V, 3 = Cek AI
    var gradeFilter by remember { mutableIntStateOf(0) } // 0 = Semua
    var query by remember { mutableStateOf("") }

    var aiInput by remember { mutableStateOf("") }
    var aiResult by remember { mutableStateOf("") }
    var aiBusy by remember { mutableStateOf(false) }

    fun copyText(label: String, content: String) {
        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cb?.setPrimaryClip(ClipData.newPlainText(label, content))
        onNotify("$label disalin ke papan klip.")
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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bank Teks & Kamus KBBI / EYD V", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Contoh teks autentik SMP (offline), kata baku, kaidah EYD V & koreksi kalimat AI.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            PrimaryTabRow(selectedTabIndex = activeTab) {
                listOf("Teks", "Baku", "EYD V", "Cek AI").forEachIndexed { idx, label ->
                    Tab(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        text = { Text(label, maxLines = 1) },
                        modifier = Modifier.testTag("lang_ref_tab_$idx")
                    )
                }
            }

            if (activeTab < 3) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = {
                        Text(
                            when (activeTab) {
                                0 -> "Cari jenis teks atau judul..."
                                1 -> "Cari kata baku / tidak baku..."
                                else -> "Cari kaidah EYD V..."
                            }
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("lang_ref_search_input")
                )
            }

            when (activeTab) {
                0 -> {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = gradeFilter == 0,
                            onClick = { gradeFilter = 0 },
                            label = { Text("Semua") }
                        )
                        GradeLevels.forEach { g ->
                            FilterChip(
                                selected = gradeFilter == g,
                                onClick = { gradeFilter = g },
                                label = { Text("Kls $g") }
                            )
                        }
                    }
                    val q = query.trim().lowercase()
                    val filtered = LanguageReferenceBank.sampleTexts.filter { item ->
                        (gradeFilter == 0 || item.grade == gradeFilter) &&
                            (q.isEmpty() || item.title.lowercase().contains(q) || item.textType.lowercase().contains(q) || item.body.lowercase().contains(q))
                    }
                    if (filtered.isEmpty()) {
                        Text("Tidak ada teks yang cocok dengan pencarian.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        filtered.forEach { item ->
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
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                            Text(
                                                "Kls ${item.grade}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Text(item.textType, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                    }
                                    Text(item.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text("Struktur: ${item.structureSummary}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    HorizontalDivider()
                                    Text(item.body, style = MaterialTheme.typography.bodySmall)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        OutlinedButton(
                                            onClick = { copyText("Teks ${item.title}", "${item.title}\n\n${item.body}\n\nStruktur: ${item.structureSummary}") },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Salin Teks")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    val q = query.trim().lowercase()
                    val filtered = LanguageReferenceBank.standardWords.filter {
                        q.isEmpty() || it.standard.lowercase().contains(q) || it.nonStandard.lowercase().contains(q) || it.note.lowercase().contains(q)
                    }
                    Text(
                        "${filtered.size} pasangan kata baku & tidak baku sesuai KBBI",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    filtered.forEach { w ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "✓ ${w.standard}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "✗ ${w.nonStandard}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                Text(w.note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                2 -> {
                    val q = query.trim().lowercase()
                    val filtered = LanguageReferenceBank.eydRules.filter {
                        q.isEmpty() || it.title.lowercase().contains(q) || it.rule.lowercase().contains(q)
                    }
                    filtered.forEach { r ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(r.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                Text(r.rule, style = MaterialTheme.typography.bodySmall)
                                Text("✓ ${r.correctExample}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text("✗ ${r.wrongExample}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                3 -> {
                    Text(
                        "Tempel kalimat atau paragraf (Kelas $defaultGrade) untuk dicek ejaan, kata baku KBBI, dan tanda baca sesuai EYD V via AI.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = aiInput,
                        onValueChange = { aiInput = it },
                        label = { Text("Kalimat / Paragraf yang Dicek") },
                        placeholder = { Text("Contoh: Aktifitas di perpustakaan sangat efektip walaupun ada yg masih ribut.") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth().testTag("eyd_ai_input")
                    )
                    Button(
                        onClick = {
                            if (aiInput.isBlank()) {
                                onNotify("Ketik atau tempel kalimat yang ingin diperiksa.")
                                return@Button
                            }
                            aiBusy = true
                            aiResult = ""
                            scope.launch {
                                runCatching {
                                    aiRepo.checkEydSentence(aiInput) { streamed -> aiResult = streamed }
                                }.onFailure { err ->
                                    onNotify("Gagal memeriksa EYD V: ${err.localizedMessage ?: "terjadi gangguan jaringan"}")
                                }
                                aiBusy = false
                            }
                        },
                        enabled = !aiBusy,
                        modifier = Modifier.fillMaxWidth().testTag("eyd_ai_check_button")
                    ) {
                        if (aiBusy) {
                            CircularProgressIndicator(strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Memeriksa EYD V...")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Periksa Ejaan & Kata Baku")
                        }
                    }
                    if (aiResult.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Hasil Pemeriksaan EYD V & KBBI", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                Text(aiResult, style = MaterialTheme.typography.bodySmall)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    OutlinedButton(onClick = { copyText("Perbaikan EYD V", aiResult) }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Salin")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
