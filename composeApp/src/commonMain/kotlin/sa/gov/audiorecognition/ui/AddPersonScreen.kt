package sa.gov.audiorecognition.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import sa.gov.audiorecognition.domain.audio.AudioRecorder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPersonScreen(
    audioRecorder: AudioRecorder,
    onSave: (String, String) -> Unit,
    onCancel: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    var recordingPath by remember { mutableStateOf<String?>(null) }
    var recordingDuration by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Add Person") })
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Person's Name") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            if (isRecording) {
                Text("Recording... $recordingDuration s", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = {
                    isRecording = false
                    recordingPath = audioRecorder.stopRecording()
                }) {
                    Text("Stop Recording")
                }
            } else {
                if (recordingPath == null) {
                    Button(onClick = {
                        isRecording = true
                        recordingDuration = 0
                        audioRecorder.startRecording()
                        scope.launch {
                            while (isRecording) {
                                delay(1000)
                                recordingDuration++
                            }
                        }
                    }) {
                        Text("Start Recording (5-10s)")
                    }
                } else {
                    Text("Sample Recorded!", color = MaterialTheme.colorScheme.primary)
                    Button(onClick = { recordingPath = null }) {
                        Text("Record Again")
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                TextButton(onClick = onCancel) { Text("Cancel") }
                Button(
                    onClick = { recordingPath?.let { onSave(name, it) } },
                    enabled = name.isNotBlank() && recordingPath != null
                ) {
                    Text("Save Person")
                }
            }
        }
    }
}
