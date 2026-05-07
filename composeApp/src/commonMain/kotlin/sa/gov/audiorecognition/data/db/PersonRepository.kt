package sa.gov.audiorecognition.data.db

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import sa.gov.audiorecognition.data.model.Person
import sa.gov.audiorecognition.db.AppDatabase

class PersonRepository(driverFactory: DriverFactory) {
    private val database = AppDatabase(driverFactory.createDriver())
    private val dbQuery = database.appDatabaseQueries

    fun savePerson(name: String, mfccVector: List<Double>, recordedAt: Long) {
        val vectorJson = Json.encodeToString(mfccVector)
        dbQuery.insertPerson(name, vectorJson, recordedAt)
    }

    fun getAllPeople(): List<Person> {
        return dbQuery.selectAllPeople().executeAsList().map {
            Person(
                id = it.id,
                name = it.name,
                mfccVector = Json.decodeFromString(it.mfccVector),
                recordedAt = it.recordedAt
            )
        }
    }

    fun deletePerson(id: Long) {
        dbQuery.deletePerson(id)
    }
}
