package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec
import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel

// Весь созданный код одного объявления — один файл с именем модуля.
internal fun createEntryFile(entry: ScreenEntryModel): FileSpec {
    val names = EntryNames(entry.property)
    // Имя, а не OptIn::class: компилятор не даёт ссылаться на OptIn как на класс.
    val optIn = AnnotationSpec.builder(ClassName(packageName = "kotlin", "OptIn"))
        .addMember(format = "%T::class", StrataNames.generatedApi)
        .build()
    val file = FileSpec.builder(names.module)
        .addAnnotation(optIn)
        .addType(createModule(names))
        .addType(createBindings(entry, names))
        .addType(createComponent(entry, names))
    if (entry.router != StrataNames.noNavigationRouter) {
        file.addType(createRouterComponent(entry, names))
            .addType(createRouterBindings(entry, names))
    }
    return file.build()
}
