package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.unit.sp
import com.example.core.AcademicCalendarStore
import com.example.core.NonEffectiveWeekItem
import com.example.core.SemesterCalendarConfig
import com.example.data.TeacherProfile
import com.example.print.PrintDocumentGenerator
import com.example.ui.theme.StatusReadyContainer
import com.example.ui.theme.StatusReadyGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarJpSheet(
    profile: TeacherProfile?,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var semester by remember { mutableStateOf(profile?.semester?.takeIf { it.isNotBlank() } ?: "Ganjil") }
    var config by remember(semester) { mutableStateOf(AcademicCalendarStore.load(context, semester)) }
    val otherConfig = remember(semester, config) {
        val other = if (semester.equals("Ganjil", ignoreCase = true)) "Genap" else "Ganjil"
        AcademicCalendarStore.load(context, other)
    }

    var newLabel by remember { mutableStateOf("") }
    var newWeeks by remember { mutableStateOf("1") }

    fun update(next: SemesterCalendarConfig) {
        config = next
        AcademicCalendarStore.save(context, next)
    }

    val yearlyJp = config.effectiveJp + otherConfig.effectiveJp
    val yearlyWeeks = config.effectiveWeeks + otherConfig.effectiveWeeks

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
            Text("Kalender Pendidikan & Pekan Efektif", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Hitung otomatis pekan efektif dan total JP per semester maupun tahunan untuk acuan Prota & Promes.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Ganjil", "Genap").forEach { sem ->
                    FilterChip(
                        selected = semester.equals(sem, ignoreCase = true),
                        onClick = { semester = sem },
                        label = { Text("Semester $sem") }
                    )
                }
            }

            // KPI Summary
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = StatusReadyContainer.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("${config.effectiveWeeks}", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = StatusReadyGreen)
                        Text("Pekan Efektif", fontSize = 10.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("${config.effectiveJp} JP", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                        Text("JP $semester", fontSize = 10.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("$yearlyJp JP", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                        Text("Total ($yearlyWeeks Mgg)", fontSize = 10.sp)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = config.totalWeeks.toString(),
                    onValueChange = { raw ->
                        val v = raw.filter(Char::isDigit).take(2).toIntOrNull() ?: 24
                        update(config.copy(totalWeeks = v.coerceIn(1, 36)))
                    },
                    label = { Text("Total Pekan") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = config.jpPerWeek.toString(),
                    onValueChange = { raw ->
                        val v = raw.filter(Char::isDigit).take(2).toIntOrNull() ?: 6
                        update(config.copy(jpPerWeek = v.coerceIn(1, 16)))
                    },
                    label = { Text("JP / Pekan") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Pekan Tidak Efektif (${config.nonEffectiveWeeks} pekan)", style = MaterialTheme.typography.titleSmall)
            config.nonEffectiveItems.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                            Text("${item.weeks} pekan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(
                            onClick = {
                                update(config.copy(nonEffectiveItems = config.nonEffectiveItems.filterNot { it.id == item.id }))
                            }
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            HorizontalDivider()
            Text("Tambah Kegiatan / Hari Libur", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newLabel,
                    onValueChange = { newLabel = it },
                    label = { Text("Kegiatan / Libur") },
                    singleLine = true,
                    modifier = Modifier.weight(1.6f)
                )
                OutlinedTextField(
                    value = newWeeks,
                    onValueChange = { newWeeks = it.filter(Char::isDigit).take(2) },
                    label = { Text("Mgg") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.6f)
                )
                OutlinedButton(
                    onClick = {
                        if (newLabel.isNotBlank()) {
                            val w = (newWeeks.toIntOrNull() ?: 1).coerceAtLeast(1)
                            update(
                                config.copy(
                                    nonEffectiveItems = config.nonEffectiveItems + NonEffectiveWeekItem(
                                        label = newLabel.trim(),
                                        weeks = w
                                    )
                                )
                            )
                            newLabel = ""
                            newWeeks = "1"
                        }
                    },
                    modifier = Modifier.testTag("calendar_add_item_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Tambah", modifier = Modifier.size(18.dp))
                }
            }

            Button(
                onClick = {
                    val ganjil = AcademicCalendarStore.load(context, "Ganjil")
                    val genap = AcademicCalendarStore.load(context, "Genap")
                    PrintDocumentGenerator.printEffectiveWeeks(context, profile, ganjil, genap)
                    onNotify("Menyiapkan cetak PDF Rincian Pekan Efektif...")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calendar_print_pdf_button")
            ) {
                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cetak PDF Pekan Efektif & JP")
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
