package io.github.nakulov.strata.screen.viewmodel

/**
 * Согласие на служебные вызовы хоста экрана: подключение ViewModel, видимость, события View. Их вызывает хост —
 * `StrataScreen`, `strata-activity`, сценарий `strata-screen-test`; код экрана их не вызывает.
 */
@RequiresOptIn(
    message = "Служебный вызов хоста экрана: StrataScreen, strata-activity, strata-screen-test",
    level = RequiresOptIn.Level.ERROR,
)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY)
public annotation class StrataScreenHostApi
