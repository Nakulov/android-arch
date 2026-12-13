package io.github.nakulov.strata.screen.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.screen.log.LocalStrataScreenLogger
import io.github.nakulov.strata.screen.log.StrataScreenLogger

// Хост UI-тестов экрана: isShown = false снимает навигацию из композиции до конца теста — уход экрана входит в
// проверяемую последовательность, а не случается после неё, при закрытии теста.
@Composable
fun TestHost(
    holder: NavigationHolder,
    logger: StrataScreenLogger,
    isShown: Boolean,
) {
    if (!isShown) return
    CompositionLocalProvider(LocalStrataScreenLogger provides logger) {
        StrataNavHost(holder)
    }
}
