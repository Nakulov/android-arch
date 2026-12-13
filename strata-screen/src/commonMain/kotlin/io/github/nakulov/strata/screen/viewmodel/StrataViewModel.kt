package io.github.nakulov.strata.screen.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.screen.saving.FeatureStorage
import kotlinx.coroutines.flow.StateFlow

/**
 * База ViewModel экрана: фичи из [features] восстанавливает, запускает и сохраняет библиотека. При первом
 * подключении к экрану — восстановление фич, запуск в `viewModelScope`, [onCreate]; дальше — [onVisible] и
 * [onHidden] при каждом показе и скрытии экрана. Методы жизненного цикла вызывает только хост экрана.
 */
public abstract class StrataViewModel<STATE>(
    private val features: List<Feature<*, *, *, *>>,
) : ViewModel() {

    /** Состояние View — `viewStateOf(feature) { state -> … }`. */
    public abstract val viewState: StateFlow<STATE>

    private var isConnected = false
    private var isVisible = false
    private var hiddenReason = VisibilityReason.Navigation

    /** Первое подключение экрана; повторное ничего не делает. */
    @StrataScreenHostApi
    public fun connect(handle: SavedStateHandle) {
        if (isConnected) return
        isConnected = true
        val storage = FeatureStorage(handle)
        storage.restore(features)
        features.forEach { feature -> feature.start(viewModelScope) }
        storage.register(features)
        onCreate()
    }

    /** Экран стал виден; причина — та, с которой он скрылся; первый показ — [VisibilityReason.Navigation]. */
    @StrataScreenHostApi
    public fun dispatchVisible() {
        if (isVisible) return
        isVisible = true
        onVisible(hiddenReason)
    }

    /** Экран скрылся по [reason]. */
    @StrataScreenHostApi
    public fun dispatchHidden(reason: VisibilityReason) {
        if (!isVisible) return
        isVisible = false
        hiddenReason = reason
        onHidden(reason)
    }

    /** Один раз за жизнь ViewModel, после запуска фич: одноразовая загрузка. */
    protected open fun onCreate() {
        // Экрану без одноразовой загрузки делать нечего.
    }

    /** Экран стал виден: обновление данных; при [VisibilityReason.ConfigurationChange] обычно ничего. */
    protected open fun onVisible(reason: VisibilityReason) {
        // Экрану без обновления при показе делать нечего.
    }

    /** Экран скрылся: остановка того, что нужно только видимому экрану. */
    protected open fun onHidden(reason: VisibilityReason) {
        // Экрану без реакции на скрытие делать нечего.
    }
}
