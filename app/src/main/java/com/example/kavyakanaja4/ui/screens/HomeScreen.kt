package com.example.kavyakanaja4.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kavyakanaja4.model.Poem
import com.example.kavyakanaja4.ui.components.KavyaSearchField
import com.example.kavyakanaja4.ui.components.PoemCard
import com.example.kavyakanaja4.ui.components.getPreview
import com.example.kavyakanaja4.viewmodel.KavyaUiState

@Composable
fun HomeScreen(
    uiState: KavyaUiState,
    onSearchChange: (String) -> Unit,
    onOpenPoem: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("KavyaKanaja", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                Text("ಕನ್ನಡ ಕಾವ್ಯದ ಸೊಗಸು", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
        item {
            KavyaSearchField(query = uiState.searchQuery, onQueryChange = onSearchChange)
        }
        uiState.poemOfTheDay?.let { poem ->
            item {
                SectionTitle("Poem of the Day")
                PoemCard(
                    poem = poem,
                    isFavorite = poem.id in uiState.favoritePoemIds,
                    onOpen = { onOpenPoem(poem.id) },
                    onToggleFavorite = { onToggleFavorite(poem.id) },
                    modifier = Modifier.padding(top = 8.dp),
                    previewText = getPreview(poem.fullPoem)
                )
            }
        }
        item {
            SectionTitle(if (uiState.searchQuery.isBlank()) "All Poems" else "Search Results")
        }
        items(uiState.filteredPoems, key = Poem::id) { poem ->
            PoemCard(
                poem = poem,
                isFavorite = poem.id in uiState.favoritePoemIds,
                onOpen = { onOpenPoem(poem.id) },
                onToggleFavorite = { onToggleFavorite(poem.id) },
                previewText = getPreview(poem.fullPoem)
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text = text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}
