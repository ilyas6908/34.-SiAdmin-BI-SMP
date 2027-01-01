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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AnbkAttemptRecord
import com.example.core.AnbkLiteracyStore
import com.example.core.AnbkPacket
import com.example.core.DateTimeUtil
import com.example.data.TeacherProfile
import com.example.print.Build17PdfExporter
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnbkTryoutSheet(
    profile: TeacherProfile?,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val packets = remember { AnbkLiteracyStore.defaultPackets }
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Paket, 1=Kerjakan, 2=Riwayat
    var activePacket by remember { mutableStateOf<AnbkPacket>(packets.first()) }
    var attempts by remember { mutableStateOf(AnbkLiteracyStore.loadAttempts(context)) }

    var participantName by remember { mutableStateOf("Siswa Kelas IX") }
    var classGroup by remember { mutableStateOf("IX-A") }
    val multiSelections = remember(activePacket.id) { mutableStateMapOf<String, Set<Int>>() }
    val essayAnswers = remember(activePacket.id) { mutableStateMapOf<String, String>() }
    var submitted by remember(activePacket.id) { mutableStateOf(false) }
    var timerRunning by remember(activePacket.id) { mutableStateOf(false) }
    var remainingSeconds by remember(activePacket.id) { mutableIntStateOf(activePacket.targetMinutes * 60) }

    LaunchedEffect(timerRunning, submitted, activePacket.id) {
        while (timerRunning && !submitted && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds == 0) {
                timerRunning = false
                onNotify("Waktu tryout selesai! Silakan tekan Selesai & Nilai.")
            }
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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bank Soal HOTS & Tryout ANBK", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Latihan literasi membaca AKM/ANBK Kelas 9 + timer, pembahasan & cetak PDF berkop resmi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Paket") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Tryout") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Riwayat (${attempts.size})") })
            }

            when (selectedTab) {
                0 -> {
                    packets.forEach { pkt ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (activePacket.id == pkt.id) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                1.dp,
                                if (activePacket.id == pkt.id) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(pkt.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${pkt.textCategory} • ${pkt.questions.size} soal HOTS (PG, PG Kompleks & Uraian) • ${pkt.targetMinutes} menit",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "Stimulus: ${pkt.stimulusTitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            activePacket = pkt
                                            submitted = false
                                            timerRunning = true
                                            remainingSeconds = pkt.targetMinutes * 60
                                            selectedTab = 1
                                        },
                                        modifier = Modifier.weight(1f).testTag("start_${pkt.id}")
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Mulai")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            Build17PdfExporter.printAnbkPacketPdf(context, profile, pkt)
                                            onNotify("Menyiapkan PDF ${pkt.title} + Kunci...")
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Cetak PDF")
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Timer & Participant row
                    val mins = remainingSeconds / 60
                    val secs = remainingSeconds % 60
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    "Sisa Waktu: %02d:%02d".format(mins, secs),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = timerRunning,
                                    onClick = { timerRunning = !timerRunning },
                                    label = { Text(if (timerRunning) "Jeda" else "Lanjut") }
                                )
                                IconButton(onClick = {
                                    remainingSeconds = activePacket.targetMinutes * 60
                                    submitted = false
                                    multiSelections.clear()
                                    essayAnswers.clear()
                                    timerRunning = true
                                }) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Ulangi paket")
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = participantName,
                            onValueChange = { participantName = it },
                            label = { Text("Nama Peserta") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )
                        OutlinedTextField(
                            value = classGroup,
                            onValueChange = { classGroup = it },
                            label = { Text("Kelas") },
                            singleLine = true,
                            modifier = Modifier.weight(0.7f)
                        )
                    }

                    // Stimulus
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(activePacket.stimulusTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(activePacket.stimulusBody, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    // Questions
                    activePacket.questions.forEachIndexed { idx, q ->
                        val picked = multiSelections[q.id].orEmpty()
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    "${idx + 1}. [${q.type.replace("_", " ")} • ${q.level}]",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(q.prompt, style = MaterialTheme.typography.bodyMedium)

                                if (q.type == "PG") {
                                    q.options.forEachIndexed { optIdx, label ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = !submitted) {
                                                    multiSelections[q.id] = setOf(optIdx)
                                                }
                                                .padding(vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = picked.contains(optIdx),
                                                onClick = if (!submitted) ({ multiSelections[q.id] = setOf(optIdx) }) else null
                                            )
                                            Text(label, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                } else if (q.type == "PG_KOMPLEKS") {
                                    q.options.forEachIndexed { optIdx, label ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = !submitted) {
                                                    val next = picked.toMutableSet()
                                                    if (!next.add(optIdx)) next.remove(optIdx)
                                                    multiSelections[q.id] = next
                                                }
                                                .padding(vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = picked.contains(optIdx),
                                                onCheckedChange = if (!submitted) { checked ->
                                                    val next = picked.toMutableSet()
                                                    if (checked) next.add(optIdx) else next.remove(optIdx)
                                                    multiSelections[q.id] = next
                                                } else null
                                            )
                                            Text(label, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                } else {
                                    OutlinedTextField(
                                        value = essayAnswers[q.id].orEmpty(),
                                        onValueChange = { if (!submitted) essayAnswers[q.id] = it },
                                        label = { Text("Jawaban Uraian") },
                                        minLines = 3,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                if (submitted) {
                                    HorizontalDivider()
                                    val isObj = q.type != "URAIAN"
                                    val isCorrect = isObj && picked == q.correctIndices.toSet()
                                    Text(
                                        text = if (isObj) {
                                            if (isCorrect) "✓ Jawaban Benar" else "✗ Belum Tepat — Kunci: ${q.correctIndices.mapNotNull { q.options.getOrNull(it)?.take(2) }.joinToString(", ")}"
                                        } else "Rubrik Penilaian Uraian:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCorrect || !isObj) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                    )
                                    Text(q.rubricOrExplanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    if (!submitted) {
                        Button(
                            onClick = {
                                val objectiveQs = activePacket.questions.filter { it.type != "URAIAN" }
                                val correct = objectiveQs.count { q ->
                                    multiSelections[q.id].orEmpty() == q.correctIndices.toSet()
                                }
                                val score = if (objectiveQs.isEmpty()) 0 else ((correct * 100f) / objectiveQs.size).toInt()
                                val record = AnbkAttemptRecord(
                                    packetId = activePacket.id,
                                    packetTitle = activePacket.title,
                                    participantName = participantName.trim().ifBlank { "Peserta" },
                                    classGroup = classGroup.trim().ifBlank { "IX-A" },
                                    score = score,
                                    correctCount = correct,
                                    objectiveCount = objectiveQs.size,
                                    finishedAtDisplay = DateTimeUtil.nowDownloadTimestamp()
                                )
                                AnbkLiteracyStore.saveAttempt(context, record)
                                attempts = AnbkLiteracyStore.loadAttempts(context)
                                timerRunning = false
                                submitted = true
                                onNotify("Tryout selesai! Skor objektif: $score ($correct/${objectiveQs.size} benar).")
                            },
                            modifier = Modifier.fillMaxWidth().testTag("submit_anbk_button")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Selesai & Lihat Nilai + Pembahasan")
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                Build17PdfExporter.printAnbkPacketPdf(context, profile, activePacket)
                                onNotify("Mencetak paket soal & kunci jawaban PDF...")
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Cetak Paket & Kunci PDF")
                        }
                    }
                }

                2 -> {
                    if (attempts.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Belum ada riwayat tryout ANBK.", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else {
                        attempts.forEach { r ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${r.participantName} (${r.classGroup})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(r.packetTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                        Text("Skor Objektif: ${r.score} (${r.correctCount}/${r.objectiveCount}) • ${r.finishedAtDisplay}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = {
                                        AnbkLiteracyStore.deleteAttempt(context, r.id)
                                        attempts = AnbkLiteracyStore.loadAttempts(context)
                                    }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus riwayat", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
