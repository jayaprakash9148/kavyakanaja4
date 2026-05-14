package com.example.kavyakanaja4.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kavyakanaja4.model.Poem
import com.example.kavyakanaja4.model.Poet
import com.example.kavyakanaja4.ui.components.PoemCard
import com.example.kavyakanaja4.ui.components.getPreview

@Composable
fun PoetDetailScreen(
    poet: Poet?,
    poems: List<Poem>,
    favoritePoemIds: Set<String>,
    onBack: () -> Unit,
    onOpenPoem: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (poet == null) {
        MissingContent(title = "Poet not found", onBack = onBack, modifier = modifier)
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text(poet.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("${poet.period} • ${poet.place}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        item {
            Text(poet.biography, style = MaterialTheme.typography.bodyLarge)
        }
        item {
            Text("Poems", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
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
