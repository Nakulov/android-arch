package io.github.nakulov.strata.sample.tabs.note.feature.note

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteAction
import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteState
import io.github.nakulov.strata.sample.tabs.note.router.NoteNavigation

private const val NOTE = "Заметка поверх вкладок"

// Фича заметки: закрытие — News в Router. О том, что экран показан диалогом, фича не знает.
internal class NoteFeature :
    Feature<NoteAction, NoteState, NoteAction, NoteNavigation>(
        initialState = NoteState(text = NOTE),
        actor = NoteActor(),
        reducer = { state, _ -> state },
        postProcessor = { _, effect ->
            when (effect) {
                is NoteAction.Close -> listOf(Reaction.Out(news = NoteNavigation.Closed))
            }
        },
    )
