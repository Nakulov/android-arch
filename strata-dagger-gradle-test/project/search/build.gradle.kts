plugins {
    id(/* id = */ "org.jetbrains.kotlin.multiplatform")
    id(/* id = */ "com.android.kotlin.multiplatform.library")
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
    id(/* id = */ "org.jetbrains.kotlin.plugin.serialization")
    id(/* id = */ "io.github.nakulov.strata.dagger")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Спрятаны от приложений: собрать граф им даёт плагин .app.
            implementation(project(path = ":shared"))
            implementation(project(path = ":history"))
            implementation(project(path = ":search-api"))
        }
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.kotestkit)
        }
    }
}

tasks.withType<Test>()
    .configureEach {
        useJUnitPlatform()
    }
