package io.github.nakulov.strata.dagger.ksp.activity

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.joinToCode
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap
import io.github.nakulov.strata.dagger.ksp.code.EntryNames
import io.github.nakulov.strata.dagger.ksp.code.StrataNames
import io.github.nakulov.strata.dagger.ksp.code.createBindingsObject
import io.github.nakulov.strata.dagger.ksp.code.createFactory
import io.github.nakulov.strata.dagger.ksp.code.createGeneratedApiOptIn
import io.github.nakulov.strata.dagger.ksp.code.createIncludingModule
import io.github.nakulov.strata.dagger.ksp.code.createModuleReferences
import io.github.nakulov.strata.dagger.ksp.code.createSubcomponent
import io.github.nakulov.strata.dagger.ksp.code.createSubcomponentAnnotation

private const val VIEW = "view"

// Параметры фабрики Router: объявлены в его компоненте, переданы из лямбды provideRouters.
private const val HOLDER = "holder"
private const val CLOSER = "closer"
private const val LOGGER = "logger"

// Весь созданный код одной Activity — один файл с именем модуля.
internal fun createActivityFile(entry: ActivityEntryModel, names: ActivityNames): FileSpec {
    val file = FileSpec.builder(names.module)
        .addAnnotation(createGeneratedApiOptIn())
        .addType(createIncludingModule(names.module, listOf(names.bindings)))
        .addType(createBindings(entry, names))
        .addType(createComponent(entry, names))
        .addType(createPartsBindings(entry, names))
    if (entry.hasRouterComponent) {
        file.addType(createRouterComponent(entry, names))
    }
    return file.addType(createViewComponent(entry, names))
        .build()
}

// Готовый NoNavigationRouter Dagger не создаёт: навигация ему не нужна, хватает лога.
private val ActivityEntryModel.hasRouterComponent: Boolean
    get() = router != StrataNames.noNavigationRouter

// Кладёт фабрику компонента в граф стека.
private fun createBindings(entry: ActivityEntryModel, names: ActivityNames): TypeSpec {
    val key = AnnotationSpec.builder(ClassKey::class)
        .addMember(format = "%T::class", entry.activity)
        .build()
    val provideFactory = FunSpec.builder(name = "provideFactory")
        .addAnnotation(Provides::class)
        .addAnnotation(IntoMap::class)
        .addAnnotation(key)
        .addParameter(EntryNames.COMPONENTS, names.componentFactory)
        .returns(StrataNames.activityComponentFactory)
        .addCode(createFactoryBody(entry.params))
        .build()
    return createBindingsObject(
        names.bindings,
        createModuleAnnotation(subcomponents = listOf(names.component)),
        functions = listOf(provideFactory),
    )
}

private fun createFactoryBody(params: TypeName?): CodeBlock {
    val create = "${EntryNames.COMPONENTS}.${EntryNames.CREATE}"
    return if (params == null) {
        CodeBlock.of(format = "return·%T·{·_·->·$create()·}\n", StrataNames.activityComponentFactory)
    } else {
        CodeBlock.of(
            format = "return·%T·{·params·->·$create(params·as·%T)·}\n",
            StrataNames.activityComponentFactory,
            params,
        )
    }
}

// Компонент Activity: живёт вместе с её ViewModel, данные из Intent получает при создании.
private fun createComponent(entry: ActivityEntryModel, names: ActivityNames): TypeSpec {
    val subcomponent = createSubcomponentAnnotation(listOf(names.partsBindings) + entry.modules)
    val activityComponent = StrataNames.activityComponent
        .parameterizedBy(
            entry.view,
            entry.viewModel,
            entry.router,
            entry.activity,
        )
    val params = entry.params
    val instances = listOfNotNull(params?.let { type -> "params" to type })
    return TypeSpec.interfaceBuilder(names.component)
        .addModifiers(KModifier.INTERNAL)
        .addSuperinterface(activityComponent)
        .addAnnotation(subcomponent)
        .addAnnotation(StrataNames.screenScope)
        .addType(createFactory(names.component, instances))
        .build()
}

