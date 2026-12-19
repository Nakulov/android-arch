package io.github.nakulov.strata.sample.tabs.note

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.tabs.note.feature.note.NoteFeature
import io.github.nakulov.strata.sample.tabs.note.router.NoteRouter
import io.github.nakulov.strata.sample.tabs.note.view.NoteActions
import io.github.nakulov.strata.sample.tabs.note.view.NoteView
import io.github.nakulov.strata.sample.tabs.note.view.model.NoteViewState
import io.github.nakulov.strata.sample.tabs.note.viewmodel.NoteViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class NoteScreen :
    StrataScreen<NoteViewState, NoEvents, NoteActions, NoteRouter, NoteViewModel>(
        viewModelClass = NoteViewModel::class,
    ) {

    override val view: StrataView<NoteViewState, NoEvents, NoteActions> = NoteView()

    override fun createViewModel(): NoteViewModel {
        return NoteViewModel(NoteFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): NoteRouter {
        return NoteRouter(navigator, logger)
    }
}
