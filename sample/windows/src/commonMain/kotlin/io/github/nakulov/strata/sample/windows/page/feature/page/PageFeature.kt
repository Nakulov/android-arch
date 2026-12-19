package io.github.nakulov.strata.sample.windows.page.feature.page

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.windows.page.feature.page.model.PageAction
import io.github.nakulov.strata.sample.windows.page.feature.page.model.PageState
import io.github.nakulov.strata.sample.windows.page.router.PageNavigation

// Номер следующей страницы считает фича: Router только открывает то, что ему сказали.
internal class PageFeature(
    number: Int,
) : Feature<PageAction, PageState, PageAction, PageNavigation>(
    initialState = PageState(number = number),
    actor = PageActor(),
    reducer = { state, _ -> state },
    postProcessor = { state, effect ->
        when (effect) {
            is PageAction.OpenNext -> listOf(Reaction.Out(news = PageNavigation.OpenPage(number = state.number + 1)))
        }
    },
)
