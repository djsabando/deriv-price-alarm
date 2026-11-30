
package com.derivpricealarm.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import com.derivpricealarm.app.ui.navigation.AppScaffold
import com.derivpricealarm.app.ui.navigation.DemoAppState
import com.derivpricealarm.app.ui.theme.DerivPriceAlarmTheme

class NavigationPreviewActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val appState = remember {
                DemoAppState()
            }

            DerivPriceAlarmTheme(
                darkTheme =
                    appState.settings.darkModeEnabled
            ) {
                AppScaffold(
                    appState = appState
                )
            }
        }
    }
}
