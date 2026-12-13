package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay

// Исключение KT-TEST-6: хост прототипа собирает Navigation 3 так же, как StrataNavHost, — ключ записи — имя,
// contentKey — id; без этой обвязки поведение библиотеки не проверить.
@Composable
fun ContractHost(backStack: List<ContractKey>, events: ContractEvents) {
    val entries = rememberDecoratedNavEntries(
        entries = backStack.map { key ->
            NavEntry(
                key = key.name,
                contentKey = key.id,
                metadata = key.metadata,
            ) { _ -> ContractScreen(key, events) }
        },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
    )
    NavDisplay(
        entries,
        sceneStrategies = listOf(DialogSceneStrategy()),
        onBack = { events.onBack() },
    )
}
