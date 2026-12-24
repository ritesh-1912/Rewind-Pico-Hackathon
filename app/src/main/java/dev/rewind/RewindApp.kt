package dev.rewind

import android.app.Application
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.launch
import com.pico.spatial.ui.platform.stub.SpatialLaunchActivity

class LaunchActivity : SpatialLaunchActivity()

class RewindApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val store = PositionStore(noBackupFilesDir)
        launch {
            DefaultWindowContainer {
                PicoTheme { Workspace(store) }
            }
        }
    }
}
