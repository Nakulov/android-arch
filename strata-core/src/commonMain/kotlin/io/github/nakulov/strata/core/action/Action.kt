package io.github.nakulov.strata.core.action

/**
 * Действие фичи. Тип действий фичи — `sealed interface`, наследник [Action]; каждое действие помечено ровно одним
 * маркером: [Wish] приходит снаружи через `accept`, [Internal] порождает Processor через
 * [io.github.nakulov.strata.core.processor.Reaction.Next].
 */
public interface Action

// Действие с двумя маркерами компилятор пропускает — проверка при отправке, всегда, не только в debug.
internal fun Action.requireSingleMarker() {
    require(!(this is Wish && this is Internal)) {
        "Действие помечено и Wish, и Internal: $this"
    }
}
