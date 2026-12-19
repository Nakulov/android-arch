package io.github.nakulov.strata.navigation.screen

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PolymorphicKind
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.serializer
import kotlin.reflect.KClass

/**
 * Тип результата экрана вместе с сериализатором.
 *
 * ### Когда
 * Экран с результатом описан своим наследником [ScreenFactory]. Функция `screen<R, O>` создаёт его сама.
 *
 * ### Как работает
 * Сериализатор нужен, чтобы незабранный результат пережил убийство процесса. Результаты `sealed`-родителя
 * сохраняются все.
 *
 * ### Пример
 * ```
 * ResultType.of<FilterResult>()
 * ```
 *
 * @param T тип результата
 * @property resultClass класс результата; другой результат при закрытии экрана — ошибка
 * @property serializer сериализатор результата
 */
public class ResultType<T : NavigationResult>(
    public val resultClass: KClass<T>,
    public val serializer: KSerializer<T>,
) {

    public companion object {

        /**
         * Создаёт тип результата с его стандартным сериализатором.
         *
         * @param T тип результата, класс с `@Serializable`
         * @return тип результата для [ScreenFactory]
         */
        public inline fun <reified T : NavigationResult> of(): ResultType<T> {
            return ResultType(resultClass = T::class, serializer = serializer<T>())
        }
    }

    @OptIn(ExperimentalSerializationApi::class)
    internal fun registerIn(builder: PolymorphicModuleBuilder<NavigationResult>) {
        val descriptor = serializer.descriptor
        if (descriptor.kind == PolymorphicKind.SEALED) {
            builder.subclassesOfSealed(serializer)
        } else {
            builder.subclass(resultClass, serializer)
        }
    }
}
