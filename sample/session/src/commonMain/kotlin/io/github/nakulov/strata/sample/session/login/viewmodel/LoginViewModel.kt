package io.github.nakulov.strata.sample.session.login.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.session.login.feature.login.LoginFeature
import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginAction
import io.github.nakulov.strata.sample.session.login.view.LoginActions
import io.github.nakulov.strata.sample.session.login.view.model.LoginViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class LoginViewModel(
    private val feature: LoginFeature,
) : StrataViewModel<LoginViewState, NoEvents, LoginActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    LoginActions {

    override val viewState: StateFlow<LoginViewState> = viewStateOf(feature) { state ->
        LoginViewState(isHintShown = state.isHintShown)
    }

    override val actions: LoginActions
        get() = this

    override fun toggleHint() {
        feature.accept(LoginAction.ToggleHint)
    }
}
