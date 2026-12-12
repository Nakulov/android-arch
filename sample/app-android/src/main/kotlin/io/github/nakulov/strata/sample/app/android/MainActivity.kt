package io.github.nakulov.strata.sample.app.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.text.BasicText

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Каталог примеров — задача #11; пока приложение проверяет сборку и подключение strata-core.
        setContent {
            BasicText(text = "Strata")
        }
    }
}
