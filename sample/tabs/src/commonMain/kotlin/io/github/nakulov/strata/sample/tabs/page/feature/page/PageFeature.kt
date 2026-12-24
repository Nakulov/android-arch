package io.github.nakulov.strata.sample.tabs.page.feature.page

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageAction
import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageState
import io.github.nakulov.strata.sample.tabs.page.feature.page.saving.PageSaver
import io.github.nakulov.strata.sample.tabs.page.router.PageNavigation

// Фича страницы: счёт сохраняется, глубину следующей страницы считает она, а не Router.
internal class PageFeature(
    title: String,
    depth: Int,
) : Feature<PageAction, PageState, PageAction, PageNavigation>(
    initialState = PageState(
        title = title,
        depth = depth,
        count = 0,
    ),
    actor = PageActor(),
    reducer = PageReducer,
    postProcessor = createReactions {
        on<PageAction.OpenDeeper> { _, state -> out(createOpenDeeper(state)) }
        on<PageAction.OpenNote> { _, _ -> out(PageNavigation.OpenNote) }
    },
    saver = PageSaver(),
)

private fun createOpenDeeper(state: PageState): PageNavigation {
    return PageNavigation.OpenPage(title = state.title, depth = state.depth + 1)
}
