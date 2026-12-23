import dev.detekt.gradle.Detekt

// KSP: запускает процессоры, которые создают код при сборке. Сами процессоры модуль подключает к каждой цели
// (`kspDesktop`, `kspAndroid`).
plugins {
    id(/* id = */ "com.google.devtools.ksp")
}

// Созданный код никто не правит: стандарт проверяет только написанный.
tasks.withType<Detekt>()
    .configureEach {
        exclude { element ->
            val file = element.file
            "/build/generated/" in file.invariantSeparatorsPath
        }
    }
