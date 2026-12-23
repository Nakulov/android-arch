import io.github.nakulov.strata.buildlogic.config.StrataBuild
import io.github.nakulov.strata.buildlogic.config.findRepositoryFile
import io.github.nakulov.strata.buildlogic.config.libs

// Модуль Strata на Kotlin JVM, а не KMP: для инструментов сборки. Тесты Kotest на JUnit Platform и detekt с правилами
// проекта. Порог `standards { coverageMinBound }` задаёт модуль. Применяют strata.jvm.library, strata-dagger-gradle
// и strata-dagger-gradle-test.
plugins {
    id(/* id = */ "org.jetbrains.kotlin.jvm")
    id(/* id = */ "standards.kotlin")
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

// Правила проекта поверх стандарта — как в strata.multiplatform.
detekt {
    config.from(findRepositoryFile(name = "detekt-project.yml"))
}
