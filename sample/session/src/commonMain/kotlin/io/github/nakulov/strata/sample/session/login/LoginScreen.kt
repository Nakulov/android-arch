package io.github.nakulov.strata.sample.session.login

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.session.login.feature.login.LoginFeature
import io.github.nakulov.strata.sample.session.login.view.LoginActions
import io.github.nakulov.strata.sample.session.login.view.LoginView
import io.github.nakulov.strata.sample.session.login.view.model.LoginViewState
import io.github.nakulov.strata.sample.session.login.viewmodel.LoginViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.StrataView

internal class LoginScreen :
    StrataScreen<LoginViewState, NoEvents, LoginActions, NoNavigationRouter, LoginViewModel>(
        viewModelClass = LoginViewModel::class,
    ) {

    override val view: StrataView<LoginViewState, NoEvents, LoginActions> = LoginView()

    override fun createViewModel(): LoginViewModel {
        return LoginViewModel(LoginFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): NoNavigationRouter {
        return NoNavigationRouter(logger)
    }
}
