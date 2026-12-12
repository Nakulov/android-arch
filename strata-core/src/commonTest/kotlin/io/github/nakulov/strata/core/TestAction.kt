package io.github.nakulov.strata.core

sealed interface TestAction : Action {

    data class Load(
        val id: Int,
    ) : TestAction,
        Wish

    data object Fail :
        TestAction,
        Wish

    data object Reload :
        TestAction,
        Internal

    data object Ambiguous :
        TestAction,
        Wish,
        Internal
}
