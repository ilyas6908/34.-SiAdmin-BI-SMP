package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Log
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
import androidx.compose.material.icons.rounded.ContentCopy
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
import androidx.compose.ui.unit.dp
import com.example.ai.AiAssistantRepository
import com.example.ai.AiContentMode
import com.example.data.DeviceCategory
import com.example.data.DocumentStatus
import com.example.data.GradeLevels
import com.example.data.TeacherProfile
import com.example.data.TeachingDevice
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch

private const val TAG_AI_SHEET = "AiAssistantSheet"

private sealed interface AiSheetState {
    data object Idle : AiSheetState
    data object Loading : AiSheetState
    data class Streaming(val text: String) : AiSheetState
    data class Success(val text: String) : AiSheetState
    data class Error(val message: String) : AiSheetState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantSheet(
    initialGrade: Int,
    profile: TeacherProfile?,
    onSaveToDevices: (TeachingDevice, () -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val aiRepo = remember { AiAssistantRepository() }

    var selectedGrade by remember { mutableIntStateOf(if (initialGrade in GradeLevels) initialGrade else 7) }
    var selectedMode by remember { mutableStateOf(AiContentMode.CONTOH_TEKS) }
    var topic by remember { mutableStateOf("") }
    var topicError by remember { mutableStateOf(false) }
    var uiState by remember { mutableStateOf<AiSheetState>(AiSheetState.Idle) }

    val resultText = when (val s = uiState) {
        is AiSheetState.Streaming -> s.text
        is AiSheetState.Success -> s.text
        else -> ""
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
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Column {
                    Text("Asisten AI Bahasa Indonesia", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Buat contoh teks, soal, LKPD & pemantik sesuai Kurikulum Merdeka.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GradeLevels.forEach { g ->
                    FilterChip(
                        selected = selectedGrade == g,
                        onClick = { selectedGrade = g },
                        label = { Text("Kelas $g") }
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiContentMode.entries.forEach { mode ->
                    FilterChip(
                        selected = selectedMode == mode,
                        onClick = { selectedMode = mode },
                        label = { Text(mode.label) }
                    )
                }
            }

            OutlinedTextField(
                value = topic,
                onValueChange = {
                    topic = it
                    if (topicError && it.isNotBlank()) topicError = false
                },
                label = { Text("Topik / Materi Bahasa Indonesia *") },
                placeholder = { Text(selectedMode.hint) },
                isError = topicError,
                supportingText = if (topicError) ({ Text("Masukkan topik terlebih dahulu") }) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_topic_input")
            )

            Button(
                onClick = {
                    if (topic.isBlank()) {
                        topicError = true
                        return@Button
                    }
                    uiState = AiSheetState.Loading
                    scope.launch {
                        try {
                            val finalText = aiRepo.streamTeachingContent(
                                grade = selectedGrade,
                                mode = selectedMode,
                                topic = topic.trim(),
                                onChunk = { partial ->
                                    uiState = AiSheetState.Streaming(partial)
                                }
                            )
                            if (finalText.isNotBlank()) {
                                uiState = AiSheetState.Success(finalText)
                            } else {
                                uiState = AiSheetState.Error("Respons AI kosong. Silakan coba lagi.")
                            }
                        } catch (e: TimeoutCancellationException) {
                            Log.e(TAG_AI_SHEET, "AI generation timed out", e)
                            uiState = AiSheetState.Error("Permintaan melebihi batas waktu. Periksa koneksi lalu coba lagi.")
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Log.e(TAG_AI_SHEET, "AI generation failed", e)
                            uiState = AiSheetState.Error(
                                e.localizedMessage ?: "Gagal menghubungi layanan AI."
                            )
                        }
                    }
                },
                enabled = uiState !is AiSheetState.Loading && uiState !is AiSheetState.Streaming,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_generate_button")
            ) {
                if (uiState is AiSheetState.Loading || uiState is AiSheetState.Streaming) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sedang Menyusun...")
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Buat ${selectedMode.label}")
                }
            }

            if (uiState is AiSheetState.Error) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = (uiState as AiSheetState.Error).message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (resultText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Hasil Asisten AI (${selectedMode.label} — Kelas $selectedGrade)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        HorizontalDivider()
                        Text(
                            text = resultText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (uiState is AiSheetState.Success) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText(selectedMode.label, resultText))
                                onNotify("Hasil AI disalin ke papan klip.")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_copy_result_button")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Salin")
                        }
                        Button(
                            onClick = {
                                val category = when (selectedMode) {
                                    AiContentMode.SOAL_PG, AiContentMode.LKPD_RUBRIK -> DeviceCategory.ASESMEN.name
                                    AiContentMode.CONTOH_TEKS, AiContentMode.PEMANTIK_MODUL -> DeviceCategory.MODUL_AJAR.name
                                }
                                val device = TeachingDevice(
                                    grade = selectedGrade,
                                    category = category,
                                    semester = profile?.semester ?: "Genap",
                                    code = "AI-$selectedGrade",
                                    title = "${selectedMode.label}: ${topic.trim()}".take(120),
                                    element = "Semua Elemen",
                                    durationJp = 2,
                                    objectives = "Disusun dengan Asisten AI untuk Kelas $selectedGrade bertopik ${topic.trim()}.",
                                    content = resultText.take(7900),
                                    status = DocumentStatus.Draf.name
                                )
                                onSaveToDevices(device) {
                                    onNotify("Disimpan ke Perangkat Kelas $selectedGrade.")
                                    onDismiss()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_save_to_device_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simpan ke Kls $selectedGrade")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
