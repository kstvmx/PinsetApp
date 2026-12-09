package io.github.kstvmx.pinset

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    private var pinned by mutableStateOf(emptySet<String>())
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val roots = Catalog.load(this)
        setContent {
            PinsetTheme {
                PinsetApp(
                    roots = roots,
                    pinned = pinned,
                    statusSupported = Shortcuts.statusSupported,
                    onPin = { node ->
                        Shortcuts.pin(this, node)
                        refreshSoon()
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPinned() // отражает и ручное удаление значка пользователем
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun refreshPinned() {
        pinned = Shortcuts.pinnedIds(this)
    }

    /** Лаунчер закрепляет ярлык после подтверждения, поэтому проверяем статус с небольшой задержкой. */
    private fun refreshSoon() {
        handler.postDelayed({ refreshPinned() }, 800)
        handler.postDelayed({ refreshPinned() }, 2500)
    }
}
