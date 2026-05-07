package sa.gov.audiorecognition

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform