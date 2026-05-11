package sa.gov.audiorecognition.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import sa.gov.audiorecognition.domain.audio.AudioSource
import sa.gov.audiorecognition.domain.audio.StreamingAudioProcessor
import sa.gov.audiorecognition.domain.model.MatchResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecognizeScreen(
    audioSource: AudioSource,
    processor: StreamingAudioProcessor,
    onBack: () -> Unit
) {
    var isListening by remember { mutableStateOf(false) }
    val detections = remember { mutableStateListOf<MatchResult?>() }

    LaunchedEffect(isListening) {
        if (isListening) {
            processor.recognitionResults.collect { result ->
                detections.add(0, result) // Add to top
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Real-time Identification") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = {
                    if (isListening) {
                        audioSource.stop()
                        isListening = false
                    } else {
                        audioSource.start { chunk ->
                            processor.processAudioChunk(chunk)
                        }
                        isListening = true
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(if (isListening) Icons.Default.Stop else Icons.Default.Mic, null)
                Spacer(Modifier.width(8.dp))
                Text(if (isListening) "Stop Listening" else "Start Real-time ID")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Detections (1.5s chunks):", style = MaterialTheme.typography.titleMedium)
            
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(detections) { result ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = result?.profile?.name ?: "Unknown Speaker",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                if (result != null) {
                                    Text(
                                        text = "Score: ${(result.score * 100).toInt()}%",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
