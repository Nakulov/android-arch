package io.github.nakulov.strata.sample.session.login.feature.login

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginAction
import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginState
import io.github.nakulov.strata.sample.session.login.feature.login.saving.LoginSaver
import io.github.nakulov.strata.screen.news.NoNavigation

// Фича входа: раскрывает и прячет пояснение. Переходов нет — «Войти» нажимают на панели сессии.
internal class LoginFeature :
    Feature<LoginAction, LoginState, LoginAction, NoNavigation>(
        initialState = LoginState(),
        actor = LoginActor(),
        reducer = { state, effect ->
            when (effect) {
                is LoginAction.ToggleHint -> state.copy(isHintShown = !state.isHintShown)
            }
        },
        saver = LoginSaver(),
    )
