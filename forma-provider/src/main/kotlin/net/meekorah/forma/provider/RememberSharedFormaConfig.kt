package net.meekorah.forma.provider

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.meekorah.forma.FormaConfig
import net.meekorah.forma.FormaConfigSnapshot
import net.meekorah.forma.FormaDefaults
import net.meekorah.forma.toSnapshot

/**
 * Compose integration that observes the shared [FormaThemeProvider] and
 * returns the current [FormaConfigSnapshot].
 *
 * All ContentResolver operations run on [Dispatchers.IO].
 *
 * Falls back to [fallback] while the initial query is in flight and when
 * the provider is unavailable (e.g. not installed).
 */
@Composable
fun rememberSharedFormaConfig(
    fallback: FormaConfig = FormaDefaults
): FormaConfigSnapshot {
    val context = LocalContext.current.applicationContext
    val fallbackSnapshot = remember(fallback) { fallback.toSnapshot() }
    var config by remember { mutableStateOf(fallbackSnapshot) }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Initial query on IO
    LaunchedEffect(Unit) {
        val result = withContext(Dispatchers.IO) {
            FormaThemeClient.queryConfig(context, fallbackSnapshot)
        }
        if (result != config) config = result
    }

    // ContentObserver — re-queries on IO when provider notifies
    DisposableEffect(context) {
        val observer = FormaThemeClient.registerObserver(context) {
            // Observer callback runs on main thread; dispatch query to IO
            // Use a coroutine launched from the effect scope isn't possible here,
            // so we use a simple thread for the re-query.
            Thread {
                val result = FormaThemeClient.queryConfig(context, fallbackSnapshot)
                if (result != config) {
                    // Post state update to main thread via Handler
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        config = result
                    }
                }
            }.start()
        }
        onDispose {
            FormaThemeClient.unregisterObserver(context, observer)
        }
    }

    // ON_RESUME re-query — catches missed observer notifications
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                Thread {
                    val result = FormaThemeClient.queryConfig(context, fallbackSnapshot)
                    if (result != config) {
                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                            config = result
                        }
                    }
                }.start()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    return config
}
