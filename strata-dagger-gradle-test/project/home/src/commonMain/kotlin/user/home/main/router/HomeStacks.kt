package user.home.main.router

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.contract.createRoute
import user.history.api.HistoryContract
import user.search.api.SearchContract
import javax.inject.Inject

// Первые экраны обоих стеков — из других модулей: граф соберётся, только если приложение видит оба контракта.
internal class HomeStacks
@Inject constructor(
    private val search: SearchContract,
    private val history: HistoryContract,
) : ContainerStacks<HomeRoute> {

    override fun createStartRoutes(route: HomeRoute): List<Route> {
        return listOf(search.createRoute(), history.createRoute())
    }
}
