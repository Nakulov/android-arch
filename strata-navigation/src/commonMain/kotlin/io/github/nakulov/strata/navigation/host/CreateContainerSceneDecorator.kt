package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.State
import androidx.navigation3.scene.SceneDecoratorStrategy
import io.github.nakulov.strata.navigation.Route

// Сцену записи вкладки оборачивает в оболочки её контейнеров, сцену вне контейнеров отдаёт как есть. Оверлеи
// (диалог) Nav3 сюда не передаёт — они рисуются поверх, без оболочки.
internal fun createContainerSceneDecorator(
    shellsState: State<Map<Any, List<ContainerShell>>>,
): SceneDecoratorStrategy<Route> {
    return SceneDecoratorStrategy { scene ->
        val contentKey = scene.entries
            .last()
            .contentKey
        val shells = shellsState.value[contentKey]
            .orEmpty()
        if (shells.isEmpty()) {
            scene
        } else {
            ContainerShellScene(
                scene = scene,
                contentKey = contentKey,
                shellsState = shellsState,
                shownShells = shells,
            )
        }
    }
}
