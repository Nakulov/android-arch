package io.github.nakulov.strata.navigation.host.saving

import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.saveable.Saver

// Значения rememberSaveable оболочки. При переходе она собрана в двух сценах, и у каждой своя копия: новая начинает
// со значений прежней, сохраняется последняя живая. Живых нет — значения последней ушедшей ждут возвращения.
internal class ShellValues(
    savedValues: Map<String, List<Any?>>,
) {

    companion object {

        val saver: Saver<ShellValues, Map<String, List<Any?>>> = Saver(
            save = { shellValues -> shellValues.getCurrent() },
            restore = { savedValues -> ShellValues(savedValues) },
        )
    }

    private val sceneRegistries = mutableListOf<SaveableStateRegistry>()
    private var lastValues = savedValues

    fun addScene(registry: SaveableStateRegistry) {
        sceneRegistries += registry
    }

    fun removeScene(registry: SaveableStateRegistry) {
        sceneRegistries -= registry
        if (sceneRegistries.isEmpty()) {
            lastValues = registry.performSave()
        }
    }

    fun getCurrent(): Map<String, List<Any?>> {
        return sceneRegistries.lastOrNull()
            ?.performSave()
            ?: lastValues
    }
}
