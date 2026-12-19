package io.github.nakulov.strata.sample.tabs.page.feature.page.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface PageAction : Action {

    data object Increment : PageAction, Wish

    data object OpenDeeper : PageAction, Wish

    data object OpenNote : PageAction, Wish
}
