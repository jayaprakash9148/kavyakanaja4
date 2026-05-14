package com.example.kavyakanaja4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kavyakanaja4.navigation.KavyaNavGraph
import com.example.kavyakanaja4.ui.theme.Kavyakanaja4Theme
import com.example.kavyakanaja4.ui.theme.KavyaPreview

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: com.example.kavyakanaja4.viewmodel.KavyaViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsState()
            Kavyakanaja4Theme(darkTheme = uiState.darkMode) {
                KavyaNavGraph(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun KavyaKanajaPreviewContent() {
    KavyaPreview()
}

@Preview(showBackground = true)
@Composable
fun KavyaKanajaPreview() {
    Kavyakanaja4Theme {
        KavyaKanajaPreviewContent()
    }
}
