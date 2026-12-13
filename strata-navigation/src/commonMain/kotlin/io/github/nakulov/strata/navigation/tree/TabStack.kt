package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Стек вкладки [tab] записи-контейнера; первая запись — корень вкладки. */
@Serializable
public data class TabStack(
    @SerialName("tab")
    public val tab: Route,
    @SerialName("entries")
    public val entries: List<StackEntry>,
)
