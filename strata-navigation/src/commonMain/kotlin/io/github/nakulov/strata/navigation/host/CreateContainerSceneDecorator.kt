package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.State
import androidx.navigation3.scene.SceneDecoratorStrategy
import io.github.nakulov.strata.navigation.Route

// Сцену записи внутри контейнера оборачивает в оболочки её контейнеров, сцену вне контейнеров отдаёт как есть. Оверлеи
// (диалог) Nav3 сюда не передаёт — они рисуются поверх, без оболочки.
internal fun createContainerSceneDecorator(
    shellsState: State<Map<Any, List<ContainerShell>>>,
): SceneDecoratorStrategy<Route> {
    return SceneDecoratorStrategy { scene ->
        val sceneEntries = scene.entries
        val contentKey = sceneEntries.last()
            .contentKey
        val shellsByContentKey = shellsState.value
        if (shellsByContentKey[contentKey].isNullOrEmpty()) {
            scene
        } else {
            ContainerShellScene(
                scene = scene,
                contentKey = contentKey,
                shellsState = shellsState,
                createdShells = sceneEntries.associate { entry ->
                    entry.contentKey to shellsByContentKey[entry.contentKey].orEmpty()
                },
            )
        }
    }
}
