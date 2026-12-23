// KSP: запускает процессоры, которые создают код при сборке. Сами процессоры модуль подключает к каждой цели
// (`kspDesktop`, `kspAndroid`).
plugins {
    id(/* id = */ "com.google.devtools.ksp")
    id(/* id = */ "strata.generated")
}
