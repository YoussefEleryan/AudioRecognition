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
        val context = try {
            appContext
        } catch (e: UninitializedPropertyAccessException) {
            // Fallback for previews or if not initialized yet
            null
        }
        
        return if (context != null) {
            AndroidSqliteDriver(AppDatabase.Schema, context, "app_database.db")
        } else {
            // This is a temporary hack for Previews, might still fail if Schema needs context
            // In a real app, use a proper DI or provide context to DriverFactory
            throw IllegalStateException("Context not initialized. Call DriverFactory.appContext = context")
        }
    }
}
