package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf

private const val NO_CONTAINER_SCOPE =
    "Нет области контейнера: оболочку рисует StrataNavHost — контейнер вызван вне хоста"

// Область даёт хост вокруг записи-контейнера; меняется с активной вкладкой — поэтому не static.
internal val LocalContainerScope: ProvidableCompositionLocal<ContainerScope> = compositionLocalOf {
    error(NO_CONTAINER_SCOPE)
}
