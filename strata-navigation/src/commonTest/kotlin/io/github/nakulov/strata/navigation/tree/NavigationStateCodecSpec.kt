package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

class NavigationStateCodecSpec : BehaviorSpec({
    val codec = NavigationStateCodec(makeCodecScreens().serializersModule)

    shouldReturnTest(expected = CODEC_JSON) {
        codec.encode(makeCodecState())
    }
    shouldReturnTest(expected = makeCodecState()) {
        codec.decode(CODEC_JSON)
    }
})
