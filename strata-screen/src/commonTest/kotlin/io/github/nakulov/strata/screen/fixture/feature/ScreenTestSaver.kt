package io.github.nakulov.strata.screen.fixture.feature

import io.github.nakulov.strata.core.saving.Saver
import kotlinx.serialization.serializer

class ScreenTestSaver : Saver<Int, ScreenTestSaved>(serializer<ScreenTestSaved>()) {

    override fun save(state: Int): ScreenTestSaved {
        return ScreenTestSaved(count = state)
    }

    override fun restore(initial: Int, saved: ScreenTestSaved): Int {
        return saved.count
    }
}
