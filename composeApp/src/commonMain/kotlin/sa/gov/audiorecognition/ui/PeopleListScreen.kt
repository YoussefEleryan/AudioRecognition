package sa.gov.audiorecognition.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import sa.gov.audiorecognition.data.db.SpeakerRepository
import sa.gov.audiorecognition.domain.model.SpeakerProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeopleListScreen(
    repository: SpeakerRepository,
    onAddSpeaker: () -> Unit,
    onRecognize: () -> Unit
) {
    var speakers by remember { mutableStateOf(emptyList<SpeakerProfile>()) }

    LaunchedEffect(Unit) {
        speakers = repository.getAllSpeakers()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Known Speakers") })
        },
        floatingActionButton = {
            Column {
                FloatingActionButton(
                    onClick = onRecognize, 
                    modifier = Modifier.padding(bottom = 8.dp),
                    containerColor = MaterialTheme.colorScheme.secondary
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Identify")
                }
                FloatingActionButton(onClick = onAddSpeaker) {
                    Icon(Icons.Default.Add, contentDescription = "Add Speaker")
                }
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (speakers.isEmpty()) {
                item {
                    Box(Modifier.fillParentMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Text("No speakers enrolled yet.")
                    }
                }
            }
            items(speakers) { speaker ->
                ListItem(
                    headlineContent = { Text(speaker.name) },
                    supportingContent = { Text("ID: ${speaker.id}") },
                    trailingContent = {
                        IconButton(onClick = {
                            repository.deleteSpeaker(speaker.id)
                            speakers = repository.getAllSpeakers()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                )
            }
        }
    }
}
