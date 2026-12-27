package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.SET
import com.squareup.kotlinpoet.STAR
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.joinToCode
import dagger.Module
import dagger.Provides
import dagger.Subcomponent

private const val SCREENS = "screens"
private const val LIFECYCLE = "lifecycle"

// Граф приложения: модуль, который подключает пользователь, и компонент основного стека.
internal fun createAppFile(
    packageName: String,
    screenModules: List<ClassName>,
    contractModules: List<ClassName>,
): FileSpec {
    val component = ClassName(packageName, "MainStackComponent")
    return FileSpec.builder(ClassName(packageName, StrataNames.APP_MODULE))
        .addAnnotation(createGeneratedApiOptIn())
        .addType(createAppModule(component, contractModules))
        .addType(createStackComponent(component, screenModules))
        .build()
}

// Контракты — на уровне приложения, а не в компоненте стека: их видят экраны всех стеков.
private fun createAppModule(component: ClassName, contractModules: List<ClassName>): TypeSpec {
    val module = AnnotationSpec.builder(Module::class)
        .addMember(format = EntryNames.SUBCOMPONENTS_FORMAT, component)
    if (contractModules.isNotEmpty()) {
        module.addMember(createModuleList(name = "includes", contractModules))
    }
    val stackFactory = StrataNames.stackFactory
        .parameterizedBy(StrataNames.mainStack)
    val provideMainStack = FunSpec.builder(name = "provideMainStack")
        .addAnnotation(Provides::class)
        .addParameter(EntryNames.COMPONENTS, component.nestedClass(EntryNames.FACTORY))
        .returns(stackFactory)
        .addStatement(
            format = "return·%T(%T::class)·{·$LIFECYCLE·->·" +
                "${EntryNames.COMPONENTS}.${EntryNames.CREATE}($LIFECYCLE).$SCREENS()·}",
            StrataNames.stackFactory,
            StrataNames.mainStack,
        )
        .build()
    return TypeSpec.objectBuilder(StrataNames.APP_MODULE)
        .addModifiers(KModifier.INTERNAL)
        .addAnnotation(module.build())
        .addFunction(provideMainStack)
        .build()
}

private fun createStackComponent(component: ClassName, screenModules: List<ClassName>): TypeSpec {
    val modules = createModuleList(name = "modules", modules = listOf(StrataNames.noScreensModule) + screenModules)
    val subcomponent = AnnotationSpec.builder(Subcomponent::class)
        .addMember(modules)
        .build()
    val screenFactory = StrataNames.screenFactory
        .parameterizedBy(STAR)
    val stackComponent = createSubcomponent(
        component,
        subcomponent,
        result = SCREENS to SET.parameterizedBy(screenFactory),
    )
    val instances = listOf(LIFECYCLE to StrataNames.stackLifecycle)
    return stackComponent.addAnnotation(StrataNames.stackScope)
        .addType(createFactory(component, instances))
        .build()
}

// Аргумент аннотации со списком модулей — по модулю на строку.
private fun createModuleList(name: String, modules: List<ClassName>): CodeBlock {
    return createModuleReferences(modules)
        .joinToCode(
            separator = ",\n",
            prefix = "$name = [\n⇥",
            suffix = ",\n⇤]",
        )
}
