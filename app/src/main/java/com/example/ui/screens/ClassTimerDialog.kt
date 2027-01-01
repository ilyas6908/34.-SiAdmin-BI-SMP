package com.example.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay

/**
 * Pengatur waktu mundur layar penuh untuk diskusi kelompok, presentasi, kuis, atau ujian.
 */
@Composable
fun ClassTimerDialog(
    onDismiss: () -> Unit
) {
    val presets = remember { listOf(2, 5, 10, 15, 20, 30, 45, 60, 90) }
    var totalSeconds by remember { mutableIntStateOf(10 * 60) }
    var remainingSeconds by remember { mutableIntStateOf(10 * 60) }
    var isRunning by remember { mutableStateOf(false) }
    var sessionLabel by remember { mutableStateOf("Diskusi Kelompok") }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds == 0) {
                isRunning = false
                finished = true
                runCatching {
                    val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 85)
                    tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 900)
                }
            }
        }
    }

    val isLastMinute = remainingSeconds in 1..60
    val ringColor by animateColorAsState(
        targetValue = when {
            finished -> Color(0xFFD9534F)
            isLastMinute -> Color(0xFFE6A832)
            else -> Color(0xFFD4B15C)
        },
        label = "timer_ring_color"
    )

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val timeText = "%02d:%02d".format(mins, secs)
    val progress = if (totalSeconds <= 0) 0f else remainingSeconds.toFloat() / totalSeconds.toFloat()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Surface(
            color = Color(0xFF12243F),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = Color(0xFFE6C875))
                        Text(
                            text = "Timer Kelas Interaktif",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFAF6EE)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("timer_close_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup timer", tint = Color(0xFFFAF6EE))
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = sessionLabel,
                        onValueChange = { sessionLabel = it },
                        singleLine = true,
                        label = { Text("Label Kegiatan", color = Color(0xFFB9C8DC)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFFFAF6EE),
                            unfocusedTextColor = Color(0xFFFAF6EE),
                            focusedBorderColor = Color(0xFFD4B15C),
                            unfocusedBorderColor = Color(0xFF3E5E8A)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .aspectRatio(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 20.dp.toPx()
                            drawArc(
                                color = Color(0xFF1F3D66),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = stroke)
                            )
                            drawArc(
                                color = ringColor,
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = timeText,
                                fontSize = 54.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (finished) Color(0xFFFF8F8B) else Color(0xFFFAF6EE)
                            )
                            Text(
                                text = when {
                                    finished -> "WAKTU HABIS!"
                                    isLastMinute -> "MENIT TERAKHIR"
                                    isRunning -> "BERJALAN"
                                    else -> "SIAP / JEDA"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = ringColor,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.forEach { m ->
                            FilterChip(
                                selected = totalSeconds == m * 60,
                                onClick = {
                                    isRunning = false
                                    finished = false
                                    totalSeconds = m * 60
                                    remainingSeconds = m * 60
                                },
                                label = { Text("${m}m") }
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                finished = false
                                totalSeconds += 60
                                remainingSeconds += 60
                            },
                            border = BorderStroke(1.dp, Color(0xFFD4B15C)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFFE6C875), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+1 mnt", color = Color(0xFFE6C875))
                        }
                        OutlinedButton(
                            onClick = {
                                finished = false
                                totalSeconds += 300
                                remainingSeconds += 300
                            },
                            border = BorderStroke(1.dp, Color(0xFFD4B15C)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFFE6C875), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+5 mnt", color = Color(0xFFE6C875))
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            isRunning = false
                            finished = false
                            remainingSeconds = totalSeconds
                        },
                        border = BorderStroke(1.dp, Color(0xFFB9C8DC)),
                        modifier = Modifier
                            .weight(0.4f)
                            .testTag("timer_reset_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset timer", tint = Color(0xFFFAF6EE), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset", color = Color(0xFFFAF6EE))
                    }
                    Button(
                        onClick = {
                            if (remainingSeconds == 0) {
                                remainingSeconds = totalSeconds
                                finished = false
                            }
                            isRunning = !isRunning
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD4B15C),
                            contentColor = Color(0xFF12243F)
                        ),
                        modifier = Modifier
                            .weight(0.6f)
                            .testTag("timer_start_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isRunning) "Jeda" else "Mulai", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
