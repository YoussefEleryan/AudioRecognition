package sa.gov.audiorecognition.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import sa.gov.audiorecognition.data.model.MatchResult
import sa.gov.audiorecognition.domain.audio.AudioRecorder
import sa.gov.audiorecognition.domain.usecase.RecognizeVoiceUseCase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecognizeScreen(
    audioRecorder: AudioRecorder,
    recognizeUseCase: RecognizeVoiceUseCase,
    onBack: () -> Unit
) {
    var isRecording by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<MatchResult?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Who is this?") },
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isProcessing) {
                CircularProgressIndicator()
                Text("Analyzing voice...")
            } else if (result != null) {
                Text(
                    text = if (result!!.score > 0) "Matched: ${result!!.name}" else "Unknown person",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = "Confidence: ${(result!!.score * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(onClick = { result = null }) {
                    Text("Try Again")
                }
            } else {
                if (isRecording) {
                    Text("Listening...", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = {
                        isRecording = false
                        isProcessing = true
                        scope.launch {
                            val path = audioRecorder.stopRecording()
                            if (path != null) {
                                result = recognizeUseCase.execute(path)
                            }
                            isProcessing = false
                        }
                    }) {
                        Text("Stop and Identify")
                    }
                } else {
                    Button(
                        onClick = {
                            isRecording = true
                            audioRecorder.startRecording()
                        },
                        modifier = Modifier.size(200.dp),
                        shape = MaterialTheme.shapes.extraLarge
                    ) {
                        Text("Who is this?")
                    }
                }
            }
        }
    }
}
