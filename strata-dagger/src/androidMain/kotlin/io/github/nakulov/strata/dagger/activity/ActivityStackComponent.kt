package io.github.nakulov.strata.dagger.activity

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.StackComponent

/**
 * Компонент Dagger стека, который открывает хотя бы одна Activity с [ActivityEntry]. От него наследует компонент,
 * который создаёт `strata-dagger-ksp`.
 */
@StrataDaggerGeneratedApi
public interface ActivityStackComponent : StackComponent {

    /**
     * Отдаёт фабрики Activity этого стека.
     *
     * @return фабрика компонента по классу Activity
     */
    public fun getActivityFactories(): Map<Class<*>, ActivityComponentFactory>
}
