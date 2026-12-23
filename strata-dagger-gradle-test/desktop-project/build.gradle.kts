plugins {
    alias(libs.plugins.kotlin.multiplatform)
    id(/* id = */ "io.github.nakulov.strata.dagger.app")
}

kotlin {
    jvm(name = "desktop")
}
