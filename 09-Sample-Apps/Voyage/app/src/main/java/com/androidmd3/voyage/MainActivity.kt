package com.androidmd3.voyage

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.androidmd3.voyage.data.ServiceLocator
import com.androidmd3.voyage.ui.VoyageApp
import com.androidmd3.voyage.ui.theme.VoyageTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val settingsRepository = ServiceLocator.settings(this)
        val tripRepository = ServiceLocator.trips(this)

        setContent {
            val settings by settingsRepository.settings.collectAsStateWithLifecycle()

            // 设置里的「模拟加载失败」变化时，让仓库重新走一遍加载流程。
            LaunchedEffect(settings.simulateFailure) {
                tripRepository.setSimulateFailure(settings.simulateFailure)
            }

            VoyageTheme(
                themeMode = settings.themeMode,
                dynamicColor = settings.dynamicColor,
                expressiveMotion = settings.expressiveMotion,
            ) {
                VoyageApp(
                    settings = settings,
                    onThemeModeChange = settingsRepository::setThemeMode,
                    onDynamicColorChange = settingsRepository::setDynamicColor,
                    onExpressiveMotionChange = settingsRepository::setExpressiveMotion,
                    onSimulateFailureChange = settingsRepository::setSimulateFailure,
                    onResetData = tripRepository::resetToSample,
                )
            }
        }
    }
}
