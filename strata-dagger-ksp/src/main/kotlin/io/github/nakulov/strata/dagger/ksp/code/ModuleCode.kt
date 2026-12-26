package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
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
    val screenFactory = StrataNames.screenFactory
        .parameterizedBy(STAR)
    val provideFactory = FunSpec.builder(name = "provideFactory")
        .addAnnotation(Provides::class)
        .addAnnotation(IntoSet::class)
        .addParameter(EntryNames.COMPONENTS, names.componentFactory)
        .addParameters(createStacksParameters(entry.kind))
        .returns(screenFactory)
        .addCode(createFactoryBody(entry))
        .build()
    return TypeSpec.objectBuilder(names.bindings)
        .addModifiers(KModifier.INTERNAL)
        .addAnnotation(module)
        .addFunction(provideFactory)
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
