package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.ViewModelStoreOwner

private const val NO_PARENT_OWNER = "Нет хранилища контейнера: его даёт StrataNavHost — экран вызван вне хоста"

// Хранилище ближайшего контейнера записи даёт хост; посредник у записи один на всю её жизнь — поэтому static.
internal val LocalParentStoreOwner: ProvidableCompositionLocal<ViewModelStoreOwner> = staticCompositionLocalOf {
    error(NO_PARENT_OWNER)
}
