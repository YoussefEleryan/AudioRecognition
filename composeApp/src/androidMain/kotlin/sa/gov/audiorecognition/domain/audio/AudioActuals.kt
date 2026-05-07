package sa.gov.audiorecognition.domain.audio

import android.media.MediaRecorder
import android.os.Build
import java.io.File
import be.tarsos.dsp.AudioDispatcher
import be.tarsos.dsp.io.TarsosDSPAudioFormat
import be.tarsos.dsp.io.TarsosDSPAudioInputStream
import be.tarsos.dsp.mfcc.MFCC
import be.tarsos.dsp.AudioEvent
import be.tarsos.dsp.AudioProcessor
import java.io.FileInputStream
import sa.gov.audiorecognition.data.db.appContext

// Simple bridge for TarsosDSP on Android
object AudioDispatcherFactory {
    fun fromPipe(filePath: String, sampleRate: Int, bufferSize: Int, bufferOverlap: Int): AudioDispatcher {
        val format = TarsosDSPAudioFormat(sampleRate.toFloat(), 16, 1, true, false)
        val inputStream = FileInputStream(filePath)
        val tarsosStream = object : TarsosDSPAudioInputStream {
            override fun read(b: ByteArray, off: Int, len: Int): Int = inputStream.read(b, off, len)
            override fun skip(n: Long): Long = inputStream.skip(n)
            override fun close() = inputStream.close()
            override fun getFormat(): TarsosDSPAudioFormat = format
            override fun getFrameLength(): Long = -1
        }
        return AudioDispatcher(tarsosStream, bufferSize, bufferOverlap)
    }
}

class AndroidAudioRecorder : AudioRecorder {
    private var recorder: MediaRecorder? = null
    private var outputFilePath: String? = null

    override fun startRecording() {
        try {
            // Ensure any previous recorder is released
            recorder?.release()
            
            val file = File(appContext.cacheDir, "recording_${System.currentTimeMillis()}.3gp")
            outputFilePath = file.absolutePath

            recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(appContext)
            } else {
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                setOutputFile(outputFilePath)
                prepare()
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            recorder = null
        }
    }

    override fun stopRecording(): String? {
        try {
            recorder?.apply {
                stop()
                release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            recorder?.release()
        }
        recorder = null
        return outputFilePath
    }
}

actual fun getAudioRecorder(): AudioRecorder = AndroidAudioRecorder()

actual class MFCCExtractor actual constructor() {
    actual fun extract(filePath: String): List<Double> {
        // This is a simplified implementation for POC.
        // TarsosDSP usually works better with real-time or specifically formatted files.
        // In a real app, you might need to convert the audio to a specific PCM format first.
        
        val sampleRate = 44100f
        val bufferSize = 1024
        val bufferOverlap = 512
        val samplesCount = 1024
        val amountOfCepstralCoefficients = 13
        
        val mfccValues = mutableListOf<FloatArray>()
        
        // Note: TarsosDSP on Android might need specific handling for file formats.
        // This is a placeholder for the logic.
        
        val dispatcher = AudioDispatcherFactory.fromPipe(filePath, sampleRate.toInt(), bufferSize, bufferOverlap)
        val mfcc = MFCC(bufferSize, sampleRate, amountOfCepstralCoefficients, 40, 133.33f, 8000f)
        
        dispatcher.addAudioProcessor(mfcc)
        dispatcher.addAudioProcessor(object : AudioProcessor {
            override fun process(audioEvent: AudioEvent?): Boolean {
                mfccValues.add(mfcc.mfcc)
                return true
            }
            override fun processingFinished() {}
        })
        
        dispatcher.run()
        
        // Average the MFCCs across all frames for a single fingerprint
        if (mfccValues.isEmpty()) return emptyList()
        
        val averaged = DoubleArray(amountOfCepstralCoefficients) { 0.0 }
        for (frame in mfccValues) {
            for (i in frame.indices) {
                averaged[i] += frame[i].toDouble()
            }
        }
        
        return averaged.map { it / mfccValues.size }
    }
}
