package com.camai.core.network.di

import android.util.Log
import com.camai.core.network.BuildConfig
import com.camai.core.network.NetworkClientFactory
import com.camai.core.network.auth.AuthInterceptor
import com.camai.core.network.auth.AuthRefreshClient
import com.camai.core.network.auth.TokenAuthenticator
import com.camai.core.network.auth.TokenStore
import com.camai.core.network.lesan.LesanApi
import com.camai.core.network.lesan.LesanClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = NetworkClientFactory.createJson()

    @Provides
    @Singleton
    @AuthRefreshClient
    fun provideAuthRefreshClient(): OkHttpClient =
        NetworkClientFactory.createOkHttpClient(debug = false)

    @Provides
    @Singleton
    fun provideTokenAuthenticator(
        tokenStore: TokenStore,
        @AuthRefreshClient refreshClient: OkHttpClient,
        json: Json,
    ): TokenAuthenticator = TokenAuthenticator(
        tokenStore = tokenStore,
        refreshClient = refreshClient,
        baseUrl = BuildConfig.API_BASE_URL,
        json = json,
    )

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator,
    ): OkHttpClient =
        NetworkClientFactory.createOkHttpClient(
            debug = BuildConfig.DEBUG,
            logSink = { message -> Log.d(LOG_TAG, message) },
        ).newBuilder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        json: Json,
    ): Retrofit = NetworkClientFactory.createRetrofit(
        baseUrl = BuildConfig.API_BASE_URL,
        client = okHttpClient,
        json = json,
    )

    @Provides
    @Singleton
    fun provideLesanClient(
        retrofit: Retrofit,
        json: Json,
    ): LesanClient = LesanClient(
        api = retrofit.create(LesanApi::class.java),
        json = json,
    )

    private const val LOG_TAG = "CAMAI-Network"
}
