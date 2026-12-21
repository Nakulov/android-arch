package io.github.nakulov.strata.navigation.host.saving

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.snapshots.Snapshot
import androidx.savedstate.compose.LocalSavedStateRegistryOwner

// Оболочка контейнера в одной сцене: со своей копией значений rememberSaveable и общим на обе сцены хранилищем записи.
// movableContentOf — ради ключей: rememberSaveable берёт ключ из места в композиции, а NavDisplay добавляет к нему
// класс и ключ сцены, и новая сцена не нашла бы значений прежней. Внутри movableContentOf отсчёт ключей начинается
// заново, и в обеих сценах они равны.
@Composable
internal fun SavedShell(state: ContainerState, contentAction: @Composable () -> Unit) {
    // Без наблюдения: копия снимается один раз, следить за состоянием прежней сцены новой незачем.
    val sceneRegistry = remember(state) { Snapshot.withoutReadObservation { state.createSceneRegistry() } }
    val shell = remember { movableContentOf<@Composable () -> Unit> { shellAction -> shellAction() } }
    CompositionLocalProvider(
        LocalSaveableStateRegistry provides sceneRegistry,
        LocalSavedStateRegistryOwner provides state.registryOwner,
    ) {
        shell(contentAction)
    }
    // После содержимого: onDispose идут в обратном порядке, и значения снимаются до ухода rememberSaveable оболочки.
    DisposableEffect(sceneRegistry) {
        state.shellValues.addScene(sceneRegistry)
        onDispose { state.shellValues.removeScene(sceneRegistry) }
    }
}
