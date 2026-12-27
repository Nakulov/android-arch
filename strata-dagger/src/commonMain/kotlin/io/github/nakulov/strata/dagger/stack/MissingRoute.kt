package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.strata.navigation.Route

// Объясняет, почему в стеке stackName нет экрана: объявлен в других стеках или не объявлен вовсе.
internal class MissingRoute(
    private val stackName: String,
    private val stacksByRoute: Map<String, List<String>>,
) {

    fun createMessage(route: Route): String {
        val routeClass = route::class
        val routeName = routeClass.simpleName
        val stacks = stacksByRoute[routeClass.qualifiedName]
            ?.joinToString()
        return if (stacks == null) {
            "Экран $routeName не объявлен ни в одном стеке: добавь @ScreenEntry или подключи его модуль к приложению"
        } else {
            "Экран $routeName объявлен в $stacks, а открыт в $stackName: открой его в $stacks или объяви и в $stackName"
        }
    }
}
