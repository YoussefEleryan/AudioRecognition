package sa.gov.audiorecognition

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import sa.gov.audiorecognition.data.db.DriverFactory
import sa.gov.audiorecognition.data.db.SpeakerRepository
import sa.gov.audiorecognition.domain.audio.*
import sa.gov.audiorecognition.domain.usecase.EnrollSpeakerUseCase
import sa.gov.audiorecognition.ui.AddPersonScreen
import sa.gov.audiorecognition.ui.PeopleListScreen
import sa.gov.audiorecognition.ui.RecognizeScreen

@Composable
fun App(driverFactory: DriverFactory) {
    // In a real app, you would load this from resources/assets
    // val modelBytes = useResource("model.onnx") { it.readBytes() }
    val modelBytes = remember { ByteArray(0) } // Placeholder
    
    val repository = remember { SpeakerRepository(driverFactory) }
    val model = remember { NativeSpeakerEmbeddingModel(modelBytes) }
    val matcher = remember { SpeakerMatcher(repository) }
    val audioSource = remember { getAudioSource() }
    
    val enrollUseCase = remember { EnrollSpeakerUseCase(repository, model) }
    val processor = remember { StreamingAudioProcessor(model, matcher) }

    var currentScreen by remember { mutableStateOf("list") }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            when (currentScreen) {
                "list" -> PeopleListScreen(
                    repository = repository,
                    onAddSpeaker = { currentScreen = "add" },
                    onRecognize = { currentScreen = "recognize" }
                )
                "add" -> AddPersonScreen(
                    audioSource = audioSource,
                    enrollUseCase = enrollUseCase,
                    onSuccess = { currentScreen = "list" },
                    onCancel = { currentScreen = "list" }
                )
                "recognize" -> RecognizeScreen(
                    audioSource = audioSource,
                    processor = processor,
                    onBack = { currentScreen = "list" }
                )
            }
        }
    }
}
