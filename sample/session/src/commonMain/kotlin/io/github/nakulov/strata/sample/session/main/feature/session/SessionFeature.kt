package io.github.nakulov.strata.sample.session.main.feature.session

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.session.main.feature.session.model.SessionAction
import io.github.nakulov.strata.sample.session.main.feature.session.model.SessionState
import io.github.nakulov.strata.sample.session.main.feature.session.saving.SessionSaver
import io.github.nakulov.strata.sample.session.main.router.SessionNavigation

// Сессия Activity: вход и выход меняют стек целиком (News → NewStack), ошибка — попап поверх стека.
class SessionFeature :
    Feature<SessionAction, SessionState, SessionAction, SessionNavigation>(
        initialState = SessionState(isSignedIn = false, history = emptyList()),
        actor = SessionActor(),
        reducer = SessionReducer,
        postProcessor = { _, effect ->
            when (effect) {
                is SessionAction.SignIn -> listOf(Reaction.Out(news = SessionNavigation.OpenHome))
                is SessionAction.SignOut -> listOf(Reaction.Out(news = SessionNavigation.OpenLogin))
                is SessionAction.Pay -> listOf(Reaction.Out(SessionNavigation.OpenPayment(orderId = effect.orderId)))
                else -> emptyList()
            }
        },
        saver = SessionSaver(),
    )
