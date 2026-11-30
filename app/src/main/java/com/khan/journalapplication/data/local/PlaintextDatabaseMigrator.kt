package com.khan.journalapplication.data.local

import android.content.Context
import net.zetetic.database.sqlcipher.SQLiteDatabase
import java.io.File
import java.nio.charset.StandardCharsets

object PlaintextDatabaseMigrator {
    private val sqliteHeader = "SQLite format 3\u0000"
        .toByteArray(StandardCharsets.US_ASCII)

    fun migrateIfNecessary(
        context: Context,
        databaseName: String,
        passphrase: ByteArray
    ) {
        val plaintextFile = context.getDatabasePath(databaseName)
        if (!plaintextFile.exists() || !hasPlaintextHeader(plaintextFile)) return

        System.loadLibrary("sqlcipher")

        val encryptedFile = File(
            plaintextFile.parentFile,
            "$databaseName.encrypted"
        )
        val backupFile = File(
            plaintextFile.parentFile,
            "$databaseName.plaintext-backup"
        )

        encryptedFile.delete()
        backupFile.delete()

        val database = SQLiteDatabase.openDatabase(
            plaintextFile.absolutePath,
            "".toByteArray(StandardCharsets.UTF_8),
            null,
            SQLiteDatabase.OPEN_READWRITE,
            null,
            null
        )

        try {
            val encryptedPath = encryptedFile.absolutePath.sqlEscaped()
            val rawKey = passphrase.toHex()

            database.rawExecSQL(
                "ATTACH DATABASE '$encryptedPath' AS encrypted KEY \"x'$rawKey'\""
            )
            database.rawExecSQL("SELECT sqlcipher_export('encrypted')")
            database.rawExecSQL(
                "PRAGMA encrypted.user_version = ${database.version}"
            )
            database.rawExecSQL("DETACH DATABASE encrypted")
        } finally {
            database.close()
        }

        check(encryptedFile.exists() && encryptedFile.length() > 0L) {
            "Encrypted journal database migration failed."
        }

        verifyEncryptedDatabase(encryptedFile, passphrase)

        check(plaintextFile.renameTo(backupFile)) {
            "Unable to preserve the journal database during encryption."
        }

        if (!encryptedFile.renameTo(plaintextFile)) {
            backupFile.renameTo(plaintextFile)
            error("Unable to activate the encrypted journal database.")
        }

        File("${plaintextFile.absolutePath}-wal").delete()
        File("${plaintextFile.absolutePath}-shm").delete()
        backupFile.delete()
    }

    private fun hasPlaintextHeader(file: File): Boolean = runCatching {
        file.inputStream().use { input ->
            val header = ByteArray(sqliteHeader.size)
            input.read(header) == header.size && header.contentEquals(sqliteHeader)
        }
    }.getOrDefault(false)

    private fun verifyEncryptedDatabase(
        encryptedFile: File,
        passphrase: ByteArray
    ) {
        val database = SQLiteDatabase.openDatabase(
            encryptedFile.absolutePath,
            passphrase,
            null,
            SQLiteDatabase.OPEN_READONLY,
            null,
            null
        )

        try {
            database.rawQuery(
                "SELECT count(*) FROM sqlite_master",
                emptyArray()
            ).use { cursor ->
                check(cursor.moveToFirst()) {
                    "Encrypted journal database verification failed."
                }
            }
        } finally {
            database.close()
        }
    }

    private fun String.sqlEscaped(): String = replace("'", "''")

    private fun ByteArray.toHex(): String = joinToString(separator = "") {
        "%02x".format(it)
    }
}
