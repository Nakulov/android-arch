package io.github.nakulov.strata.screen.view

/**
 * Маркер действий экрана: их вызывает View, в них Router передаёт результат экрана сверху. Обычно ViewModel
 * реализует их сама — `override val actions: SearchActions get() = this`; экран без действий — `NoActions`.
 */
public interface ViewActions
