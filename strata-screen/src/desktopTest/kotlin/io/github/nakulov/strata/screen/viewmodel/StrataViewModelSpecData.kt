package io.github.nakulov.strata.screen.viewmodel

import androidx.lifecycle.SavedStateHandle
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestSaver
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewModel
import io.mockk.mockk

const val VIEW_MODEL_INITIAL_COUNT = 4
const val VIEW_MODEL_SAVED_COUNT = 7
const val VIEW_MODEL_COUNTED_COUNT = 2
const val VIEW_MODEL_FOREIGN_COUNT = 5
const val VIEW_MODEL_NOT_RESTORED = "TestViewModel: connect до restore"
const val VIEW_MODEL_UNHANDLED_NEWS = "TestViewModel: News без получателя — Counted(count=2)"
const val VIEW_MODEL_FOREIGN_EVENT = "TestViewModel: событие Foreign(count=5) не типа Shown"
const val VIEW_MODEL_NO_EVENTS_FOREIGN = "NoEventsViewModel: событие Shown(count=5) не типа NoEvents"
const val VIEW_MODEL_CANCELLED_ACCEPT = "ScreenTestFeature: accept после отмены scope — Count(value=7)"

// Handle, как его отдаёт система после убийства процесса: в нём сохранено VIEW_MODEL_SAVED_COUNT.
@OptIn(StrataScreenHostApi::class)
fun makeSavedHandle(): SavedStateHandle {
    val sourceHandle = SavedStateHandle()
    val source = TestViewModel(
        ScreenTestFeature(initialCount = VIEW_MODEL_SAVED_COUNT, saver = ScreenTestSaver()),
        mockk<ScreenTestEvents>(relaxUnitFun = true),
    )
    source.restore(sourceHandle)
    return SavedStateHandle.createHandle(
        restoredState = sourceHandle.savedStateProvider()
            .saveState(),
        defaultState = null,
    )
}
