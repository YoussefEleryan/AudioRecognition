package sa.gov.audiorecognition.data.db

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import sa.gov.audiorecognition.domain.model.SpeakerProfile
import sa.gov.audiorecognition.db.AppDatabase

class SpeakerRepository(driverFactory: DriverFactory) {
    private val database = AppDatabase(driverFactory.createDriver())
    private val dbQuery = database.appDatabaseQueries

    fun saveSpeaker(profile: SpeakerProfile) {
        val embeddingJson = Json.encodeToString(profile.embedding)
        dbQuery.insertSpeaker(profile.id, profile.name, embeddingJson)
    }

    fun getAllSpeakers(): List<SpeakerProfile> {
        return dbQuery.selectAllSpeakers().executeAsList().map {
            SpeakerProfile(
                id = it.id,
                name = it.name,
                embedding = Json.decodeFromString(it.embedding)
            )
        }
    }

    fun deleteSpeaker(id: String) {
        dbQuery.deleteSpeaker(id)
    }

    fun getSpeakerById(id: String): SpeakerProfile? {
        return dbQuery.selectSpeakerById(id).executeAsOneOrNull()?.let {
            SpeakerProfile(
                id = it.id,
                name = it.name,
                embedding = Json.decodeFromString(it.embedding)
            )
        }
    }
}
