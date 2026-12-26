package io.github.nakulov.strata.dagger.graph.overview

import io.github.nakulov.strata.navigation.contract.ScreenContract

// Вход — запрос. Маршрут результатов контейнер узнаёт только отсюда, как из чужого модуля.
fun interface ResultsContract : ScreenContract<String>
