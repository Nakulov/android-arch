package io.github.nakulov.strata.dagger.activity

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi

/**
 * Компонент Dagger одной Activity. От него наследует компонент, который создаёт `strata-dagger-ksp`.
 *
 * ### Как работает
 * Компонент живёт вместе с ViewModel Activity. Router и View он сам не хранит, а отдаёт их фабрики: в каждом `onCreate`
 * они новые.
 *
 * @param V View Activity
 * @param VM ViewModel Activity
 * @param ROUTER Router Activity
 */
@StrataDaggerGeneratedApi
public interface ActivityComponent<V, VM, ROUTER> {

    /**
     * Создаёт ViewModel. Activity вызывает его один раз, поворот его не повторяет.
     *
     * @return новая ViewModel
     */
    public fun viewModel(): VM

    /**
     * Отдаёт фабрику Router.
     *
     * @return фабрика Router
     */
    public fun routers(): ActivityRouterFactory<ROUTER>

    /**
     * Отдаёт фабрику View.
     *
     * @return фабрика View
     */
    public fun views(): ActivityViewFactory<V>
}
