package io.github.nakulov.strata.screen.fixture.viewmodel

import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.view.ViewActions

interface ScreenTestActions : ViewActions {

    fun emit(news: ScreenTestNews)
}
