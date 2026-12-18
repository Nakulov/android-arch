package io.github.nakulov.strata.screen.view

/**
 * Действия экрана, у которого их нет: `override val actions: NoActions = NoActions`, Router — `Router<NAV, NoActions>`.
 * Результат экрана сверху такой Router не обрабатывает.
 */
public data object NoActions : ViewActions
