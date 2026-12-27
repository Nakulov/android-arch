package io.github.nakulov.strata.dagger.graph.suggestions

import io.github.nakulov.strata.dagger.graph.PartsProbe
import io.github.nakulov.strata.dagger.graph.SESSION_PART
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.github.nakulov.strata.dagger.stack.StackScope
import javax.inject.Inject

// Общий объект стека: один на все его экраны.
@StackScope
class SuggestionsSession
@Inject constructor(
    probe: PartsProbe,
    lifecycle: StackLifecycle,
) {

    init {
        probe.onCreated(SESSION_PART)
        lifecycle.onClose { probe.onReleased(SESSION_PART) }
    }
}
