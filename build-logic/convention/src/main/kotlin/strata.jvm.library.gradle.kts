import io.github.nakulov.strata.buildlogic.config.StrataBuild
import io.github.nakulov.strata.buildlogic.config.libs

// Библиотечный модуль strata-* на Kotlin JVM, а не KMP: для инструментов сборки. Тесты Kotest на JUnit Platform,
// detekt с правилами проекта и публикация (strata.publishing). Порог `standards { coverageMinBound }` задаёт модуль.
plugins {
    id(/* id = */ "org.jetbrains.kotlin.jvm")
    id(/* id = */ "standards.kotlin")
    id(/* id = */ "strata.publishing")
}

kotlin {
    explicitApi()
    jvmToolchain(StrataBuild.JVM_VERSION)
}

java {
    withSourcesJar()
}

dependencies {
    testImplementation(libs.kotestkit)
}

tasks.withType<Test>()
    .configureEach {
        useJUnitPlatform()
    }

// Правила проекта поверх стандарта — как в strata.multiplatform.
detekt {
    config.from(rootProject.file(/* path = */ "detekt-project.yml"))
}

// Kotlin JVM, в отличие от KMP, публикацию сам не создаёт.
publishing {
    publications {
        create<MavenPublication>(/* name = */ "maven") {
            from(components["java"])
        }
    }
}
