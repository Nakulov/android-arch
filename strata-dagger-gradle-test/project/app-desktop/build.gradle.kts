plugins {
    id(/* id = */ "org.jetbrains.kotlin.jvm")
    id(/* id = */ "io.github.nakulov.strata.dagger.app")
    application
}

kotlin {
    jvmToolchain(jdkVersion = 17)
}

application {
    mainClass = "user.app.MainKt"
}

dependencies {
    implementation(project(path = ":search"))
}
