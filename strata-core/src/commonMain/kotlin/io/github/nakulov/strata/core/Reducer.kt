package io.github.nakulov.strata.core

/**
 * Чистая функция `(State, Effect) -> State`: без `CoroutineScope` и побочных эффектов; исключение здесь — баг,
 * не перехватывается.
 */
public fun interface Reducer<STATE, in EFFECT : Any> {

    public fun reduce(state: STATE, effect: EFFECT): STATE
}
