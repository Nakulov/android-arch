package io.github.nakulov.strata.screen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.CreationExtras
import kotlin.reflect.KClass

private const val NOT_FOUND =
    "не найдена в ближайшем контейнере: открой экран внутри контейнера с этой ViewModel"

/**
 * Достаёт ViewModel, которую уже создал владелец хранилища. Сама её не создаёт.
 *
 * ### Когда
 * Шаг мастера берёт общую ViewModel контейнера. Создаёт её экран контейнера — наследник `StrataContainerScreen`.
 *
 * ### Пример
 * ```
 * screen<CategoryStepRoute> { route, parent ->
 *     val wizard = remember(parent) { parent.requireViewModel<FilterWizardViewModel>() }
 *     CategoryStepScreen(route.category, wizard.handle)
 * }
 * ```
 *
 * @param VM класс ViewModel, с которым её создал владелец
 * @return ViewModel владельца
 * @throws IllegalStateException если владелец её ещё не создал
 */
public inline fun <reified VM : ViewModel> ViewModelStoreOwner.requireViewModel(): VM {
    return requireViewModel(VM::class)
}

// @PublishedApi — её вызывает inline requireViewModel<VM>() в коде приложения. Фабрика-отказ: ViewModel в хранилище
// есть — провайдер вернёт её, не спрашивая фабрику; нет — фабрика бросает вместо создания.
@PublishedApi
internal fun <VM : ViewModel> ViewModelStoreOwner.requireViewModel(viewModelClass: KClass<VM>): VM {
    val refusingFactory = object : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: KClass<T>, extras: CreationExtras): T {
            error(message = "${modelClass.simpleName} $NOT_FOUND")
        }
    }
    return ViewModelProvider.create(viewModelStore, refusingFactory)
        .get(viewModelClass)
}
