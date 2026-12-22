package io.github.nakulov.strata.sample.session.main.feature.session.saving

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.session.main.feature.session.model.SessionState
import io.kotest.core.spec.style.BehaviorSpec

class SessionSaverSpec : BehaviorSpec({
    val saver = SessionSaver()

    shouldReturnTest(
        expected = SessionSaved(isSignedIn = true),
        options = TestOptions(name = "save отдаёт только вход"),
    ) {
        saver.save(
            SessionState(
                isSignedIn = true,
                history = listOf(CREATED_ENTRY),
                error = ERROR_TEXT,
            ),
        )
    }

    shouldReturnTest(
        expected = SessionState(isSignedIn = true, history = emptyList()),
        options = TestOptions(name = "restore берёт сохранённый вход"),
    ) {
        saver.restore(
            initial = SessionState(isSignedIn = false, history = emptyList()),
            saved = SessionSaved(isSignedIn = true),
        )
    }

    // Сохранённое состояние переживает смену версии: смена имени поля потеряла бы вход.
    withJson {
        shouldDecodeTest(resource = SESSION_SAVED_RESOURCE, expected = SessionSaved(isSignedIn = true))
        shouldEncodeTest(value = SessionSaved(isSignedIn = true), resource = SESSION_SAVED_RESOURCE)
    }
})
