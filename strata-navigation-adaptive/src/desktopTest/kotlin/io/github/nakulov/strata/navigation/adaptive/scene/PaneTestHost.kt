package io.github.nakulov.strata.navigation.adaptive.scene

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalWindowInfo
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.material3.scene.rememberBottomSheetStrategy

// Хост со стратегиями «список + деталь» и sheet в окне шириной windowWidth dp.
@Composable
internal fun PaneTestHost(holder: NavigationHolder, windowWidth: Int) {
    val windowInfo = remember(windowWidth) { makeWindowInfo(windowWidth) }
    CompositionLocalProvider(LocalWindowInfo provides windowInfo) {
        StrataNavHost(
            holder = holder,
            sceneStrategies = listOf(rememberListDetailStrategy(), rememberBottomSheetStrategy()),
        )
    }
}
