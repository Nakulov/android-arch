package io.github.nakulov.strata.screen.fixture.viewmodel

import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

interface ScreenTestEvents {

    fun onCreate(count: Int)

    fun onVisible(reason: VisibilityReason)

    fun onHidden(reason: VisibilityReason)
}
