package sa.gov.audiorecognition.domain.audio

interface AudioRecorder {
    fun startRecording()
    fun stopRecording(): String? // returns file path or null
}

expect fun getAudioRecorder(): AudioRecorder

expect class MFCCExtractor() {
    fun extract(filePath: String): List<Double>
}
