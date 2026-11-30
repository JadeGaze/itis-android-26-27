# ItisAndroid — an educational Android project

A single-module Compose app for classes: two feature modules in one package
(movies and weather), a design system, navigation, ViewModel + StateFlow, Room,
Retrofit, and dependency injection with Hilt.

**The dependency graph is assembled by Hilt** (`di/DatabaseModule`, `di/NetworkModule`);
there is no multi-module setup — the project is intentionally single-module.

## Stack

| Layer | Technologies |
| --- | --- |
| UI | Jetpack Compose, Material 3, Navigation Compose |
| State | ViewModel (`@HiltViewModel`), `StateFlow` + `collectAsState` |
| DI | Hilt (Dagger): `@HiltAndroidApp`, `@AndroidEntryPoint`, modules in `di/` |
| Database | Room (KSP), Flow queries, one `itis_db` database per app |
| Network | Retrofit + Gson, OpenWeatherMap API |
| Async | Kotlin Coroutines, `viewModelScope`, `flatMapLatest` |

## App navigation

Bottom navigation (4 tabs):

1. **Movies** — a CRUD example on Room: list, details, add.
   It also demonstrates a "bad" screen that loses its state on rotation.
2. **Weather** — the main weather screen: city search, current weather,
   hourly and 5-day forecast.
3. **Cities** — saved cities (reading/deleting rows from Room).
4. **UI Kit** — the design system showcase: colors, typography, buttons,
   cards, states, spacing.

The day details screen (`weather/day/{date}`) is opened from the forecast list
and lives outside the bottom navigation.

## Package structure

```
com.itis.itisandroid
├── ItisApplication.kt           // @HiltAndroidApp — root of the DI graph
├── MainActivity.kt              // entry point (@AndroidEntryPoint) + navigation
├── di/
│   ├── DatabaseModule.kt        // Room database and DAOs
│   └── NetworkModule.kt         // OkHttp, Retrofit, OpenWeatherApi
├── data/local/AppDatabase.kt    // the single Room database (movies + weather)
├── data/local/Converters.kt     // TypeConverters: Date, List<String>, enum
├── movie/
│   ├── data/                    // repository, DAO, Entity
│   └── presentation/            // models, ViewModel, screens, routes
├── weather/
│   ├── data/                    // Retrofit, OkHttp interceptors, DTOs, cache
│   └── presentation/            // models, ViewModel, screens, components
└── ui/
    ├── theme/                   // Color, Type, Shape, Dimens, Theme
    ├── components/              // shared design system components
    └── showcase/                // UI Kit screen
```

Layering rule: `presentation` knows nothing about Room or Retrofit; `data` knows
nothing about Compose. The repository is the single place where DTO/Entity → domain
model mapping happens.

## Dependency injection (Hilt)

- `ItisApplication` is annotated with `@HiltAndroidApp` — this is where Hilt generates
  the `SingletonComponent`, a dependency graph shared per app process.
- `MainActivity` is annotated with `@AndroidEntryPoint` — this enables creation of
  `@HiltViewModel` instances and wires in the Hilt ViewModel factory.
- ViewModels receive their dependencies through `@Inject constructor`
  (a repository, `@ApplicationContext Context`) and are created in tabs through
  `hiltViewModel()`.
- Repositories (`MovieRepository`, `WeatherRepository`) and
  `OpenWeatherDataSource` are `@Singleton` with an `@Inject` constructor; manual
  singletons (`AppDatabase.getInstance()`, `object OpenWeatherDataSource`)
  are no longer needed.
- `di/DatabaseModule` provides `AppDatabase` and DAOs, `di/NetworkModule` provides
  `OkHttpClient`, `Retrofit`, and `OpenWeatherApi`. All bindings live in the
  `SingletonComponent`.

The result: the `presentation` layer depends on repository interfaces, while the concrete
implementations and their constructors are assembled in one place — the DI modules.

## Design system

All tokens are collected in `ui/theme`:

- `Color.kt` — the palette and semantic light/dark theme pairs;
- `Type.kt` — the full Material 3 scale (display / headline / title / body / label);
- `Shape.kt` — shared corner radii;
- `Dimens.kt` — a 4/8/16/24/32 dp spacing grid;
- `Theme.kt` — `MaterialTheme` plus a dynamic color switch (off by default
  so the brand palette shows on any device).

Shared components (`ui/components`): `AppTopBar`, `AppBottomBar`, `AppCard`,
`PrimaryButton` / `SecondaryButton` / `DangerButton`, `AppSearchField`,
`SectionHeader`, `StatTile`, `LoadingView` / `ErrorView` / `EmptyView`.

