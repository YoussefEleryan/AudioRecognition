package sa.gov.audiorecognition.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import sa.gov.audiorecognition.data.db.PersonRepository
import sa.gov.audiorecognition.data.model.Person

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeopleListScreen(
    repository: PersonRepository,
    onAddPerson: () -> Unit,
    onRecognize: () -> Unit
) {
    var people by remember { mutableStateOf(emptyList<Person>()) }

    LaunchedEffect(Unit) {
        people = repository.getAllPeople()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Voice-Name Memory") })
        },
        floatingActionButton = {
            Column {
                FloatingActionButton(onClick = onRecognize, modifier = Modifier.padding(bottom = 8.dp)) {
                    Icon(Icons.Default.Search, contentDescription = "Recognize")
                }
                FloatingActionButton(onClick = onAddPerson) {
                    Icon(Icons.Default.Add, contentDescription = "Add Person")
                }
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
            items(people) { person ->
                ListItem(
                    headlineContent = { Text(person.name) },
                    supportingContent = { Text("Recorded: ${person.recordedAt}") },
                    trailingContent = {
                        IconButton(onClick = {
                            repository.deletePerson(person.id)
                            people = repository.getAllPeople()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                )
            }
        }
    }
}
