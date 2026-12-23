package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.TypeSpec
import dagger.Module
import dagger.Provides
import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel

// Даёт частям экрана фабрику Router: каждый новый Router — из нового компонента.
internal fun createRouterBindings(entry: ScreenEntryModel, names: EntryNames): TypeSpec {
    val module = AnnotationSpec.builder(Module::class)
        .addMember(format = EntryNames.SUBCOMPONENTS_FORMAT, names.routerComponent)
        .build()
    val routerFactory = StrataNames.routerFactory
        .parameterizedBy(entry.router)
    val provideRouters = FunSpec.builder(name = "provideRouters")
        .addAnnotation(Provides::class)
        .addParameter(EntryNames.COMPONENTS, names.routerComponentFactory)
        .returns(routerFactory)
        .addStatement(
            format = "return·%T·{·navigator,·logger·->·${EntryNames.COMPONENTS}.${EntryNames.CREATE}" +
                "(navigator,·logger).${EntryNames.ROUTER}()·}",
            StrataNames.routerFactory,
        )
        .build()
    return TypeSpec.objectBuilder(names.routerBindings)
        .addModifiers(KModifier.INTERNAL)
        .addAnnotation(module)
        .addFunction(provideRouters)
        .build()
}
