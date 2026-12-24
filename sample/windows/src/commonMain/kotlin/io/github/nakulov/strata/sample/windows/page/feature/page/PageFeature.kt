package io.github.nakulov.strata.sample.windows.page.feature.page

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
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
    postProcessor = createReactions {
        on<PageAction.OpenNext> { _, state -> out(PageNavigation.OpenPage(number = state.number + 1)) }
    },
)
