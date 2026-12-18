package io.github.nakulov.strata.sample.app.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.adaptive.scene.rememberListDetailStrategy
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.navigation.material3.scene.rememberBottomSheetStrategy
import io.github.nakulov.strata.sample.app.android.navigation.DemoRoute
import io.github.nakulov.strata.sample.app.android.navigation.createDemoScreens

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Каталог примеров — задача #11; пока Activity показывает демо навигации.
        setContent {
            val screens = remember { createDemoScreens() }
            val holder = rememberNavigationHolder(screens, DemoRoute.Home)
            StrataNavHost(
                holder = holder,
                sceneStrategies = listOf(rememberListDetailStrategy(), rememberBottomSheetStrategy()),
            )
        }
    }
}
