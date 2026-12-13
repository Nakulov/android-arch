package io.github.nakulov.strata.navigation

import kotlin.uuid.Uuid

// Обёртка над Uuid.random(): системный вызов — только здесь.
internal class UuidSupplier : () -> String {

    override fun invoke(): String {
        return Uuid.random()
            .toString()
    }
}
