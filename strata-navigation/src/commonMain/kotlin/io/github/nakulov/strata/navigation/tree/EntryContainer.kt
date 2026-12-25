package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private const val UNKNOWN_STACK = "Вкладки нет в контейнере: "

/**
 * Стеки контейнера: экрана, внутри которого открываются другие экраны.
 *
 * @property stacks стеки по порядку; первый — стартовый
 * @property activeStack маршрут, с которым создан показанный стек
 */
@Serializable
public data class EntryContainer(
    @SerialName("stacks")
    public val stacks: List<ContainerStack>,
    @SerialName("activeStack")
    public val activeStack: Route,
) {

    internal fun requireStack(startRoute: Route): ContainerStack {
        val found = stacks.firstOrNull { stack -> stack.startRoute == startRoute }
        return requireNotNull(found) { UNKNOWN_STACK + startRoute }
    }

    internal fun getActiveEntries(): List<StackEntry> {
        return requireStack(activeStack)
            .entries
    }

    internal fun withStackEntries(startRoute: Route, entries: List<StackEntry>): EntryContainer {
        requireStack(startRoute)
        return copy(
            stacks = stacks.map { stack ->
                if (stack.startRoute == startRoute) {
                    stack.copy(entries = entries)
                } else {
                    stack
                }
            },
        )
    }
}
