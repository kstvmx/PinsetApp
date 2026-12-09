package io.github.kstvmx.pinset

import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.graphics.drawable.toBitmap

object Shortcuts {
    private const val PREFIX = "s_"

    /** Узнать, какие ярлыки закреплены, можно только на Android 7.1 (API 25) и новее. */
    val statusSupported: Boolean get() = Build.VERSION.SDK_INT >= 25

    /** Идентификаторы пунктов, ярлыки которых сейчас закреплены на рабочем столе. */
    fun pinnedIds(ctx: Context): Set<String> {
        if (!statusSupported) return emptySet()
        return try {
            ShortcutManagerCompat.getShortcuts(ctx, ShortcutManagerCompat.FLAG_MATCH_PINNED)
                .map { it.id }
                .filter { it.startsWith(PREFIX) }
                .map { it.removePrefix(PREFIX) }
                .toSet()
        } catch (e: Exception) {
            emptySet()
        }
    }

    /**
     * Закрепляет ярлык, который запускает системный интент напрямую.
     * Подтверждение показывает сам лаунчер. Повторное закрепление с тем же id дубль не создаёт.
     */
    fun pin(ctx: Context, node: Node) {
        val intent = node.intent() ?: return
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(ctx)) {
            Toast.makeText(ctx, R.string.pin_unsupported, Toast.LENGTH_LONG).show()
            return
        }
        val info = ShortcutInfoCompat.Builder(ctx, PREFIX + node.id)
            .setShortLabel(node.title)
            .setLongLabel(node.title)
            .setIcon(shortcutIcon(ctx, node.icon))
            .setIntent(intent)
            .build()
        ShortcutManagerCompat.requestPinShortcut(ctx, info, null)
    }

    fun open(ctx: Context, node: Node) {
        val intent = node.intent() ?: return
        try {
            ctx.startActivity(intent)
        } catch (e: Exception) { // ActivityNotFoundException, SecurityException
            Toast.makeText(ctx, R.string.open_failed, Toast.LENGTH_SHORT).show()
        }
    }

    /** Старые лаунчеры (до Android 8) не умеют читать векторные ресурсы, поэтому отдаём им растр. */
    private fun shortcutIcon(ctx: Context, @DrawableRes res: Int): IconCompat {
        if (Build.VERSION.SDK_INT >= 26) return IconCompat.createWithResource(ctx, res)
        val d = ContextCompat.getDrawable(ctx, res) ?: return IconCompat.createWithResource(ctx, res)
        return IconCompat.createWithBitmap(d.toBitmap(192, 192))
    }
}
