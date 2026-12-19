package io.github.nakulov.strata.core.saving

import kotlinx.serialization.KSerializer

/**
 * Описывает, что фича сохраняет на случай убийства процесса.
 *
 * ### Когда
 * Часть состояния нельзя получить заново: введённый текст, выбранный фильтр. Загруженные данные обычно не сохраняют.
 *
 * ### Как работает
 * [save] выбирает из состояния нужное, [restore] собирает состояние обратно. Где хранить модель, решает владелец фичи.
 *
 * ### Пример
 * ```
 * object SearchSaver : Saver<SearchState, SearchSaved>(serializer<SearchSaved>()) {
 *
 *     override fun save(state: SearchState): SearchSaved = SearchSaved(query = state.query)
 *
 *     override fun restore(initial: SearchState, saved: SearchSaved): SearchState {
 *         return initial.copy(query = saved.query)
 *     }
 * }
 * ```
 *
 * @param STATE тип состояния фичи
 * @param SAVED сохраняемая модель, класс с `@Serializable`
 * @property serializer сериализатор модели
 */
public abstract class Saver<STATE, SAVED : Any>(
    public val serializer: KSerializer<SAVED>,
) {

    /**
     * Выбирает из состояния то, что нужно сохранить.
     *
     * @param state текущее состояние
     * @return модель для хранилища
     */
    public abstract fun save(state: STATE): SAVED

    /**
     * Собирает состояние после убийства процесса. Не вызывается, если сохранённой модели нет.
     *
     * @param initial начальное состояние фичи
     * @param saved модель, которую вернул [save]
     * @return состояние, с которым фича запустится
     */
    public abstract fun restore(initial: STATE, saved: SAVED): STATE

    internal fun <R : Any> encode(state: STATE, encoder: StateEncoder<R>): R {
        return encoder.encode(serializer, save(state))
    }

    internal fun decode(initial: STATE, decoder: StateDecoder): STATE {
        val saved = decoder.decode(serializer) ?: return initial
        return restore(initial, saved)
    }
}
