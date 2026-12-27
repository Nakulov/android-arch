package io.github.nakulov.strata.dagger.stack

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner

private const val NO_OWNER =
    "Нет LocalViewModelStoreOwner: вызови rememberStack внутри setContent у Activity или внутри Window"

/**
 * Даёт стек окна, в котором вызвана. Повторный вызов в том же окне возвращает тот же стек.
 *
 * ### Когда
 * Экраны рисует Compose без своей Activity, например окно desktop. В Activity стек берут через
 * [StackFactory.getOrCreate].
 *
 * ### Пример
 * ```
 * val stack = rememberStack(appComponent.getMainStack())
 * val holder = rememberNavigationHolder(stack.screens, start = SearchRoute, logger = logger)
 * StrataNavHost(holder)
 * ```
 *
 * @param factory фабрика стека из компонента приложения
 * @return стек этого окна
 * @throws IllegalStateException если вызвана вне Activity и окна
 */
@Composable
public fun rememberStack(factory: StackFactory<*>): StrataStack {
    val owner = checkNotNull(LocalViewModelStoreOwner.current) { NO_OWNER }
    return factory.getOrCreate(owner)
}
