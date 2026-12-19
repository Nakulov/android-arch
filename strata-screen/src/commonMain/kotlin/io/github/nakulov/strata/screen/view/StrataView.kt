package io.github.nakulov.strata.screen.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.nakulov.strata.screen.news.ViewNews
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Базовый класс View экрана: рисует состояние и показывает разовые события.
 *
 * ### Когда
 * У каждого экрана на `StrataScreen` или `StrataActivity` своя View. Зависимости, например состояние снекбара, она
 * получает в конструктор.
 *
 * ### Как работает
 * View не знает о ViewModel, она видит только состояние и действия. Поэтому [Content] можно показать в превью. Строки и
 * цвета из ресурсов берут здесь, а не во ViewModel: иначе они не обновятся при смене языка или темы.
 *
 * ### Пример
 * ```
 * class SearchView : StrataView<SearchViewState, SearchEvent, SearchActions>() {
 *
 *     @Composable
 *     override fun Content(state: SearchViewState, actions: SearchActions) {
 *         SearchField(onSearchConsumer = { query -> actions.search(query) })
 *         SearchResults(state.results)
 *     }
 * }
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия экрана
 */
public abstract class StrataView<STATE : ViewState, EVENT : ViewNews, ACTIONS : ViewActions> {

    /**
     * Рисует экран.
     *
     * @param state текущее состояние
     * @param actions что вызвать по действиям пользователя
     */
    @Composable
    public abstract fun Content(state: STATE, actions: ACTIONS)

    /**
     * Показывает событие. Следующее ждёт, пока функция не завершится. Если событие пришло, пока экран скрыт, оно
     * показывается при возврате. Реализация по умолчанию ничего не делает.
     *
     * @param event событие одной из фич экрана
     */
    public open suspend fun onEvent(event: EVENT) {
        // Экрану без событий показывать нечего.
    }

    /**
     * Подключает View к состоянию и событиям. Вызывает её хост экрана. В превью вызывают [Content].
     *
     * @param viewState состояние из ViewModel
     * @param events события из ViewModel
     * @param actions действия экрана
     */
    @Composable
    public fun Render(
        viewState: StateFlow<STATE>,
        events: Flow<EVENT>,
        actions: ACTIONS,
    ) {
        val state by viewState.collectAsStateWithLifecycle()
        EventsEffect(events) { event -> onEvent(event) }
        Content(state, actions)
    }
}
