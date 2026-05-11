package sa.gov.audiorecognition.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import sa.gov.audiorecognition.domain.audio.AudioSource
import sa.gov.audiorecognition.domain.usecase.EnrollSpeakerUseCase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPersonScreen(
    audioSource: AudioSource,
    enrollUseCase: EnrollSpeakerUseCase,
    onSuccess: () -> Unit,
    onCancel: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    val capturedAudio = remember { mutableStateListOf<Float>() }
    var recordingDuration by remember { mutableStateOf(0) }
    var isSaving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Enroll New Speaker") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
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
            TextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Speaker Name") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            if (isRecording) {
                Text("Recording... $recordingDuration s", style = MaterialTheme.typography.headlineMedium)
                Text("Keep speaking to capture your voice profile.", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        isRecording = false
                        audioSource.stop()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Stop Recording")
                }
            } else {
                if (capturedAudio.isEmpty()) {
                    Button(onClick = {
                        capturedAudio.clear()
                        isRecording = true
                        recordingDuration = 0
                        audioSource.start { chunk ->
                            capturedAudio.addAll(chunk.toList())
                        }
                        scope.launch {
                            while (isRecording) {
                                delay(1000)
                                recordingDuration++
                            }
                        }
                    }) {
                        Text("Start Voice Capture")
                    }
                } else {
                    Text("Voice Profile Captured (${capturedAudio.size / 16000} seconds)", color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { capturedAudio.clear() }) {
                        Text("Re-record")
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (isSaving) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = {
                        isSaving = true
                        scope.launch {
                            enrollUseCase.execute(name, capturedAudio.toFloatArray())
                            onSuccess()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = name.isNotBlank() && capturedAudio.size > 16000
                ) {
                    Text("Save Speaker Profile")
                }
            }
        }
    }
}
