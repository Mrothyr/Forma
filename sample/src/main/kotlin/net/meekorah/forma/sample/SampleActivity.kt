package net.meekorah.forma.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.meekorah.forma.FormaConfigSnapshot
import net.meekorah.forma.FormaPresets
import net.meekorah.forma.FormaTheme
import net.meekorah.forma.provider.FormaThemeClient

class SampleActivity : ComponentActivity() {

    private var config by mutableStateOf<FormaConfigSnapshot>(FormaPresets.Playful)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Load existing config from provider (or seed with Playful)
        lifecycleScope.launch(Dispatchers.IO) {
            config = FormaThemeClient.queryConfig(this@SampleActivity, FormaPresets.Playful)
        }

        setContent {
            FormaTheme(config = config) {
                SampleApp(
                    state = config,
                    onEvent = ::handleThemeEvent
                )
            }
        }
    }

    private fun handleThemeEvent(event: ThemeEvent) {
        val newConfig = reduceThemeEvent(config, event)
        config = newConfig
        lifecycleScope.launch(Dispatchers.IO) {
            FormaThemeClient.updateConfig(this@SampleActivity, newConfig)
        }
    }
}
