package io.github.nakulov.strata.core.saving

import kotlinx.serialization.SerializationStrategy

/**
 * Переводит сохраняемую модель фичи в формат хранилища.
 *
 * ### Когда
 * Нужно своё хранилище. На экране его уже даёт `strata-screen`.
 *
 * @param R формат хранилища
 */
public interface StateEncoder<out R : Any> {

    /**
     * Кодирует модель.
     *
     * @param T тип модели
     * @param serializer сериализатор модели из [Saver]
     * @param value модель
     * @return модель в формате хранилища
     */
    public fun <T> encode(serializer: SerializationStrategy<T>, value: T): R
}
