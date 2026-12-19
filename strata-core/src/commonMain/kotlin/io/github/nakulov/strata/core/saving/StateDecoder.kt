package io.github.nakulov.strata.core.saving

import kotlinx.serialization.DeserializationStrategy

/**
 * Читает сохранённую модель фичи из хранилища.
 *
 * ### Когда
 * Нужно своё хранилище. На экране его уже даёт `strata-screen`.
 */
public interface StateDecoder {

    /**
     * Читает сохранённую модель.
     *
     * @param T тип модели
     * @param deserializer сериализатор модели из [Saver]
     * @return модель; `null` — сохранённого нет, фича останется с начальным состоянием
     */
    public fun <T : Any> decode(deserializer: DeserializationStrategy<T>): T?
}
