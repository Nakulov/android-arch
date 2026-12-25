package user.history.main

import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import user.history.main.viewmodel.HistoryViewModel
import user.shared.PlainView
import user.shared.PlainViewState
import javax.inject.Inject

internal class HistoryScreen
@Inject constructor(
    parts: ScreenParts<PlainView, HistoryViewModel, NoNavigationRouter>,
) : InjectedScreen<PlainViewState, NoEvents, NoActions, NoNavigationRouter, HistoryViewModel>(
    HistoryViewModel::class,
    parts,
)
