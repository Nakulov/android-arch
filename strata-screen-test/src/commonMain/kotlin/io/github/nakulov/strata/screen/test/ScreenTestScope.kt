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
 * Шаги сценария ViewModel экрана: [create] — первое подключение, как у `StrataScreen`; [visible] и [hidden] —
 * видимость; [saveAndRecreate] — убийство процесса. [viewModel] — ViewModel сценария, после [saveAndRecreate] —
 * новая.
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

    public var viewModel: VM = viewModelSupplier()
        private set

    private val recordedEvents = mutableListOf<EVENT>()

    private var handle = SavedStateHandle()

    init {
        record(viewModel)
    }

    /** Первое подключение: восстановление фич, запуск, `onCreate`. */
    public fun create() {
        viewModel.connect(
            handle = handle,
            router = router,
            logger = logger,
        )
    }

    /** Экран стал виден — `onVisible` с причиной последнего скрытия. */
    public fun visible() {
        viewModel.dispatchVisible()
    }

    /** Экран скрылся по [reason]. */
    public fun hidden(reason: VisibilityReason) {
        viewModel.dispatchHidden(reason)
    }

    /**
     * Убийство процесса: сохраняет хранилище экрана, отменяет scope ViewModel, создаёт следующую той же фабрикой и
     * подключает к восстановленному хранилищу — восстановление фич, запуск, `onCreate`.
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
