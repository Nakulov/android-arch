package io.github.nakulov.strata.navigation.screen

/**
 * Вид показа экрана: на всё окно, диалогом или по-своему.
 *
 * ### Когда
 * Готовые виды — [FullScreenPresentation] и [DialogPresentation]. Свой вид нужен вместе со своей `SceneStrategy` из
 * Navigation 3, которая его рисует.
 *
 * ### Как работает
 * Вид только помечает экран через [metadata]. Стратегия узнаёт по метке свой экран. Если для метки нет стратегии, экран
 * займёт всё окно.
 */
public interface Presentation {

    /**
     * Метаданные записи Navigation 3. По ним `SceneStrategy` решает, рисовать ли этот экран и как.
     */
    public val metadata: Map<String, Any>
}
