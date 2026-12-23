package io.github.nakulov.strata.dagger.scope

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi

private const val COMPONENT_KEY_PREFIX = "strata.dagger.component."

/**
 * Создаёт экран из компонента Dagger и хранит компонент, пока экран есть в стеке.
 *
 * ### Как работает
 * Компонент лежит рядом с ViewModel экрана. Поворот его не пересоздаёт. Сам экран вместе с View создаётся заново при
 * каждом появлении в композиции.
 *
 * ### Пример
 * ```
 * rememberInjectedScreen(
 *     key = "com.example.search.searchEntry",
 *     componentSupplier = { components.create() },
 *     screenFunction = { component -> plainScreen(SearchViewModel::class, component.parts()) },
 * ).Content()
 * ```
 *
 * @param COMPONENT компонент Dagger экрана
 * @param SCREEN экран
 * @param key полное имя объявления экрана: по нему компонент находят в хранилище
 * @param componentSupplier создаёт компонент; вызывается один раз, пока экран есть в стеке
 * @param screenFunction создаёт экран из компонента
 * @return экран; один и тот же, пока он в композиции
 */
@StrataDaggerGeneratedApi
@Composable
public fun <COMPONENT : Any, SCREEN : Any> rememberInjectedScreen(
    key: String,
    componentSupplier: () -> COMPONENT,
    screenFunction: (COMPONENT) -> SCREEN,
): SCREEN {
    val holder = viewModel(key = COMPONENT_KEY_PREFIX + key) { ComponentHolder(componentSupplier()) }
    return remember(holder) { screenFunction(holder.component) }
}
