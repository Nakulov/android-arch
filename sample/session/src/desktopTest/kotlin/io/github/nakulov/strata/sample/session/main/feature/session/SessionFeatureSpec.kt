package io.github.nakulov.strata.sample.session.main.feature.session

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.session.main.feature.session.model.SessionAction
import io.github.nakulov.strata.sample.session.main.feature.session.model.SessionState
import io.github.nakulov.strata.sample.session.main.router.SessionNavigation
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
class SessionFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<SessionNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = SessionFeature()

    withGivens(
        nameFn = { case -> "переход по действию: ${case.arg1}" },
        case(arg1 = SessionAction.SignIn, arg2 = SessionNavigation.OpenHome),
        case(arg1 = SessionAction.SignOut, arg2 = SessionNavigation.OpenLogin),
        case(arg1 = SessionAction.Pay(orderId = 7L), arg2 = SessionNavigation.OpenPayment(orderId = 7L)),
    ) { action, expected ->
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(action)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(expected)) }
            }
        }
    }

    withGivens(
        nameFn = { case -> "состояние после действия: ${case.arg1}" },
        case(
            arg1 = SessionAction.SignIn,
            arg2 = SessionState(isSignedIn = true, history = emptyList()),
        ),
        case(
            arg1 = SessionAction.ShowError(message = ERROR_TEXT),
            arg2 = SessionState(
                isSignedIn = false,
                history = emptyList(),
                error = ERROR_TEXT,
            ),
        ),
        case(
            arg1 = SessionAction.Record(entry = CREATED_ENTRY),
            arg2 = SessionState(isSignedIn = false, history = listOf(CREATED_ENTRY)),
        ),
        case(
            arg1 = SessionAction.Pay(orderId = 7L),
            arg2 = SessionState(isSignedIn = false, history = emptyList()),
        ),
    ) { action, expected ->
        `when` {
            runTest {
                feature.test(this) { _ ->
                    accept(action)
                    advanceUntilIdle()
                }
            }
            then {
                feature.state
                    .value shouldBe expected
            }
        }
    }

    given(name = "вход, затем выход") {
        `when` {
            runTest {
                feature.test(this) { _ ->
                    accept(SessionAction.SignIn)
                    accept(SessionAction.SignOut)
                    advanceUntilIdle()
                }
            }
            then {
                feature.state
                    .value shouldBe SessionState(isSignedIn = false, history = emptyList())
            }
        }
    }

    given(name = "ошибка показана и закрыта") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(SessionAction.ShowError(message = ERROR_TEXT))
                    accept(SessionAction.DismissError)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(emptyList()) }
                feature.state
                    .value shouldBe SessionState(isSignedIn = false, history = emptyList())
            }
        }
    }
})
