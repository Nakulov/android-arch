import io.github.nakulov.strata.buildlogic.StrataBuild
import io.github.nakulov.strata.buildlogic.libs
import io.github.nakulov.strata.buildlogic.substituteStrataArtifacts

// Десктоп-приложение sample: Kotlin JVM, Compose Desktop, detekt с правилами проекта, тесты Kotest на JUnit Platform
// и порог покрытия стандарта; главный класс задаёт модуль в `compose.desktop`, порог — в `standards { coverageMinBound }`.
plugins {
    id(/* id = */ "org.jetbrains.kotlin.jvm")
    id(/* id = */ "org.jetbrains.compose")
    id(/* id = */ "standards.kotlin")
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    jvmToolchain(StrataBuild.JVM_VERSION)
}

dependencies {
    testImplementation(libs.kotestkit)
}

tasks.withType<Test>()
    .configureEach {
        useJUnitPlatform()
    }

// Правила проекта поверх стандарта — как в strata.library: имена @Composable с заглавной.
detekt {
    config.from(rootProject.file(/* path = */ "detekt-project.yml"))
}

substituteStrataArtifacts()
