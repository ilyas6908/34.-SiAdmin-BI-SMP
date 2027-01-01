package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.DateTimeUtil
import com.example.core.QuizScoreboardSession
import com.example.core.QuizScoreboardStore
import com.example.core.ScoreboardEvent
import com.example.core.ScoreboardGroup
import com.example.core.SpinnerHistoryStore
import com.example.data.TeacherProfile
import com.example.print.Build14PdfExporter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScoreboardSheet(
    profile: TeacherProfile?,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val spinnerBatches = remember { SpinnerHistoryStore.loadGroupBatches(context) }
    var sessions by remember { mutableStateOf(QuizScoreboardStore.loadAll(context)) }
    var activeSession by remember {
        mutableStateOf(
            sessions.firstOrNull() ?: QuizScoreboardSession(
                title = "Kuis Cepat Bahasa Indonesia",
                classGroup = "VII-A",
                groups = (1..4).map { ScoreboardGroup(name = "Kelompok $it") }
            )
        )
    }
    var newTitle by remember { mutableStateOf("") }
    var newClass by remember { mutableStateOf(activeSession.classGroup) }

    fun saveAndRefresh(updated: QuizScoreboardSession) {
        activeSession = updated
        QuizScoreboardStore.upsert(context, updated)
        sessions = QuizScoreboardStore.loadAll(context)
    }

    fun applyDelta(groupId: String, delta: Int) {
        val timeStr = SimpleDateFormat("HH:mm", Locale("id", "ID")).format(Date())
        var targetName = "Kelompok"
        val newGroups = activeSession.groups.map { g ->
            if (g.id == groupId) {
                targetName = g.name.ifBlank { "Kelompok" }
                g.copy(score = (g.score + delta).coerceAtLeast(0))
            } else g
        }
        val ev = ScoreboardEvent(
            groupName = targetName,
            delta = delta,
            note = if (delta >= 0) "Poin kuis" else "Koreksi poin",
            timeDisplay = timeStr
        )
        saveAndRefresh(activeSession.copy(groups = newGroups, events = listOf(ev) + activeSession.events))
    }

    val maxScore = remember(activeSession) { activeSession.groups.maxOfOrNull { it.score }?.coerceAtLeast(1) ?: 1 }
    val rankedGroups = remember(activeSession) { activeSession.groups.sortedByDescending { it.score } }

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
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Column(modifier = Modifier.weight(1f)) {
                    Text("Papan Skor Kelompok", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${activeSession.title} • ${activeSession.classGroup}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = {
                        Build14PdfExporter.printScoreboardRecap(context, profile, activeSession)
                        onNotify("Menyiapkan rekap papan skor PDF...")
                    },
                    modifier = Modifier.testTag("print_scoreboard_pdf_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = "Cetak papan skor PDF", tint = MaterialTheme.colorScheme.primary)
                }
            }

            // Tarik langsung dari Spinner Kelompok
            if (spinnerBatches.isNotEmpty()) {
                Text("Muat dari Hasil Spinner Kelompok", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    spinnerBatches.take(6).forEach { batch ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                val groups = batch.groups.mapIndexed { idx, members ->
                                    ScoreboardGroup(
                                        name = "Kelompok ${idx + 1}",
                                        score = 0,
                                        membersSummary = members.joinToString(", ")
                                    )
                                }
                                saveAndRefresh(
                                    QuizScoreboardSession(
                                        title = batch.taskTitle.ifBlank { "Kuis Kelompok" },
                                        classGroup = batch.classGroup,
                                        groups = groups
                                    )
                                )
                                newClass = batch.classGroup
                                onNotify("Kelompok dari \"${batch.taskTitle}\" dimuat ke Papan Skor.")
                            },
                            label = { Text("${batch.classGroup}: ${batch.taskTitle.take(16)}", maxLines = 1) }
                        )
                    }
                }
            }

            // Daftar peringkat live + tombol kalkulator poin cepat
            rankedGroups.forEachIndexed { rank, g ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (rank == 0 && g.score > 0) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        if (rank == 0 && g.score > 0) 1.5.dp else 1.dp,
                        if (rank == 0 && g.score > 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "#${rank + 1}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (rank == 0 && g.score > 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(g.name, style = MaterialTheme.typography.titleSmall)
                                if (g.membersSummary.isNotBlank()) {
                                    Text(
                                        text = g.membersSummary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = "${g.score} pt",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (activeSession.groups.size > 1) {
                                IconButton(
                                    onClick = {
                                        saveAndRefresh(
                                            activeSession.copy(groups = activeSession.groups.filterNot { it.id == g.id })
                                        )
                                    }
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Hapus ${g.name}",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        LinearProgressIndicator(
                            progress = { (g.score.toFloat() / maxScore).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { applyDelta(g.id, -1) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("-1") }
                            Button(
                                onClick = { applyDelta(g.id, 1) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("+1") }
                            Button(
                                onClick = { applyDelta(g.id, 5) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("+5") }
                            Button(
                                onClick = { applyDelta(g.id, 10) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("+10") }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val nextIdx = activeSession.groups.size + 1
                        saveAndRefresh(
                            activeSession.copy(groups = activeSession.groups + ScoreboardGroup(name = "Kelompok $nextIdx"))
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Kelompok")
                }
                OutlinedButton(
                    onClick = {
                        saveAndRefresh(
                            activeSession.copy(
                                groups = activeSession.groups.map { it.copy(score = 0) },
                                events = emptyList()
                            )
                        )
                        onNotify("Semua skor direset ke 0.")
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset Skor")
                }
            }

            HorizontalDivider()
            Text("Buat Sesi Kuis Baru", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text("Judul Kuis") },
                    singleLine = true,
                    modifier = Modifier.weight(0.65f)
                )
                OutlinedTextField(
                    value = newClass,
                    onValueChange = { newClass = it },
                    label = { Text("Rombel") },
                    singleLine = true,
                    modifier = Modifier.weight(0.35f)
                )
            }
            Button(
                onClick = {
                    val created = QuizScoreboardSession(
                        title = newTitle.trim().ifBlank { "Kuis Cepat ${DateTimeUtil.todayDisplayLong()}" },
                        classGroup = newClass.trim().ifBlank { "VII-A" },
                        groups = (1..4).map { ScoreboardGroup(name = "Kelompok $it") }
                    )
                    saveAndRefresh(created)
                    newTitle = ""
                    onNotify("Sesi papan skor baru dibuat.")
                },
                modifier = Modifier.fillMaxWidth().testTag("create_scoreboard_session_button")
            ) {
                Text("Mulai Sesi Baru (4 Kelompok)")
            }

            if (sessions.size > 1) {
                Text("Riwayat Sesi Tersimpan (${sessions.size})", style = MaterialTheme.typography.titleSmall)
                sessions.forEach { s ->
                    Surface(
                        onClick = {
                            activeSession = s
                            newClass = s.classGroup
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (s.id == activeSession.id) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${s.classGroup} • ${s.groups.size} kelompok • ${s.updatedDisplay}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(
                                onClick = {
                                    QuizScoreboardStore.delete(context, s.id)
                                    sessions = QuizScoreboardStore.loadAll(context)
                                    if (activeSession.id == s.id) {
                                        activeSession = sessions.firstOrNull() ?: QuizScoreboardSession(
                                            title = "Kuis Cepat",
                                            classGroup = "VII-A",
                                            groups = (1..4).map { ScoreboardGroup(name = "Kelompok $it") }
                                        )
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus sesi skor", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}
