package com.itis.itisandroid.weather.data

import com.itis.itisandroid.weather.data.model.ForecastResponse
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Remote data source — the class that actually TALKS to the API.
 *
 * The Retrofit/OkHttp stack itself is built by
 * [com.itis.itisandroid.di.NetworkModule]; this class receives the ready
 * [OpenWeatherApi] through its constructor. The repository uses the data
 * source, the ViewModel never touches Retrofit directly.
 *
 * `@Inject` on the constructor tells Hilt how to create the class, and
 * `@Singleton` keeps one instance per app process, just like the former
 * `object` did.
 *
 * Why the data source is a separate class from the repository?
 *  - The data source knows HOW to talk to OpenWeatherMap (URL, HTTP, JSON).
 *  - The repository knows WHAT data the app needs and converts the DTOs
 *    into domain models. If tomorrow we add a second API (e.g. geocoding),
 *    we add another data source and combine both in the same repository.
 */
@Singleton
class OpenWeatherDataSource @Inject constructor(
    private val api: OpenWeatherApi,
) {

    /**
     * Requests the 5-day forecast for the given city.
     *
     * The method is suspend: Retrofit does the network call on a
     * background thread and suspends the coroutine until the answer
     * arrives. On failure (no internet, wrong city, bad API key) it
     * throws an exception, which the repository catches.
     *
     * @param city the city name, e.g. "London" or "Moscow"
     */
    suspend fun getForecast(city: String): ForecastResponse {
        // appid and units are added by ApiKeyInterceptor, not here.
        return api.getForecast(city = city)
    }
}
