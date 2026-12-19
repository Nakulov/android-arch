package io.github.nakulov.strata.screen.view

/**
 * Маркер действий экрана. Это интерфейс с методами, которые View вызывает по действиям пользователя, например
 * `search(query)`. Обычно его реализует ViewModel. Экран без действий берёт [NoActions].
 */
public interface ViewActions
