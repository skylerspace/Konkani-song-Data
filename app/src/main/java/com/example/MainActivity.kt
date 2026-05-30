package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.data.AppDatabase
import com.example.data.SongRepository
import com.example.ui.SongBookScreen
import com.example.ui.SongViewModel
import com.example.ui.SongViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    // Initialize Database and Repository lazily using the application Context
    private val database by lazy { AppDatabase.getDatabase(this) }
    private val repository by lazy { SongRepository(database.songDao(), database.settingDao()) }

    // Initialize our primary ViewModel with our custom constructor factory
    private val viewModel: SongViewModel by viewModels {
        SongViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable full Edge-to-Edge display (camera notches/gesture pill overlays integration)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    SongBookScreen(viewModel = viewModel)
                }
            }
        }
    }
}
