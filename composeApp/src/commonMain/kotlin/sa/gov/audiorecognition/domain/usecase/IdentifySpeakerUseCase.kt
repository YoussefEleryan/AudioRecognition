package sa.gov.audiorecognition.domain.usecase

import sa.gov.audiorecognition.domain.audio.SpeakerEmbeddingModel
import sa.gov.audiorecognition.domain.audio.SpeakerMatcher
import sa.gov.audiorecognition.domain.model.MatchResult

class IdentifySpeakerUseCase(
    private val model: SpeakerEmbeddingModel,
    private val matcher: SpeakerMatcher
) {
    fun execute(audioData: FloatArray): MatchResult? {
        val embedding = model.getEmbedding(audioData)
        return matcher.findBestMatch(embedding)
    }
}
