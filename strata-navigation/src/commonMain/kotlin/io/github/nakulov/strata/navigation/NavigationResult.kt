package io.github.nakulov.strata.navigation

/**
 * Результат экрана для экрана под ним — `Pop(result = …)`. Класс результата — `@Serializable`, его тип
 * объявляется при регистрации экрана: `screen<R>(result = ResultType.of<T>())`.
 */
public interface NavigationResult
