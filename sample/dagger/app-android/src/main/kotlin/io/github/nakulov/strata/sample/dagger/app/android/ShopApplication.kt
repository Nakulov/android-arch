package io.github.nakulov.strata.sample.dagger.app.android

import android.app.Application

// Компонент — один на приложение, поэтому живёт здесь, а не в Activity: её пересоздаёт поворот.
class ShopApplication : Application() {

    internal val component: AppComponent by lazy { DaggerAppComponent.create() }
}
