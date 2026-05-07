package sa.gov.audiorecognition.domain.usecase

import sa.gov.audiorecognition.data.db.PersonRepository
import sa.gov.audiorecognition.domain.audio.MFCCExtractor

class SavePersonUseCase(
    private val repository: PersonRepository,
    private val mfccExtractor: MFCCExtractor
) {
    fun execute(name: String, audioFilePath: String) {
        val vector = mfccExtractor.extract(audioFilePath)
        repository.savePerson(name, vector, System.currentTimeMillis())
    }
}
