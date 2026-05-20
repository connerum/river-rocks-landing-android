### River Rocks Landing Resort - Android App

A full Android port of the iOS River Rocks Landing Resort app, built with Jetpack Compose and Material 3.

## Features
- Home: Gate access, quick actions, events, weather
- Dining: Restaurant menu + Meal Prep To-Go
- Bookings: Stays, vehicle rentals, events
- SafetyLinq: Bracelet tracking, safe zones
- Profile: Authentication, resort pass management

## Tech Stack
- Kotlin + Jetpack Compose (Material 3)
- MVVM with Compose ViewModel
- PocketBase for backend (auth, data)
- Kotlin Serialization + Ktor Client

## Build
- Export ANDROID_HOME=/path/to/android-sdk
- ./gradlew assembleDebug
- APK: app/build/outputs/apk/debug/app-debug.apk

## Push to GitHub
git remote add origin https://github.com/<your-username>/<repo-name>.git
git branch -M main && git push -u origin main
