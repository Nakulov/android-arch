package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.LIST
import com.squareup.kotlinpoet.MAP
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.SET
import com.squareup.kotlinpoet.STAR
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.joinToCode
import dagger.Module
import dagger.Provides
import dagger.Subcomponent

private const val SCREENS = "screens"
private const val LIFECYCLE = "lifecycle"
private const val STACKS_BY_ROUTE = "stacksByRoute"

// Граф приложения: модуль, который подключает пользователь, и по компоненту на стек. stacksByRoute — полные имена
// стеков по полному имени маршрута.
internal fun createAppFile(
    packageName: String,
    stacks: List<AppStack>,
    contractModules: List<ClassName>,
    stacksByRoute: Map<String, List<String>>,
): FileSpec {
    val componentByStack = stacks.associateWith { stack -> ClassName(packageName, stack.name + "Component") }
    val appModule = createAppModule(
        componentByStack,
        contractModules,
        stacksByRoute,
    )
    return FileSpec.builder(ClassName(packageName, StrataNames.APP_MODULE))
        .addAnnotation(createGeneratedApiOptIn())
        .addType(appModule)
        .addTypes(componentByStack.map { (stack, component) -> createStackComponent(component, stack.modules) })
        .build()
}

// Контракты — на уровне приложения, а не в компоненте стека: их видят экраны всех стеков.
private fun createAppModule(
    componentByStack: Map<AppStack, ClassName>,
    contractModules: List<ClassName>,
    stacksByRoute: Map<String, List<String>>,
): TypeSpec {
    val components = componentByStack.values
    val module = AnnotationSpec.builder(Module::class)
        .addMember(createModuleList(name = "subcomponents", modules = components.toList()))
    if (contractModules.isNotEmpty()) {
        module.addMember(createModuleList(name = "includes", contractModules))
    }
    return TypeSpec.objectBuilder(StrataNames.APP_MODULE)
        .addModifiers(KModifier.INTERNAL)
        .addAnnotation(module.build())
        .addProperty(createStacksProperty(stacksByRoute))
        .addFunctions(componentByStack.map { (stack, component) -> createStackProvider(stack, component) })
        .build()
}

// Имена, а не классы: маршрут чужого модуля может быть internal.
private fun createStacksProperty(stacksByRoute: Map<String, List<String>>): PropertySpec {
    val type = MAP.parameterizedBy(STRING, LIST.parameterizedBy(STRING))
    val entries = stacksByRoute.map { (route, stacks) ->
        val names = stacks.map { stack -> CodeBlock.of(format = "%S", stack) }
        CodeBlock.of(
            format = "%S to listOf(%L)",
            route,
            names.joinToCode(),
        )
    }
    val value = if (entries.isEmpty()) {
        CodeBlock.of(format = "emptyMap()")
    } else {
        entries.joinToCode(
            separator = ",\n",
            prefix = "mapOf(\n⇥",
            suffix = ",\n⇤)",
        )
    }
    return PropertySpec.builder(STACKS_BY_ROUTE, type)
        .addModifiers(KModifier.PRIVATE)
        .initializer(value)
        .build()
}

private fun createStackProvider(stack: AppStack, component: ClassName): FunSpec {
    val stackFactory = StrataNames.stackFactory
        .parameterizedBy(stack.stack)
    return FunSpec.builder(name = "provide${stack.name}")
        .addAnnotation(Provides::class)
        .addParameter(EntryNames.COMPONENTS, component.nestedClass(EntryNames.FACTORY))
        .returns(stackFactory)
        .addStatement(
            format = "return·%T(%T::class,·$STACKS_BY_ROUTE)·{·$LIFECYCLE·->·" +
                "${EntryNames.COMPONENTS}.${EntryNames.CREATE}($LIFECYCLE).$SCREENS()·}",
            StrataNames.stackFactory,
            stack.stack,
        )
        .build()
}

private fun createStackComponent(component: ClassName, stackModules: List<ClassName>): TypeSpec {
    val modules = createModuleList(name = "modules", modules = listOf(StrataNames.noScreensModule) + stackModules)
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
