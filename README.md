# Call Blocker Android

An independently developed Android application built with Kotlin that identifies and blocks unwanted incoming calls using a locally maintained blocklist.

## Demo Video

Watch the application demo:
[Click here to watch the demo video]([demo-video-callblocker.mp4](https://drive.google.com/file/d/1VXa6zjWh9X3ickzHOJ5TqbN_OH-aJZYk/view?usp=drive_link))

## Features

- **Incoming Call Screening:** Uses Android's `CallScreeningService` to identify incoming calls and block numbers present in the local blocklist.
- **Blocklist Management:** Add, edit, and delete blocked phone numbers.
- **Input Validation:** Validates phone numbers and detects duplicate entries.
- **Local Data Storage:** Persists blocked numbers using Room Database.
- **User Interface:** Built with Jetpack Compose and Material Design 3.
- **Notifications:** Provides notifications and feedback for relevant app actions.

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose, Material Design 3
- **Database:** Room Database
- **Architecture:** Repository, ViewModel, DAO
- **Asynchronous Programming:** Kotlin Coroutines and Flow
- **Android API:** CallScreeningService

## Architecture

The application uses a layered architecture:

- **UI Layer:** Compose screens for managing blocked numbers.
- **ViewModel Layer:** Manages UI state and application logic.
- **Repository Layer:** Handles data operations.
- **Database Layer:** Room Database with DAO and entity models.
- **Call Screening Service:** Checks incoming calls against the locally stored blocklist.

## Getting Started

1. Clone the repository:

   ```bash
   git clone YOUR_REPOSITORY_URL
   ```

2. Open the project in Android Studio.
3. Allow Gradle to sync and download the required dependencies.
4. Build and run the application on a compatible Android device.

## Platform Requirements

- Minimum Android version: Android 7.0 (API 24)
- Target SDK: Android 16 (API 36)

## Permissions and Configuration

The application requires the relevant Android permissions and must be configured as the device's call-screening application through Android settings to screen incoming calls.

## Project Status

Independently developed Android application.
