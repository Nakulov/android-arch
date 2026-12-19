package io.github.nakulov.strata.screen.fixture.viewmodel

import io.github.nakulov.strata.screen.news.ScreenNews
import io.github.nakulov.strata.screen.view.ViewActions

interface ScreenTestActions : ViewActions {

    fun emit(news: ScreenNews)
}
