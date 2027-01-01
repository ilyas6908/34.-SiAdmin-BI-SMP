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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.core.ExamAnalysisCalculator
import com.example.core.ExamAnalysisStore
import com.example.core.GraduateDimension
import com.example.core.GraduateProfileStore
import com.example.core.MasteryLevel
import com.example.core.ReportWeightStore
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.print.CertificatePrintItem
import com.example.print.NextGenPdfExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CertificateSheet(
    profile: TeacherProfile?,
    students: List<StudentRecord>,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val candidates = remember(students) {
        val list = mutableListOf<CertificatePrintItem>()
        // 1. From Exam Analysis enrichment rows
        val activeSession = ExamAnalysisStore.loadSessions(context).firstOrNull()
        if (activeSession != null) {
            val summary = ExamAnalysisCalculator.compute(activeSession)
            summary.enrichmentRows.forEach { er ->
                list.add(
                    CertificatePrintItem(
                        studentName = er.studentName,
                        classGroup = activeSession.classGroup,
                        achievementTitle = "Penghargaan Program Pengayaan",
                        description = "Atas capaian sangat baik (Nilai ${er.score}) pada ${activeSession.assessmentTitle} mata pelajaran Bahasa Indonesia serta keaktifan menyelesaikan program pengayaan."
                    )
                )
            }
        }
        // 2. From 8 Dimensi Profil Lulusan (SB)
        GraduateProfileStore.loadAll(context)
            .filter { MasteryLevel.fromRaw(it.level) == MasteryLevel.SB }
            .forEach { obs ->
                val dim = GraduateDimension.fromRaw(obs.dimension).label
                list.add(
                    CertificatePrintItem(
                        studentName = obs.studentName,
                        classGroup = obs.classGroup,
                        achievementTitle = "Apresiasi 8 Dimensi Profil Lulusan",
                        description = "Atas pencapaian Sangat Berkembang (SB) pada dimensi $dim sesuai kerangka Pembelajaran Mendalam Kemendikdasmen."
                    )
                )
            }
        // 3. From Report Card Pengayaan
        val cfg = ReportWeightStore.loadConfig(context)
        ReportWeightStore.loadEntries(context)
            .map { ReportWeightStore.compute(it, cfg) }
            .filter { it.status == "PENGAYAAN" }
            .forEach { rg ->
                list.add(
                    CertificatePrintItem(
                        studentName = rg.entry.studentName,
                        classGroup = rg.entry.classGroup,
                        achievementTitle = "Prestasi Nilai Akhir Bahasa Indonesia",
                        description = "Atas prestasi gemilang meraih Nilai Akhir Rapor ${rg.finalScore} (Predikat ${rg.predicate}) dalam pembelajaran Bahasa Indonesia."
                    )
                )
            }
        list.distinctBy { "${it.studentName.lowercase()}|${it.achievementTitle}" }
    }

    val selectedMap = remember(candidates) {
        mutableStateMapOf<Int, Boolean>().apply {
            candidates.indices.forEach { put(it, true) }
        }
    }

    var customName by remember { mutableStateOf(students.firstOrNull()?.fullName.orEmpty()) }
    var customClass by remember { mutableStateOf(students.firstOrNull()?.classGroup ?: "VIII-A") }
    var customTitle by remember { mutableStateOf("Apresiasi Peserta Didik Berprestasi") }
    var customDesc by remember {
        mutableStateOf("Atas ketekunan, kreativitas, dan capaian luar biasa dalam pembelajaran Bahasa Indonesia serta penyelesaian program pengayaan.")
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Text("Piagam Apresiasi Siswa (PDF)", style = MaterialTheme.typography.headlineSmall)
            }
            Text(
                "Cetak sertifikat Landscape A4 berbingkai emas & kop sekolah untuk siswa kategori Pengayaan dan capaian SB pada 8 Dimensi Lulusan.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (candidates.isNotEmpty()) {
                Text("Otomatis Terpilih (${candidates.size} kandidat)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                candidates.forEachIndexed { idx, item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = selectedMap[idx] == true,
                                onCheckedChange = { selectedMap[idx] = it }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${item.studentName} (${item.classGroup})", style = MaterialTheme.typography.titleSmall)
                                Text(item.achievementTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        val toPrint = candidates.filterIndexed { i, _ -> selectedMap[i] == true }
                        if (toPrint.isEmpty()) {
                            onNotify("Centang minimal 1 siswa terlebih dahulu.")
                        } else {
                            NextGenPdfExporter.printCertificates(context, profile, toPrint)
                            onNotify("Menyiapkan ${toPrint.size} piagam apresiasi Landscape A4...")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("print_selected_certificates_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cetak Piagam Terpilih")
                }
                HorizontalDivider()
            }

            Text("Buat Piagam Kustom / Manual", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            if (students.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    students.forEach { st ->
                        FilterChip(
                            selected = customName == st.fullName,
                            onClick = {
                                customName = st.fullName
                                customClass = st.classGroup
                            },
                            label = { Text(st.fullName) }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = customName,
                onValueChange = { customName = it },
                label = { Text("Nama Peserta Didik") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = customClass,
                    onValueChange = { customClass = it },
                    label = { Text("Kelas/Rombel") },
                    singleLine = true,
                    modifier = Modifier.weight(0.38f)
                )
                OutlinedTextField(
                    value = customTitle,
                    onValueChange = { customTitle = it },
                    label = { Text("Judul Penghargaan") },
                    singleLine = true,
                    modifier = Modifier.weight(0.62f)
                )
            }
            OutlinedTextField(
                value = customDesc,
                onValueChange = { customDesc = it },
                label = { Text("Keterangan Apresiasi") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    if (customName.isBlank()) {
                        onNotify("Isi nama peserta didik terlebih dahulu.")
                    } else {
                        NextGenPdfExporter.printCertificates(
                            context,
                            profile,
                            listOf(
                                CertificatePrintItem(
                                    studentName = customName.trim(),
                                    classGroup = customClass.trim().ifBlank { "VIII-A" },
                                    achievementTitle = customTitle.trim().ifBlank { "Apresiasi Peserta Didik" },
                                    description = customDesc.trim()
                                )
                            )
                        )
                        onNotify("Menyiapkan piagam apresiasi untuk ${customName.trim()}...")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("print_custom_certificate_button")
            ) {
                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cetak Piagam Manual (PDF)")
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
