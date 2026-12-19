package io.github.nakulov.strata.sample.tabs.note.feature.note

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteAction
import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteState

// Пример без загрузки: Effect — само действие.
internal class NoteActor : Actor<NoteAction, NoteState, NoteAction>() {

    init {
        handle<NoteAction.Close>(PassThroughHandler())
    }
}
