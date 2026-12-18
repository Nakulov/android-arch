package io.github.nakulov.strata.navigation.adaptive.scene

// Жизнь ViewModel экранов теста: тест проверяет события моком.
internal interface PaneEvents {

    fun onCreated(label: String)

    fun onCleared(label: String)
}
