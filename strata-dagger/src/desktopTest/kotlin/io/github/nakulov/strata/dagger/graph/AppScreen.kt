package io.github.nakulov.strata.dagger.graph

import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

// Базовый класс всех экранов приложения: зависимость приходит от последнего наследника.
open class AppScreen<
    ROUTER : Router<*, NoActions>,
    VM : StrataViewModel<SearchViewState, NoEvents, NoActions, ROUTER>,
    >(
    viewModelClass: KClass<VM>,
    parts: ScreenParts<out StrataView<SearchViewState, NoEvents, NoActions>, VM, ROUTER>,
    session: ResultsSession,
) : InjectedScreen<SearchViewState, NoEvents, NoActions, ROUTER, VM>(viewModelClass, parts) {

    init {
        session.addPart(SCREEN_PART)
    }
}
