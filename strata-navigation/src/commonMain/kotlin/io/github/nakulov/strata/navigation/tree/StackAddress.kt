package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.strata.navigation.Route

// Адрес, а не ссылка на список: дерево неизменяемое, стек по адресу берётся из того дерева, к которому применяется
// шаг команды.
internal sealed interface StackAddress {

    data object Root : StackAddress

    data class Container(
        val containerId: String,
        val startRoute: Route,
    ) : StackAddress
}
