package io.github.nakulov.strata.dagger.activity

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.screen.view.StackSlot

/**
 * Создаёт View Activity. Место для стека экранов появляется только в `onCreate`, поэтому View нельзя создать вместе с
 * ViewModel.
 *
 * @param V View Activity
 */
// Без out — как у ActivityRouterFactory.
@StrataDaggerGeneratedApi
public fun interface ActivityViewFactory<V> {

    /**
     * Создаёт новую View.
     *
     * @param stack стек экранов Activity
     * @return новая View
     */
    public fun create(stack: StackSlot): V
}
