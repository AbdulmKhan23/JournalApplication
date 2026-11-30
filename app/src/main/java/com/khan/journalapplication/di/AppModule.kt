package com.khan.journalapplication.di

import android.content.Context
import androidx.room.Room.databaseBuilder
import com.khan.journalapplication.R
import com.khan.journalapplication.data.local.Database
import com.khan.journalapplication.data.local.DatabaseDAO
import com.khan.journalapplication.data.local.DatabaseKeyManager
import com.khan.journalapplication.data.local.PlaintextDatabaseMigrator
import com.khan.journalapplication.data.remote.AuthApi
import com.khan.journalapplication.data.remote.AccessTokenStore
import com.khan.journalapplication.data.remote.GoogleAuthClient
import com.khan.journalapplication.data.remote.SecureSessionStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

@InstallIn(SingletonComponent::class)
@Module
object AppModule {
    @Singleton
    @Provides
    fun providesDatabaseDAO(journalDatabase: Database): DatabaseDAO
     = journalDatabase.journalDao()

    @Singleton
    @Provides
    fun providesAppDatabase(
        @ApplicationContext context: Context
    ): Database {
        val databaseName = "journal_db"
        val passphrase = DatabaseKeyManager(context).getOrCreatePassphrase()

        PlaintextDatabaseMigrator.migrateIfNecessary(
            context = context,
            databaseName = databaseName,
            passphrase = passphrase
        )
        System.loadLibrary("sqlcipher")

        return databaseBuilder(
            context,
            Database::class.java,
            context.getDatabasePath(databaseName).absolutePath
        )
            .openHelperFactory(SupportOpenHelperFactory(passphrase))
            .build()
    }

    @Singleton
    @Provides
    fun provideSecureSessionStore(
        @ApplicationContext context: Context
    ): SecureSessionStore {
        return SecureSessionStore(context)
    }

    @Singleton
    @Provides
    fun provideGoogleAuthClient(
        @ApplicationContext context: Context,
        authApi: AuthApi,
        sessionStore: SecureSessionStore,
        accessTokenStore: AccessTokenStore
    ): GoogleAuthClient {
        return GoogleAuthClient(
            context = context,
            authApi = authApi,
            webClientId = context.getString(
                R.string.google_web_client_id
            ),
            sessionStore = sessionStore,
            accessTokenStore = accessTokenStore
        )
    }

}
