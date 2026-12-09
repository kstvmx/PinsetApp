package io.github.kstvmx.pinset

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.DrawableRes
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * Узел каталога. Категория: action == null и есть дети. Пункт: action != null.
 * icon — значок категории; пункты наследуют значок родителя (его получает ярлык на рабочем столе).
 */
data class Node(
    val id: String,
    val ru: String,
    val en: String,
    val action: String?,
    @DrawableRes val icon: Int,
    val children: List<Node>,
) {
    val title: String get() = if (Locale.getDefault().language == "ru") ru else en

    fun intent(): Intent? = action?.let { Intent(it).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }

    fun matches(q: String): Boolean =
        action != null && (q.isEmpty() || ru.contains(q, ignoreCase = true) || en.contains(q, ignoreCase = true))
}

object Catalog {
    /** Читает каталог и оставляет только то, что реально открывается на этом устройстве. */
    fun load(ctx: Context): List<Node> {
        val text = ctx.assets.open("settings_catalog.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(text)
        val pm = ctx.packageManager
        return (0 until arr.length()).mapNotNull { parse(arr.getJSONObject(it), pm, 0) }
    }

    private fun parse(o: JSONObject, pm: PackageManager, parentIcon: Int): Node? {
        val min = o.optInt("min", 1)
        val max = o.optInt("max", Int.MAX_VALUE)
        if (Build.VERSION.SDK_INT !in min..max) return null

        val id = o.getString("id")
        val icon = if (parentIcon != 0) parentIcon else categoryIcon(id)

        val kids = o.optJSONArray("children")?.let { a ->
            (0 until a.length()).mapNotNull { parse(a.getJSONObject(it), pm, icon) }
        } ?: emptyList()

        val action = o.optString("action").ifEmpty { null }
        val available = action != null && handledOnlyBySystemApps(pm, action)
        val finalAction = if (available) action else null
        if (finalAction == null && kids.isEmpty()) return null

        return Node(id, o.getString("ru"), o.getString("en"), finalAction, icon, kids)
    }

    /**
     * Пункт доступен, если действие обрабатывается и притом только системными приложениями.
     * Так ярлык не может открыть стороннее приложение, объявившее такое же действие.
     */
    private fun handledOnlyBySystemApps(pm: PackageManager, action: String): Boolean {
        val handlers = pm.queryIntentActivities(Intent(action), 0)
        return handlers.isNotEmpty() && handlers.all {
            (it.activityInfo?.applicationInfo?.flags ?: 0) and ApplicationInfo.FLAG_SYSTEM != 0
        }
    }
}
