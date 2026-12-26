package io.github.nakulov.strata.dagger.graph.sections

import io.github.nakulov.strata.dagger.graph.ResultsRouter
import io.github.nakulov.strata.dagger.graph.ResultsSession
import io.github.nakulov.strata.dagger.graph.overview.OverviewView
import io.github.nakulov.strata.dagger.graph.overview.OverviewViewModel
import io.github.nakulov.strata.dagger.screen.ScreenParts
import javax.inject.Inject

class SectionsScreen
@Inject constructor(
    parts: ScreenParts<OverviewView, OverviewViewModel, ResultsRouter>,
    session: ResultsSession,
) : AppContainerScreen<ResultsRouter, OverviewViewModel>(
    OverviewViewModel::class,
    parts,
    session,
)
