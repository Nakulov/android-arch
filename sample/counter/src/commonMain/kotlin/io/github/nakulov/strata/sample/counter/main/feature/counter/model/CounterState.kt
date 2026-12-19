package io.github.nakulov.strata.sample.counter.main.feature.counter.model

internal data class CounterState(
    val count: Int,
    val visibilityLog: List<String>,
)
