package io.github.nakulov.strata.sample.windows.page.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Страница стека окна; с неё же начинается стек нового окна.
@Serializable
@SerialName("windows_page")
internal data class PageRoute(
    @SerialName("number")
    val number: Int,
) : Route
