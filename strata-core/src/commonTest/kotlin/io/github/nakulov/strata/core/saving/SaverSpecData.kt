package io.github.nakulov.strata.core.saving

import kotlinx.serialization.serializer

const val ENCODED_STATE = "закодировано"

fun makeIdentitySaver(): Saver<Int, Int> {
    return object : Saver<Int, Int>(serializer<Int>()) {

        override fun save(state: Int): Int {
            return state
        }

        override fun restore(initial: Int, saved: Int): Int {
            return saved
        }
    }
}
