package sa.gov.audiorecognition.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class SpeakerProfile(
    val id: String,
    val name: String,
    val embedding: List<Float>
)

data class MatchResult(
    val profile: SpeakerProfile,
    val score: Float
)
