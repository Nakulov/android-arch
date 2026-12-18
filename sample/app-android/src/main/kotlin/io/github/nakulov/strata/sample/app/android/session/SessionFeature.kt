package io.github.nakulov.strata.sample.app.android.session

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction

// Сессия Activity: вход и выход меняют стек целиком (News → NewStack), ошибка — попап поверх стека.
class SessionFeature : Feature<SessionAction, SessionState, SessionAction, SessionNews>(
    initialState = SessionState(isSignedIn = false, history = emptyList()),
    actor = SessionActor(),
    reducer = SessionReducer,
    postProcessor = { _, effect ->
        when (effect) {
            is SessionAction.SignIn -> listOf(Reaction.Out(news = SessionNews.OpenHome))
            is SessionAction.SignOut -> listOf(Reaction.Out(news = SessionNews.OpenLogin))
            is SessionAction.Pay -> listOf(Reaction.Out(SessionNews.OpenPayment(orderId = effect.orderId)))
            else -> emptyList()
        }
    },
    saver = SessionSaver(),
)
