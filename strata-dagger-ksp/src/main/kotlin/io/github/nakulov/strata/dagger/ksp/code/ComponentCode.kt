package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.joinToCode
import dagger.BindsInstance
import dagger.Subcomponent
import io.github.nakulov.strata.dagger.ksp.entry.ScreenContent
import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel

// Компонент экрана: живёт вместе с ViewModel, данные экрана получает при создании.
internal fun createComponent(entry: ScreenEntryModel, names: EntryNames): TypeSpec {
    val routerModule = if (entry.router == StrataNames.noNavigationRouter) {
        StrataNames.noNavigationModule
    } else {
        names.routerBindings
    }
    val modules = (listOf(routerModule) + entry.modules)
        .map { module -> CodeBlock.of(format = "%T::class", module) }
        .joinToCode(prefix = "modules = [", suffix = "]")
    val subcomponent = AnnotationSpec.builder(Subcomponent::class)
        .addMember(modules)
        .build()
    val params = entry.params
    val instances = listOfNotNull(params?.let { type -> "params" to type })
    val component = createSubcomponent(
        names.component,
        subcomponent,
        result = createContentResult(entry.content),
    )
    return component.addAnnotation(StrataNames.screenScope)
        .addType(createFactory(names.component, instances))
        .build()
}

// Имя и тип функции, через которую компонент отдаёт содержимое экрана.
private fun createContentResult(content: ScreenContent): Pair<String, TypeName> {
    return when (content) {
        is ScreenContent.Parts -> EntryNames.PARTS to createPartsType(content)
        is ScreenContent.Custom -> EntryNames.SCREEN to content.screen
    }
}

private fun createPartsType(content: ScreenContent.Parts): TypeName {
    return StrataNames.screenParts
        .parameterizedBy(
            content.view,
            content.viewModel,
            content.router,
        )
}

// Компонент Router: создаётся заново при каждом появлении экрана, навигацию и лог видит только он.
internal fun createRouterComponent(entry: ScreenEntryModel, names: EntryNames): TypeSpec {
    val subcomponent = AnnotationSpec.builder(Subcomponent::class)
        .build()
    val instances = listOf("navigator" to StrataNames.navigator, "logger" to StrataNames.logger)
    val component = createSubcomponent(
        names.routerComponent,
        subcomponent,
        result = EntryNames.ROUTER to entry.router,
    )
    return component.addType(createFactory(names.routerComponent, instances))
        .build()
}

internal fun createSubcomponent(
    name: ClassName,
    annotation: AnnotationSpec,
    result: Pair<String, TypeName>,
): TypeSpec.Builder {
    val (functionName, type) = result
    val function = FunSpec.builder(functionName)
        .addModifiers(KModifier.ABSTRACT)
        .returns(type)
        .build()
    return TypeSpec.interfaceBuilder(name)
        .addModifiers(KModifier.INTERNAL)
        .addAnnotation(annotation)
        .addFunction(function)
}

// Фабрика компонента: instances — объекты, которые он получает при создании.
internal fun createFactory(component: ClassName, instances: List<Pair<String, TypeName>>): TypeSpec {
    val parameters = instances.map { (name, type) ->
        ParameterSpec.builder(name, type)
            .addAnnotation(BindsInstance::class)
            .build()
    }
    val create = FunSpec.builder(EntryNames.CREATE)
        .addModifiers(KModifier.ABSTRACT)
        .addParameters(parameters)
        .returns(component)
        .build()
    return TypeSpec.interfaceBuilder(EntryNames.FACTORY)
        .addAnnotation(Subcomponent.Factory::class)
        .addFunction(create)
        .build()
}
