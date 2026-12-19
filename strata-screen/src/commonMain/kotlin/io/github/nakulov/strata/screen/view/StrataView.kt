package io.github.nakulov.strata.screen.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import io.github.nakulov.strata.screen.news.ViewNews
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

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
        val lifecycleOwner = LocalLifecycleOwner.current
        LaunchedEffect(events, lifecycleOwner) { showEvents(events, lifecycleOwner) }
        Content(state, actions)
    }

    private suspend fun showEvents(events: Flow<EVENT>, lifecycleOwner: LifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { collectEvents(events) }
    }

    // Main.immediate: событие не теряется между получением из очереди и показом.
    private suspend fun collectEvents(events: Flow<EVENT>) {
        val mainDispatcher = Dispatchers.Main
        withContext(mainDispatcher.immediate) {
            events.collect { event -> onEvent(event) }
        }
    }
}
