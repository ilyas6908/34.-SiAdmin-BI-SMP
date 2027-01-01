package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.ImportedPdfDevice
import com.example.core.ImportedPdfStore
import com.example.data.DeviceCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Penampil PDF asli (uncompressed) langsung di dalam aplikasi menggunakan PdfRenderer bawaan Android.
 * Mendukung zoom cubit/tombol, geser halaman, simpan salinan asli, dan cetak stream mentah.
 */
@Composable
fun ImportedPdfViewerDialog(
    entry: ImportedPdfDevice,
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val file = remember(entry.id) { ImportedPdfStore.resolveFile(context, entry) }

    var pageIndex by remember(entry.id) { mutableIntStateOf(0) }
    var totalPages by remember(entry.id) { mutableIntStateOf(entry.pageCount.coerceAtLeast(1)) }
    var currentBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isRendering by remember { mutableStateOf(true) }
    var renderError by remember { mutableStateOf<String?>(null) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    val saveCopyLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            val ok = ImportedPdfStore.copyOriginalToUri(context, entry, uri)
            onNotify(
                if (ok) "Salinan PDF asli berhasil disimpan tanpa kompresi."
                else "Gagal menyimpan salinan PDF."
            )
        }
    }

    // Render halaman asli beresolusi tinggi di thread IO agar tajam & responsif
    LaunchedEffect(file.absolutePath, pageIndex) {
        isRendering = true
        renderError = null
        val rendered = withContext(Dispatchers.IO) {
            runCatching {
                if (!file.exists()) error("Berkas PDF asli tidak ditemukan di penyimpanan aplikasi.")
                ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        val count = renderer.pageCount.coerceAtLeast(1)
                        val safeIndex = pageIndex.coerceIn(0, count - 1)
                        renderer.openPage(safeIndex).use { page ->
                            val targetW = (page.width * 2.4f).toInt().coerceIn(800, 2200)
                            val targetH = ((page.height.toFloat() / page.width.coerceAtLeast(1)) * targetW)
                                .toInt().coerceIn(800, 3200)
                            val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                            bmp.eraseColor(AndroidColor.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            Pair(bmp, count)
                        }
                    }
                }
            }
        }
        rendered.onSuccess { (bmp, count) ->
            val old = currentBitmap
            currentBitmap = bmp
            totalPages = count
            zoom = 1f
            offsetX = 0f
            offsetY = 0f
            if (old != null && !old.isRecycled && old !== bmp) {
                old.recycle()
            }
        }.onFailure { err ->
            renderError = err.localizedMessage ?: "Gagal menampilkan halaman PDF."
        }
        isRendering = false
    }

    DisposableEffect(Unit) {
        onDispose {
            currentBitmap?.let { if (!it.isRecycled) it.recycle() }
            currentBitmap = null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Surface(
            color = Color(0xFF1A222E),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Header
                Surface(color = Color(0xFF12243F), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = null,
                            tint = Color(0xFFE6C875),
                            modifier = Modifier.padding(start = 6.dp).size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFFAF6EE),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Kls ${entry.grade} • ${DeviceCategory.fromRaw(entry.category).shortLabel} • PDF Asli ${ImportedPdfStore.formatBytes(entry.fileSizeBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFB9C8DC),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { saveCopyLauncher.launch(entry.originalFileName) },
                            modifier = Modifier.testTag("pdf_viewer_download_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = "Simpan salinan PDF asli", tint = Color(0xFFFAF6EE))
                        }
                        IconButton(
                            onClick = {
                                ImportedPdfStore.printOriginalPdf(context, entry)
                                onNotify("Menyiapkan cetak berkas PDF asli...")
                            },
                            modifier = Modifier.testTag("pdf_viewer_print_button")
                        ) {
                            Icon(Icons.Rounded.Print, contentDescription = "Cetak PDF asli", tint = Color(0xFFE6C875))
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("pdf_viewer_close_button")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Tutup penampil PDF", tint = Color(0xFFFAF6EE))
                        }
                    }
                }

                // Canvas area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color(0xFF232B38))
                        .pointerInput(pageIndex) {
                            detectTransformGestures { _, pan, zoomChange, _ ->
                                val nextZoom = (zoom * zoomChange).coerceIn(1f, 3.5f)
                                zoom = nextZoom
                                if (nextZoom > 1f) {
                                    offsetX = (offsetX + pan.x).coerceIn(-800f * nextZoom, 800f * nextZoom)
                                    offsetY = (offsetY + pan.y).coerceIn(-900f * nextZoom, 900f * nextZoom)
                                } else {
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        renderError != null -> {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = Color(0xFFE6C875), modifier = Modifier.size(40.dp))
                                Text(renderError.orEmpty(), color = Color.White, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        currentBitmap != null -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .horizontalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    bitmap = currentBitmap!!.asImageBitmap(),
                                    contentDescription = "Halaman ${pageIndex + 1} dari ${entry.title}",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp)
                                        .graphicsLayer {
                                            scaleX = zoom
                                            scaleY = zoom
                                            translationX = offsetX
                                            translationY = offsetY
                                        }
                                )
                            }
                        }
                    }

                    if (isRendering) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xCC12243F)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(color = Color(0xFFE6C875), strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                Text("Memuat halaman asli...", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                // Bottom Controls
                Surface(color = Color(0xFF12243F), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (pageIndex > 0) pageIndex -= 1 },
                                enabled = pageIndex > 0,
                                modifier = Modifier.testTag("pdf_prev_page_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.NavigateBefore, contentDescription = "Halaman sebelumnya", tint = Color(0xFFFAF6EE))
                            }
                            Text(
                                text = "Hal. ${pageIndex + 1} / $totalPages",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFE6C875)
                            )
                            IconButton(
                                onClick = { if (pageIndex < totalPages - 1) pageIndex += 1 },
                                enabled = pageIndex < totalPages - 1,
                                modifier = Modifier.testTag("pdf_next_page_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.NavigateNext, contentDescription = "Halaman berikutnya", tint = Color(0xFFFAF6EE))
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    zoom = (zoom - 0.5f).coerceAtLeast(1f)
                                    if (zoom == 1f) { offsetX = 0f; offsetY = 0f }
                                }
                            ) {
                                Icon(Icons.Rounded.ZoomOut, contentDescription = "Perkecil", tint = Color(0xFFFAF6EE))
                            }
                            OutlinedButton(
                                onClick = { zoom = 1f; offsetX = 0f; offsetY = 0f },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("${(zoom * 100).toInt()}%", color = Color(0xFFFAF6EE), style = MaterialTheme.typography.labelSmall)
                            }
                            IconButton(
                                onClick = { zoom = (zoom + 0.5f).coerceAtMost(3.5f) }
                            ) {
                                Icon(Icons.Rounded.ZoomIn, contentDescription = "Perbesar", tint = Color(0xFFFAF6EE))
                            }
                        }
                    }
                }
            }
        }
    }
}
