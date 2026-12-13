package io.github.nakulov.strata.screen.test

/** Что видит View в конце сценария `runScreenTest`: состояние и события по порядку с начала сценария. */
public data class ScreenSnapshot<STATE, EVENT>(
    public val viewState: STATE,
    public val events: List<EVENT>,
)
