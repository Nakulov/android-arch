package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Стек одной вкладки контейнера.
 *
 * @property tab маршрут вкладки
 * @property entries записи стека снизу вверх; первая — корневой экран вкладки
 */
@Serializable
public data class TabStack(
    @SerialName("startRoute")
    public val tab: Route,
    @SerialName("entries")
    public val entries: List<StackEntry>,
)
