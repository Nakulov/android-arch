package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Один стек контейнера.
 *
 * @property startRoute маршрут, с которым стек создан. По нему стек называют и выбирают, даже если первый экран
 * заменён командой `Replace`
 * @property entries записи стека снизу вверх; первая — первый экран стека
 */
@Serializable
public data class ContainerStack(
    @SerialName("startRoute")
    public val startRoute: Route,
    @SerialName("entries")
    public val entries: List<StackEntry>,
)