Screens must not contain "magic" colors, font sizes, or spacing —
everything comes from the theme and the components.

## Weather: how networking and the database work

```
UI → WeatherViewModel → WeatherRepository ──Retrofit──> OpenWeatherMap
                              │
                              └── Room (slot cache + saved cities)
UI ← StateFlow ← ViewModel ← Flow from Room
```

1. The user searches for a city → `WeatherRepository.refreshForecast()` goes to the network.
2. A successful response is stored in the `weather_forecast_slots` table.
3. The screen subscribes to `observeForecast()` — data comes **from the database**,
   so when the network is unavailable the last successful forecast is shown.
4. The city is added to `saved_cities`; deleting a city also deletes its cache
   in a single transaction.

3-hour slots are aggregated into days already in the repository (min/max temperature,
average humidity, maximum wind).

## Previews and mocks

Previews live in the debug source set: `app/src/debug/java/com/itis/itisandroid/preview/`.

- `MoviePreviewData.kt` / `WeatherPreviewData.kt` — mocks for all states;
- `MovieScreenPreviews.kt` — list (content/empty/dark theme), details, add (filled/empty), the "bad" screen;
- `WeatherScreenPreviews.kt` — the main screen (content, search, loading, error without data, cache + error, empty, dark theme), day details (with/without data), cities (list/empty);
- `DesignSystemPreview.kt` — the UI Kit screen in light and dark theme.

They open in Android Studio through the **Preview** window. Previews and mocks do not end up in the release build.

## Getting started

1. Open the project in Android Studio (JDK 17, Gradle Wrapper 8.13).
2. Get a free OpenWeatherMap key: https://openweathermap.org/api
3. Add the key to `local.properties` (the file is in `.gitignore` and never lands in the repository):

   ```properties
   openweather.api.key=your_key
   openweather.base.url=https://api.openweathermap.org/data/2.5/
   ```

   Gradle reads these values and generates `BuildConfig.OPENWEATHER_API_KEY` and
   `BuildConfig.OPENWEATHER_BASE_URL`; the code accesses them through
   `weather/data/OpenWeatherConfig.kt`.

4. Run the app. Without a key the weather screen shows a clear error
   (HTTP 401) instead of crashing.

## Class topics

1. **Compose basics**: declarative UI, recomposition, `Modifier`, lists (`LazyColumn`).
2. **Theme and typography**: design tokens, `MaterialTheme`, light/dark theme,
   why colors and sizes must not be hardcoded.
3. **Design system**: why shared components matter, how to reuse
   `AppCard`, `PrimaryButton`, `StatTile`.
4. **Navigation**: `NavHost`, route arguments, bottom navigation, deep links.
5. **State**: ViewModel, `StateFlow`, `collectAsState`, why `remember`
   does not survive rotation (the `BadAddMovieScreen` screen).
6. **Room**: Entity / DAO / Database, Flow queries, transactions, caching,
   `TypeConverters` (`Converters.kt`: `Date`, `List<String>`, enum).
7. **Networking**: the Retrofit interface, DTOs and Gson, `suspend` functions, error
   handling, OkHttp interceptors (`OpenWeatherInterceptors.kt`: key, logging).
8. **Offline-first**: the network as a source of updates, the database as the source of truth for the UI.
9. **DI and Hilt**: why a dependency graph is needed, `@Inject`, `@Module` / `@Provides`,
   `SingletonComponent`, the difference between `viewModel()` and `hiltViewModel()`.

## Possible exercises

- Add a unit settings screen (°C / °F) and persist the choice in DataStore.
- Show humidity/wind on the day details screen as a chart.
- Add pull-to-refresh to the main weather screen.
- Add city lookup by geolocation (`FusedLocationProvider`).
- Put the ready-made converters from `Converters.kt` to use: store a movie's genres
  as `List<String>` and a city's unit as `TemperatureUnit`.
- Write a network interceptor that retries a request once on `IOException`
  or a `5xx` response (retry), and compare it with the application interceptors.
- Migrate the movie screens to design system components and move strings into `strings.xml`.
- Extract repository interfaces and bind the implementations via `@Binds` in a Hilt module.
- Add `@HiltAndroidTest` and `HiltTestApplication` so repositories can be replaced
  with test modules (`@TestInstallIn`).

## Educational project limitations

- `fallbackToDestructiveMigration()` — the database is recreated when the schema changes.
  Production needs `Migration`s.
- The API key is taken from `local.properties` and lands in `BuildConfig`, which means
  it is still compiled into the APK. A real project keeps the key on the backend.
- Emoji are used instead of weather images to avoid bundling assets and Coil.
- Multi-module setup is deliberately not used; DI is done with Hilt.
