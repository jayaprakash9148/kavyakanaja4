package com.example.kavyakanaja4.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kavyakanaja4.model.AudioState

@Composable
fun AudioPlayer(
    audioState: AudioState,
    controlsCurrentPoem: Boolean,
    onPlayPause: () -> Unit,
    onSeek: (Int) -> Unit,
    onSkip: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val duration = if (controlsCurrentPoem) audioState.durationMs else 0
    val progress = if (controlsCurrentPoem) audioState.progressMs else 0
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledIconButton(onClick = { onSkip(-10_000) }, enabled = controlsCurrentPoem && duration > 0) {
                    Icon(Icons.Default.FastRewind, contentDescription = "Back 10 seconds")
                }
                FilledIconButton(onClick = onPlayPause) {
                    Icon(
                        imageVector = if (controlsCurrentPoem && audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (controlsCurrentPoem && audioState.isPlaying) "Pause" else "Play"
                    )
                }
                FilledIconButton(onClick = { onSkip(10_000) }, enabled = controlsCurrentPoem && duration > 0) {
                    Icon(Icons.Default.FastForward, contentDescription = "Forward 10 seconds")
                }
            }
            Slider(
                value = progress.toFloat(),
                onValueChange = { onSeek(it.toInt()) },
                valueRange = 0f..duration.coerceAtLeast(1).toFloat(),
                enabled = controlsCurrentPoem && duration > 0
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatTime(progress), style = MaterialTheme.typography.bodyMedium)
                Text(formatTime(duration), style = MaterialTheme.typography.bodyMedium)
            }
            if (controlsCurrentPoem && audioState.errorMessage != null) {
                Text(audioState.errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private fun formatTime(milliseconds: Int): String {
    val totalSeconds = milliseconds.coerceAtLeast(0) / 1000
    return "${totalSeconds / 60}:${(totalSeconds % 60).toString().padStart(2, '0')}"
}
