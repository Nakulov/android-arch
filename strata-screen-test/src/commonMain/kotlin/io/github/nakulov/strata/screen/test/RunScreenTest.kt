package io.github.nakulov.strata.screen.test

import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private const val NO_SNAPSHOT = "Сценарий экрана не завершился: runTest вернулся без снимка"

/**
 * Выполняет сценарий экрана без Compose и возвращает то, что увидела бы View.
 *
 * ### Когда
 * Тест проверяет ViewModel вместе с настоящими фичами и Router. Навигацию проверяют по командам `RecordingNavigator`
 * из `strata-navigation-test`.
 *
 * ### Как работает
 * На время сценария `Dispatchers.Main` заменён тестовым. Поэтому ViewModel создаёт сам сценарий, а не тест заранее.
 *
 * ### Пример
 * ```
 * val snapshot = runScreenTest(
 *     router = SearchRouter(navigator, logger),
 *     logger = logger,
 *     viewModelSupplier = { SearchViewModel(SearchFeature(repository)) },
 * ) {
 *     create()
 *     visible()
 *     viewModel.search(query = "kotlin")
 * }
 * snapshot.viewState shouldBe expectedState
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия экрана
 * @param ROUTER Router экрана
 * @param VM ViewModel экрана
 * @param router Router, который получает News навигации
 * @param logger лог экрана; обычно мок
 * @param viewModelSupplier создаёт ViewModel с новыми фичами; вызывается ещё раз при `saveAndRecreate`
 * @param scenarioConsumer шаги сценария
 * @return состояние View и все её события к концу сценария
 * @throws IllegalStateException если сценарий не завершился и снимка нет
 */
@OptIn(ExperimentalCoroutinesApi::class)
public fun <
    STATE : ViewState,
    EVENT : ViewNews,
    ACTIONS : ViewActions,
    ROUTER : Router<*, ACTIONS>,
    VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
    > runScreenTest(
    router: ROUTER,
    logger: StrataScreenLogger,
    viewModelSupplier: () -> VM,
    scenarioConsumer: ScreenTestScope<STATE, EVENT, ACTIONS, ROUTER, VM>.() -> Unit,
): ScreenSnapshot<STATE, EVENT> {
    var snapshot: ScreenSnapshot<STATE, EVENT>? = null
    // runTest на JVM (Android, десктоп) завершается до возврата: снимок готов к return.
    runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val screenScope = ScreenTestScope(
                router = router,
                logger = logger,
                viewModelSupplier = viewModelSupplier,
                scope = this,
            )
            screenScope.scenarioConsumer()
            snapshot = screenScope.takeSnapshot()
            screenScope.cancel()
        } finally {
            Dispatchers.resetMain()
        }
    }
    return checkNotNull(snapshot) { NO_SNAPSHOT }
}
