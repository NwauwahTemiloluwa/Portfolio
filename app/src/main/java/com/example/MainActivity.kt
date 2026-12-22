package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BookmarkStore
import com.example.data.CustomPostStore
import com.example.data.PortfolioRepository
import com.example.ui.FolioApp
import com.example.ui.PortfolioViewModel
import com.example.ui.theme.FolioTheme

class MainActivity : ComponentActivity() {

    private val viewModel: PortfolioViewModel by viewModels {
        val store = BookmarkStore(applicationContext)
        val postStore = CustomPostStore(applicationContext)
        val repository = PortfolioRepository(store, postStore)
        PortfolioViewModel.factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            FolioTheme(themeMode = state.themeMode) {
                FolioApp(viewModel = viewModel)
            }
        }
    }
}
