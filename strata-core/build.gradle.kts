plugins {
    alias(libs.plugins.strata.library)
}

// Тестовые source set'ы KMP (`commonTest`, `desktopTest`) не попадают под маску `**/test/**` стандарта.
detekt {
    config.from(rootProject.file("detekt-project.yml"))
}

// Исходников пока нет: замерять нечего, порог — 100 (KT-TEST-7).
standards {
    coverageMinBound = 100
}
