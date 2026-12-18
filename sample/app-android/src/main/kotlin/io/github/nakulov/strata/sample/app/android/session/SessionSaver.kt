package io.github.nakulov.strata.sample.app.android.session

import io.github.nakulov.strata.core.saving.Saver
import kotlinx.serialization.serializer

// Журнал и ошибка не сохраняются: после убийства процесса — только вход; дерево стека хранит держатель.
class SessionSaver : Saver<SessionState, SessionSaved>(serializer<SessionSaved>()) {

    override fun save(state: SessionState): SessionSaved {
        return SessionSaved(isSignedIn = state.isSignedIn)
    }

    override fun restore(initial: SessionState, saved: SessionSaved): SessionState {
        return initial.copy(isSignedIn = saved.isSignedIn)
    }
}
