package com.example.mindbridgeapp.core.di

import com.example.mindbridgeapp.BuildConfig
import com.example.mindbridgeapp.core.sync.SyncApiService
import com.example.mindbridgeapp.feature.auth.data.datasource.SecureTokenStorage
import com.example.mindbridgeapp.feature.auth.data.remote.AuthApiService
import com.example.mindbridgeapp.feature.chatbot.data.remote.AIApiService
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningProfileApiService
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        secureTokenStorage: SecureTokenStorage,
        tokenAuthenticator: TokenAuthenticator
    ): OkHttpClient {
        val authInterceptor = Interceptor { chain ->
            val token = secureTokenStorage.getTokenSync()
            val request = if (!token.isNullOrBlank() && token != SecureTokenStorage.OFFLINE_LOCAL_SESSION) {
                chain.request().newBuilder()
                    .addHeader("Authorization", "Bearer $token")
                    .build()
            } else {
                chain.request()
            }
            chain.proceed(request)
        }

        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            })
            .connectTimeout(BuildConfig.HTTP_CONNECT_TIMEOUT_SEC, TimeUnit.SECONDS)
            .readTimeout(BuildConfig.HTTP_READ_TIMEOUT_SEC, TimeUnit.SECONDS)
            .writeTimeout(BuildConfig.HTTP_WRITE_TIMEOUT_SEC, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    fun provideAIApiService(retrofit: Retrofit): AIApiService =
        retrofit.create(AIApiService::class.java)

    @Provides
    @Singleton
    fun provideLearningProfileApiService(retrofit: Retrofit): LearningProfileApiService =
        retrofit.create(LearningProfileApiService::class.java)

    @Provides
    @Singleton
    fun provideSyncApiService(retrofit: Retrofit): SyncApiService =
        retrofit.create(SyncApiService::class.java)

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService =
        retrofit.create(AuthApiService::class.java)

    @Provides
    @Singleton
    fun provideVoiceApiService(retrofit: Retrofit): com.example.mindbridgeapp.feature.voice.data.VoiceApiService =
        retrofit.create(com.example.mindbridgeapp.feature.voice.data.VoiceApiService::class.java)
}
