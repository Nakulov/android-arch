package io.github.nakulov.strata.sample.windows.main.feature.windows

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsAction
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsState
import io.github.nakulov.strata.sample.windows.main.feature.windows.saving.WindowsSaver
import io.github.nakulov.strata.sample.windows.main.router.WindowsNavigation

private const val INITIAL_TEXT = "Esc в поле ввода уводит назад — поведение Compose Multiplatform"
private const val FIRST_PAGE = 1

// Фича главного экрана: хранит текст поля ввода; диалог, страница и новое окно — News в Router.
internal class WindowsFeature :
    Feature<WindowsAction, WindowsState, WindowsAction, WindowsNavigation>(
        initialState = WindowsState(text = INITIAL_TEXT),
        actor = WindowsActor(),
        reducer = WindowsReducer,
        postProcessor = createReactions {
            on<WindowsAction.ShowDialog> { _, _ -> out(WindowsNavigation.OpenDialog) }
            on<WindowsAction.OpenPage> { _, _ -> out(WindowsNavigation.OpenPage(number = FIRST_PAGE)) }
            on<WindowsAction.OpenWindow> { _, _ -> out(WindowsNavigation.OpenWindow(number = FIRST_PAGE)) }
        },
        saver = WindowsSaver(),
    )
