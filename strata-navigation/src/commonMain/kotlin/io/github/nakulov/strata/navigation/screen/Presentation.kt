package io.github.nakulov.strata.navigation.screen

/**
 * Как показывается экран: [FullScreenPresentation], `DialogPresentation` или свой вид — реализация с метаданными,
 * которые читает своя `SceneStrategy` из `StrataNavHost(sceneStrategies = …)`.
 */
public interface Presentation {

    /** Метаданные записи Navigation 3: по ним `SceneStrategy` решает, как показать запись. */
    public val metadata: Map<String, Any>
}
