package io.github.kstvmx.pinset

import androidx.annotation.DrawableRes

/** Явное сопоставление (а не getIdentifier), чтобы R8 не вырезал «неиспользуемые» ресурсы. */
@DrawableRes
fun categoryIcon(id: String): Int = when (id) {
    "network" -> R.drawable.ic_cat_network
    "display" -> R.drawable.ic_cat_display
    "sound" -> R.drawable.ic_cat_sound
    "battery" -> R.drawable.ic_cat_battery
    "storage" -> R.drawable.ic_cat_storage
    "apps" -> R.drawable.ic_cat_apps
    "security" -> R.drawable.ic_cat_security
    "accounts" -> R.drawable.ic_cat_accounts
    "language" -> R.drawable.ic_cat_language
    "access" -> R.drawable.ic_cat_access
    "special" -> R.drawable.ic_cat_special
    else -> R.drawable.ic_cat_system
}
