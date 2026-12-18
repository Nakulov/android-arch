package io.github.nakulov.strata.screen.test.fixture.viewmodel

import io.github.nakulov.strata.screen.test.fixture.feature.SampleNews
import io.github.nakulov.strata.screen.view.ViewActions

interface SampleActions : ViewActions {

    fun count(value: Int)

    fun emit(news: SampleNews)
}
