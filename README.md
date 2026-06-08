<div align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.0+-blue.svg" alt="Kotlin Version">
  <img src="https://img.shields.io/badge/Platform-Android_SDK_36_(Min_25)-lightgrey.svg" alt="Platform">
  <img src="https://img.shields.io/badge/Architecture-MVVM-green.svg" alt="Architecture">
  <img src="https://img.shields.io/badge/UI-Jetpack_Compose-purple.svg" alt="UI">
</div>

<br>

<div align="center">
  <h1>☁️ CloudyApp</h1>
  <p><b>A modern Android weather application built with Jetpack Compose & Clean Architecture</b></p>
</div>

---

## 📱 About

**CloudyApp** is a fully-featured Android weather application that delivers real-time weather conditions, hourly forecasts, and 5-day daily forecasts for any location on the globe. The app supports GPS-based auto-detection as well as manual location selection via an interactive Google Maps picker. Built entirely with Jetpack Compose following MVVM + Clean Architecture principles and Modern Android Development (MAD) best practices.

---

## ✨ Features

- 📍 **Real-Time Location Weather** — Fetch current weather conditions using GPS or a manually picked map location
- 🗺️ **Google Maps Picker** — Interactively pin any location on the map to retrieve its weather
- ⏱️ **Weather Alerts** — Schedule one-time background notifications or alarm-style alerts via WorkManager
- 🌡️ **Hourly & Daily Forecasts** — 3-hour interval hourly forecast and 5-day daily breakdown
- ❤️ **Favourite Places** — Save multiple locations to Room Database and view their weather with a bottom sheet
- 📴 **Offline Screen** — Graceful offline fallback screen when there is no network connectivity
- 🌍 **Multi-Language Support** — Dynamically switch between English and Arabic using AppCompatDelegate locale APIs
- ⚙️ **Customisable Units** — Choose temperature unit (Metric / Imperial / Standard) and wind speed unit
- 📍 **Location Mode** — Switch between GPS auto-detection and map-based manual selection in Settings
- 🎬 **Lottie Animations** — Splash screen and loading states powered by Lottie
- 🎨 **Animated Background** — Dynamic animated weather background on the Home screen

---

## 🛠️ Technologies Used

