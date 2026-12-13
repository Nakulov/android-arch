package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

class NavigationStateCodecSpec : BehaviorSpec({
    val codec = NavigationStateCodec(makeCodecScreens().serializersModule)

    withJson(json = codec.json) {
        shouldDecodeTest(resource = CODEC_RESOURCE, expected = makeCodecState())
        shouldEncodeTest(value = makeCodecState(), resource = CODEC_RESOURCE)
    }
    shouldReturnTest(expected = makeCodecState()) {
        codec.decode(codec.encode(makeCodecState()))
    }
})
