package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.FileSpec
import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel

// Весь созданный код одного объявления — один файл с именем модуля.
internal fun createEntryFile(entry: ScreenEntryModel, names: EntryNames): FileSpec {
    val file = FileSpec.builder(names.module)
        .addAnnotation(createGeneratedApiOptIn())
        .addType(createIncludingModule(names.module, listOf(names.bindings)))
        .addType(createBindings(entry, names))
        .addType(createComponent(entry, names))
    if (entry.router != StrataNames.noNavigationRouter) {
        file.addType(createRouterComponent(entry, names))
            .addType(createRouterBindings(entry, names))
    }
    return file.build()
}
