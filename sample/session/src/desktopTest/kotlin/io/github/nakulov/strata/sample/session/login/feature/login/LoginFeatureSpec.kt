package io.github.nakulov.strata.sample.session.login.feature.login

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginAction
import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginState
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class LoginFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val feature = LoginFeature()

    given(name = "пояснение раскрыто") {
        `when` {
            runTest {
                feature.test(this) { _ ->
                    accept(LoginAction.ToggleHint)
                    advanceUntilIdle()
                }
            }
            then {
                feature.state
                    .value shouldBe LoginState(isHintShown = true)
            }
        }
    }

    given(name = "пояснение раскрыто и спрятано") {
        `when` {
            runTest {
                feature.test(this) { _ ->
                    accept(LoginAction.ToggleHint)
                    accept(LoginAction.ToggleHint)
                    advanceUntilIdle()
                }
            }
            then {
                feature.state
                    .value shouldBe LoginState(isHintShown = false)
            }
        }
    }
})
