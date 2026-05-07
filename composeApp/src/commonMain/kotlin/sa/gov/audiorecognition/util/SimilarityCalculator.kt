package sa.gov.audiorecognition.util

import kotlin.math.sqrt

object SimilarityCalculator {
    fun cosineSimilarity(vectorA: List<Double>, vectorB: List<Double>): Double {
        if (vectorA.size != vectorB.size || vectorA.isEmpty()) return 0.0

        var dotProduct = 0.0
        var normA = 0.0
        var normB = 0.0

        for (i in vectorA.indices) {
            dotProduct += vectorA[i] * vectorB[i]
            normA += vectorA[i] * vectorA[i]
            normB += vectorB[i] * vectorB[i]
        }

        val denominator = sqrt(normA) * sqrt(normB)
        return if (denominator == 0.0) 0.0 else dotProduct / denominator
    }

    fun euclideanDistance(vectorA: List<Double>, vectorB: List<Double>): Double {
        if (vectorA.size != vectorB.size || vectorA.isEmpty()) return Double.MAX_VALUE

        var sum = 0.0
        for (i in vectorA.indices) {
            val diff = vectorA[i] - vectorB[i]
            sum += diff * diff
        }
        return sqrt(sum)
    }
}
