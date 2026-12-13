package io.github.nakulov.strata.screen.fixture.viewmodel

import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews

interface ScreenTestActions {

    fun emit(news: ScreenTestNews)
}
