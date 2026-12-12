package com.example.labtask04

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.labtask04.ui.theme.LabTask04Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LabTask04Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BookCatalogueScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
