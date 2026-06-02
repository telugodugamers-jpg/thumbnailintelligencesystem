package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.data.local.AppDatabase
import com.example.data.remote.GeminiService
import com.example.data.repository.ThumbnailRepository
import com.example.ui.screens.MainAppScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ThumbnailViewModel
import com.example.ui.viewmodel.ThumbnailViewModelFactory

class MainActivity : ComponentActivity() {

    // Request permissions launcher for Speech Recognition
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // Permission was granted or denied. Handled gracefully online.
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Safely verify and pre-request Record Audio permission for speech features
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }

        // Initialize Local DB + Api + Repo
        val database = AppDatabase.getDatabase(this)
        val dao = database.thumbnailProjectDao()
        val apiService = GeminiService.create()
        val repository = ThumbnailRepository(dao, apiService)

        // Instantiate ViewModel
        val factory = ThumbnailViewModelFactory(repository)
        val viewModel: ThumbnailViewModel by viewModels { factory }

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppScreen(viewModel = viewModel)
                }
            }
        }
    }
}
