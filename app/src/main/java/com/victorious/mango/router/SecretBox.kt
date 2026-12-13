package com.victorious.mango.router

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Victorious Framework: encrypts small secrets at rest. */
interface SecretBox {
    fun encrypt(plain: ByteArray): ByteArray
    fun decrypt(sealed: ByteArray): ByteArray
}

/**
 * AES-256-GCM with a key supplied by [key]. Output is the 12-byte IV followed by the ciphertext
 * and tag. Pure JVM given a key, so it is unit-tested with a software key.
 */
class AesGcmBox(private val key: () -> SecretKey) : SecretBox {
    override fun encrypt(plain: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val iv = cipher.iv
        require(iv.size == IV_BYTES) { "unexpected IV size ${iv.size}" }
        return iv + cipher.doFinal(plain)
    }

    override fun decrypt(sealed: ByteArray): ByteArray {
        require(sealed.size > IV_BYTES) { "sealed value too short" }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(TAG_BITS, sealed, 0, IV_BYTES))
        return cipher.doFinal(sealed, IV_BYTES, sealed.size - IV_BYTES)
    }

    companion object {
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_BYTES = 12
        const val TAG_BITS = 128
    }
}

/**
 * The router password key lives in the Android Keystore: it never leaves the device's key store,
 * is not part of app data, and so is not in any backup or device transfer.
 */
object KeystoreKeys {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    const val ROUTER_ALIAS = "victormango_router_login"

    fun routerBox(): SecretBox = AesGcmBox { getOrCreate(ROUTER_ALIAS) }

    @Synchronized
    private fun getOrCreate(alias: String): SecretKey {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (ks.getKey(alias, null) as? SecretKey)?.let { return it }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        gen.init(
            KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return gen.generateKey()
    }
}

/**
 * How the password is stored in preferences: "v1:" + Base64(IV || ciphertext). A value without
 * the prefix is a password saved by an older version in plain text.
 */
class PasswordCodec(private val box: SecretBox) {
    sealed class Decoded {
        data class Encrypted(val password: String) : Decoded()
        data class Legacy(val password: String) : Decoded()
        /** Stored but unreadable, for example after the key was lost. The user must re-enter it. */
        object Unreadable : Decoded()
    }

    fun encode(password: String): String =
        PREFIX + Base64.getEncoder().encodeToString(box.encrypt(password.toByteArray(Charsets.UTF_8)))

    fun decode(stored: String): Decoded {
        if (!stored.startsWith(PREFIX)) return Decoded.Legacy(stored)
        return try {
            val sealed = Base64.getDecoder().decode(stored.removePrefix(PREFIX))
            Decoded.Encrypted(String(box.decrypt(sealed), Charsets.UTF_8))
        } catch (_: Exception) {
            Decoded.Unreadable
        }
    }

    companion object {
        const val PREFIX = "v1:"
    }
}
