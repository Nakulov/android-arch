package io.github.nakulov.strata.screen.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import io.github.nakulov.strata.screen.news.ViewNews
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

// Показ событий — общий для StrataView и StrataContainerView: по одному и только пока экран виден.
@Composable
internal fun <EVENT : ViewNews> EventsEffect(events: Flow<EVENT>, eventConsumer: suspend (EVENT) -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(events, lifecycleOwner) {
        showEvents(
            events,
            lifecycleOwner,
            eventConsumer,
        )
    }
}

private suspend fun <EVENT : ViewNews> showEvents(
    events: Flow<EVENT>,
    lifecycleOwner: LifecycleOwner,
    eventConsumer: suspend (EVENT) -> Unit,
) {
    lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { collectEvents(events, eventConsumer) }
}

// Main.immediate: событие не теряется между получением из очереди и показом.
private suspend fun <EVENT : ViewNews> collectEvents(events: Flow<EVENT>, eventConsumer: suspend (EVENT) -> Unit) {
    val mainDispatcher = Dispatchers.Main
    withContext(mainDispatcher.immediate) {
        events.collect { event -> eventConsumer(event) }
    }
}
