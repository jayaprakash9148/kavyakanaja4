package com.example.kavyakanaja4.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kavyakanaja4.model.Poem
import com.example.kavyakanaja4.ui.components.PoemCard
import com.example.kavyakanaja4.ui.components.getPreview

@Composable
fun FavoritesScreen(
    poems: List<Poem>,
    favoritePoemIds: Set<String>,
    onOpenPoem: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (poems.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No favorite poems yet", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Favorites", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
        items(poems, key = Poem::id) { poem ->
            PoemCard(
                poem = poem,
                isFavorite = poem.id in favoritePoemIds,
                onOpen = { onOpenPoem(poem.id) },
                onToggleFavorite = { onToggleFavorite(poem.id) },
                previewText = getPreview(poem.fullPoem)
            )
        }
    }
}
