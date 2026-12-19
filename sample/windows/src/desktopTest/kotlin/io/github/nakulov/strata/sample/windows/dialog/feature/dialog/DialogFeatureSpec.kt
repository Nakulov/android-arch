package io.github.nakulov.strata.sample.windows.dialog.feature.dialog

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.windows.dialog.feature.dialog.model.DialogAction
import io.github.nakulov.strata.sample.windows.dialog.router.DialogNavigation
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class DialogFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<DialogNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = DialogFeature()

    given(name = "диалог закрыт кнопкой") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(DialogAction.Close)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(DialogNavigation.Closed)) }
            }
        }
    }
})
