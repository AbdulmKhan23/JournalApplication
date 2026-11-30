package com.khan.journalapplication.pin

import android.content.Context
import android.util.Base64
import androidx.core.content.edit
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PinStore {
    private const val PREFERENCES_NAME = "pin_preferences"
    private const val PIN_HASH = "pin_hash"
    private const val PIN_SALT = "pin_salt"
    private const val FAILED_ATTEMPTS = "failed_attempts"
    private const val LOCKED_UNTIL = "locked_until"

    private const val ITERATIONS = 210_000
    private const val KEY_LENGTH_BITS = 256
    private const val ATTEMPTS_BEFORE_DELAY = 3
    private const val INITIAL_LOCKOUT_MILLIS = 30_000L
    private const val MAX_LOCKOUT_MILLIS = 15 * 60_000L

    fun isPinSet(context: Context): Boolean =
        preferences(context).contains(PIN_HASH) &&
                preferences(context).contains(PIN_SALT)

    fun savePin(context: Context, pin: String) {
        require(isValidPin(pin)) {
            "PIN must contain exactly 6 digits."
        }

        val salt = ByteArray(16).also {
            SecureRandom().nextBytes(it)
        }
        val hash = hashPin(pin, salt)

        preferences(context).edit {
            putString(PIN_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
            putString(PIN_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            remove(FAILED_ATTEMPTS)
            remove(LOCKED_UNTIL)
        }
        hash.fill(0)
        salt.fill(0)
    }

    fun verifyPin(context: Context, pin: String): PinVerificationResult {
        val remainingLockout = remainingLockoutMillis(context)
        if (remainingLockout > 0L) {
            return PinVerificationResult.Locked(remainingLockout)
        }

        val preferences = preferences(context)
        val storedHashString = preferences.getString(PIN_HASH, null)
            ?: return PinVerificationResult.Incorrect
        val storedSaltString = preferences.getString(PIN_SALT, null)
            ?: return PinVerificationResult.Incorrect

        val matches = runCatching {
            val storedHash = Base64.decode(storedHashString, Base64.NO_WRAP)
            val salt = Base64.decode(storedSaltString, Base64.NO_WRAP)
            val suppliedHash = hashPin(pin, salt)
            val result = MessageDigest.isEqual(storedHash, suppliedHash)

            storedHash.fill(0)
            salt.fill(0)
            suppliedHash.fill(0)
            result
        }.getOrDefault(false)

        if (matches) {
            clearFailures(context)
            return PinVerificationResult.Success
        }

        return recordFailure(context)
    }

    fun removePin(context: Context) {
        preferences(context).edit {
            remove(PIN_HASH)
            remove(PIN_SALT)
            remove(FAILED_ATTEMPTS)
            remove(LOCKED_UNTIL)
        }
    }

    fun isValidPin(pin: String): Boolean =
        pin.length == 6 && pin.all(Char::isDigit)

    fun isValidUnlockPin(pin: String): Boolean =
        // Preserve access for PINs created before the six-digit policy.
        pin.length in 4..6 && pin.all(Char::isDigit)

    fun remainingLockoutMillis(context: Context): Long {
        val lockedUntil = preferences(context).getLong(LOCKED_UNTIL, 0L)
        return (lockedUntil - System.currentTimeMillis()).coerceAtLeast(0L)
    }

    private fun recordFailure(context: Context): PinVerificationResult {
        val preferences = preferences(context)
        val attempts = preferences.getInt(FAILED_ATTEMPTS, 0) + 1
        val delayMillis = if (attempts < ATTEMPTS_BEFORE_DELAY) {
            0L
        } else {
            val exponent = (attempts - ATTEMPTS_BEFORE_DELAY).coerceAtMost(5)
            (INITIAL_LOCKOUT_MILLIS shl exponent)
                .coerceAtMost(MAX_LOCKOUT_MILLIS)
        }

        preferences.edit {
            putInt(FAILED_ATTEMPTS, attempts)
            if (delayMillis > 0L) {
                putLong(LOCKED_UNTIL, System.currentTimeMillis() + delayMillis)
            }
        }

        return if (delayMillis > 0L) {
            PinVerificationResult.Locked(delayMillis)
        } else {
            PinVerificationResult.Incorrect
        }
    }

    private fun clearFailures(context: Context) {
        preferences(context).edit {
            remove(FAILED_ATTEMPTS)
            remove(LOCKED_UNTIL)
        }
    }

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    private fun hashPin(pin: String, salt: ByteArray): ByteArray {
        val specification = PBEKeySpec(
            pin.toCharArray(),
            salt,
            ITERATIONS,
            KEY_LENGTH_BITS
        )

        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(specification)
                .encoded
        } finally {
            specification.clearPassword()
        }
    }
}

sealed interface PinVerificationResult {
    data object Success : PinVerificationResult
    data object Incorrect : PinVerificationResult
    data class Locked(val remainingMillis: Long) : PinVerificationResult
}
