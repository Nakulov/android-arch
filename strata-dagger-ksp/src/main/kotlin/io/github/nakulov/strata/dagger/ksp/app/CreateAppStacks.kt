package io.github.nakulov.strata.dagger.ksp.app

import com.google.devtools.ksp.getClassDeclarationByName
import com.google.devtools.ksp.processing.Resolver
import com.squareup.kotlinpoet.ClassName
import io.github.nakulov.strata.dagger.ksp.code.AppStack
import io.github.nakulov.strata.dagger.ksp.code.StrataNames
import io.github.nakulov.strata.dagger.ksp.code.getStackModulesName
import io.github.nakulov.strata.dagger.ksp.index.IndexedModules
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation

private const val STACK_SUFFIX = "Stack"

// Стеки, у которых есть экраны или Activity, и основной — всегда. Порядок — по имени: созданный код не зависит от
// порядка модулей в classpath.
internal fun createAppStacks(resolver: Resolver, indexed: IndexedModules): List<AppStack> {
    val screensByStack = indexed.screens
        .groupBy { screen ->
            val entry = screen.routeEntry
            entry.stack
        }
    val activitiesByStack = indexed.activities
        .sortedBy { activity -> activity.activity }
        .groupBy { activity -> activity.stack }
    val stacks = (screensByStack.keys + activitiesByStack.keys + StrataNames.mainStack).sorted()
    val shortNames = stacks.map { stack -> createShortName(stack) }
    return stacks.map { stack ->
        val shortName = createShortName(stack)
        val screenModules = screensByStack[stack].orEmpty()
            .map { screen -> screen.module }
            .sorted()
        val activities = activitiesByStack[stack].orEmpty()
        AppStack(
            stack = stack,
            name = shortName.takeIf { _ -> shortNames.count { name -> name == shortName } == 1 }
                ?: createLongName(stack),
            modules = findStackModules(resolver, stack) + screenModules +
                activities.map { activity -> activity.module },
            activities = activities.map { activity -> activity.activity },
        )
    }
}

private fun findStackModules(resolver: Resolver, stack: ClassName): List<ClassName> {
    val declaration = requireNotNull(resolver.getClassDeclarationByName(stack.canonicalName))
    return listOf(getStackModulesName(stack)).filter { _ -> declaration.hasAnnotation(StrataTypes.STACK_MODULES) }
}

// Имя всегда кончается на Stack: по нему созданный код исключают из покрытия.
private fun createShortName(stack: ClassName): String {
    val names = stack.simpleNames
    return names.joinToString(separator = "")
        .removeSuffix(STACK_SUFFIX) + STACK_SUFFIX
}

// Два стека с одним коротким именем: имя — из полного. Суффикс остаётся: в одном пакете Filter и FilterStack
// отличаются только им.
private fun createLongName(stack: ClassName): String {
    val packageName = stack.packageName
    val prefix = packageName.split(".")
        .joinToString(separator = "") { word -> word.replaceFirstChar { char -> char.uppercase() } }
    val names = stack.simpleNames
    return prefix + names.joinToString(separator = "") + STACK_SUFFIX
}
