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
 * Сценарий ViewModel экрана без Compose и записи стека: подключает фичи, [router] и [logger], как `StrataScreen`,
 * и возвращает снимок того, что видит View в конце. ViewModel создаёт [viewModelSupplier] — после подмены
 * `Dispatchers.Main`: `viewStateOf` запускает сбор в `viewModelScope` уже в конструкторе. Router — настоящий, с
 * `RecordingNavigator` из `strata-navigation-test`: навигация проверяется списком команд. `SavedStateHandle` на
 * Android — `Bundle`: `saveAndRecreate` — в тестах десктопа или с Robolectric.
 *
 * ```
 * val snapshot = runScreenTest(router, logger, viewModelSupplier = { SearchViewModel(search, mapper) }) {
 *     create()
 *     visible()
 *     viewModel.search(query = "kotlin")
 * }
 * snapshot.viewState shouldBe expectedState
 * ```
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
