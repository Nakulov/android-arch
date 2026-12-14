package io.github.nakulov.strata.screen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.CreationExtras
import kotlin.reflect.KClass

private const val NOT_CREATED = "ViewModel контейнера не создана: оболочка мастера — StrataScreen"

/**
 * ViewModel [VM], которую уже создал владелец хранилища: шаг мастера берёт ViewModel контейнера —
 * `parent.requireViewModel<EditViewModel>()`. Ключ — тот же, что у `StrataScreen`. Не создана — ошибка: создаёт её
 * только оболочка контейнера, у неё маршрут контейнера.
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
            error(NOT_CREATED)
        }
    }
    return ViewModelProvider.create(viewModelStore, refusingFactory)
        .get(viewModelClass)
}
