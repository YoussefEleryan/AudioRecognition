package sa.gov.audiorecognition.domain.audio

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import java.nio.FloatBuffer
import java.util.Collections

actual class NativeSpeakerEmbeddingModel actual constructor(modelBytes: ByteArray) : SpeakerEmbeddingModel {
    private var env: OrtEnvironment? = null
    private var session: OrtSession? = null

    init {
        if (modelBytes.isNotEmpty()) {
            try {
                env = OrtEnvironment.getEnvironment()
                session = env?.createSession(modelBytes)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun getEmbedding(audioData: FloatArray): List<Float> {
        val currentSession = session ?: return emptyList()
        val currentEnv = env ?: return emptyList()

        val shape = longArrayOf(1, audioData.size.toLong())
        val inputTensor = OnnxTensor.createTensor(currentEnv, FloatBuffer.wrap(audioData), shape)
        
        val inputName = currentSession.inputNames.iterator().next()
        val output = currentSession.run(Collections.singletonMap(inputName, inputTensor))
        
        @Suppress("UNCHECKED_CAST")
        val embedding = (output.get(0).value as Array<FloatArray>)[0]
        
        inputTensor.close()
        output.close()
        
        return embedding.toList()
    }

    override fun close() {
        session?.close()
        env?.close()
    }
}
