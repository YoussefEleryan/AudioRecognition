# Voice-Name Memory Assistant: Confidence Threshold Tuning Guide

This POC uses **Cosine Similarity** to compare MFCC (Mel Frequency Cepstral Coefficients) feature vectors extracted from voice samples.

## Current Configuration
- **Algorithm:** Cosine Similarity
- **Default Threshold:** `0.80`
- **Feature Vector Size:** 13 (Averaged across all voiced frames)
- **Audio Format:** PCM WAV (44.1kHz, 16-bit, Mono)
- **Voice Activity Detection:** Enabled (RMS threshold 0.005)

## How to Tune the Threshold

The threshold is located in `RecognizeVoiceUseCase.kt`:
```kotlin
.takeIf { it.score > 0.80 } // confidence threshold
```

### Increasing Accuracy (Reducing False Positives)
If the app is identifying the wrong person:
1. Increase the threshold to `0.85` or `0.90`.
2. Ensure voice samples are recorded in a quiet environment.
3. Record longer samples (at least 10 seconds).

### Increasing Recall (Reducing "Unknown" results)
If the app frequently returns "Unknown person" even for known people:
1. Decrease the threshold to `0.70` or `0.75`.
2. Note that this may increase the chance of false matches.

## Environment Factors
- **Noise:** MFCC is sensitive to background noise. For the POC, try to keep the environment consistent between recording and recognition.
- **Microphone Distance:** Consistent distance from the microphone improves the stability of the feature vector.
- **Voice Variation:** Natural variations in voice (pitch, speed) can affect the similarity score. Averaging MFCCs helps mitigate this, but more complex models (like GMM or Deep Learning) would be needed for higher robustness.

## Future Improvements
- Implement **Dynamic Time Warping (DTW)** for better temporal alignment.
- Use a pre-trained **Speaker Verification** model (e.g., ECAPA-TDNN) for production-grade accuracy.
- Store multiple samples per person and use the average or best match.
