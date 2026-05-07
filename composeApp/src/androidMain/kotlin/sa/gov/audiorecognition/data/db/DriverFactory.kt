package sa.gov.audiorecognition.data.db

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import sa.gov.audiorecognition.db.AppDatabase

// Note: In a real app, you'd pass context via DI or a singleton.
// For this POC, we'll use a hack or assume it's set.
lateinit var appContext: Context

actual class DriverFactory {
    actual fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(AppDatabase.Schema, appContext, "app_database.db")
    }
}
