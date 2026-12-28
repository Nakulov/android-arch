package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import io.github.nakulov.strata.navigation.NavigationResult

private const val NO_CLOSE_CONSUMER =
    "Нет LocalEntryCloseConsumer: закрытие записи даёт StrataNavHost — экран вызван вне хоста"

// Закрывает запись текущего экрана, где бы она ни была в стеке: так отвечает чужая Activity; null — результата нет.
internal val LocalEntryCloseConsumer: ProvidableCompositionLocal<(NavigationResult?) -> Unit> =
    staticCompositionLocalOf { error(NO_CLOSE_CONSUMER) }
