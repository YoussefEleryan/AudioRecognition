package sa.gov.audiorecognition.domain.audio

interface AudioSource {
    fun start(onAudioChunk: (FloatArray) -> Unit)
    fun stop()
}

expect fun getAudioSource(): AudioSource
