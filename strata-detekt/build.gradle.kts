plugins {
    alias(libs.plugins.strata.jvm.library)
}

dependencies {
    // detekt-api во время работы даёт сам detekt потребителя.
    compileOnly(libs.detekt.api)

    // Правила ищут типы по полным именам: тесты на настоящем ядре падают, если тип переименован.
    testImplementation(projects.strataCore)
    testImplementation(libs.detekt.api)
    testImplementation(libs.detekt.test)
}

tasks.test {
    // Без флага пример с ошибкой компиляции остаётся без типов, и случай «правило молчит» проходит впустую.
    systemProperty(/* name = */ "compile-test-snippets", /* value = */ "true")
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
