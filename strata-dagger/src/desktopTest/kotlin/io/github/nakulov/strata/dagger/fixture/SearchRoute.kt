package io.github.nakulov.strata.dagger.fixture

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Без @Serializable: родитель не корень сериализации — Screens сохраняет маршруты полиморфно по классам экранов.
sealed interface SearchRoute : Route {

    @Serializable
    @SerialName("home")
    data object Home : SearchRoute

    // Контейнер.
    @Serializable
    @SerialName("overview")
    data object Overview : SearchRoute

    // Контейнер со своим классом.
    @Serializable
    @SerialName("sections")
    data object Sections : SearchRoute

    // Экран, которому нужны данные контейнера Overview.
    @Serializable
    @SerialName("summary")
    data object Summary : SearchRoute

    // Экран, которому нужны данные контейнера, а такого контейнера нет.
    @Serializable
    @SerialName("lost")
    data object Lost : SearchRoute

    // Экрана у маршрута нет ни в одном стеке.
    @Serializable
    @SerialName("undeclared")
    data object Undeclared : SearchRoute

    @Serializable
    @SerialName("results")
    data class Results(
        @SerialName("query")
        val query: String,
    ) : SearchRoute

    @Serializable
    @SerialName("suggestions")
    data class Suggestions(
        @SerialName("query")
        val query: String,
    ) : SearchRoute
}
