package sa.gov.audiorecognition.domain.usecase

import sa.gov.audiorecognition.data.db.PersonRepository
import sa.gov.audiorecognition.data.model.MatchResult
import sa.gov.audiorecognition.domain.audio.MFCCExtractor
import sa.gov.audiorecognition.util.SimilarityCalculator

class RecognizeVoiceUseCase(
    private val repository: PersonRepository,
    private val mfccExtractor: MFCCExtractor
) {
    fun execute(audioFilePath: String): MatchResult {
        val inputMFCC = mfccExtractor.extract(audioFilePath)
        val storedPeople = repository.getAllPeople()
        
        return storedPeople
            .map { person ->
                val similarity = SimilarityCalculator.cosineSimilarity(inputMFCC, person.mfccVector)
                MatchResult(person.name, similarity)
            }
            .maxByOrNull { it.score }
            ?.takeIf { it.score > 0.80 } // confidence threshold
            ?: MatchResult("Unknown", 0.0)
    }
}
