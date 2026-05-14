package com.example.kavyakanaja4.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.kavyakanaja4.model.AudioState
import com.example.kavyakanaja4.model.Poem
import com.example.kavyakanaja4.ui.components.AudioPlayer
import com.example.kavyakanaja4.ui.components.WordMeaningDialog

@Composable
fun PoemDetailScreen(
    poem: Poem?,
    audioState: AudioState,
    selectedMeaning: Pair<String, String>?,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onMeaningClick: (String, String) -> Unit,
    onDismissMeaning: () -> Unit,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onSeek: (Int) -> Unit,
    onSkip: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val poem = poem ?: run {
        MissingContent(title = "Poem not found", onBack = onBack, modifier = modifier)
        return
    }
    val context = LocalContext.current
    val hasAudio = remember(poem.id, poem.audio) {
        safeAudioResourceId(context, poem.audio) != 0
    }

    WordMeaningDialog(selectedMeaning = selectedMeaning, onDismiss = onDismissMeaning)

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(poemBackgroundBrush(poem.background))
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.58f),
                            Color.Black.copy(alpha = 0.18f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(poem.title.ifBlank { "Untitled" }, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(poem.poetName.ifBlank { "Unknown Poet" }, style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.88f))
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                        tint = Color.White
                    )
                }
            }

            if (hasAudio) {
                AudioPlayer(
                    audioState = audioState,
                    controlsCurrentPoem = audioState.poemId == poem.id,
                    onPlayPause = {
                        if (audioState.poemId == poem.id && audioState.isPlaying) onPause() else onPlay()
                    },
                    onSeek = onSeek,
                    onSkip = onSkip
                )
            }

            ReadingCard {
                ClickablePoemText(
                    text = poem.fullPoem,
                    meanings = poem.meanings,
                    onMeaningClick = onMeaningClick
                )
            }

            ReadingCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Bhavartha", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(poem.bhavartha.ifBlank { "Bhavartha not available" }, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun ReadingCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(20.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun ClickablePoemText(
    text: String,
    meanings: Map<String, String>,
    onMeaningClick: (String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        val safePoemText = text.ifBlank { "No poem available" }

        safePoemText.split("\n").forEach { line ->

            if (line.isBlank()) {

                Text(
                    text = " ",
                    style = MaterialTheme.typography.bodyLarge
                )

            } else {

                SafeWordFlowRow(
                    horizontalSpacing = 4.dp,
                    verticalSpacing = 4.dp
                ) {

                    line.split(Regex("\\s+"))
                        .filter { it.isNotBlank() }
                        .forEach { rawWord ->

                            val lookupWord = cleanWordForMeaningLookup(rawWord)

                            val meaning = try {
                                meanings[lookupWord]
                                    ?: meanings[lookupWord.lowercase()]
                                    ?: meanings[lookupWord.trim()]
                                    ?: "Meaning not available"
                            } catch (e: Exception) {
                                "Meaning not available"
                            }

                            Text(
                                text = rawWord,
                                modifier = Modifier.clickable {

                                    try {

                                        onMeaningClick(
                                            lookupWord.ifBlank {
                                                rawWord.trim()
                                            },
                                            meaning
                                        )

                                    } catch (e: Exception) {
                                        onMeaningClick(
                                            rawWord,
                                            "Meaning not available"
                                        )
                                    }
                                },
                                color = MaterialTheme.colorScheme.primary,
                                textDecoration = TextDecoration.Underline,
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodyLarge.merge(
                                    TextStyle(
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            )
                        }
                }
            }
        }
    }
}

@Composable
private fun SafeWordFlowRow(
    horizontalSpacing: Dp,
    verticalSpacing: Dp,
    content: @Composable () -> Unit
) {
    Layout(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        content = content
    ) { measurables, constraints ->
        val horizontalSpacingPx = horizontalSpacing.roundToPx()
        val verticalSpacingPx = verticalSpacing.roundToPx()
        val maxWidth = constraints.maxWidth

        val rows = mutableListOf<List<androidx.compose.ui.layout.Placeable>>()
        val rowWidths = mutableListOf<Int>()
        val rowHeights = mutableListOf<Int>()
        var currentRow = mutableListOf<androidx.compose.ui.layout.Placeable>()
        var currentWidth = 0
        var currentHeight = 0

        measurables.forEach { measurable ->
            val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
            val nextWidth = if (currentRow.isEmpty()) {
                placeable.width
            } else {
                currentWidth + horizontalSpacingPx + placeable.width
            }

            if (currentRow.isNotEmpty() && nextWidth > maxWidth) {
                rows += currentRow
                rowWidths += currentWidth
                rowHeights += currentHeight
                currentRow = mutableListOf()
                currentWidth = placeable.width
                currentHeight = placeable.height
                currentRow += placeable
            } else {
                currentRow += placeable
                currentWidth = nextWidth
                currentHeight = maxOf(currentHeight, placeable.height)
            }
        }

        if (currentRow.isNotEmpty()) {
            rows += currentRow
            rowWidths += currentWidth
            rowHeights += currentHeight
        }

        val layoutWidth = if (constraints.hasBoundedWidth) {
            maxWidth
        } else {
            rowWidths.maxOrNull() ?: constraints.minWidth
        }.coerceIn(constraints.minWidth, constraints.maxWidth)
        val layoutHeight = rowHeights.sum() + verticalSpacingPx * (rowHeights.size - 1).coerceAtLeast(0)

        layout(layoutWidth, layoutHeight.coerceAtLeast(constraints.minHeight)) {
            var y = 0
            rows.forEachIndexed { rowIndex, row ->
                var x = 0
                row.forEach { placeable ->
                    placeable.placeRelative(x, y)
                    x += placeable.width + horizontalSpacingPx
                }
                y += rowHeights[rowIndex] + verticalSpacingPx
            }
        }
    }
}

private fun cleanWordForMeaningLookup(rawWord: String): String {
    return runCatching { rawWord.trim().trim(*meaningLookupTrimChars) }.getOrDefault(rawWord.trim())
}

private fun safeAudioResourceId(context: android.content.Context, audio: String?): Int {
    return try {
        val audioName = audio
            ?.substringBeforeLast(".")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: return 0
        context.resources.getIdentifier(audioName, "raw", context.packageName)
    } catch (e: Exception) {
        0
    }
}

private val meaningLookupTrimChars = charArrayOf(
    ',', '.', '!', '?', ';', ':', '"', '\'', '(', ')', '[', ']', '{', '}',
    '-', '_', '/', '\\', '|', '\u0964', '\u0965', '\u2018', '\u2019',
    '\u201c', '\u201d', '\u2013', '\u2014'
)

private fun poemBackgroundBrush(name: String?): Brush {
    return when (name?.substringBeforeLast(".").orEmpty()) {
        "bg_poem" -> Brush.linearGradient(listOf(Color(0xFF2B1D1A), Color(0xFF7A3E2D), Color(0xFFD9A441)))
        "bg_poet" -> Brush.linearGradient(listOf(Color(0xFF143B40), Color(0xFF385A64), Color(0xFFB8D9D4)))
        "bg_login" -> Brush.linearGradient(listOf(Color(0xFF1C1719), Color(0xFF6E2F45), Color(0xFFD7B46A)))
        else -> Brush.linearGradient(listOf(Color(0xFF5D1F2A), Color(0xFF1F5F63), Color(0xFFF2C66D)))
    }
}

@Composable
fun MissingContent(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
    }
}
