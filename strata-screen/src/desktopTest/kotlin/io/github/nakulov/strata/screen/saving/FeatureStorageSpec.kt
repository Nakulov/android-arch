package io.github.nakulov.strata.screen.saving

import androidx.lifecycle.SavedStateHandle
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestSaver
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class FeatureStorageSpec : BehaviorSpec({
    given(name = "две фичи одного класса и фича без Saver") {
        val sourceHandle = SavedStateHandle()
        FeatureStorage(sourceHandle).register(
            listOf(
                ScreenTestFeature(initialCount = STORAGE_SAVED_COUNT, saver = ScreenTestSaver()),
                ScreenTestFeature(initialCount = STORAGE_SECOND_COUNT, saver = ScreenTestSaver()),
                ScreenTestFeature(initialCount = STORAGE_SAVED_COUNT),
            ),
        )
        val first = ScreenTestFeature(initialCount = STORAGE_INITIAL_COUNT, saver = ScreenTestSaver())
        val second = ScreenTestFeature(initialCount = STORAGE_INITIAL_COUNT, saver = ScreenTestSaver())
        val plain = ScreenTestFeature(initialCount = STORAGE_INITIAL_COUNT)
        `when` {
            val restoredHandle = SavedStateHandle.createHandle(
                restoredState = sourceHandle.savedStateProvider()
                    .saveState(),
                defaultState = null,
            )
            FeatureStorage(restoredHandle).restore(
                listOf(
                    first,
                    second,
                    plain,
                ),
            )
            then {
                first.state
                    .value shouldBe STORAGE_SAVED_COUNT
                second.state
                    .value shouldBe STORAGE_SECOND_COUNT
                plain.state
                    .value shouldBe STORAGE_INITIAL_COUNT
            }
        }
    }
    given(name = "сохранённого нет") {
        val feature = ScreenTestFeature(initialCount = STORAGE_INITIAL_COUNT, saver = ScreenTestSaver())
        `when` {
            FeatureStorage(SavedStateHandle()).restore(listOf(feature))
            then {
                feature.state
                    .value shouldBe STORAGE_INITIAL_COUNT
            }
        }
    }
    given(name = "ключи фич одного класса") {
        val handle = SavedStateHandle()
        FeatureStorage(handle).register(
            listOf(
                ScreenTestFeature(initialCount = STORAGE_SAVED_COUNT, saver = ScreenTestSaver()),
                ScreenTestFeature(initialCount = STORAGE_SECOND_COUNT, saver = ScreenTestSaver()),
            ),
        )
        // Ключ строится из qualifiedName класса: без kotlin-reflect на JVM он доступен, и ключи фич не сливаются.
        shouldReturnTest(expected = setOf(STORAGE_FEATURE_KEY, STORAGE_SECOND_FEATURE_KEY)) {
            SavedStateHandle.createHandle(
                restoredState = handle.savedStateProvider()
                    .saveState(),
                defaultState = null,
            )
                .keys()
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(
        message = STORAGE_ANONYMOUS_ERROR,
        options = TestOptions(name = "register: фича без имени класса"),
    ) {
        FeatureStorage(SavedStateHandle()).register(listOf(makeAnonymousFeature()))
    }
    shouldThrowWithMessageTest<IllegalStateException>(
        message = STORAGE_ANONYMOUS_ERROR,
        options = TestOptions(name = "restore: фича без имени класса"),
    ) {
        FeatureStorage(SavedStateHandle()).restore(listOf(makeAnonymousFeature()))
    }
})
