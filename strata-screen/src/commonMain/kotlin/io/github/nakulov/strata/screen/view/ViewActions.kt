package io.github.nakulov.strata.screen.view

/**
 * Маркер действий экрана: интерфейса с методами, которые View вызывает по действиям пользователя, например
 * `search(query)`. Обычно его реализует ViewModel. Экран без действий берёт [NoActions].
 */
public interface ViewActions
