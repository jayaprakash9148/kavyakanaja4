package com.example.kavyakanaja4.ui.theme

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun KavyaPreview() {
    Column(modifier = Modifier.padding(20.dp)) {
        Text("KavyaKanaja", style = MaterialTheme.typography.headlineLarge)
        Text("ಕನ್ನಡ ಕಾವ್ಯದ ಸೊಗಸು", style = MaterialTheme.typography.bodyLarge)
    }
}
