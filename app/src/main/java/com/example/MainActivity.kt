package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppViewModel
import com.example.ui.StudentNotebookRoot
import com.example.ui.theme.StudentNotebookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as StudentNotebookApp).container.repository
        setContent {
            StudentNotebookTheme {
                val appViewModel: AppViewModel = viewModel(
                    factory = AppViewModel.provideFactory(repository),
                )
                StudentNotebookRoot(
                    viewModel = appViewModel,
                    repository = repository,
                )
            }
        }
    }
}
