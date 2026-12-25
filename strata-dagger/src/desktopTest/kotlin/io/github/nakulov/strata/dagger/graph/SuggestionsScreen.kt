package io.github.nakulov.strata.dagger.graph

import io.github.nakulov.strata.dagger.screen.ScreenParts
import javax.inject.Inject

class SuggestionsScreen
@Inject constructor(
    parts: ScreenParts<ResultsView, ResultsViewModel, ResultsRouter>,
    session: ResultsSession,
) : ListScreen<ResultsViewModel>(
    ResultsViewModel::class,
    parts,
    session,
)
