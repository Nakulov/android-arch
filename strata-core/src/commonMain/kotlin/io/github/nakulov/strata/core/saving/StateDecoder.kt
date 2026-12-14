package io.github.nakulov.strata.core.saving

import kotlinx.serialization.DeserializationStrategy

/**
 * Читает сохранённую модель фичи из хранилища владельца; `null` — сохранённого нет.
 */
public interface StateDecoder {

    public fun <T : Any> decode(deserializer: DeserializationStrategy<T>): T?
}
