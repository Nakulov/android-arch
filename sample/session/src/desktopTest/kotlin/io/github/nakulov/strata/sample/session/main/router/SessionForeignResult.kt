package io.github.nakulov.strata.sample.session.main.router

import io.github.nakulov.strata.navigation.NavigationResult

// Результат чужого экрана: Router сессии его не разбирает и пишет предупреждение.
internal data object SessionForeignResult : NavigationResult
