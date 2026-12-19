package io.github.nakulov.strata.navigation

/**
 * Разрешает создать держатель навигации без Activity и окна. Нужна только тестам: такой держатель не переживает ни
 * поворот, ни убийство процесса.
 */
@RequiresOptIn(
    message = "Держатель без владельца — только для тестов: не переживает поворот и убийство процесса",
    level = RequiresOptIn.Level.ERROR,
)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
public annotation class StrataNavigationTestApi
