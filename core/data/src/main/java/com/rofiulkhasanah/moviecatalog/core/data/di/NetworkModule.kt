package com.rofiulkhasanah.moviecatalog.core.data.di

import com.rofiulkhasanah.moviecatalog.core.data.BuildConfig
import com.rofiulkhasanah.moviecatalog.core.data.remote.AuthInterceptor
import com.rofiulkhasanah.moviecatalog.core.data.remote.TmdbApi
import com.rofiulkhasanah.moviecatalog.core.data.remote.createTmdbApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import javax.inject.Singleton

private const val BASE_URL = "https://api.themoviedb.org/3/"

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {
    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
            redactHeader(AuthInterceptor.HEADER_AUTHORIZATION)
        }
        return OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(BuildConfig.TMDB_ACCESS_TOKEN))
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideTmdbApi(client: OkHttpClient, json: Json): TmdbApi =
        createTmdbApi(BASE_URL, client, json)
}