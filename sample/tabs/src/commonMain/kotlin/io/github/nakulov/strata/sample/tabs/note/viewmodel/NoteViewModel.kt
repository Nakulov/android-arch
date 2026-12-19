package io.github.nakulov.strata.sample.tabs.note.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.tabs.note.feature.note.NoteFeature
import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteAction
import io.github.nakulov.strata.sample.tabs.note.router.NoteRouter
import io.github.nakulov.strata.sample.tabs.note.view.NoteActions
import io.github.nakulov.strata.sample.tabs.note.view.model.NoteViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class NoteViewModel(
    private val feature: NoteFeature,
) : StrataViewModel<NoteViewState, NoEvents, NoteActions, NoteRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    NoteActions {

    override val viewState: StateFlow<NoteViewState> = viewStateOf(feature) { state ->
        NoteViewState(text = state.text)
    }

    override val actions: NoteActions
        get() = this

    override fun close() {
        feature.accept(NoteAction.Close)
    }
}
