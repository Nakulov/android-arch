package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.STAR
import com.squareup.kotlinpoet.TypeSpec
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoSet
import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel
import io.github.nakulov.strata.dagger.ksp.entry.ScreenKind

// Кладёт фабрику экрана в общий набор экранов приложения.
internal fun createBindings(entry: ScreenEntryModel, names: EntryNames): TypeSpec {
    val module = AnnotationSpec.builder(Module::class)
        .addMember(format = EntryNames.SUBCOMPONENTS_FORMAT, names.component)
        .build()
    val provideFactory = createFactoryProvider()
        .addParameter(EntryNames.COMPONENTS, names.componentFactory)
        .addParameters(createStacksParameters(entry.kind))
        .addCode(createFactoryBody(entry))
        .build()
    return createBindingsObject(
        names.bindings,
        module,
        functions = listOf(provideFactory),
    )
}

// Общее начало функции модуля, которая отдаёт фабрику: одно для экрана и для маршрута в другую Activity.
internal fun createFactoryProvider(): FunSpec.Builder {
    val screenFactory = StrataNames.screenFactory
        .parameterizedBy(STAR)
    return FunSpec.builder(name = "provideFactory")
        .addAnnotation(Provides::class)
        .addAnnotation(IntoSet::class)
        .returns(screenFactory)
}

internal fun createBindingsObject(
    name: ClassName,
    module: AnnotationSpec,
    functions: List<FunSpec>,
): TypeSpec {
    return TypeSpec.objectBuilder(name)
        .addModifiers(KModifier.INTERNAL)
        .addAnnotation(module)
        .addFunctions(functions)
        .build()
}

// Стеки нужны навигации раньше, чем открыт контейнер, поэтому их отдаёт граф приложения, а не компонент экрана.
private fun createStacksParameters(kind: ScreenKind): List<ParameterSpec> {
    return when (kind) {
        is ScreenKind.Plain -> emptyList()
        is ScreenKind.Nested -> emptyList()
        is ScreenKind.Container -> listOf(ParameterSpec(EntryNames.STACKS, kind.stacks))
    }
}
