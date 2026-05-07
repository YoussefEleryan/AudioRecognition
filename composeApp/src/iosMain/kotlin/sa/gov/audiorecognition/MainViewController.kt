package sa.gov.audiorecognition

import androidx.compose.ui.window.ComposeUIViewController
import sa.gov.audiorecognition.data.db.DriverFactory
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController = ComposeUIViewController {
    App(DriverFactory())
}
