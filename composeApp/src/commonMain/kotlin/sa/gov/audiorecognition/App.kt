package sa.gov.audiorecognition

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import sa.gov.audiorecognition.data.db.DriverFactory
import sa.gov.audiorecognition.data.db.PersonRepository
import sa.gov.audiorecognition.domain.audio.MFCCExtractor
import sa.gov.audiorecognition.domain.audio.getAudioRecorder
import sa.gov.audiorecognition.domain.usecase.RecognizeVoiceUseCase
import sa.gov.audiorecognition.domain.usecase.SavePersonUseCase
import sa.gov.audiorecognition.ui.AddPersonScreen
import sa.gov.audiorecognition.ui.PeopleListScreen
import sa.gov.audiorecognition.ui.RecognizeScreen

@Composable
fun App(driverFactory: DriverFactory) {
    val repository = remember { PersonRepository(driverFactory) }
    val mfccExtractor = remember { MFCCExtractor() }
    val audioRecorder = remember { getAudioRecorder() }
    val savePersonUseCase = remember { SavePersonUseCase(repository, mfccExtractor) }
    val recognizeVoiceUseCase = remember { RecognizeVoiceUseCase(repository, mfccExtractor) }

    var currentScreen by remember { mutableStateOf("list") }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            when (currentScreen) {
                "list" -> PeopleListScreen(
                    repository = repository,
                    onAddPerson = { currentScreen = "add" },
                    onRecognize = { currentScreen = "recognize" }
                )
                "add" -> AddPersonScreen(
                    audioRecorder = audioRecorder,
                    onSave = { name, path ->
                        savePersonUseCase.execute(name, path)
                        currentScreen = "list"
                    },
                    onCancel = { currentScreen = "list" }
                )
                "recognize" -> RecognizeScreen(
                    audioRecorder = audioRecorder,
                    recognizeUseCase = recognizeVoiceUseCase,
                    onBack = { currentScreen = "list" }
                )
            }
        }
    }
}
