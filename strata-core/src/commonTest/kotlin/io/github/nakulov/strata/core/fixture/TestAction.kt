package io.github.nakulov.strata.core.fixture

import io.github.nakulov.strata.core.Action
import io.github.nakulov.strata.core.Internal
import io.github.nakulov.strata.core.Wish

sealed interface TestAction : Action {

    data class Load(
        val id: Int,
    ) : TestAction, Wish

    data object Fail : TestAction, Wish

    data object Reload : TestAction, Internal

    data object Ambiguous : TestAction, Wish, Internal
}
