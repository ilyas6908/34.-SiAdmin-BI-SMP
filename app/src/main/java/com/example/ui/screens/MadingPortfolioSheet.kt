package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.MadingPortfolioStore
import com.example.core.MadingWorkItem
import com.example.data.TeacherProfile
import com.example.print.Build17PdfExporter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MadingPortfolioSheet(
    profile: TeacherProfile?,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var works by remember { mutableStateOf(MadingPortfolioStore.loadAll(context)) }
    var filterCategory by remember { mutableStateOf("Semua") }
    var showForm by remember { mutableStateOf(false) }

    val defaultMonth = remember {
        SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(Date())
    }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Puisi") }
    var authorName by remember { mutableStateOf("") }
    var classGroup by remember { mutableStateOf("VIII-A") }
    var editionMonth by remember { mutableStateOf(defaultMonth) }
    var excerpt by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Terbit") }
    var photoPath by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val saved = MadingPortfolioStore.savePhotoFromUri(context, uri)
            if (saved != null) {
                photoPath = saved
                onNotify("Foto karya mading berhasil dilampirkan.")
            } else {
                onNotify("Gagal memuat foto karya.")
            }
        }
    }

    val visibleWorks = remember(works, filterCategory) {
        if (filterCategory == "Semua") works else works.filter { it.category == filterCategory }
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
                Icon(Icons.Rounded.Newspaper, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text("Portofolio Mading & Literasi", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Katalog puisi, cerpen, opini & resensi siswa lengkap foto karya + piagam Penulis Terbaik.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { showForm = !showForm },
                    modifier = Modifier.weight(1f).testTag("toggle_mading_form_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (showForm) "Tutup Form" else "Tambah Karya")
                }
                OutlinedButton(
                    onClick = {
                        Build17PdfExporter.printMadingEditionPdf(context, profile, editionMonth.ifBlank { defaultMonth }, visibleWorks)
                        onNotify("Menyiapkan PDF Edisi Mading Literasi...")
                    },
                    enabled = visibleWorks.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cetak Edisi")
                }
            }

            if (showForm) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul Karya") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MadingPortfolioStore.categories.forEach { cat ->
                                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = authorName, onValueChange = { authorName = it }, label = { Text("Nama Penulis") }, singleLine = true, modifier = Modifier.weight(1.3f))
                            OutlinedTextField(value = classGroup, onValueChange = { classGroup = it }, label = { Text("Kelas") }, singleLine = true, modifier = Modifier.weight(0.7f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = editionMonth, onValueChange = { editionMonth = it }, label = { Text("Edisi Bulan") }, singleLine = true, modifier = Modifier.weight(1f))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 8.dp)) {
                                listOf("Terbit", "Draf").forEach { st ->
                                    FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                                }
                            }
                        }
                        OutlinedTextField(value = excerpt, onValueChange = { excerpt = it }, label = { Text("Isi / Kutipan Karya") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                            ) {
                                Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (photoPath.isBlank()) "Lampirkan Foto" else "Ganti Foto")
                            }
                            if (photoPath.isNotBlank()) {
                                Text("Foto siap", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Button(
                            onClick = {
                                if (title.isBlank() || authorName.isBlank() || excerpt.isBlank()) {
                                    onNotify("Lengkapi judul, nama penulis, dan isi karya.")
                                    return@Button
                                }
                                MadingPortfolioStore.upsert(
                                    context,
                                    MadingWorkItem(
                                        title = title.trim(),
                                        category = category,
                                        authorName = authorName.trim(),
                                        classGroup = classGroup.trim().ifBlank { "VIII-A" },
                                        editionMonth = editionMonth.trim().ifBlank { defaultMonth },
                                        excerpt = excerpt.trim(),
                                        status = status,
                                        photoPath = photoPath
                                    )
                                )
                                works = MadingPortfolioStore.loadAll(context)
                                title = ""; authorName = ""; excerpt = ""; photoPath = ""; showForm = false
                                onNotify("Karya mading berhasil disimpan.")
                            },
                            modifier = Modifier.fillMaxWidth().testTag("save_mading_work_button")
                        ) {
                            Text("Simpan Karya Mading")
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = filterCategory == "Semua", onClick = { filterCategory = "Semua" }, label = { Text("Semua (${works.size})") })
                MadingPortfolioStore.categories.forEach { cat ->
                    val cnt = works.count { it.category == cat }
                    if (cnt > 0 || filterCategory == cat) {
                        FilterChip(selected = filterCategory == cat, onClick = { filterCategory = cat }, label = { Text("$cat ($cnt)") })
                    }
                }
            }

            if (visibleWorks.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Belum ada karya mading tersimpan. Ketuk 'Tambah Karya' untuk memulai edisi literasi bulan ini.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            } else {
                visibleWorks.forEach { w ->
                    val bmp = remember(w.photoPath) { MadingPortfolioStore.loadPhotoBitmap(w.photoPath) }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            if (w.isFeaturedBest) 1.5.dp else 1.dp,
                            if (w.isFeaturedBest) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = w.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(64.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(w.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${w.category} • ${w.authorName} (${w.classGroup}) • ${w.editionMonth} • ${w.status}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(w.excerpt, style = MaterialTheme.typography.bodySmall, maxLines = 4)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(onClick = {
                                    MadingPortfolioStore.upsert(context, w.copy(isFeaturedBest = !w.isFeaturedBest))
                                    works = MadingPortfolioStore.loadAll(context)
                                }) {
                                    Icon(
                                        if (w.isFeaturedBest) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = "Tandai karya terbaik",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        Build17PdfExporter.printMadingBestAuthorCertificatePdf(context, profile, w)
                                        onNotify("Menyiapkan Piagam Penulis Terbaik untuk ${w.authorName}...")
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Piagam Penulis Terbaik", maxLines = 1)
                                }
                                IconButton(onClick = {
                                    MadingPortfolioStore.delete(context, w.id)
                                    works = MadingPortfolioStore.loadAll(context)
                                    onNotify("Karya dihapus.")
                                }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus karya", tint = MaterialTheme.colorScheme.error)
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
