package io.github.nakulov.strata.dagger.graph

import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

// Второй уровень: базовый класс экранов со списком.
open class ListScreen<VM : StrataViewModel<SearchViewState, NoEvents, NoActions, ResultsRouter>>(
    viewModelClass: KClass<VM>,
    parts: ScreenParts<ResultsView, VM, ResultsRouter>,
    session: ResultsSession,
) : AppScreen<ResultsRouter, VM>(
    viewModelClass,
    parts,
    session,
)
