package io.github.nakulov.strata.core.saving

import kotlinx.serialization.KSerializer

/**
 * Что фича сохраняет на случай убийства процесса: [save] выбирает из состояния нужное, [restore] собирает
 * состояние из начального и сохранённого. [SAVED] — `@Serializable`-модель, [serializer] — её сериализатор
 * (`serializer<SearchSaved>()`): типы состояния, модели и сериализатора совпадают при компиляции.
 */
public abstract class Saver<STATE, SAVED : Any>(
    public val serializer: KSerializer<SAVED>,
) {

    public abstract fun save(state: STATE): SAVED

    public abstract fun restore(initial: STATE, saved: SAVED): STATE

    internal fun <R : Any> encode(state: STATE, encoder: StateEncoder<R>): R {
        return encoder.encode(serializer, save(state))
    }

    internal fun decode(initial: STATE, decoder: StateDecoder): STATE {
        val saved = decoder.decode(serializer) ?: return initial
        return restore(initial, saved)
    }
}
