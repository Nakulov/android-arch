package io.github.nakulov.strata.sample.windows.main.feature.windows

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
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
        postProcessor = { _, effect ->
            when (effect) {
                is WindowsAction.ChangeText -> emptyList()

                is WindowsAction.ShowDialog -> listOf(Reaction.Out(news = WindowsNavigation.OpenDialog))

                is WindowsAction.OpenPage ->
                    listOf(Reaction.Out(news = WindowsNavigation.OpenPage(number = FIRST_PAGE)))

                is WindowsAction.OpenWindow ->
                    listOf(Reaction.Out(news = WindowsNavigation.OpenWindow(number = FIRST_PAGE)))
            }
        },
        saver = WindowsSaver(),
    )
