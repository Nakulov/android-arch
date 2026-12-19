package io.github.nakulov.strata.screen.test

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataScreenHostApi
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher

/**
 * Шаги сценария [runScreenTest]: повторяют то, что с экраном делает `StrataScreen`.
 *
 * ### Как работает
 * Сценарий начинают с [create]: до него фичи не запущены. Дальше вызывают действия [viewModel] и меняют видимость.
 *
 * ### Пример
 * ```
 * create()
 * visible()
 * viewModel.search(query = "kotlin")
 * saveAndRecreate()
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия экрана
 * @param ROUTER Router экрана
 * @param VM ViewModel экрана
 * @param router Router, который получает News навигации
 * @param logger лог экрана
 * @param viewModelSupplier создаёт ViewModel
 * @param scope scope теста
 */
@OptIn(ExperimentalCoroutinesApi::class, StrataScreenHostApi::class)
public class ScreenTestScope<
    STATE : ViewState,
    EVENT : ViewNews,
    ACTIONS : ViewActions,
    ROUTER : Router<*, ACTIONS>,
    VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
    >
internal constructor(
    private val router: ROUTER,
    private val logger: StrataScreenLogger,
    private val viewModelSupplier: () -> VM,
    private val scope: TestScope,
) {

    /**
     * ViewModel экрана. После [saveAndRecreate] здесь новая, прежнюю не используют.
     */
    public var viewModel: VM = viewModelSupplier()
        private set

    private val recordedEvents = mutableListOf<EVENT>()

    private var handle = SavedStateHandle()

    init {
        record(viewModel)
    }

    /**
     * Открывает экран: запускает фичи и вызывает `onCreate` у ViewModel.
     */
    public fun create() {
        viewModel.connect(
            handle = handle,
            router = router,
            logger = logger,
        )
    }

    /**
     * Показывает экран: вызывает `onVisible` с причиной, по которой он был скрыт.
     */
    public fun visible() {
        viewModel.dispatchVisible()
    }

    /**
     * Скрывает экран: вызывает `onHidden`. Ничего не делает, если экран не показан.
     *
     * @param reason почему экран скрылся
     */
    public fun hidden(reason: VisibilityReason) {
        viewModel.dispatchHidden(reason)
    }

    /**
     * Имитирует убийство процесса: сохраняет фичи, создаёт новую ViewModel, восстанавливает фичи и вызывает `onCreate`.
     * Экран после этого скрыт, показывает его [visible].
     *
     * На Android сохранению нужен настоящий `Bundle`, поэтому такой тест запускают на десктопе или с Robolectric.
     */
    public fun saveAndRecreate() {
        val saved = handle.savedStateProvider()
            .saveState()
        cancel()
        handle = SavedStateHandle.createHandle(restoredState = saved, defaultState = null)
        viewModel = viewModelSupplier()
        record(viewModel)
        create()
    }

    internal fun takeSnapshot(): ScreenSnapshot<STATE, EVENT> {
        val viewState = viewModel.viewState
            .value
        return ScreenSnapshot(viewState = viewState, events = recordedEvents.toList())
    }

    internal fun cancel() {
        viewModel.viewModelScope
            .cancel()
    }

    private fun record(screenViewModel: VM) {
        scope.backgroundScope
            .launch(UnconfinedTestDispatcher(scope.testScheduler)) {
                screenViewModel.events
                    .collect { event -> recordedEvents += event }
            }
    }
}
