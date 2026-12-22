package io.github.nakulov.strata.sample.tabs.page.feature.page.saving

import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageState

const val PAGE_SAVED_RESOURCE = "tabs/page_saved.json"

internal fun makeNewPage(): PageState {
    return makePage(count = 0)
}

internal fun makeCountedPage(): PageState {
    return makePage(count = 2)
}

private fun makePage(count: Int): PageState {
    return PageState(
        title = "Первая",
        depth = 1,
        count = count,
    )
}
