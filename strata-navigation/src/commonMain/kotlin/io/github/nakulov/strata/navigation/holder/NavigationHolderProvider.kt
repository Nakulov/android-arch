package io.github.nakulov.strata.navigation.holder

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.log.createPlatformLogger
import io.github.nakulov.strata.navigation.screen.Screens

/**
 * Держатель дерева навигации владельца [owner] — Activity или окна: переживает поворот, дерево — убийство процесса.
 * Владелец даёт и `SavedStateRegistry` (`HasDefaultViewModelProviderFactory` с `SavedStateRegistryOwner`), иначе
 * `createSavedStateHandle` бросит исключение — голый `ViewModelStoreOwner` не подходит. [screens] нужны всегда —
 * по ним проверяются переходы и читается сохранённое дерево; [start] — только при первом создании, при
 * восстановлении берётся сохранённое дерево; [logger] — куда держатель пишет предупреждения, по умолчанию —
 * лог платформы. Вне композиции — для ссылок в `onNewIntent` и уведомлений; в композиции — `rememberNavigationHolder`.
 */
public fun navigationHolder(
    owner: ViewModelStoreOwner,
    screens: Screens,
    start: Route,
    logger: StrataNavigationLogger = createPlatformLogger(),
): NavigationHolder {
    val factory = viewModelFactory {
        initializer {
            NavigationHolderViewModel(
                handle = createSavedStateHandle(),
                screens = screens,
                start = start,
                logger = logger,
            )
        }
    }
    return ViewModelProvider.create(owner, factory)
        .get(NavigationHolderViewModel::class)
        .holder
}
