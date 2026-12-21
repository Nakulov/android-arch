package io.github.nakulov.strata.navigation.host.saving

import androidx.compose.runtime.saveable.SaveableStateRegistry
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

class ShellValuesSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val firstScene = mockk<SaveableStateRegistry> {
        every { performSave() } returns makeFirstSceneValues()
    }
    val secondScene = mockk<SaveableStateRegistry> {
        every { performSave() } returns makeSecondSceneValues()
    }
    val shellValues = ShellValues(makeSavedValues())

    shouldReturnTest(expected = makeSavedValues(), options = TestOptions(name = "сцен ещё не было")) {
        shellValues.getCurrent()
    }
    given(name = "вторая сцена вошла при живой первой") {
        shellValues.addScene(firstScene)
        shellValues.addScene(secondScene)
        shouldReturnTest(expected = makeSecondSceneValues()) {
            shellValues.getCurrent()
        }
    }
    given(name = "переход закончен — первая сцена ушла") {
        shellValues.addScene(firstScene)
        shellValues.addScene(secondScene)
        shellValues.removeScene(firstScene)
        shouldReturnTest(expected = makeSecondSceneValues()) {
            shellValues.getCurrent()
        }
    }
    given(name = "«назад» отменён — вторая сцена ушла") {
        shellValues.addScene(firstScene)
        shellValues.addScene(secondScene)
        shellValues.removeScene(secondScene)
        shouldReturnTest(expected = makeFirstSceneValues()) {
            shellValues.getCurrent()
        }
    }
    given(name = "ушли все сцены — остались значения последней") {
        shellValues.addScene(firstScene)
        shellValues.addScene(secondScene)
        shellValues.removeScene(firstScene)
        shellValues.removeScene(secondScene)
        shouldReturnTest(expected = makeSecondSceneValues()) {
            shellValues.getCurrent()
        }
    }
})
