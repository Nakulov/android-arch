package io.github.nakulov.strata.screen.news

/**
 * Тип событий для экрана, у которого их нет: в ViewModel передают `eventClass = NoEvents::class`. Значений у него нет.
 */
public sealed interface NoEvents : ViewNews
