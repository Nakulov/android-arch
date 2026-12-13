package io.github.nakulov.strata.navigation.screen

import androidx.compose.ui.window.DialogProperties
import androidx.navigation3.scene.DialogSceneStrategy
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

class DialogPresentationSpec : BehaviorSpec({
    shouldReturnTest(
        expected = DialogSceneStrategy.dialog(
            DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        ),
    ) {
        DialogPresentation(isDismissibleOnBack = false, isDismissibleOnClickOutside = false)
            .metadata
    }
})
