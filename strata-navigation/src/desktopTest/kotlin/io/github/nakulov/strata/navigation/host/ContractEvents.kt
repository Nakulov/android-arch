package io.github.nakulov.strata.navigation.host

interface ContractEvents {

    fun onCreated(name: String)

    fun onCleared(name: String)

    fun onEntered(name: String)

    fun onExited(name: String)

    fun onMarker(marker: String)

    fun onBack()
}
