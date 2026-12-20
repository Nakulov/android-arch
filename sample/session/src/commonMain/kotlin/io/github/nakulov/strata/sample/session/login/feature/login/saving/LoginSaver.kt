package io.github.nakulov.strata.sample.session.login.feature.login.saving

import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginState
import kotlinx.serialization.serializer

// Раскрытие выбрал пользователь: после убийства процесса экран такой, каким его оставили.
internal class LoginSaver : Saver<LoginState, LoginSaved>(serializer<LoginSaved>()) {

    override fun save(state: LoginState): LoginSaved {
        return LoginSaved(isHintShown = state.isHintShown)
    }

    override fun restore(initial: LoginState, saved: LoginSaved): LoginState {
        return initial.copy(isHintShown = saved.isHintShown)
    }
}
