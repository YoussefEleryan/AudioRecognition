package sa.gov.audiorecognition.domain.audio

import platform.AVFoundation.*
import platform.AudioToolbox.*
import platform.Foundation.*
import kotlinx.cinterop.*

class IOSAudioSource : AudioSource {
    private val audioEngine = AVAudioEngine()
    private val sampleRate = 16000.0

    override fun start(onAudioChunk: (FloatArray) -> Unit) {
        val inputNode = audioEngine.inputNode
        val bus = 0u
        
        val inputFormat = inputNode.inputFormatForBus(bus)
        val recordingFormat = AVAudioFormat(
            commonFormat = AVAudioPCMFormatFloat32,
            sampleRate = sampleRate,
            channels = 1u,
            interleaved = false
        )

        val converter = AVAudioConverter(fromFormat = inputFormat, toFormat = recordingFormat!!)

        inputNode.installTapOnBus(bus, 1024u, inputFormat) { buffer, _ ->
            if (buffer == null) return@installTapOnBus
            
            val frameCount = buffer.frameLength.toInt()
            val convertedBuffer = AVAudioPCMBuffer(
                format = recordingFormat,
                frameCapacity = buffer.frameLength
            )
            
            var error: NSError? = null
            converter?.convertBuffer(buffer, toBuffer = convertedBuffer!!, error = null)
            
            val floatData = convertedBuffer?.floatChannelData?.get(0)
            if (floatData != null) {
                val array = FloatArray(frameCount)
                for (i in 0 until frameCount) {
                    array[i] = floatData[i]
                }
                onAudioChunk(array)
            }
        }

        audioEngine.prepare()
        audioEngine.startAndReturnError(null)
    }

    override fun stop() {
        audioEngine.stop()
        audioEngine.inputNode.removeTapOnBus(0u)
    }
}

actual fun getAudioSource(): AudioSource = IOSAudioSource()
