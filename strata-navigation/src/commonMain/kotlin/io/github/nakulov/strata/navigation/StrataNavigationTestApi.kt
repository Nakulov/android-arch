package io.github.nakulov.strata.navigation

/**
 * Согласие на держатель без владельца — только для тестов (`strata-navigation-test`): он не переживает поворот
 * и убийство процесса.
 */
@RequiresOptIn(
    message = "Держатель без владельца — только для тестов: не переживает поворот и убийство процесса",
    level = RequiresOptIn.Level.ERROR,
)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
public annotation class StrataNavigationTestApi
