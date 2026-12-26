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
            implementation(project(path = ":shared"))
            // Только контракты: самих модулей search и history контейнер не видит.
            implementation(project(path = ":search-api"))
            implementation(project(path = ":history-api"))
        }
    }
}
