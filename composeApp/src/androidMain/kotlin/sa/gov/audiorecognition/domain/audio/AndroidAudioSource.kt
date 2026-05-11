package sa.gov.audiorecognition.domain.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class AndroidAudioSource : AudioSource {
    private var audioRecord: AudioRecord? = null
    private var isRecording = false
    private var recordingJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    private val sampleRate = 16000
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_FLOAT
    private val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat).let { 
        if (it <= 0) 1024 else it 
    }

    @SuppressLint("MissingPermission")
    override fun start(onAudioChunk: (FloatArray) -> Unit) {
        if (isRecording) return
        
        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            channelConfig,
            audioFormat,
            bufferSize
        )

        audioRecord?.startRecording()
        isRecording = true

        recordingJob = scope.launch {
            val audioData = FloatArray(bufferSize / 4) // Float is 4 bytes
            while (isRecording) {
                val read = audioRecord?.read(audioData, 0, audioData.size, AudioRecord.READ_BLOCKING) ?: -1
                if (read > 0) {
                    onAudioChunk(audioData.take(read).toFloatArray())
                }
            }
        }
    }

    override fun stop() {
        isRecording = false
        recordingJob?.cancel()
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
    }
}

actual fun getAudioSource(): AudioSource = AndroidAudioSource()
