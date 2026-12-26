package io.github.nakulov.strata.dagger.graph.sections

import io.github.nakulov.strata.dagger.container.InjectedContainerScreen
import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.dagger.graph.ResultsSession
import io.github.nakulov.strata.dagger.graph.SCREEN_PART
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataContainerView
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

// Базовый класс всех контейнеров приложения: зависимость приходит от последнего наследника.
open class AppContainerScreen<
    ROUTER : Router<*, NoActions>,
    VM : StrataViewModel<SearchViewState, NoEvents, NoActions, ROUTER>,
    >(
    viewModelClass: KClass<VM>,
    parts: ScreenParts<out StrataContainerView<SearchViewState, NoEvents, NoActions>, VM, ROUTER>,
    session: ResultsSession,
) : InjectedContainerScreen<SearchViewState, NoEvents, NoActions, ROUTER, VM>(viewModelClass, parts) {

    init {
        session.addPart(SCREEN_PART)
    }
}
