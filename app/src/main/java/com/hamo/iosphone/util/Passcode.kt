package com.hamo.iosphone.util

import android.content.Context
import android.util.Base64
import com.hamo.iosphone.data.Prefs
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object Passcode {

    private const val KEY_HASH = "pass_hash"
    private const val KEY_SALT = "pass_salt"
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH = 256

    fun isEnabled(context: Context): Boolean {
        Prefs.init(context)
        return !Prefs.raw().getString(KEY_HASH, null).isNullOrBlank()
    }

    fun set(context: Context, code: String) {
        Prefs.init(context)
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = derive(code, salt)
        Prefs.raw().edit()
            .putString(KEY_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
            .apply()
    }

    fun clear(context: Context) {
        Prefs.init(context)
        Prefs.raw().edit().remove(KEY_HASH).remove(KEY_SALT).apply()
    }

    fun verify(context: Context, code: String): Boolean {
        Prefs.init(context)
        val saltText = Prefs.raw().getString(KEY_SALT, null) ?: return false
        val hashText = Prefs.raw().getString(KEY_HASH, null) ?: return false
        val salt = runCatching { Base64.decode(saltText, Base64.NO_WRAP) }.getOrNull() ?: return false
        val expected = runCatching { Base64.decode(hashText, Base64.NO_WRAP) }.getOrNull() ?: return false
        val actual = derive(code, salt)
        if (actual.size != expected.size) return false
        var diff = 0
        for (i in actual.indices) diff = diff or (actual[i].toInt() xor expected[i].toInt())
        return diff == 0
    }

    private fun derive(code: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(code.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }
}