| Category | Library / Tool |
|---|---|
| **UI Framework** | [Jetpack Compose](https://developer.android.com/jetpack/compose) + Material 3 |
| **Architecture** | MVVM (Model-View-ViewModel) + Clean Architecture |
| **Asynchrony & Reactive** | Kotlin Coroutines & StateFlow |
| **Network** | [Retrofit 2](https://square.github.io/retrofit/) + Gson Converter |
| **Local Database** | [Room Database](https://developer.android.com/training/data-storage/room) (KSP) |
| **Key-Value Storage** | SharedPreferences (`LocalPrefsData`) |
| **Background Processing** | [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager) (`CoroutineWorker`) |
| **Location Services** | FusedLocationProviderClient |
| **Maps** | Google Maps Compose SDK + Places SDK |
| **Image Loading** | [Coil Compose](https://coil-kt.github.io/coil/) |
| **Animations** | [Lottie Compose](https://airbnb.io/lottie/) |
| **Navigation** | Compose Navigation (Type-Safe, Serialization) |
| **Serialization** | Kotlin Serialization JSON |
| **Localization** | AppCompat AppCompatDelegate locale switching |
| **Testing** | JUnit 4, MockK, Mockito-Kotlin, Coroutines Test, Architecture Core Testing |

---

## 🏗️ Architecture

The project follows **MVVM + Clean Architecture** with a clear layer separation:

```
com.example.cloudyapp
│
├── data
│   ├── data_source
│   │   ├── local_data_source/    # Room DAO wrappers (ILocalDataSource / LocalDataSource)
│   │   ├── pref/                 # SharedPreferences wrapper (LocalPrefsData)
│   │   └── remote_data_source/   # Retrofit wrappers (IRemoteDataSource / RemoteDataSource)
│   ├── db/                       # Room Database, FavDao, AlertDao
│   ├── model/                    # Data models & Mapper (WeatherResponse, FavoritePlace, AlertEntity…)
│   ├── network/                  # RetrofitHelper, WeatherService (API interface)
│   └── repo
│       ├── local/                # LocalWeatherRepo (favorites + alerts + prefs)
│       └── remote/               # RemoteWeatherRepo (current weather, hourly, daily)
│
├── presentation
│   ├── navigation/               # AppNavHost, RouteScreen, BottomNavBar
│   ├── view_model/               # HomeViewModel, SettingsViewModel, AlertViewModel, FavoriteViewModel, SplashViewModel
│   ├── view/                     # Compose screens (Home, Favourite, Alert, Settings, Splash, Offline)
│   ├── map/                      # MapScreen, UserLocation helper
│   └── worker/                   # AlertWorker (CoroutineWorker)
│
└── utilites/                     # WeatherState sealed class, AnimatedBackground, LocationPermission
```

### Data Flow

```
UI (Compose Screen)
    ↕  collectAsState / LaunchedEffect
ViewModel  (StateFlow<WeatherState<T>>)
    ↕  suspend / Flow
Repository  (Remote / Local)
    ↕
Data Source  (Retrofit / Room / SharedPreferences)
```

---

## 📸 Screenshots

### Splash Screen
<p align="center">
  <img src="Screens/WhatsApp Image 2026-06-08 at 3.12.54 PM.jpeg" width="30%">
  <img src="Screens/WhatsApp Image 2026-06-08 at 3.12.55 PM.jpeg" width="30%">
</p>
<p align="center"><i>Splash / onboarding screens</i></p>

### Home Screen
<p align="center">
  <img src="Screens/WhatsApp Image 2026-06-08 at 3.19.22 PM.jpeg" width="30%">
  <img src="Screens/WhatsApp Image 2026-06-08 at 3.19.23 PM.jpeg" width="30%">
  <img src="Screens/WhatsApp Image 2026-06-08 at 3.19.23 PM (1).jpeg" width="30%">
</p>
<p align="center"><i>Home screen showing current weather, hourly and daily forecasts</i></p>

### Favourites & Alerts
<p align="center">
  <img src="Screens/WhatsApp Image 2026-06-08 at 3.19.23 PM (2).jpeg" width="30%">
  <img src="Screens/WhatsApp Image 2026-06-08 at 3.19.24 PM.jpeg" width="30%">
  <img src="Screens/WhatsApp Image 2026-06-08 at 3.19.24 PM (1).jpeg" width="30%">
</p>
<p align="center"><i>Favourite places list and Alert scheduling screens</i></p>

---

## 🌐 API

This project uses the [OpenWeatherMap API](https://openweathermap.org/) to fetch real-time weather data:

- **Current Weather** — Latest conditions based on GPS or map-picked coordinates
- **Hourly Forecast** — 3-hour interval forecast data for the next 24+ hours
- **5-Day / 3-Hour Forecast** — Processed to render daily high/low forecast cards
- **Geocoding** — Reverse geocoding for resolving coordinates to city names

> **Note:** You will need your own API Key from [OpenWeatherMap](https://openweathermap.org/api) to make live requests.

---

## 🚀 Getting Started

### Prerequisites

- Android Studio (Hedgehog or higher recommended)
- Java Development Kit (JDK) 11+
- Android SDK 36 (Min SDK 25)
- An Android device or emulator running API 25+

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/ahmedSayed321/CloudyApp.git
   cd CloudyApp
   ```

2. **Set up your API Key**
   - Open `app/src/main/java/com/example/cloudyapp/data/network/RetrofitHelper.kt`
   - Replace the placeholder with your OpenWeatherMap API key

3. **Set up your Maps API Key**
   - In `AndroidManifest.xml`, replace the value for `com.google.android.geo.API_KEY` with your Google Maps API key

4. **Build and run**
   - Open the project in Android Studio
   - Sync Gradle
   - Run on your emulator or physical device

---

## 🧪 Testing

The project includes unit tests using:

- **JUnit 4** — Core test runner
- **MockK** — Kotlin-first mocking library
- **Mockito-Kotlin** — Mockito bindings for Kotlin
- **Kotlinx Coroutines Test** — Testing coroutines and Flows
- **AndroidX Architecture Core Testing** — `InstantTaskExecutorRule` for LiveData/ViewModel testing

```bash
./gradlew test          # Run unit tests
./gradlew connectedTest # Run instrumented tests
```

---

## 📄 License

This project is for educational purposes. Feel free to explore and learn from the code.
