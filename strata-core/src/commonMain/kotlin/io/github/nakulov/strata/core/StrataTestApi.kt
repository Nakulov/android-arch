package io.github.nakulov.strata.core

/**
 * Разрешает наследовать [FeatureHandle] в обход [Feature]. Нужна только тестовым двойникам: у такого наследника
 * действия не попадают в очередь фичи и не обрабатываются.
 */
@RequiresOptIn(
    message = "FeatureHandle наследует только тестовый двойник: в обход Feature действия не проходят цикл доставки",
    level = RequiresOptIn.Level.ERROR,
)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS)
public annotation class StrataTestApi
