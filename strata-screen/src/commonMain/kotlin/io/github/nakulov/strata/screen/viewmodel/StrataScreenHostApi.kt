package io.github.nakulov.strata.screen.viewmodel

/**
 * Помечает служебные вызовы ViewModel: подключение, видимость, события View. Их делает хост экрана: `StrataScreen`,
 * `StrataContainerScreen`, `StrataActivity` или `runScreenTest`. Код экрана их не вызывает.
 */
@RequiresOptIn(
    message = "Служебный вызов хоста экрана: StrataScreen, StrataContainerScreen, StrataActivity, strata-screen-test",
    level = RequiresOptIn.Level.ERROR,
)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY)
public annotation class StrataScreenHostApi
