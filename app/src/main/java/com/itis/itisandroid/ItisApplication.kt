package com.itis.itisandroid

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point for Hilt.
 *
 * [HiltAndroidApp] triggers generation of the application-level dependency
 * graph (the `SingletonComponent`). Every `@Inject` constructor, `@Module`
 * and `@HiltViewModel` in the project is resolved from this graph.
 *
 * The class must be registered in AndroidManifest.xml as
 * `android:name=".ItisApplication"`, otherwise Hilt fails at startup.
 *
 * A @HiltViewModel can only be created inside an `@AndroidEntryPoint`
 * Activity/Fragment, which is why [MainActivity] is annotated too.
 */
@HiltAndroidApp
class ItisApplication : Application()
