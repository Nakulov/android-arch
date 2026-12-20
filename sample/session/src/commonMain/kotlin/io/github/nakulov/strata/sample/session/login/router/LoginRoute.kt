package io.github.nakulov.strata.sample.session.login.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут входа: с него приложение начинает работу, на него возвращает выход из сессии. */
@Serializable
@SerialName("login")
data object LoginRoute : Route
