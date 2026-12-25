package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.navigation3.scene.SceneState
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.rememberSceneState
import io.github.nakulov.strata.navigation.Route

// Декоратор один на хост: Nav3 не пересчитывает сцены по смене декоратора, поэтому оболочки он читает из State при
// отрисовке.
@Composable
internal fun rememberHostSceneState(
    treeEntries: TreeNavEntries,
    sceneStrategies: List<SceneStrategy<Route>>,
    onBackAction: () -> Unit,
): SceneState<Route> {
    val shellsState = rememberUpdatedState(treeEntries.shellsByContentKey)
    val sceneDecorator = remember(shellsState) { createContainerSceneDecorator(shellsState) }
    val sceneStrategy = remember(sceneStrategies) { createSceneStrategy(sceneStrategies) }
    return rememberSceneState(
        entries = treeEntries.visibleEntries,
        sceneStrategies = listOf(sceneStrategy),
        sceneDecoratorStrategies = listOf(sceneDecorator),
        onBack = onBackAction,
    )
}
