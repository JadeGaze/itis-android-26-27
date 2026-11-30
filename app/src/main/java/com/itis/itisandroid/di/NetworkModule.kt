package com.itis.itisandroid.di

import com.itis.itisandroid.BuildConfig
import com.itis.itisandroid.weather.data.ApiKeyInterceptor
import com.itis.itisandroid.weather.data.OpenWeatherApi
import com.itis.itisandroid.weather.data.OpenWeatherConfig
import com.itis.itisandroid.weather.data.WeatherLoggingInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

/**
 * Hilt module that provides the network stack of the weather feature.
 *
 * The former [com.itis.itisandroid.weather.data.OpenWeatherDataSource]
 * singleton is split into bindings:
 *  - [OkHttpClient] — transport with the API-key and logging interceptors;
 *  - [Retrofit]     — HTTP client + base URL + JSON converter;
 *  - [OpenWeatherApi] — the Retrofit-generated API implementation.
 *
 * All three are `@Singleton`: building them is expensive (thread pools,
 * reflection-based proxies), so they are created once and reused.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /**
     * Shared OkHttp client.
     *
     * Interceptor order: [ApiKeyInterceptor] appends `appid` and `units`,
     * then [WeatherLoggingInterceptor] logs the already-built URL. On the
     * way back the order is reversed.
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(
            ApiKeyInterceptor(
                apiKey = BuildConfig.OPENWEATHER_API_KEY,
                units = OpenWeatherConfig.UNITS,
            )
        )
        .addInterceptor(WeatherLoggingInterceptor())
        .build()

    /** Retrofit with the OpenWeatherMap base URL and the Gson converter. */
    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.OPENWEATHER_BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    /** The generated implementation of the API interface. */
    @Provides
    @Singleton
    fun provideOpenWeatherApi(retrofit: Retrofit): OpenWeatherApi =
        retrofit.create(OpenWeatherApi::class.java)
}
