package io.github.nakulov.strata.screen.test.fixture.viewmodel

import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

interface SampleEvents {

    fun onCreate(count: Int)

    fun onVisible(reason: VisibilityReason)

    fun onHidden(reason: VisibilityReason)
}
