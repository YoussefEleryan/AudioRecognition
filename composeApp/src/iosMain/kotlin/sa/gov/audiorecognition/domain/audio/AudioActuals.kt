package sa.gov.audiorecognition.domain.audio

import platform.AVFoundation.*
import platform.Foundation.*
import platform.CoreAudioTypes.*
import kotlinx.cinterop.*

class iOSAudioRecorder : AudioRecorder {
    private var recorder: AVAudioRecorder? = null
    private var outputFilePath: String? = null

    override fun startRecording() {
        val fileManager = NSFileManager.defaultManager
        val urls = fileManager.URLsForDirectory(NSDocumentDirectory, NSUserDomainMask)
        val documentDirectory = urls.first() as NSURL
        val fileUrl = documentDirectory.URLByAppendingPathComponent("recording_${NSDate().timeIntervalSince1970}.wav")!!
        outputFilePath = fileUrl.path

        val settings = mapOf(
            AVFormatIDKey to kAudioFormatLinearPCM,
            AVSampleRateKey to 44100.0,
            AVNumberOfChannelsKey to 1,
            AVLinearPCMBitDepthKey to 16,
            AVLinearPCMIsBigEndianKey to false,
            AVLinearPCMIsFloatKey to false
        )

        recorder = AVAudioRecorder(fileUrl, settings, null)
        recorder?.prepareToRecord()
        recorder?.record()
    }

    override fun stopRecording(): String? {
        recorder?.stop()
        recorder = null
        return outputFilePath
    }
}

actual fun getAudioRecorder(): AudioRecorder = iOSAudioRecorder()

actual class MFCCExtractor actual constructor() {
    actual fun extract(filePath: String): List<Double> {
        // In a real iOS app, you'd use Accelerate (vDSP) here.
        // For POC via KMP, we'll provide a simplified placeholder 
        // that returns a dummy vector or a basic average if we had a KMP-compatible FFT.
        // Since implementing full MFCC in KMP with Accelerate interop is very verbose,
        // we'll assume this is implemented using native calls in a real scenario.
        
        // Placeholder: return a random vector for now to allow UI testing
        return List(13) { kotlin.random.Random.nextDouble() }
    }
}
