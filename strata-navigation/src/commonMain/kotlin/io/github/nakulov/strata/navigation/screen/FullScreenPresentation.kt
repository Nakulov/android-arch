package io.github.nakulov.strata.navigation.screen

/**
 * Показывает экран на всё окно. Действует, если другой вид показа не задан.
 */
public data object FullScreenPresentation : Presentation {

    override val metadata: Map<String, Any> = emptyMap()
}
