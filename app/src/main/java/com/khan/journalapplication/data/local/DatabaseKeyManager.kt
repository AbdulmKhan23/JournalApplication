package com.khan.journalapplication.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class DatabaseKeyManager(
    context: Context
) {
    private val keyFile = AtomicFile(
        context.noBackupFilesDir.resolve(KEY_FILE_NAME)
    )
    private val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply {
        load(null)
    }

    @Synchronized
    fun getOrCreatePassphrase(): ByteArray {
        if (keyFile.baseFile.exists()) {
            return decrypt(keyFile.readFully())
        }

        val passphrase = ByteArray(PASSPHRASE_SIZE_BYTES).also {
            SecureRandom().nextBytes(it)
        }
        val encryptedPassphrase = encrypt(passphrase)
        val output = keyFile.startWrite()

        try {
            output.write(encryptedPassphrase)
            keyFile.finishWrite(output)
        } catch (error: Exception) {
            keyFile.failWrite(output)
            passphrase.fill(0)
            throw error
        }

        return passphrase
    }

    private fun encrypt(passphrase: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateWrappingKey())
        val ciphertext = cipher.doFinal(passphrase)

        return byteArrayOf(FORMAT_VERSION) +
                cipher.iv.size.toByte() +
                cipher.iv +
                ciphertext
    }

    private fun decrypt(payload: ByteArray): ByteArray {
        require(payload.size > 2 && payload[0] == FORMAT_VERSION) {
            "Invalid encrypted database key."
        }

        val ivSize = payload[1].toInt() and 0xff
        require(ivSize in 12..16 && payload.size > 2 + ivSize) {
            "Invalid encrypted database key."
        }

        val iv = payload.copyOfRange(2, 2 + ivSize)
        val ciphertext = payload.copyOfRange(2 + ivSize, payload.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            getOrCreateWrappingKey(),
            GCMParameterSpec(GCM_TAG_SIZE_BITS, iv)
        )

        return cipher.doFinal(ciphertext)
    }

    private fun getOrCreateWrappingKey(): SecretKey {
        val existingKey = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existingKey != null) return existingKey

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEY_STORE
        )
        keyGenerator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )

        return keyGenerator.generateKey()
    }

    private companion object {
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val KEY_ALIAS = "journal_database_wrapping_key"
        const val KEY_FILE_NAME = "journal_database_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_TAG_SIZE_BITS = 128
        const val PASSPHRASE_SIZE_BYTES = 32
        const val FORMAT_VERSION: Byte = 1
    }
}
