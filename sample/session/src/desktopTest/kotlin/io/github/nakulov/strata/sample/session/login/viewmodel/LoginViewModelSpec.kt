package io.github.nakulov.strata.sample.session.login.viewmodel

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.sample.session.login.feature.login.LoginFeature
import io.github.nakulov.strata.sample.session.login.view.model.LoginViewState
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.test.runScreenTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class LoginViewModelSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val router = NoNavigationRouter(logger)

    given(name = "экран открыт") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { LoginViewModel(LoginFeature()) },
            ) {
                create()
            }
            then {
                snapshot.viewState shouldBe LoginViewState(isHintShown = false)
            }
        }
    }

    given(name = "пояснение раскрыто") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { LoginViewModel(LoginFeature()) },
            ) {
                create()
                viewModel.actions
                    .toggleHint()
            }
            then {
                snapshot.viewState shouldBe LoginViewState(isHintShown = true)
            }
        }
    }

    given(name = "убийство процесса с раскрытым пояснением") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { LoginViewModel(LoginFeature()) },
            ) {
                create()
                viewModel.actions
                    .toggleHint()
                saveAndRecreate()
            }
            then {
                snapshot.viewState shouldBe LoginViewState(isHintShown = true)
            }
        }
    }
})
