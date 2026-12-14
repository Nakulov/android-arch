package io.github.nakulov.strata.screen.test.fixture.feature

import io.github.nakulov.strata.core.saving.Saver
import kotlinx.serialization.serializer

class SampleSaver : Saver<Int, SampleSaved>(serializer<SampleSaved>()) {

    override fun save(state: Int): SampleSaved {
        return SampleSaved(count = state)
    }

    override fun restore(initial: Int, saved: SampleSaved): Int {
        return saved.count
    }
}
