package io.github.nakulov.strata.core.actor

import io.github.nakulov.strata.core.action.Action
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

internal class HandlerRunner<ACTION : Action, A : ACTION, STATE, EFFECT : Any>(
    private val handler: Handler<A, STATE, EFFECT>,
    private val castFunction: (ACTION) -> A,
    private val scope: CoroutineScope,
    private val effectConsumer: (EFFECT) -> Unit,
) {

    private val sequentialQueue = Channel<Pair<A, STATE>>(Channel.UNLIMITED)

    private var latestJob: Job? = null

    init {
        if (handler.strategy == Strategy.Sequential) {
            scope.launch { runSequentially() }
        }
    }

    fun run(action: ACTION, state: STATE) {
        val handlerAction = castFunction(action)
        when (handler.strategy) {
            Strategy.Latest -> runLatest(handlerAction, state)
            Strategy.Sequential -> sequentialQueue.trySend(handlerAction to state)
            Strategy.Merge -> scope.launch { execute(handlerAction, state) }
        }
    }

    private fun runLatest(action: A, state: STATE) {
        latestJob?.cancel()
        latestJob = scope.launch { execute(action, state) }
    }

    private suspend fun runSequentially() {
        for ((action, state) in sequentialQueue) {
            execute(action, state)
        }
    }

    private suspend fun execute(action: A, state: STATE) {
        try {
            handler.handle(action, state)
                .collect { effect -> effectConsumer(effect) }
        } catch (@Suppress("TooGenericExceptionCaught") error: Throwable) {
            // Граница обработчика: любую ошибку решает фича в onError, null — неосознанная ошибка, приложение падает.
            // Отмена корутины — не ошибка: ensureActive пробрасывает её мимо onError.
            currentCoroutineContext().ensureActive()
            val effect = handler.onError(action, error) ?: throw error
            effectConsumer(effect)
        }
    }
}
