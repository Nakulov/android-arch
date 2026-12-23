package io.github.nakulov.strata.dagger

/**
 * Помечает то, чем пользуется только код, созданный `strata-dagger-ksp`. Приложение это не вызывает: в следующей
 * версии имена и параметры могут измениться вместе с созданным кодом.
 */
@RequiresOptIn(
    message = "Только для кода, созданного strata-dagger-ksp",
    level = RequiresOptIn.Level.ERROR,
)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
public annotation class StrataDaggerGeneratedApi
