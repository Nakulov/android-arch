package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.TypeSpec
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry

private const val PACKAGE_SEPARATOR = "."
private const val WORD_SEPARATOR = "_"

// Указатель на модуль экрана: по нему модуль находит приложение. Пакет у всех указателей один, поэтому имя — из
// полного имени модуля. Подчёркивание удваивается, чтобы a.b_c и a_b.c не дали одно имя.
internal fun createIndexFile(module: ClassName, routeEntry: RouteEntry): FileSpec {
    val name = module.canonicalName
        .replace(WORD_SEPARATOR, WORD_SEPARATOR + WORD_SEPARATOR)
        .replace(PACKAGE_SEPARATOR, WORD_SEPARATOR)
    val annotation = AnnotationSpec.builder(StrataNames.moduleIndex)
        .addMember(format = "module = %T::class", module)
        .addMember(format = "route = %T::class", routeEntry.route)
        .addMember(format = "entry = %S", routeEntry.entry)
        .build()
    val index = TypeSpec.objectBuilder(name)
        .addAnnotation(annotation)
        .build()
    return FileSpec.builder(StrataNames.INDEX_PACKAGE, name)
        .addAnnotation(createGeneratedApiOptIn())
        .addType(index)
        .build()
}
