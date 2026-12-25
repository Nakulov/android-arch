package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.navigation3.scene.NavigationBackHandler
import androidx.navigation3.scene.SceneInfo
import androidx.navigation3.scene.SceneState
import androidx.navigation3.scene.rememberNavigationEventState
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.NavigationEventState
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.tree.NavigationState

// Подключает «назад» хоста и отдаёт состояние жеста для NavDisplay. Сильнее тот обработчик, который добавлен позже,
// поэтому порядок важен: обработчик Nav3, за ним — без предпросмотра, а обработчики экранов NavDisplay добавит после.
@Composable
internal fun rememberHostBackState(
    holder: NavigationHolder,
    state: NavigationState,
    sceneState: SceneState<Route>,
): NavigationEventState<SceneInfo<Route>> {
    val sceneEventState = rememberNavigationEventState(sceneState)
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
    return sceneEventState
}
