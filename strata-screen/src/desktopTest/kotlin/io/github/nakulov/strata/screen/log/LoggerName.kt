package io.github.nakulov.strata.screen.log

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable

// Имя класса лога композиции — текстом: UI-тест видит, какой лог действует по умолчанию.
@Composable
fun LoggerName() {
    val logger = LocalStrataScreenLogger.current
    val loggerName = logger::class.simpleName
    BasicText(text = loggerName.orEmpty())
}
