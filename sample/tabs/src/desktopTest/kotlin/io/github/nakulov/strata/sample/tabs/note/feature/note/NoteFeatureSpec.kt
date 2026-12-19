package io.github.nakulov.strata.sample.tabs.note.feature.note

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteAction
import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteState
import io.github.nakulov.strata.sample.tabs.note.router.NoteNavigation
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class NoteFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<NoteNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = NoteFeature()

    given(name = "заметку закрыли") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(NoteAction.Close)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(NoteNavigation.Closed)) }
                feature.state
                    .value shouldBe NoteState(text = "Заметка поверх вкладок")
            }
        }
    }
})
