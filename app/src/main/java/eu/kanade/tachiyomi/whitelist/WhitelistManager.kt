package eu.kanade.tachiyomi.whitelist

import java.util.Locale

object WhitelistManager {

    @Volatile
    private var allowedTitles: Set<String> = emptySet()

    private fun normalize(title: String): String {
        return title.trim().lowercase(Locale.ROOT)
    }

    fun load(text: String) {
        allowedTitles = text.lineSequence()
            .map { normalize(it) }
            .filter { it.isNotBlank() }
            .toSet()
    }

    fun isAllowed(title: String): Boolean {
        return normalize(title) in allowedTitles
    }

    fun clear() {
        allowedTitles = emptySet()
    }
}
