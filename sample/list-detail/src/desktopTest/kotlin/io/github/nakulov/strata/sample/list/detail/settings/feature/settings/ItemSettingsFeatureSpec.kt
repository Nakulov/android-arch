package io.github.nakulov.strata.sample.list.detail.settings.feature.settings

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.model.ItemSettingsAction
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.model.ItemSettingsState
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsNavigation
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
class ItemSettingsFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<ItemSettingsNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = ItemSettingsFeature()

    given(name = "настройки закрыли") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(ItemSettingsAction.Close)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(ItemSettingsNavigation.Closed)) }
                feature.state
                    .value shouldBe ItemSettingsState(title = "Настройки поверх элемента")
            }
        }
    }
})
