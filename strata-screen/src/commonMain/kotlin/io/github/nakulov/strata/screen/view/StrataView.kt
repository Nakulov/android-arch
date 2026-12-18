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
 * Каркас View экрана: зависимости — в конструктор, ViewModel View не знает — видит только действия [ACTIONS].
 * [Render] подписывается на состояние с учётом lifecycle и показывает события по одному, пока экран виден;
 * [Content] рисует состояние и открыт для превью: `SearchView(previewDeps).Content(state, previewActions)`.
 * Строки и цвета из ресурсов приложения разрешаются здесь, а не во ViewModel: иначе при смене языка или темы они
 * не обновятся.
 */
public abstract class StrataView<STATE : ViewState, EVENT : ViewNews, ACTIONS : ViewActions> {

    @Composable
    public abstract fun Content(state: STATE, actions: ACTIONS)

    /**
     * Событие экрана — снекбар, тост; следующее ждёт завершения этого. Событие, пришедшее, пока экран скрыт,
     * показывается при возврате.
     */
    public open suspend fun onEvent(event: EVENT) {
        // Экрану без событий показывать нечего.
    }

    /** Состояние и события экрана; вызывает `StrataScreen`. */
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
