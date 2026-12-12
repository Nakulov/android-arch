package io.github.nakulov.strata.core

/**
 * Согласие наследовать [FeatureHandle] — только для тестовых двойников `strata-core-test`: наследник в обход
 * `Feature` обходит цикл доставки.
 */
@RequiresOptIn(
    message = "FeatureHandle наследует только тестовый двойник: в обход Feature действия не проходят цикл доставки",
    level = RequiresOptIn.Level.ERROR,
)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS)
public annotation class StrataTestApi
