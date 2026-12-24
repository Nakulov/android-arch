package io.github.nakulov.strata.core.fixture

sealed interface TestEffect {

    data class Loaded(
        val id: Int,
    ) : TestEffect

    data object Ignored : TestEffect

    data object Skipped : TestEffect

    sealed interface Failed : TestEffect {

        data object Network : Failed
    }
}
