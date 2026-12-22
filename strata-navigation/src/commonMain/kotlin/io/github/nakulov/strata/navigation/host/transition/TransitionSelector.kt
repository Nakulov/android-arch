package io.github.nakulov.strata.navigation.host.transition

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.screen.StrataTransitions

internal typealias TransitionFunction = AnimatedContentTransitionScope<*>.() -> ContentTransform
internal typealias PredictiveBackFunction = AnimatedContentTransitionScope<*>.(swipeEdge: Int) -> ContentTransform

// Переход задаёт тот, кого открыли, а если никого не открыли — кого закрыли. Nav3 этого не знает: он видит только
// верхний экран сцены, без контейнеров и вкладок. Своего перехода нет или только сменилась вкладка — переход хоста.
// Снимка нет, если своя SceneStrategy заменила метаданные записи.
internal class TransitionSelector(
    private val holder: NavigationHolder,
    private val hostTransitions: StrataTransitions,
) {

    fun selectForward(initial: EntrySnapshot?, target: EntrySnapshot?): TransitionFunction {
        return findOwnFunction(initial, target) ?: hostTransitions.forwardFunction
    }

    fun selectBackward(initial: EntrySnapshot?, target: EntrySnapshot?): TransitionFunction {
        return findOwnFunction(initial, target) ?: hostTransitions.backwardFunction
    }

    // Пока жест не завершён, дерево прежнее — каким оно станет, считает держатель.
    fun selectPredictiveBack(initial: EntrySnapshot?): PredictiveBackFunction {
        val ownTransitions = initial?.let { snapshot -> findClosedByBack(snapshot) }
            ?.let { route -> findTransitions(route) }
        return ownTransitions?.predictiveBackFunction ?: hostTransitions.predictiveBackFunction
    }

    private fun findOwnFunction(initial: EntrySnapshot?, target: EntrySnapshot?): TransitionFunction? {
        if (initial == null || target == null) return null
        val openedRoute = target.findRouteMissingIn(initial.state)
        val closedRoute = initial.findRouteMissingIn(target.state)
        return when {
            openedRoute != null -> findTransitions(openedRoute)?.forwardFunction
            closedRoute != null -> findTransitions(closedRoute)?.backwardFunction
            else -> null
        }
    }

    private fun findClosedByBack(snapshot: EntrySnapshot): Route? {
        return holder.findStateAfterBack(snapshot.state)
            ?.let { stateAfterBack -> snapshot.findRouteMissingIn(stateAfterBack) }
    }

    private fun findTransitions(route: Route): StrataTransitions? {
        val screens = holder.screens
        return screens.requireFactory(route)
            .transitions
    }
}
