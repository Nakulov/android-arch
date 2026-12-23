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

// Граф экранов приложения: модуль, который подключает пользователь, и компонент основного стека.
internal fun createAppFile(packageName: String, screenModules: List<ClassName>): FileSpec {
    val component = ClassName(packageName, "MainStackComponent")
    return FileSpec.builder(ClassName(packageName, StrataNames.APP_MODULE))
        .addAnnotation(createGeneratedApiOptIn())
        .addType(createAppModule(component))
        .addType(createStackComponent(component, screenModules))
        .build()
}

private fun createAppModule(component: ClassName): TypeSpec {
    val module = AnnotationSpec.builder(Module::class)
        .addMember(format = EntryNames.SUBCOMPONENTS_FORMAT, component)
        .build()
    val stackFactory = StrataNames.stackFactory
        .parameterizedBy(StrataNames.mainStack)
    val provideMainStack = FunSpec.builder(name = "provideMainStack")
        .addAnnotation(Provides::class)
        .addParameter(EntryNames.COMPONENTS, component.nestedClass(EntryNames.FACTORY))
        .returns(stackFactory)
        .addStatement(
            format = "return·%T·{·%T(${EntryNames.COMPONENTS}.${EntryNames.CREATE}().$SCREENS())·}",
            StrataNames.stackFactory,
            StrataNames.strataStack,
        )
        .build()
    return TypeSpec.objectBuilder(StrataNames.APP_MODULE)
        .addModifiers(KModifier.INTERNAL)
        .addAnnotation(module)
        .addFunction(provideMainStack)
        .build()
}

// Экраны, собранные руками, лежат в компоненте приложения: Dagger сам складывает их с экранами этого компонента.
private fun createStackComponent(component: ClassName, screenModules: List<ClassName>): TypeSpec {
    val modules = (listOf(StrataNames.noScreensModule) + screenModules)
        .map { module -> CodeBlock.of(format = "%T::class", module) }
        .joinToCode(
            separator = ",\n",
            prefix = "modules = [\n⇥",
            suffix = ",\n⇤]",
        )
    val subcomponent = AnnotationSpec.builder(Subcomponent::class)
        .addMember(modules)
        .build()
    val screenFactory = StrataNames.screenFactory
        .parameterizedBy(STAR)
    val screens = FunSpec.builder(SCREENS)
        .addModifiers(KModifier.ABSTRACT)
        .returns(SET.parameterizedBy(screenFactory))
        .build()
    return TypeSpec.interfaceBuilder(component)
        .addModifiers(KModifier.INTERNAL)
        .addAnnotation(subcomponent)
        .addFunction(screens)
        .addType(createFactory(component, instances = emptyList()))
        .build()
}
