package sa.gov.audiorecognition.domain.audio

import sa.gov.audiorecognition.data.db.SpeakerRepository
import sa.gov.audiorecognition.domain.model.MatchResult
import sa.gov.audiorecognition.domain.model.SpeakerProfile
import sa.gov.audiorecognition.util.SimilarityCalculator

class SpeakerMatcher(private val repository: SpeakerRepository) {
    private val threshold = 0.75f // Minimum similarity score to be considered a match

    fun findBestMatch(embedding: List<Float>): MatchResult? {
        val speakers = repository.getAllSpeakers()
        if (speakers.isEmpty()) return null

        var bestMatch: SpeakerProfile? = null
        var maxSimilarity = -1.0f

        for (speaker in speakers) {
            val similarity = SimilarityCalculator.cosineSimilarity(embedding, speaker.embedding)
            if (similarity > maxSimilarity) {
                maxSimilarity = similarity
                bestMatch = speaker
            }
        }

        return if (maxSimilarity >= threshold && bestMatch != null) {
            MatchResult(bestMatch, maxSimilarity)
        } else {
            null
        }
    }
}
