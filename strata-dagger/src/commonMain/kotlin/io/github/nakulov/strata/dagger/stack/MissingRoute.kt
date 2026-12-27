package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.strata.navigation.Route

private const val NAME_SEPARATOR = "."

// Объясняет, почему в стеке stackName нет экрана: объявлен в других стеках или не объявлен вовсе. Имена стеков —
// полные.
internal class MissingRoute(
    private val stackName: String,
    private val stacksByRoute: Map<String, List<String>>,
) {

    fun createMessage(route: Route): String {
        val routeClass = route::class
        val routeName = routeClass.simpleName
        val declaredStacks = stacksByRoute[routeClass.qualifiedName]
        return if (declaredStacks == null) {
            "Экран $routeName не объявлен ни в одном стеке: добавь @ScreenEntry или подключи его модуль к приложению"
        } else {
            createOtherStackMessage(routeName, declaredStacks)
        }
    }

    private fun createOtherStackMessage(routeName: String?, declaredStacks: List<String>): String {
        val fullNames = declaredStacks + stackName
        val shortNames = fullNames.map { name -> name.substringAfterLast(NAME_SEPARATOR) }
        // Стеки с одним коротким именем в разных пакетах различает только полное.
        val names = shortNames.takeIf { _ -> shortNames.distinct() == shortNames } ?: fullNames
        val stacks = names.dropLast(n = 1)
            .joinToString()
        val openedStack = names.last()
        return "Экран $routeName объявлен в $stacks, а открыт в $openedStack: открой его в $stacks или объяви и в " +
            openedStack
    }
}
