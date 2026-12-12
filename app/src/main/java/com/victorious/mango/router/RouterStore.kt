package com.victorious.mango.router

import android.content.Context

/**
 * On-device router login used by the VPN toggle after the user confirms.
 *
 * Victorious Framework: the password is encrypted with a key in the Android Keystore
 * ([KeystoreKeys]) before it is written to preferences, and the preferences file is excluded from
 * backups and device transfers (res/xml/backup_rules.xml, data_extraction_rules.xml). A password
 * an older version saved in plain text is re-saved encrypted the first time it is loaded.
 */
class RouterStore(
    context: Context,
    box: SecretBox = KeystoreKeys.routerBox(),
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val codec = PasswordCodec(box)

    data class Credentials(val host: String, val username: String, val password: String)

    fun load(): Credentials? {
        val host = prefs.getString(KEY_HOST, null)?.trim().orEmpty()
        val user = prefs.getString(KEY_USER, "root")?.trim().orEmpty().ifBlank { "root" }
        val stored = prefs.getString(KEY_PASS, null) ?: return null
        val pass = when (val decoded = codec.decode(stored)) {
            is PasswordCodec.Decoded.Encrypted -> decoded.password
            is PasswordCodec.Decoded.Legacy -> decoded.password.also { migrate(it) }
            PasswordCodec.Decoded.Unreadable -> return null
        }
        if (host.isBlank() || pass.isBlank()) return null
        return Credentials(host, user, pass)
    }

    fun save(host: String, username: String, password: String) {
        prefs.edit()
            .putString(KEY_HOST, host.trim())
            .putString(KEY_USER, username.trim().ifBlank { "root" })
            .putString(KEY_PASS, codec.encode(password))
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    /** Replaces a plain-text password left by an older version. */
    private fun migrate(plain: String) {
        if (plain.isEmpty()) return
        runCatching { prefs.edit().putString(KEY_PASS, codec.encode(plain)).apply() }
    }

    companion object {
        const val PREFS = "router"
        const val KEY_HOST = "host"
        const val KEY_USER = "username"
        const val KEY_PASS = "password"
        const val DEFAULT_HOST = "192.168.8.1"
    }
}
