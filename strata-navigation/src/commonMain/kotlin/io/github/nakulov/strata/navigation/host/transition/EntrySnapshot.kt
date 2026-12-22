package io.github.nakulov.strata.navigation.host.transition

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.tree.NavigationState

// Запись и дерево, в котором хост её создал. Сцена перехода хранит свои записи, поэтому снимки двух сцен — деревья
// до и после команды, даже если дерево успело измениться посреди анимации.
internal data class EntrySnapshot(
    val state: NavigationState,
    val entryId: String,
) {

    // Путь — от внешнего контейнера к самой записи: контейнер открывают и закрывают целиком, поэтому он важнее шага.
    fun findRouteMissingIn(otherState: NavigationState): Route? {
        val path = state.getContainerPath(entryId) + listOfNotNull(state.findEntry(entryId))
        return path.firstOrNull { entry -> otherState.findEntry(entry.id) == null }
            ?.route
    }
}
