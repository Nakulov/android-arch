package io.github.nakulov.strata.sample.dagger.home.main.feature.home.model

import io.github.nakulov.strata.sample.dagger.home.main.router.HomeSection

// Не сохраняется: разделы заданы кодом. Открытого раздела здесь нет — им владеет навигация.
internal data class HomeState(
    val sections: List<HomeSection>,
)
