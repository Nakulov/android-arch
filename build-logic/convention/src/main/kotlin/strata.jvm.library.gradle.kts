// Библиотечный модуль strata-* на Kotlin JVM (strata.jvm) с публикацией (strata.publishing). Порог
// `standards { coverageMinBound }` задаёт модуль.
plugins {
    id(/* id = */ "strata.jvm")
    id(/* id = */ "strata.publishing")
}

kotlin {
    explicitApi()
}

java {
    withSourcesJar()
}

// Kotlin JVM, в отличие от KMP, публикацию сам не создаёт.
publishing {
    publications {
        create<MavenPublication>(/* name = */ "maven") {
            from(components["java"])
        }
    }
}
