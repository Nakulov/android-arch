package io.github.nakulov.strata.dagger.graph

import androidx.compose.foundation.text.BasicText
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoSet
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen

// Экран без объявления, собранный руками: в граф его кладёт само приложение.
@Module
object HomeScreenModule {

    @Provides
    @IntoSet
    fun provideHome(): ScreenFactory<*> {
        return screen<SearchRoute.Home> { _ -> BasicText(text = "Поиск") }
    }
}
