package io.github.nakulov.strata.dagger.activity

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.StackFactory

/**
 * Фабрики всех Activity с [ActivityEntry]. Их отдаёт компонент приложения с `@StrataApp`, а берёт [InjectedActivity]
 * через [InjectedApplication].
 *
 * ### Пример
 * ```
 * @StrataApp
 * @Component(modules = [StrataAppModule::class])
 * interface AppComponent {
 *
 *     fun getActivityFactories(): ActivityFactories
 * }
 * ```
 *
 * @param stacksByActivity стек Activity по полному имени её класса
 */
@OptIn(StrataDaggerGeneratedApi::class)
public class ActivityFactories
@StrataDaggerGeneratedApi
public constructor(
    private val stacksByActivity: Map<String, StackFactory<*>>,
) {

    // Первый вызов у владельца создаёт стек и компонент Activity, следующие возвращают их же: поворот их не
    // пересоздаёт. Стек создан раньше компонента и отпускается последним.
    internal fun getOrCreate(
        activityClass: Class<*>,
        owner: ViewModelStoreOwner,
        paramsSupplier: () -> Any,
    ): RetainedActivity<*, *, *> {
        val stackFactory = checkNotNull(stacksByActivity[activityClass.name]) {
            "${activityClass.simpleName} нет в графе приложения: подключи к нему модуль, где она лежит"
        }
        val stack = stackFactory.getOrCreate(owner)
        val factory = viewModelFactory {
            initializer {
                val stackComponent = stack.component as ActivityStackComponent
                val componentFactory = stackComponent.activities()
                    .getValue(activityClass)
                RetainedActivity(screens = stack.screens, component = componentFactory.create(paramsSupplier()))
            }
        }
        return ViewModelProvider.create(owner, factory)
            .get(RetainedActivity::class)
    }
}
