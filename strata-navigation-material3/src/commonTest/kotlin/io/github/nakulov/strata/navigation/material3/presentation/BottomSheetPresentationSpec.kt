package io.github.nakulov.strata.navigation.material3.presentation

import androidx.navigation3.runtime.get
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.kotest.core.spec.style.BehaviorSpec

class BottomSheetPresentationSpec : BehaviorSpec({
    shouldReturnTest(expected = BottomSheetPresentation(isDismissibleOnBack = false, hasPartialHeight = true)) {
        BottomSheetPresentation(isDismissibleOnBack = false, hasPartialHeight = true)
            .metadata[BottomSheetPresentation.Key]
    }

    shouldThrowWithMessageTest<IllegalArgumentException>(
        message = "Промежуточная высота без свайпа: развернуть sheet пользователю нечем",
    ) {
        BottomSheetPresentation(isDismissibleOnSwipe = false, hasPartialHeight = true)
    }
})
