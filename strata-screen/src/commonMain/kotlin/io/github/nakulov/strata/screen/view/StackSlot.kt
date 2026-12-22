package io.github.nakulov.strata.screen.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Область, в которой View Activity рисует стек экранов. Её создаёт `StrataActivity` и передаёт в `createView`.
 *
 * ### Как работает
 * Внутри — хост навигации Activity с её экранами, способами показа и анимациями. View не знает о навигации. Она
 * решает только, где в раскладке стоит стек.
 */
public fun interface StackSlot {

    /**
     * Рисует стек экранов. View вызывает его один раз там, где должен быть стек.
     *
     * @param modifier размер и место стека в раскладке View
     */
    @Composable
    public fun Content(modifier: Modifier)
}
