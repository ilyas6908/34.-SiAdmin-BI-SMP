package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.TeacherProfile
import com.example.print.Build20PdfExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LjkTemplateSheet(
    profile: TeacherProfile?,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var examTitle by remember { mutableStateOf("SUMATIF AKHIR SEMESTER BAHASA INDONESIA") }
    var classLabel by remember { mutableStateOf("KELAS VII / VIII / IX") }
    var pgCount by remember { mutableIntStateOf(30) }
    var essayCount by remember { mutableIntStateOf(5) }
    var paperSize by remember { mutableStateOf("A4") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Template Lembar LJK Bahasa Indonesia",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Cetak LJK khusus Bahasa Indonesia lengkap kop SMPN 1 Gondang, penanda sudut optik (untuk kamera LJK Presisi), bulatan PG A–D, dan kotak skor uraian.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = examTitle,
                onValueChange = { examTitle = it },
                label = { Text("Judul Asesmen / Ujian") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("ljk_tpl_title_input")
            )
            OutlinedTextField(
                value = classLabel,
                onValueChange = { classLabel = it },
                label = { Text("Label Kelas / Rombel") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("ljk_tpl_class_input")
            )

            Text("Jumlah Soal Pilihan Ganda (PG)", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(20, 30, 40).forEach { cnt ->
                    FilterChip(
                        selected = pgCount == cnt,
                        onClick = { pgCount = cnt },
                        label = { Text("$cnt PG") },
                        modifier = Modifier.testTag("ljk_tpl_pg_$cnt")
                    )
                }
            }

            Text("Jumlah Kolom Uraian / Esai", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0, 3, 5).forEach { cnt ->
                    FilterChip(
                        selected = essayCount == cnt,
                        onClick = { essayCount = cnt },
                        label = { Text(if (cnt == 0) "Tanpa Esai" else "$cnt Esai") },
                        modifier = Modifier.testTag("ljk_tpl_essay_$cnt")
                    )
                }
            }

            Text("Ukuran Kertas", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("A4", "F4").forEach { size ->
                    FilterChip(
                        selected = paperSize == size,
                        onClick = { paperSize = size },
                        label = { Text(if (size == "F4") "F4 (Folio)" else "A4") },
                        modifier = Modifier.testTag("ljk_tpl_paper_$size")
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Ringkasan Cetak: $pgCount soal PG (A–D) + ${if (essayCount == 0) "tanpa uraian" else "$essayCount kotak uraian & skor"} • Kertas $paperSize • 4 penanda optik sudut hitam.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Button(
                onClick = {
                    Build20PdfExporter.printBiLjkTemplatePdf(
                        context = context,
                        profile = profile,
                        examTitle = examTitle.ifBlank { "ASESMEN BAHASA INDONESIA" },
                        classLabel = classLabel.ifBlank { "KELAS VII–IX" },
                        pgCount = pgCount,
                        essayCount = essayCount,
                        paperSize = paperSize
                    )
                    onNotify("Menyiapkan Template LJK $pgCount PG ($paperSize)...")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ljk_tpl_print_button")
            ) {
                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cetak Template LJK PDF ($paperSize)")
            }
            Spacer(modifier = Modifier.padding(bottom = 16.dp))
        }
    }
}
