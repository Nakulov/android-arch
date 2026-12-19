package io.github.nakulov.strata.sample.counter.main.router

import io.github.nakulov.strata.navigation.NavigationResult

// Результат чужого экрана: Router счётчика его не разбирает и пишет предупреждение.
internal data object CounterForeignResult : NavigationResult
