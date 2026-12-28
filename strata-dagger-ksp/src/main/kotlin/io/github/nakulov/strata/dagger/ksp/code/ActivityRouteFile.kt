package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.joinToCode
import dagger.Module
import dagger.Subcomponent
import io.github.nakulov.strata.dagger.ksp.entry.ActivityAnswer
import io.github.nakulov.strata.dagger.ksp.entry.ActivityRouteModel

// Функция созданного компонента, которая отдаёт контракт.
private const val CONTRACT = "contract"

// Созданный код маршрута в другую Activity. Контракт создаёт свой компонент: его модули остальной стек не видит.
internal fun createActivityRouteFile(entry: ActivityRouteModel, names: EntryNames): FileSpec {
    val file = FileSpec.builder(names.module)
        .addAnnotation(createGeneratedApiOptIn())
        .addType(createIncludingModule(names.module, listOf(names.bindings)))
    val answer = entry.answer
    if (answer == null) {
        file.addType(createPlainBindings(entry, names))
    } else {
        file.addType(
            createAnswerBindings(
                entry,
                answer,
                names,
            ),
        )
            .addType(
                createContractComponent(
                    entry,
                    answer,
                    names,
                ),
            )
    }
    return file.build()
}

private fun createPlainBindings(entry: ActivityRouteModel, names: EntryNames): TypeSpec {
    val provideFactory = createFactoryProvider()
        .addStatement(
            format = "return·%M<%T>(%M.intentFunction)",
            StrataNames.activity,
            entry.route,
            entry.property,
        )
        .build()
    val module = AnnotationSpec.builder(Module::class)
        .build()
    return createBindingsObject(
        names,
        module,
        provideFactory,
    )
}

private fun createAnswerBindings(
    entry: ActivityRouteModel,
    answer: ActivityAnswer,
    names: EntryNames,
): TypeSpec {
    val module = AnnotationSpec.builder(Module::class)
        .addMember(format = EntryNames.SUBCOMPONENTS_FORMAT, names.component)
        .build()
    val provideFactory = createFactoryProvider()
        .addParameter(EntryNames.COMPONENTS, names.componentFactory)
        .addStatement(
            format = "return·%M<%T,·%T>(${EntryNames.COMPONENTS}.${EntryNames.CREATE}().$CONTRACT())",
            StrataNames.activity,
            entry.route,
            answer.result,
        )
        .build()
    return createBindingsObject(
        names,
        module,
        provideFactory,
    )
}

private fun createContractComponent(
    entry: ActivityRouteModel,
    answer: ActivityAnswer,
    names: EntryNames,
): TypeSpec {
    val modules = createModuleReferences(entry.modules)
        .joinToCode(prefix = "modules = [", suffix = "]")
    val subcomponent = AnnotationSpec.builder(Subcomponent::class)
        .addMember(modules)
        .build()
    val component = createSubcomponent(
        names.component,
        subcomponent,
        result = CONTRACT to answer.contract,
    )
    return component.addType(createFactory(names.component, instances = emptyList()))
        .build()
}
