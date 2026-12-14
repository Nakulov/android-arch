package io.github.nakulov.strata.navigation.host

import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import io.github.nakulov.strata.navigation.tree.NavigationState

private const val NOT_IN_CONTAINER = "Запись не в контейнере: хранилище контейнера есть только у шага контейнера"
private const val CONTAINER_NOT_COMPOSED = "Хранилище контейнера не найдено: запись-контейнер ещё не в композиции — "

// Хранилище ViewModel записи-контейнера даёт декоратор Nav3 только в её композиции, а шаг-диалог рисуется без
// оболочки контейнера: хранилище идёт к шагу через хост по id контейнера. Карта не snapshot: пишется и читается в
// композиции, перекомпозицию не вызывает.
internal class ContainerOwners {

    private val ownersById = mutableMapOf<String, ViewModelStoreOwner>()

    fun register(containerId: String, owner: ViewModelStoreOwner) {
        ownersById[containerId] = owner
    }

    fun retainIn(state: NavigationState) {
        val containerIds = state.getAllEntries()
            .filter { entry -> entry.container != null }
            .map { entry -> entry.id }
        ownersById.keys.retainAll(containerIds.toSet())
    }

    // Посредник ищет хранилище при обращении: запись создаётся раньше, чем её контейнер входит в композицию.
    fun createParentOwner(containerId: String?): ViewModelStoreOwner {
        return object : ViewModelStoreOwner {
            override val viewModelStore: ViewModelStore
                get() = requireOwner(containerId).viewModelStore
        }
    }

    private fun requireOwner(containerId: String?): ViewModelStoreOwner {
        val id = checkNotNull(containerId) { NOT_IN_CONTAINER }
        return checkNotNull(ownersById[id]) { CONTAINER_NOT_COMPOSED + id }
    }
}
