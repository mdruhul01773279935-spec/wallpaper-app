# 🖼️ Wallpaper App

A complete Android wallpaper app with **static image wallpapers** and **live video wallpapers**, built with Jetpack Compose, Material 3, and clean architecture.

## ✨ Features

- **Static Wallpapers** — Browse, preview (pinch-to-zoom), set as home/lock/both
- **Live Wallpapers** — Video wallpapers with ExoPlayer, proper `WallpaperService` engine
- **Categories** — Organized wallpaper browsing
- **Staggered Grid** — Pinterest-style masonry layout
- **Search** — Find wallpapers by name/tags (English debounced search)
- **Favorites** — Heart wallpapers, persisted with Room DB
- **Downloads** — Save wallpapers to device gallery
- **Share** — Share wallpapers with other apps
- **Settings** — Dark mode, download quality, auto-change interval, cache management
- **Edge-to-Edge UI** — Modern Android design with Material You

## 🏗️ Architecture

```
wallpaper-app/
├── app/src/main/java/com/wallpaperapp/
│   ├── di/                          # Hilt dependency injection modules
│   │   ├── DatabaseModule.kt
│   │   ├── NetworkModule.kt
│   │   └── RepositoryModule.kt
│   │
│   ├── domain/                      # Business logic layer
│   │   ├── model/                   # Data models (Wallpaper, LiveWallpaper, Category)
│   │   ├── repository/              # Repository interface
│   │   └── usecase/                 # Use cases
│   │
│   ├── data/                        # Data layer
│   │   ├── local/                   # Room database, DAOs, entities
│   │   ├── remote/                  # ⭐ YOUR DATABASE CONNECTION GOES HERE
│   │   ├── mapper/                  # Entity ↔ Domain mappers
│   │   └── repository/              # Repository implementation
│   │
│   ├── presentation/                # UI layer
│   │   ├── navigation/              # Nav graph & screen routes
│   │   ├── theme/                   # Material 3 theme, colors, typography
│   │   └── ui/
│   │       ├── home/                # Home screen with tabs
│   │       ├── wallpaper/           # Wallpaper grid + LiveWallpaperService
│   │       ├── preview/             # Image & video preview screens
│   │       ├── favorites/           # Favorites screen
│   │       ├── search/              # Search screen
│   │       ├── settings/            # Settings screen
│   │       ├── common/              # Shared components
│   │       └── MainActivity.kt
│   │
│   └── WallpaperApplication.kt     # Hilt application entry point
│
├── app/src/main/res/
│   ├── xml/                         # Wallpaper service config, backup rules
│   └── values/                      # Themes, colors, strings
│
├── build.gradle.kts                 # Project-level Gradle
├── app/build.gradle.kts             # App-level Gradle
├── settings.gradle.kts
└── gradle.properties
```

## 🔌 Connect Your Database

The app is designed so you plug in your own data source. Here's how:

### 1. Edit `WallpaperRemoteDataSource.kt`

Location: `data/remote/WallpaperRemoteDataSource.kt`

This is the interface between the app and your database. Implement these methods to fetch from your backend (Firebase, REST API, Supabase, etc.):

```kotlin
interface WallpaperRemoteDataSource {
    suspend fun fetchCategories(): List<Category>
    suspend fun fetchWallpapers(categoryId: String?, page: Int, limit: Int): List<Wallpaper>
    suspend fun fetchLiveWallpapers(categoryId: String?, page: Int, limit: Int): List<LiveWallpaper>
    suspend fun searchWallpapers(query: SearchQuery, page: Int, limit: Int): List<Wallpaper>
    suspend fun searchLiveWallpapers(query: SearchQuery, page: Int, limit: Int): List<LiveWallpaper>
}
```

### 2. Provide Your Implementation

Create a class that implements `WallpaperRemoteDataSource`. For example, with Firebase:

```kotlin
class FirebaseWallpaperDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) : WallpaperRemoteDataSource {
    override suspend fun fetchCategories(): List<Category> {
        return firestore.collection("categories").get().await()
            .toObjects(Category::class.java)
    }
    // ... implement other methods
}
```

### 3. Wire It Up in DI

Update `NetworkModule.kt` to provide your implementation:

```kotlin
@Provides @Singleton
fun provideRemoteDataSource(firestore: FirebaseFirestore): WallpaperRemoteDataSource {
    return FirebaseWallpaperDataSource(firestore)
}
```

## 🛠️ Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| DI | Hilt |
| Database | Room |
| Image Loading | Coil |
| Video Playback | ExoPlayer (Media3) |
| Navigation | Navigation Compose |
| Async | Kotlin Coroutines + Flow |

## 📋 Requirements

- Android Studio Hedgehog (2023.1.1) or later
- Minimum SDK: 24 (Android 7.0)
- Target SDK: 34 (Android 14)
- Kotlin 1.9+

## 🚀 Getting Started

1. Clone/copy this project
2. Open in Android Studio
3. Sync Gradle
4. Implement your `WallpaperRemoteDataSource` (see above)
5. Run on device/emulator

## 📱 Screens

| Screen | Description |
|--------|-------------|
| **Home** | Two tabs — Wallpapers & Live Wallpapers, category grid |
| **Wallpaper Grid** | Staggered grid view filtered by category |
| **Image Preview** | Full-screen with zoom, set/download/share/favorite |
| **Video Preview** | Looping video player with set live wallpaper |
| **Favorites** | All favorited wallpapers (both types) |
| **Search** | Debounced search with recent history |
| **Settings** | Dark mode, quality, auto-change, cache |

## 📜 Permissions

- `SET_WALLPAPER` — Set static wallpapers
- `INTERNET` — Download wallpapers
- `WRITE_EXTERNAL_STORAGE` (API < 29) — Save to gallery
- `READ_MEDIA_IMAGES` / `READ_MEDIA_VIDEO` (API 33+) — Media access

## License

MIT — use however you like.
