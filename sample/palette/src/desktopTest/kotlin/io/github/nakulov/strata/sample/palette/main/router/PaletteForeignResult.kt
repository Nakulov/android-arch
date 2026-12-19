package io.github.nakulov.strata.sample.palette.main.router

import io.github.nakulov.strata.navigation.NavigationResult

// Результат чужого экрана: Router палитры его не разбирает и пишет предупреждение.
internal data object PaletteForeignResult : NavigationResult
