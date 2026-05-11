package sa.gov.audiorecognition.domain.usecase

import sa.gov.audiorecognition.data.db.SpeakerRepository
import sa.gov.audiorecognition.domain.audio.SpeakerEmbeddingModel
import sa.gov.audiorecognition.domain.model.SpeakerProfile
import kotlin.random.Random

class EnrollSpeakerUseCase(
    private val repository: SpeakerRepository,
    private val model: SpeakerEmbeddingModel
) {
    fun execute(name: String, audioData: FloatArray) {
        val embedding = model.getEmbedding(audioData)
        val profile = SpeakerProfile(
            id = Random.nextLong().toString(),
            name = name,
            embedding = embedding
        )
        repository.saveSpeaker(profile)
    }
}
