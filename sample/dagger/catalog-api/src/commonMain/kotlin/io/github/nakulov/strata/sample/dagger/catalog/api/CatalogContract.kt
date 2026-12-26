package io.github.nakulov.strata.sample.dagger.catalog.api

import io.github.nakulov.strata.navigation.contract.ScreenContract

/** Открытие каталога из другого модуля: сам маршрут — `internal` в `sample:dagger:catalog`. */
fun interface CatalogContract : ScreenContract<Unit>
