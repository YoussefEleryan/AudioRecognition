package sa.gov.audiorecognition.domain.audio

interface SpeakerEmbeddingModel {
    fun getEmbedding(audioData: FloatArray): List<Float>
    fun close()
}

expect class NativeSpeakerEmbeddingModel(modelBytes: ByteArray) : SpeakerEmbeddingModel
