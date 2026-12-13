package io.github.nakulov.strata.navigation.host

data class ContractKey(
    val id: String,
    val name: String,
    val metadata: Map<String, Any> = emptyMap(),
)