// Фабрики Router и View: каждый новый — из нового компонента.
private fun createPartsBindings(entry: ActivityEntryModel, names: ActivityNames): TypeSpec {
    val routerComponents = listOf(names.routerComponent).filter { _ -> entry.hasRouterComponent }
    return createBindingsObject(
        names.partsBindings,
        createModuleAnnotation(subcomponents = routerComponents + names.viewComponent),
        functions = listOf(createRoutersFunction(entry, names), createViewsFunction(entry, names)),
    )
}

private fun createRoutersFunction(entry: ActivityEntryModel, names: ActivityNames): FunSpec {
    val routerFactory = StrataNames.activityRouterFactory
        .parameterizedBy(entry.router)
    val function = FunSpec.builder(name = "provideRouters")
        .addAnnotation(Provides::class)
        .returns(routerFactory)
    if (entry.hasRouterComponent) {
        function.addParameter(EntryNames.COMPONENTS, names.routerComponentFactory)
            .addStatement(
                format = "return·%T·{·$HOLDER,·$CLOSER,·$LOGGER·->·${EntryNames.COMPONENTS}.${EntryNames.CREATE}" +
                    "($HOLDER,·$CLOSER,·$LOGGER).${EntryNames.ROUTER}()·}",
                StrataNames.activityRouterFactory,
            )
    } else {
        function.addStatement(
            format = "return·%T·{·_,·_,·$LOGGER·->·%T($LOGGER)·}",
            StrataNames.activityRouterFactory,
            StrataNames.noNavigationRouter,
        )
    }
    return function.build()
}

private fun createViewsFunction(entry: ActivityEntryModel, names: ActivityNames): FunSpec {
    val viewFactory = StrataNames.activityViewFactory
        .parameterizedBy(entry.view)
    return FunSpec.builder(name = "provideViews")
        .addAnnotation(Provides::class)
        .addParameter(EntryNames.COMPONENTS, names.viewComponentFactory)
        .returns(viewFactory)
        .addStatement(
            format = "return·%T·{·stack·->·${EntryNames.COMPONENTS}.${EntryNames.CREATE}(stack).$VIEW()·}",
            StrataNames.activityViewFactory,
        )
        .build()
}

// Навигацию, закрытие и лог видит только Router: у ViewModel они удержали бы старую Activity после поворота.
private fun createRouterComponent(entry: ActivityEntryModel, names: ActivityNames): TypeSpec {
    return createPartComponent(
        names.routerComponent,
        result = EntryNames.ROUTER to entry.router,
        instances = listOf(
            HOLDER to StrataNames.navigationHolder,
            CLOSER to StrataNames.activityCloser,
            LOGGER to StrataNames.logger,
        ),
    )
}

// Место для стека экранов видит только View — по той же причине.
private fun createViewComponent(entry: ActivityEntryModel, names: ActivityNames): TypeSpec {
    return createPartComponent(
        names.viewComponent,
        result = VIEW to entry.view,
        instances = listOf("stack" to StrataNames.stackSlot),
    )
}

private fun createPartComponent(
    name: ClassName,
    result: Pair<String, TypeName>,
    instances: List<Pair<String, TypeName>>,
): TypeSpec {
    val subcomponent = AnnotationSpec.builder(Subcomponent::class)
        .build()
    val component = createSubcomponent(
        name,
        subcomponent,
        result,
    )
    return component.addType(createFactory(name, instances))
        .build()
}

private fun createModuleAnnotation(subcomponents: List<ClassName>): AnnotationSpec {
    val references = createModuleReferences(subcomponents)
        .joinToCode(prefix = "subcomponents = [", suffix = "]")
    return AnnotationSpec.builder(Module::class)
        .addMember(references)
        .build()
}
