package io.github.nakulov.strata.screen.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.holder.NavigationResultReceiver
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.mapNotNull

// Результат забирается, пока экран виден: при показе (сигнал уже поднят) и по сигналу — экран под диалогом виден и
// onVisible не получает.
@Composable
internal fun ResultEffect(
    isVisible: Boolean,
    receiver: NavigationResultReceiver,
    resultConsumer: (NavigationResult) -> Unit,
) {
    val currentResultConsumer by rememberUpdatedState(resultConsumer)
    LaunchedEffect(isVisible, receiver) {
        if (!isVisible) return@LaunchedEffect
        receiver.hasPendingResult
            .filter { isPending -> isPending }
            .mapNotNull { _ -> receiver.takeResult() }
            .collect { result -> currentResultConsumer(result) }
    }
}
