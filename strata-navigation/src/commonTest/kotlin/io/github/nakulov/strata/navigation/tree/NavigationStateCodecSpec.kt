package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.makeTreeState
import io.kotest.core.spec.style.BehaviorSpec

class NavigationStateCodecSpec : BehaviorSpec({
    val codec = NavigationStateCodec(makeCodecScreens().serializersModule)

    withJson(json = codec.json) {
        shouldDecodeTest(resource = CODEC_RESOURCE, expected = makeCodecState())
        shouldEncodeTest(value = makeCodecState(), resource = CODEC_RESOURCE)
        shouldDecodeTest(resource = CODEC_TABS_RESOURCE, expected = makeTreeState())
        shouldEncodeTest(value = makeTreeState(), resource = CODEC_TABS_RESOURCE)
        shouldDecodeTest(resource = CODEC_OPENER_RESOURCE, expected = makeCodecOpenerState())
        shouldEncodeTest(value = makeCodecOpenerState(), resource = CODEC_OPENER_RESOURCE)
        shouldDecodeTest(resource = CODEC_HOST_RESULT_RESOURCE, expected = makeCodecHostResultState())
        shouldEncodeTest(value = makeCodecHostResultState(), resource = CODEC_HOST_RESULT_RESOURCE)
    }
    // Образцы выше идут через codec.json и не вызывают encode и decode: без этого прогона они не покрыты,
    // а порог покрытия не снижается (KT-TEST-7).
    shouldReturnTest(expected = makeCodecState(), options = TestOptions(name = "encode и decode — круг без потерь")) {
        codec.decode(codec.encode(makeCodecState()))
    }
})
