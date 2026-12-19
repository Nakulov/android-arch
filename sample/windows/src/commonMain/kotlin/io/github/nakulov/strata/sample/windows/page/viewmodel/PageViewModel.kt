package io.github.nakulov.strata.sample.windows.page.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.sample.windows.page.feature.page.PageFeature
import io.github.nakulov.strata.sample.windows.page.feature.page.model.PageAction
import io.github.nakulov.strata.sample.windows.page.router.PageRouter
import io.github.nakulov.strata.sample.windows.page.view.PageActions
import io.github.nakulov.strata.sample.windows.page.view.model.PageViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

private const val CLEARED_PREFIX = "Очищена ViewModel страницы "

// Очистка видна в логе: по ней вручную проверяется, что закрытое окно освобождает ViewModel своих экранов.
internal class PageViewModel(
    private val number: Int,
    private val feature: PageFeature,
    private val logger: StrataNavigationLogger,
) : StrataViewModel<PageViewState, NoEvents, PageActions, PageRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    PageActions {

    override val viewState: StateFlow<PageViewState> = viewStateOf(feature) { state ->
        PageViewState(number = state.number)
    }

    override val actions: PageActions
        get() = this

    override fun openNext() {
        feature.accept(PageAction.OpenNext)
    }

    override fun onCleared() {
        logger.warn(CLEARED_PREFIX + number)
    }
}
