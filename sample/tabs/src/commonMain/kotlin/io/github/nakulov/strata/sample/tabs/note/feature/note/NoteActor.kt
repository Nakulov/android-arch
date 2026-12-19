package io.github.nakulov.strata.sample.tabs.note.feature.note

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteAction
import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteState
import kotlinx.coroutines.flow.flowOf

// Пример без загрузки: Effect — само действие.
internal class NoteActor : Actor<NoteAction, NoteState, NoteAction>() {

    init {
        on<NoteAction.Close>(Strategy.Sequential, errorFunction = { _ -> null }) { action, _ -> flowOf(action) }
    }
}
