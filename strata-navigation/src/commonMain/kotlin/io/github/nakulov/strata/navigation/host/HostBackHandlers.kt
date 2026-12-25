package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.navigation3.scene.NavigationBackHandler
import androidx.navigation3.scene.SceneInfo
import androidx.navigation3.scene.SceneState
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.NavigationEventState
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.tree.NavigationState

// Сильнее тот обработчик, который добавлен позже, поэтому порядок важен: обработчик Nav3, за ним — без предпросмотра,
// а обработчики экранов NavDisplay добавит после. Вызывается до NavDisplay.
@Composable
internal fun HostBackHandlers(
    holder: NavigationHolder,
    state: NavigationState,
    sceneState: SceneState<Route>,
    sceneEventState: NavigationEventState<SceneInfo<Route>>,
) {
    NavigationBackHandler(
        sceneState,
        sceneEventState,
        onBackCompleted = { holder.back() },
    )
    // Жест Nav3 показал бы предыдущую видимую запись, а «назад» откроет другую.
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = holder.isBackWithoutPreview(state),
        onBackCompleted = { holder.back() },
    )
}
