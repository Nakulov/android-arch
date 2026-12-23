package io.github.nakulov.strata.dagger.graph

import io.github.nakulov.strata.dagger.scope.ScreenScope
import javax.inject.Inject

// Общий объект экрана: создан один раз — значит, один и компонент.
@ScreenScope
class ResultsSession
@Inject constructor(
    private val probe: PartsProbe,
) {

    init {
        probe.onCreated(SESSION_PART)
    }

    fun addPart(part: String) {
        probe.onCreated(part)
    }
}
