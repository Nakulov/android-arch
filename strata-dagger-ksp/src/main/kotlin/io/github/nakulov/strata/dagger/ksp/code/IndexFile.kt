package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.TypeSpec
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry

private const val PACKAGE_SEPARATOR = "."
private const val WORD_SEPARATOR = "_"
private const val MODULE_FORMAT = "module = %T::class"
private const val ENTRY_FORMAT = "entry = %S"

// Указатель на модуль экрана: по нему модуль находит приложение.
internal fun createIndexFile(module: ClassName, routeEntry: RouteEntry): FileSpec {
    val annotation = AnnotationSpec.builder(StrataNames.moduleIndex)
        .addMember(MODULE_FORMAT, module)
        .addMember(format = "route = %T::class", routeEntry.route)
        .addMember(ENTRY_FORMAT, routeEntry.entry)
        .addMember(format = "stack = %T::class", routeEntry.stack)
        .addMember(format = "ownContainer = %S", getContainerName(routeEntry.ownContainer))
        .addMember(format = "parentContainer = %S", getContainerName(routeEntry.parentContainer))
        .build()
    return createFile(module, annotation)
}

// Аннотация не хранит null: нет контейнера — пустая строка. Вложенный класс отделён знаком $: по точкам IndexReader не
// отличил бы внешний класс от пакета.
private fun getContainerName(container: ClassName?): String {
    return container?.reflectionName()
        .orEmpty()
}

// Указатель на модуль контракта: contract — полный тип, entry — полное имя функции.
internal fun createContractIndexFile(
    module: ClassName,
    contract: String,
    entry: String,
): FileSpec {
    val annotation = AnnotationSpec.builder(StrataNames.contractIndex)
        .addMember(MODULE_FORMAT, module)
        .addMember(format = "contract = %S", contract)
        .addMember(ENTRY_FORMAT, entry)
        .build()
    return createFile(module, annotation)
}

// Пакет у всех указателей один, поэтому имя — из полного имени модуля. Подчёркивание удваивается, чтобы a.b_c и a_b.c
// не дали одно имя.
private fun createFile(module: ClassName, annotation: AnnotationSpec): FileSpec {
    val name = module.canonicalName
        .replace(WORD_SEPARATOR, WORD_SEPARATOR + WORD_SEPARATOR)
        .replace(PACKAGE_SEPARATOR, WORD_SEPARATOR)
    val index = TypeSpec.objectBuilder(name)
        .addAnnotation(annotation)
        .build()
    return FileSpec.builder(StrataNames.INDEX_PACKAGE, name)
        .addAnnotation(createGeneratedApiOptIn())
        .addType(index)
        .build()
}
