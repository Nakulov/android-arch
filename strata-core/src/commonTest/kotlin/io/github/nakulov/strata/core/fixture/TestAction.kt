package io.github.nakulov.strata.core.fixture

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Internal
import io.github.nakulov.strata.core.action.Wish

sealed interface TestAction : Action {

    data class Load(
        val id: Int,
    ) : TestAction, Wish

    data object Fail : TestAction, Wish

    data object Reload : TestAction, Internal

    // Два маркера намеренно: на этом действии проверяется ошибка при отправке.
    @Suppress("SingleActionMarker")
    data object Ambiguous : TestAction, Wish, Internal
}
