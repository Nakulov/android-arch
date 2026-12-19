package io.github.nakulov.strata.sample.tabs.page.feature.page

import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageState
import io.github.nakulov.strata.sample.tabs.page.router.PageNavigation

const val PAGE_TITLE = "Первая"
const val PAGE_DEPTH = 2

internal fun makeOpenedPage(): PageState {
    return makePage(count = 0)
}

internal fun makeIncrementedPage(): PageState {
    return makePage(count = 1)
}

internal fun makeDeeperAndNoteNews(): List<PageNavigation> {
    return listOf(PageNavigation.OpenPage(title = PAGE_TITLE, depth = 3), PageNavigation.OpenNote)
}

private fun makePage(count: Int): PageState {
    return PageState(
        title = PAGE_TITLE,
        depth = PAGE_DEPTH,
        count = count,
    )
}
