package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private const val UNKNOWN_TAB = "Вкладки нет в контейнере: "

/**
 * Вкладки контейнера: экрана, внутри которого открываются другие экраны. У каждой вкладки свой стек.
 *
 * @property tabs стеки вкладок по порядку; первая вкладка — стартовая
 * @property activeTab маршрут вкладки, которая показана
 */
@Serializable
public data class EntryContainer(
    @SerialName("stacks")
    public val tabs: List<TabStack>,
    @SerialName("activeStack")
    public val activeTab: Route,
) {

    internal fun requireTab(tab: Route): TabStack {
        return requireNotNull(tabs.firstOrNull { stack -> stack.tab == tab }) { UNKNOWN_TAB + tab }
    }

    internal fun getActiveEntries(): List<StackEntry> {
        return requireTab(activeTab)
            .entries
    }

    internal fun withTabEntries(tab: Route, entries: List<StackEntry>): EntryContainer {
        requireTab(tab)
        return copy(
            tabs = tabs.map { stack ->
                if (stack.tab == tab) {
                    stack.copy(entries = entries)
                } else {
                    stack
                }
            },
        )
    }
}
