package sa.gov.audiorecognition

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

import sa.gov.audiorecognition.data.db.DriverFactory
import sa.gov.audiorecognition.data.db.appContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        
        appContext = applicationContext

        setContent {
            App(DriverFactory())
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App(DriverFactory())
}