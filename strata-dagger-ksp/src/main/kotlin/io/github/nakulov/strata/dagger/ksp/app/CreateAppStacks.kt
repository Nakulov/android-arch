package io.github.nakulov.strata.dagger.ksp.app

import com.squareup.kotlinpoet.ClassName
import io.github.nakulov.strata.dagger.ksp.code.AppStack
import io.github.nakulov.strata.dagger.ksp.code.StrataNames
import io.github.nakulov.strata.dagger.ksp.index.IndexedScreen

private const val STACK_SUFFIX = "Stack"

// Стеки, у которых есть экраны, и основной — всегда. Порядок — по имени: созданный код не зависит от порядка модулей в
// classpath.
internal fun createAppStacks(screens: Set<IndexedScreen>): List<AppStack> {
    val screensByStack = screens.groupBy { screen ->
        val entry = screen.routeEntry
        entry.stack
    }
    val stacks = (screensByStack.keys + StrataNames.mainStack).sorted()
    val shortNames = stacks.map { stack -> createShortName(stack) }
    return stacks.map { stack ->
        val shortName = createShortName(stack)
        AppStack(
            stack = stack,
            name = shortName.takeIf { _ -> shortNames.count { name -> name == shortName } == 1 }
                ?: createLongName(stack),
            modules = screensByStack[stack].orEmpty()
                .map { screen -> screen.module }
                .sorted(),
        )
    }
}

// Имя всегда кончается на Stack: по нему созданный код исключают из покрытия.
private fun createShortName(stack: ClassName): String {
    val names = stack.simpleNames
    return names.joinToString(separator = "")
        .removeSuffix(STACK_SUFFIX) + STACK_SUFFIX
}

// Два стека с одним коротким именем в разных пакетах: имя — из полного.
private fun createLongName(stack: ClassName): String {
    val packageName = stack.packageName
    val prefix = packageName.split(".")
        .joinToString(separator = "") { word -> word.replaceFirstChar { char -> char.uppercase() } }
    return prefix + createShortName(stack)
}
