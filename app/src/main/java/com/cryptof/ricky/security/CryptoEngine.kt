package com.cryptof.ricky.security

import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import java.nio.charset.StandardCharsets
import java.util.Base64

object CryptoEngine {

    private const val ALGORITHM = "AES/GCM/NoPadding"
    private const val GCM_TAG_LENGTH = 128
    private const val IV_SIZE = 12
    private const val VERSION = "v1"

    fun encrypt(plainText: String, password: String): String {
        val key = deriveKey(password)
        val iv = generateIV()
        val cipher = Cipher.getInstance(ALGORITHM)
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))
        val encrypted = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
        val payload = ByteArray(IV_SIZE + encrypted.size)
        System.arraycopy(iv, 0, payload, 0, IV_SIZE)
        System.arraycopy(encrypted, 0, payload, IV_SIZE, encrypted.size)
        return "$VERSION.${Base64.getEncoder().encodeToString(payload)}"
    }

    fun decrypt(cipherText: String, password: String): String {
        val parts = cipherText.split(".", limit = 2)
        val encoded = if (parts.size == 2) parts[1] else parts[0]
        val decoded = Base64.getDecoder().decode(encoded)
        val iv = decoded.copyOfRange(0, IV_SIZE)
        val encrypted = decoded.copyOfRange(IV_SIZE, decoded.size)
        val key = deriveKey(password)
        val cipher = Cipher.getInstance(ALGORITHM)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))
        val decrypted = cipher.doFinal(encrypted)
        return String(decrypted, StandardCharsets.UTF_8)
    }

    private fun deriveKey(password: String): SecretKey {
        val bytes = password.toByteArray(StandardCharsets.UTF_8)
        val padded = ByteArray(32)
        System.arraycopy(bytes, 0, padded, 0, minOf(bytes.size, 32))
        return SecretKeySpec(padded, "AES")
    }

    private fun generateIV(): ByteArray {
        val iv = ByteArray(IV_SIZE)
        java.security.SecureRandom().nextBytes(iv)
        return iv
    }
}
