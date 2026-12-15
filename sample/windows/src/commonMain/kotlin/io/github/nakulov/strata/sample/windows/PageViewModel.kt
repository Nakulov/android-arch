package io.github.nakulov.strata.sample.windows

import androidx.lifecycle.ViewModel
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger

private const val CLEARED_PREFIX = "Очищена ViewModel страницы "

// Очистка видна в логе: по ней вручную проверяется, что закрытое окно освобождает ViewModel своих экранов.
internal class PageViewModel(
    private val number: Int,
    private val logger: StrataNavigationLogger,
) : ViewModel() {

    override fun onCleared() {
        logger.warn(CLEARED_PREFIX + number)
    }
}
