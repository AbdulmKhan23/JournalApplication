package com.khan.journalapplication.data.remote

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SecureSessionStore(
    context: Context
) {
    private val sessionFile = File(
        context.noBackupFilesDir,
        "auth_session"
    )

    private val keyStore = KeyStore
        .getInstance("AndroidKeyStore")
        .apply { load(null) }

    private fun getOrCreateKey(): SecretKey {
        val existingKey = keyStore.getKey(
            KEY_ALIAS,
            null
        ) as? SecretKey

        if (existingKey != null) {
            return existingKey
        }

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )

        keyGenerator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or
                        KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(
                    KeyProperties.ENCRYPTION_PADDING_NONE
                )
                .setKeySize(256)
                .build()
        )

        return keyGenerator.generateKey()
    }

    suspend fun saveRefreshToken(
        refreshToken: String
    ) = withContext(Dispatchers.IO) {
        val cipher = Cipher.getInstance(TRANSFORMATION)

        cipher.init(
            Cipher.ENCRYPT_MODE,
            getOrCreateKey()
        )

        val encryptedToken = cipher.doFinal(
            refreshToken.toByteArray(Charsets.UTF_8)
        )

        val payload = listOf(
            Base64.encodeToString(
                cipher.iv,
                Base64.NO_WRAP
            ),
            Base64.encodeToString(
                encryptedToken,
                Base64.NO_WRAP
            )
        ).joinToString("\n")

        sessionFile.writeText(payload)
    }

    suspend fun readRefreshToken(): String? =
        withContext(Dispatchers.IO) {
            if (!sessionFile.exists()) {
                return@withContext null
            }

            try {
                val parts = sessionFile.readLines()

                if (parts.size != 2) {
                    clear()
                    return@withContext null
                }

                val iv = Base64.decode(
                    parts[0],
                    Base64.NO_WRAP
                )

                val encryptedToken = Base64.decode(
                    parts[1],
                    Base64.NO_WRAP
                )

                val cipher = Cipher.getInstance(TRANSFORMATION)

                cipher.init(
                    Cipher.DECRYPT_MODE,
                    getOrCreateKey(),
                    GCMParameterSpec(128, iv)
                )

                cipher.doFinal(encryptedToken)
                    .toString(Charsets.UTF_8)
            } catch (_: Exception) {
                clear()
                null
            }
        }

    suspend fun clear() = withContext(Dispatchers.IO) {
        sessionFile.delete()

        if (keyStore.containsAlias(KEY_ALIAS)) {
            keyStore.deleteEntry(KEY_ALIAS)
        }
    }

    private companion object {
        const val KEY_ALIAS = "journal_refresh_token"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}