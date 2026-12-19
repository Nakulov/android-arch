package io.github.nakulov.strata.sample.tabs.note.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Имя — с префиксом модуля: Screens приложения держит маршруты всех примеров.
@Serializable
@SerialName("tabs_note")
internal data object NoteRoute : Route
