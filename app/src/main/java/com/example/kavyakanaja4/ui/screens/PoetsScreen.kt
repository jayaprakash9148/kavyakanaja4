package com.example.kavyakanaja4.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kavyakanaja4.model.Poet
import com.example.kavyakanaja4.ui.components.PoetCard

@Composable
fun PoetsScreen(
    poets: List<Poet>,
    onOpenPoet: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Poets", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
        items(poets, key = Poet::id) { poet ->
            PoetCard(poet = poet, onOpen = { onOpenPoet(poet.id) })
        }
    }
}
