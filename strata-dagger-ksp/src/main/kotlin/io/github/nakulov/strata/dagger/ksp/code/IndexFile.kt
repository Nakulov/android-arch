package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.joinToCode
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry

private const val PACKAGE_SEPARATOR = "."
private const val WORD_SEPARATOR = "_"
private const val MODULE_FORMAT = "module = %T::class"
private const val ENTRY_FORMAT = "entry = %S"
private const val STACK_FORMAT = "stack = %T::class"

// Указатель на модуль экрана: по нему модуль находит приложение. uses — классы, из которых собран экран.
internal fun createIndexFile(
    module: ClassName,
    routeEntry: RouteEntry,
    uses: List<ClassName>,
): FileSpec {
    val annotation = AnnotationSpec.builder(StrataNames.moduleIndex)
        .addMember(MODULE_FORMAT, module)
        .addMember(format = "route = %T::class", routeEntry.route)
        .addMember(ENTRY_FORMAT, routeEntry.entry)
        .addMember(STACK_FORMAT, routeEntry.stack)
        .addMember(format = "ownContainer = %S", getContainerName(routeEntry.ownContainer))
        .addMember(format = "parentContainer = %S", getContainerName(routeEntry.parentContainer))
        .addMember(createUses(uses))
        .build()
    return createFile(module, annotation)
}

// Указатель на модуль Activity: activity — сам класс, uses — классы, из которых она собрана.
internal fun createActivityIndexFile(
    module: ClassName,
    activity: ClassName,
    stack: ClassName,
    uses: List<ClassName>,
): FileSpec {
    val annotation = AnnotationSpec.builder(StrataNames.activityIndex)
        .addMember(MODULE_FORMAT, module)
        // Имя для JVM: по нему Activity ищет себя при запуске.
        .addMember(format = "activity = %S", activity.reflectionName())
        .addMember(STACK_FORMAT, stack)
        .addMember(createUses(uses))
        .build()
    return createFile(module, annotation)
}

private fun createUses(uses: List<ClassName>): CodeBlock {
    return uses.map { used -> CodeBlock.of(format = "%S", used.canonicalName) }
        .joinToCode(prefix = "uses = [", suffix = "]")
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

// Указатель на класс с @Inject: viewModel — ViewModel своего класса экрана, у самой ViewModel пусто.
internal fun createInjectedIndexFile(injected: ClassName, viewModel: ClassName?): FileSpec {
    val viewModelName = viewModel?.canonicalName
        .orEmpty()
    val annotation = AnnotationSpec.builder(StrataNames.injectedIndex)
        .addMember(format = "name = %S", injected.canonicalName)
        .addMember(format = "viewModel = %S", viewModelName)
        .build()
    return createFile(injected, annotation)
}

// Пакет у всех указателей один, поэтому имя — из полного имени класса, на который он указывает. Подчёркивание
// удваивается, чтобы a.b_c и a_b.c не дали одно имя.
private fun createFile(target: ClassName, annotation: AnnotationSpec): FileSpec {
    val name = target.canonicalName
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
