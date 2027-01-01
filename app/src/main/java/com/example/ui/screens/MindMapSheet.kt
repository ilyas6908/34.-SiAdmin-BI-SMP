package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiAssistantRepository
import com.example.core.DateTimeUtil
import com.example.core.MindMapBranch
import com.example.core.MindMapDoc
import com.example.core.MindMapStore
import com.example.data.GradeLevels
import com.example.data.TeacherProfile
import com.example.print.Build13PdfExporter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch

private val mindMapBranchColors = listOf(
    Color(0xFF1B365D),
    Color(0xFF9C7A2C),
    Color(0xFF1E6F50),
    Color(0xFF7D3C4A)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindMapSheet(
    defaultGrade: Int,
    profile: TeacherProfile?,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val aiRepo = remember { AiAssistantRepository() }

    val textTypes = remember {
        listOf("Teks Deskripsi", "Teks LHO", "Teks Berita", "Teks Prosedur", "Teks Pidato", "Cerita Fantasi", "Teks Rekon", "Teks Argumentasi")
    }
    var grade by remember { mutableIntStateOf(defaultGrade.coerceIn(7, 9)) }
    var textType by remember { mutableStateOf(textTypes.first()) }
    var topic by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var savedDocs by remember { mutableStateOf(MindMapStore.loadAll(context)) }
    var activeDoc by remember { mutableStateOf<MindMapDoc?>(savedDocs.firstOrNull()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.AccountTree, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("Peta Pikiran & Kerangka Teks AI", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Susun mind map otomatis via Gemini dan cetak sebagai LKS Landscape A4.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GradeLevels.forEach { g ->
                    FilterChip(selected = grade == g, onClick = { grade = g }, label = { Text("Kelas $g") })
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                textTypes.forEach { tt ->
                    FilterChip(selected = textType == tt, onClick = { textType = tt }, label = { Text(tt) })
                }
            }

            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text("Topik Tulisan *") },
                placeholder = { Text("Mis. Keindahan Wisata Gunung Bromo / Kebersihan Kantin") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mindmap_topic_input")
            )

            Button(
                onClick = {
                    if (topic.isBlank()) {
                        errorMsg = "Isi topik tulisan terlebih dahulu."
                        return@Button
                    }
                    isLoading = true
                    errorMsg = null
                    scope.launch {
                        try {
                            val result = aiRepo.generateMindMap(grade, textType, topic.trim())
                            val doc = MindMapDoc(
                                grade = grade,
                                textType = textType,
                                topic = topic.trim(),
                                centralIdea = result.centralIdea,
                                branches = result.branches.map { MindMapBranch(it.title, it.points) },
                                createdDisplay = DateTimeUtil.todayDisplayLong()
                            )
                            MindMapStore.save(context, doc)
                            savedDocs = MindMapStore.loadAll(context)
                            activeDoc = doc
                            onNotify("Peta pikiran berhasil disusun AI.")
                        } catch (e: TimeoutCancellationException) {
                            errorMsg = "Koneksi AI timeout. Silakan coba lagi."
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            errorMsg = e.localizedMessage ?: "Gagal menyusun peta pikiran."
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("generate_mindmap_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Menyusun Peta Pikiran...")
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Susun Peta Pikiran dengan AI")
                }
            }

            if (errorMsg != null) {
                Text(errorMsg.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            activeDoc?.let { doc ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "${doc.textType.uppercase()} • KELAS ${doc.grade}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFE6C875)
                        )
                        Text(
                            doc.centralIdea,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFAF6EE)
                        )
                    }
                }
                doc.branches.forEachIndexed { idx, br ->
                    val bCol = mindMapBranchColors[idx % mindMapBranchColors.size]
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, bCol.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(bCol)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    "${idx + 1}. ${br.title}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                br.points.forEach { pt ->
                                    Text("• $pt", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        Build13PdfExporter.printMindMapWorksheet(context, profile, doc)
                        onNotify("Menyiapkan cetak LKS Peta Pikiran PDF (Landscape A4)...")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("print_mindmap_pdf_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cetak LKS Peta Pikiran (Landscape A4)")
                }
            }

            if (savedDocs.isNotEmpty()) {
                HorizontalDivider()
                Text("Arsip Peta Pikiran Tersimpan", style = MaterialTheme.typography.titleSmall)
                savedDocs.take(5).forEach { item ->
                    Surface(
                        onClick = { activeDoc = item },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.topic, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                                Text("${item.textType} • Kls ${item.grade} • ${item.createdDisplay}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { Build13PdfExporter.printMindMapWorksheet(context, profile, item) }) {
                                Icon(Icons.Rounded.Print, contentDescription = "Cetak peta pikiran", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = {
                                MindMapStore.delete(context, item.id)
                                savedDocs = MindMapStore.loadAll(context)
                                if (activeDoc?.id == item.id) activeDoc = savedDocs.firstOrNull()
                            }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
