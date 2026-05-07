package sa.gov.audiorecognition.domain.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.io.FileInputStream
import be.tarsos.dsp.AudioDispatcher
import be.tarsos.dsp.io.TarsosDSPAudioFormat
import be.tarsos.dsp.io.TarsosDSPAudioInputStream
import be.tarsos.dsp.mfcc.MFCC
import be.tarsos.dsp.AudioEvent
import be.tarsos.dsp.AudioProcessor
import sa.gov.audiorecognition.data.db.appContext
import kotlin.concurrent.thread

// Custom bridge for TarsosDSP because be.tarsos.dsp.io.android.AudioDispatcherFactory is missing in some versions
class AndroidAudioInputStream(private val stream: FileInputStream, private val format: TarsosDSPAudioFormat) : TarsosDSPAudioInputStream {
    override fun read(b: ByteArray?, off: Int, len: Int): Int = stream.read(b, off, len)
    override fun skip(n: Long): Long = stream.skip(n)
    override fun close() = stream.close()
    override fun getFormat(): TarsosDSPAudioFormat = format
    override fun getFrameLength(): Long = -1
}

class AndroidAudioRecorder : AudioRecorder {
    private var audioRecord: AudioRecord? = null
    private var isRecording = false
    private var outputFilePath: String? = null
    
    private val sampleRate = 44100
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private val minBufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)

    @SuppressLint("MissingPermission")
    override fun startRecording() {
        val file = File(appContext.cacheDir, "recording_${System.currentTimeMillis()}.wav")
        outputFilePath = file.absolutePath

        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            channelConfig,
            audioFormat,
            minBufferSize
        )

        isRecording = true
        audioRecord?.startRecording()

        thread {
            FileOutputStream(file).use { out ->
                val header = ByteArray(44)
                out.write(header)
                
                val buffer = ByteArray(minBufferSize)
                while (isRecording) {
                    val read = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                    if (read > 0) {
                        out.write(buffer, 0, read)
                    }
                }
            }
            
            val finalFile = File(outputFilePath!!)
            if (finalFile.exists()) {
                val totalAudioLen = finalFile.length() - 44
                updateWavHeader(finalFile, totalAudioLen)
            }
        }
    }

    override fun stopRecording(): String? {
        isRecording = false
        audioRecord?.apply {
            try {
                if (state == AudioRecord.STATE_INITIALIZED && recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                    stop()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            release()
        }
        audioRecord = null
        return outputFilePath
    }

    private fun updateWavHeader(file: File, totalAudioLen: Long) {
        val totalDataLen = totalAudioLen + 36
        val channels = 1
        val byteRate = (sampleRate * channels * 16 / 8).toLong()
        
        RandomAccessFile(file, "rw").use { raf ->
            raf.seek(0)
            raf.writeBytes("RIFF")
            raf.writeInt(Integer.reverseBytes(totalDataLen.toInt()))
            raf.writeBytes("WAVE")
            raf.writeBytes("fmt ")
            raf.writeInt(Integer.reverseBytes(16))
            raf.writeShort(java.lang.Short.reverseBytes(1.toShort()).toInt())
            raf.writeShort(java.lang.Short.reverseBytes(channels.toShort()).toInt())
            raf.writeInt(Integer.reverseBytes(sampleRate))
            raf.writeInt(Integer.reverseBytes(byteRate.toInt()))
            raf.writeShort(java.lang.Short.reverseBytes((channels * 2).toShort()).toInt())
            raf.writeShort(java.lang.Short.reverseBytes(16.toShort()).toInt())
            raf.writeBytes("data")
            raf.writeInt(Integer.reverseBytes(totalAudioLen.toInt()))
        }
    }
}

actual fun getAudioRecorder(): AudioRecorder = AndroidAudioRecorder()

actual class MFCCExtractor actual constructor() {
    actual fun extract(filePath: String): List<Double> {
        val sampleRate = 44100f
        val bufferSize = 1024
        val bufferOverlap = 512
        val amountOfCepstralCoefficients = 13
        
        val mfccValues = mutableListOf<FloatArray>()
        
        val format = TarsosDSPAudioFormat(sampleRate, 16, 1, true, false)
        val fileInputStream = FileInputStream(filePath)
        // Skip WAV header (44 bytes) to reach raw PCM data
        fileInputStream.skip(44)
        
        val tarsosStream = AndroidAudioInputStream(fileInputStream, format)
        val dispatcher = AudioDispatcher(tarsosStream, bufferSize, bufferOverlap)
        
        val mfcc = MFCC(bufferSize, sampleRate, amountOfCepstralCoefficients, 40, 133.33f, 8000f)
        
        dispatcher.addAudioProcessor(mfcc)
        dispatcher.addAudioProcessor(object : AudioProcessor {
            override fun process(audioEvent: AudioEvent?): Boolean {
                if (audioEvent == null) return true
                val rms = audioEvent.getRMS()
                if (rms > 0.005) {
                    mfccValues.add(mfcc.mfcc.copyOf())
                }
                return true
            }
            override fun processingFinished() {}
        })
        
        dispatcher.run()
        
        if (mfccValues.isEmpty()) return emptyList()
        
        val averaged = DoubleArray(amountOfCepstralCoefficients) { 0.0 }
        for (frame in mfccValues) {
            for (i in frame.indices) {
                averaged[i] += frame[i].toDouble()
            }
        }
        
        val size = mfccValues.size.toDouble()
        val result = mutableListOf<Double>()
        for (sum in averaged) {
            result.add(sum / size)
        }
        return result
    }
}
