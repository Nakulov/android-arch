plugins {
    id(/* id = */ "com.android.application")
    id(/* id = */ "io.github.nakulov.strata.dagger.app")
}

android {
    namespace = "user.app"
    compileSdk {
        version = release(version = 37) { minorApiLevel = 1 }
    }
    defaultConfig {
        applicationId = "user.app"
        minSdk = 24
    }
}

kotlin {
    jvmToolchain(jdkVersion = 17)
}

dependencies {
    implementation(project(path = ":home"))
    implementation(project(path = ":search"))
    testImplementation(libs.kotestkit)
}

tasks.withType<Test>()
    .configureEach {
        useJUnitPlatform()
    }
