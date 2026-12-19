package io.github.nakulov.strata.sample.tabs.page.feature.page

import io.github.nakulov.strata.core.Reducer
import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageAction
import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageState

internal object PageReducer : Reducer<PageState, PageAction> {

    override fun reduce(state: PageState, effect: PageAction): PageState {
        return when (effect) {
            is PageAction.Increment -> state.copy(count = state.count + 1)
            is PageAction.OpenDeeper -> state
            is PageAction.OpenNote -> state
        }
    }
}
