package io.github.nakulov.strata.screen.view

/**
 * Маркер состояния View экрана: то, что рисует `StrataView.Content`. Строит его ViewModel из состояний фич —
 * `viewStateOf(search) { state -> mapper.map(state) }`; фича маркер не реализует и о слое экрана не знает.
 */
public interface ViewState
