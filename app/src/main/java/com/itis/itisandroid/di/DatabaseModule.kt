package com.itis.itisandroid.di

import android.content.Context
import androidx.room.Room
import com.itis.itisandroid.data.local.AppDatabase
import com.itis.itisandroid.movie.data.local.MovieDao
import com.itis.itisandroid.weather.data.local.WeatherDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module that provides the Room database and its DAOs.
 *
 * `@InstallIn(SingletonComponent::class)` means the bindings live in the
 * application-wide graph, so they are created once per app process — exactly
 * what a database needs.
 *
 * `@Singleton` on the database provider replaces the former manual
 * `AppDatabase.getInstance()` singleton: Hilt now owns the instance and
 * hands the same object to every consumer.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * Builds the single app database.
     *
     * [ApplicationContext] is injected instead of an Activity context so the
     * database cannot leak an Activity and lives as long as the process.
     * The seed callback fills the tables on first creation, so screens are
     * not empty on the very first launch.
     */
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DB_NAME,
        )
            .addCallback(AppDatabase.seedCallback())
            // Simplification for the learning project: on a schema change the
            // old database is dropped. Production code needs real Migration().
            .fallbackToDestructiveMigration()
            .build()

    /** Movies DAO, resolved from the shared database instance. */
    @Provides
    fun provideMovieDao(database: AppDatabase): MovieDao = database.movieDao()

    /** Weather DAO, resolved from the shared database instance. */
    @Provides
    fun provideWeatherDao(database: AppDatabase): WeatherDao = database.weatherDao()
}
