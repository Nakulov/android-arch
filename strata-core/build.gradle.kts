plugins {
    alias(libs.plugins.strata.library)
}

// Исходников пока нет: замерять нечего, порог — 100 (KT-TEST-7).
standards {
    coverageMinBound = 100
}
