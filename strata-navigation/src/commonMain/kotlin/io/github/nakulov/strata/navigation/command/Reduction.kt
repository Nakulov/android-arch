package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.tree.NavigationState

// Решатели чистые и без лога: предупреждения и отказ несут причину, в лог их пишет держатель.
internal sealed interface Reduction {

    data class Applied(
        val state: NavigationState,
        val warnings: List<String> = emptyList(),
    ) : Reduction {

        fun then(next: Reduction): Reduction {
            return when (next) {
                is Applied -> next.copy(warnings = warnings + next.warnings)
                is Rejected -> next
            }
        }
    }

    data class Rejected(
        val warning: String,
    ) : Reduction
}
