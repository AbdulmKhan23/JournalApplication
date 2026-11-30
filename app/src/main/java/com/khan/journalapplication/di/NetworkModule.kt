package com.khan.journalapplication.di

import com.khan.journalapplication.BuildConfig
import com.khan.journalapplication.data.remote.AuthApi
import com.khan.journalapplication.data.remote.AuthInterceptor
import com.khan.journalapplication.data.remote.JournalApi
import com.khan.journalapplication.data.remote.TokenAuthenticator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val AUTH_RETROFIT = "authRetrofit"
    private const val JOURNAL_RETROFIT = "journalRetrofit"

    @Provides
    @Singleton
    @Named(AUTH_RETROFIT)
    fun provideAuthRetrofit(): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides
    @Singleton
    fun provideAuthApi(
        @Named(AUTH_RETROFIT) retrofit: Retrofit
    ): AuthApi = retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideAuthenticatedHttpClient(
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .authenticator(tokenAuthenticator)
        .build()

    @Provides
    @Singleton
    @Named(JOURNAL_RETROFIT)
    fun provideJournalRetrofit(
        authenticatedHttpClient: OkHttpClient
    ): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(authenticatedHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides
    @Singleton
    fun provideJournalApi(
        @Named(JOURNAL_RETROFIT) retrofit: Retrofit
    ): JournalApi = retrofit.create(JournalApi::class.java)
}
