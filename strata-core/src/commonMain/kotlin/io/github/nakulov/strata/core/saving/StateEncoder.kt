package io.github.nakulov.strata.core.saving

import kotlinx.serialization.SerializationStrategy

/**
 * Кодирует сохраняемую модель фичи в формат хранилища владельца — например `SavedState` в `strata-screen`.
 * Ядро знает сериализатор, но не хранилище.
 */
public interface StateEncoder<out R : Any> {

    public fun <T> encode(serializer: SerializationStrategy<T>, value: T): R
}
