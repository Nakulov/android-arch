package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.STAR
import com.squareup.kotlinpoet.TypeSpec
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoSet
import io.github.nakulov.strata.dagger.ksp.entry.ScreenContent
import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel

// Публичный модуль: только его пользователь видит и подключает к своему компоненту.
internal fun createModule(names: EntryNames): TypeSpec {
    val module = AnnotationSpec.builder(Module::class)
        .addMember(format = "includes = [%T::class]", names.bindings)
        .build()
    return TypeSpec.objectBuilder(names.module)
        .addAnnotation(module)
        .build()
}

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
        .returns(screenFactory)
        .addCode(createFactoryBody(entry))
        .build()
    return TypeSpec.objectBuilder(names.bindings)
        .addModifiers(KModifier.INTERNAL)
        .addAnnotation(module)
        .addFunction(provideFactory)
        .build()
}

// «·» — пробел, на котором KotlinPoet не переносит строку, «⇥» и «⇤» — отступ.
private fun createFactoryBody(entry: ScreenEntryModel): CodeBlock {
    val property = entry.property
    // Тип результата компилятор выводит сам: из ResultRoute<…> маршрута.
    val resultArgument = if (entry.isResultRoute) ",·_" else ""
    val paramsArgument = if (entry.params == null) "" else "%entry:M.params(route)"
    val screen = when (entry.content) {
        is ScreenContent.Parts -> "%plainScreen:M(%viewModel:T::class,·component.${EntryNames.PARTS}())"
        is ScreenContent.Custom -> "component.${EntryNames.SCREEN}()"
    }
    val format = """
        |return·%screen:M<%route:T$resultArgument>(%entry:M.presentation,·%entry:M.transitions)·{·route·->
        |⇥%remember:M(
        |⇥key·=·%key:S,
        |componentSupplier·=·{·${EntryNames.COMPONENTS}.${EntryNames.CREATE}($paramsArgument)·},
        |screenFunction·=·{·component·->·$screen·},
        |⇤).Content()
        |⇤}
    """.trimMargin()
    val arguments = mapOf(
        "screen" to StrataNames.screen,
        "route" to entry.route,
        "entry" to property,
        "remember" to StrataNames.rememberInjectedScreen,
        "key" to property.canonicalName,
        "plainScreen" to StrataNames.plainScreen,
        "viewModel" to entry.viewModel,
    )
    return CodeBlock.builder()
        .addNamed(format, arguments)
        .build()
}
