package com.victorious.mango.router

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.crypto.KeyGenerator

/** Victorious Framework: the router password is stored encrypted, and old plain values migrate. */
class PasswordCodecTest {

    private fun softwareKey() = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
    private val key = softwareKey()
    private val codec = PasswordCodec(AesGcmBox { key })

    @Test
    fun aSavedPasswordIsNotStoredInPlainText() {
        val stored = codec.encode("goodlife123")
        assertTrue(stored.startsWith("v1:"))
        assertFalse(stored.contains("goodlife123"))
        assertEquals(PasswordCodec.Decoded.Encrypted("goodlife123"), codec.decode(stored))
    }

    @Test
    fun eachSaveUsesAFreshIv() {
        assertNotEquals(codec.encode("same"), codec.encode("same"))
    }

    @Test
    fun aPlainValueFromAnOlderVersionIsReadAsLegacy() {
        assertEquals(PasswordCodec.Decoded.Legacy("oldpass"), codec.decode("oldpass"))
    }

    @Test
    fun aValueSealedWithAnotherKeyIsUnreadableNotACrash() {
        val other = PasswordCodec(AesGcmBox { softwareKey() })
        assertEquals(PasswordCodec.Decoded.Unreadable, codec.decode(other.encode("x")))
        assertEquals(PasswordCodec.Decoded.Unreadable, codec.decode("v1:not-base64!"))
        assertEquals(PasswordCodec.Decoded.Unreadable, codec.decode("v1:AAAA"))
    }

    @Test
    fun aTamperedValueIsRejected() {
        val stored = codec.encode("goodlife123")
        val bytes = java.util.Base64.getDecoder().decode(stored.removePrefix("v1:"))
        bytes[bytes.size - 1] = (bytes[bytes.size - 1].toInt() xor 1).toByte()
        val tampered = "v1:" + java.util.Base64.getEncoder().encodeToString(bytes)
        assertEquals(PasswordCodec.Decoded.Unreadable, codec.decode(tampered))
    }

    @Test
    fun unicodePasswordsRoundTrip() {
        assertEquals(PasswordCodec.Decoded.Encrypted("pässwörd✓"), codec.decode(codec.encode("pässwörd✓")))
    }
}
