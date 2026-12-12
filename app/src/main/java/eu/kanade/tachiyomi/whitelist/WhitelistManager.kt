package eu.kanade.tachiyomi.whitelist

import android.content.Context
import android.content.Intent
import android.net.Uri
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

    fun getAllowedTitles(): List<String> {
        return allowedTitles.sorted()
    }

    fun selectFile(context: Context, uri: Uri) {
        context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )

        context.getSharedPreferences("whitelist", Context.MODE_PRIVATE)
            .edit()
            .putString("file_uri", uri.toString())
            .apply()

        reload(context)
    }

    fun reload(context: Context) {
        clear()

        val uri = context
            .getSharedPreferences("whitelist", Context.MODE_PRIVATE)
            .getString("file_uri", null) ?: return

        try {
            val text = context.contentResolver
                .openInputStream(Uri.parse(uri))
                ?.bufferedReader()
                ?.use { it.readText() } ?: return

            load(text)
        } catch (_: Exception) {
            clear()
        }
    }

    fun clear() {
        allowedTitles = emptySet()
    }
}
