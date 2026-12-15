package io.github.nakulov.strata.navigation.screen

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PolymorphicKind
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.serializer
import kotlin.reflect.KClass

/**
 * Тип результата экрана: регистрация строит его из маршрута `ResultRoute<T>` — `screen<PickerRoute, PickerResult>`;
 * несколько результатов — `sealed`-родитель. Сериализатор отсюда сохраняет незабранный результат на случай
 * убийства процесса.
 */
public class ResultType<T : NavigationResult>(
    public val resultClass: KClass<T>,
    public val serializer: KSerializer<T>,
) {

    public companion object {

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
