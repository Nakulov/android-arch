package io.github.nakulov.strata.sample.windows.page.feature.page.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface PageAction : Action {

    data object OpenNext : PageAction, Wish
}
