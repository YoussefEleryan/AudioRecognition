package sa.gov.audiorecognition.domain.audio

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import sa.gov.audiorecognition.domain.model.MatchResult

class StreamingAudioProcessor(
    private val model: SpeakerEmbeddingModel,
    private val matcher: SpeakerMatcher
) {
    private val _recognitionResults = MutableSharedFlow<MatchResult?>(replay = 1)
    val recognitionResults: Flow<MatchResult?> = _recognitionResults

    private val sampleRate = 16000
    private val windowSizeSeconds = 1.5f
    private val windowSizeSamples = (sampleRate * windowSizeSeconds).toInt()
    
    private val audioBuffer = mutableListOf<Float>()

    fun processAudioChunk(chunk: FloatArray) {
        audioBuffer.addAll(chunk.toList())
        
        while (audioBuffer.size >= windowSizeSamples) {
            val window = audioBuffer.take(windowSizeSamples).toFloatArray()
            // Keep some overlap if needed, but for now just consume
            // For simple diarization-like, we might want to slide the window
            val embedding = model.getEmbedding(window)
            val match = matcher.findBestMatch(embedding)
            
            _recognitionResults.tryEmit(match)
            
            // Slide window by 0.5s (8000 samples)
            val slideSamples = (sampleRate * 0.5f).toInt()
            for (i in 0 until slideSamples) {
                if (audioBuffer.isNotEmpty()) audioBuffer.removeAt(0)
            }
        }
    }
}
