package io.github.nakulov.strata.dagger.stack

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import kotlin.reflect.KClass

private const val STACK_KEY_PREFIX = "strata.dagger.stack."

/**
 * Даёт стек [STACK]. Фабрику даёт компонент приложения с `@StrataApp`.
 *
 * ### Как работает
 * У Activity или окна стек один. Поворот его не пересоздаёт, а закрытие Activity или окна отпускает. Другое окно
 * получает свой стек.
 *
 * ### Пример
 * ```
 * class MainActivity : ComponentActivity() {
 *
 *     private val screens: Screens by lazy {
 *         appComponent.getMainStack()
 *             .getOrCreate(owner = this)
 *             .screens
 *     }
 * }
 * ```
 *
 * @param STACK какой стек создаётся, например [MainStack]
 * @param stackClass класс стека: по его имени стек находят в хранилище владельца
 * @param stacksByRoute полные имена стеков, в которых объявлен маршрут, по его полному имени
 * @param factoriesFunction создаёт экраны стека; вызывается один раз на стек
 */
public class StackFactory<STACK : Stack>
@StrataDaggerGeneratedApi
public constructor(
    private val stackClass: KClass<STACK>,
    private val stacksByRoute: Map<String, List<String>>,
    private val factoriesFunction: (StackLifecycle) -> Set<ScreenFactory<*>>,
) {

    /**
     * Даёт стек владельца [owner]. Первый вызов создаёт стек, следующие возвращают его же.
     * Вызывается на главном потоке.
     *
     * @param owner Activity или окно, вместе с которым живёт стек
     * @return стек с готовым набором экранов
     */
    public fun getOrCreate(owner: ViewModelStoreOwner): StrataStack {
        val factory = viewModelFactory {
            initializer { createHolder() }
        }
        val provider = ViewModelProvider.create(owner, factory)
        val holder = provider[STACK_KEY_PREFIX + stackClass.qualifiedName, StackHolder::class]
        return holder.stack
    }

    @OptIn(StrataDaggerGeneratedApi::class)
    private fun createHolder(): StackHolder {
        val lifecycle = StackLifecycle()
        val stackName = stackClass.qualifiedName
            .orEmpty()
        val stack = StrataStack(
            factories = factoriesFunction(lifecycle),
            missingRoute = MissingRoute(stackName, stacksByRoute),
        )
        return StackHolder(stack, lifecycle)
    }
}
