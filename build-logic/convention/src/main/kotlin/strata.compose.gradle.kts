// Compose в библиотечном модуле: компилятор Compose и Compose Multiplatform. Подключается модулем, которому нужен Compose, —
// strata.library Compose не включает.
plugins {
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
    id(/* id = */ "org.jetbrains.compose")
}
