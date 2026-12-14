package io.github.nakulov.strata.core.saving

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.fixture.FIRST_ID
import io.github.nakulov.strata.core.fixture.INITIAL_STATE
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import kotlinx.serialization.serializer

class SaverSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val saver = makeIdentitySaver()
    val encoder = mockk<StateEncoder<String>> {
        every { encode(serializer<Int>(), FIRST_ID) } returns ENCODED_STATE
    }
    val decoder = mockk<StateDecoder>()

    shouldReturnTest(expected = ENCODED_STATE) {
        saver.encode(FIRST_ID, encoder)
    }
    withGivens(
        nameFn = { case -> "сохранено: ${case.arg1}" },
        case(arg1 = FIRST_ID, arg2 = FIRST_ID),
        case(arg1 = null, arg2 = INITIAL_STATE),
    ) { saved, expected ->
        every { decoder.decode(serializer<Int>()) } returns saved
        shouldReturnTest(expected) {
            saver.decode(INITIAL_STATE, decoder)
        }
    }
})
