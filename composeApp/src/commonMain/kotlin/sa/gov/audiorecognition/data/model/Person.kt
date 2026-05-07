package sa.gov.audiorecognition.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Person(
    val id: Long = 0,
    val name: String,
    val mfccVector: List<Double>,
    val recordedAt: Long
)

data class MatchResult(
    val name: String,
    val score: Double
)
