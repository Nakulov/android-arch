package io.github.nakulov.strata.sample.session.main.feature.session

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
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
        postProcessor = createReactions {
            on<SessionAction.SignIn> { _, _ -> out(SessionNavigation.OpenHome) }
            on<SessionAction.SignOut> { _, _ -> out(SessionNavigation.OpenLogin) }
            on<SessionAction.Pay> { pay, _ -> out(SessionNavigation.OpenPayment(orderId = pay.orderId)) }
        },
        saver = SessionSaver(),
    )
