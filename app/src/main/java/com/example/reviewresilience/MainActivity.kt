package com.example.reviewresilience

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reviewresilience.ui.theme.ReviewResilienceTheme
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("Lifecycle", "onCreate called")
        enableEdgeToEdge()
        setContent {
            ReviewResilienceTheme {
                val context = LocalContext.current.applicationContext
                val dataStore = remember { ReviewDataStore(context) }
                val viewModel: ReviewViewModel = viewModel(
                    factory = ReviewViewModel.provideFactory(dataStore)
                )

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ReviewScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d("Lifecycle", "onStart called")
    }

    override fun onResume() {
        super.onResume()
        Log.d("Lifecycle", "onResume called")
    }

    override fun onPause() {
        super.onPause()
        Log.d("Lifecycle", "onPause called")
    }

    override fun onStop() {
        super.onStop()
        Log.d("Lifecycle", "onStop called")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("Lifecycle", "onDestroy called")
    }
}

@Composable
fun ReviewScreen(viewModel: ReviewViewModel, modifier: Modifier = Modifier) {
    val rating by viewModel.rating.collectAsState()
    val comment by viewModel.comment.collectAsState()

    // Impedir cierre de la app con botón atrás si hay comentario
    BackHandler(enabled = comment.isNotEmpty()) {
        // No hace nada para prevenir el cierre
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Sistema de Reseñas", style = MaterialTheme.typography.headlineMedium)

        Text(text = "Puntaje: ${rating.roundToInt()} / 5")
        Slider(
            value = rating,
            onValueChange = { viewModel.setRating(it) },
            valueRange = 1f..5f,
            steps = 3
        )

        OutlinedTextField(
            value = comment,
            onValueChange = { viewModel.setComment(it) },
            label = { Text("Escribe tu comentario") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Button(onClick = { viewModel.saveDraft() }) {
            Text("Guardar Borrador")
        }
    }
}