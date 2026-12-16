# Accessibility-Focused Android Call Blocker

A native Android application built using Kotlin and Jetpack Compose to identify, block, and manage unwanted incoming calls. The application combines Android's native call-screening capabilities with persistent block-list management and an accessibility-conscious user interface.

## Demo Video

Watch the application demo: [Click here to watch the demo video](https://drive.google.com/file/d/1ILEzC-NsHh7AKVt--eKNeZpnZMjkINry/view?usp=sharing)

## Features

### 1. Native Call Blocking
- Integrated Android's `CallScreeningService` to intercept and evaluate incoming calls.
- Automatically identifies and rejects incoming calls matching numbers stored in the blocked list.
- Integrated Android's `ROLE_CALL_SCREENING` using `RoleManager` to request call-screening privileges from the user.
- Implemented phone number matching using the last 10 digits to accommodate country-code variations.
- Displays notifications when an incoming call is blocked, subject to notification permissions and system settings.
- Retains blocked calls in the device call log.

### 2. Block List Management
- Add, view, edit, and remove blocked phone numbers.
- Store blocked numbers persistently using Room Database.
- Support optional titles and notes for individual blocked numbers.
- Implement duplicate-number detection and input validation.
- Normalize phone numbers by removing non-digit characters and automatically prepend the Indian country code (`91`) to 10-digit numbers.
- Support four sorting strategies:
  - Newest first
  - Oldest first
  - Title (A–Z)
  - Title (Z–A)
- Provide success and error feedback for block-list operations.
- Support selection and bulk removal of blocked numbers.

### 3. Accessibility-Conscious UI

Designed using Jetpack Compose with consideration for accessibility and usability.

- **Scalable Text and Layouts:** Use scalable text units and flexible Compose layouts to accommodate different text sizes and prevent content clipping.
- **Accessible Controls:** Implement a 56dp minimum-height primary action and minimum 48dp secondary interactive controls.
- **Screen Reader Support:** Use Jetpack Compose semantics and polite live-region announcements to communicate in-app status changes to screen readers such as TalkBack.
- **Simple Navigation:** Provide straightforward tab-based navigation between adding numbers and viewing the blocked list.
- **Readable Interface:** Use Material 3 components, consistent spacing, and dedicated light and dark color schemes.
- **Accessible Dialogs:** Use standard Compose dialogs with scrollable content and appropriately sized interactive controls.

### 4. User Feedback and Permissions
- Implemented system-level call-screening role detection and permission request handling.
- Display call-screening activation status within the application.
- Provide contextual feedback for successful additions, updates, deletions, and validation errors.
- Integrated Android notifications to inform users about blocked incoming calls.
- Handle notification permission requirements on Android 13 and above.

## Architecture

The application follows the **Model-View-ViewModel (MVVM)** architecture with a Repository layer.

```text
                UI Layer
            (Jetpack Compose)
                    |
                    v
              ViewModel
          (State Management)
                    |
                    v
               Repository
            (Data Operations)
                    |
                    v
              Room Database
              (DAO / Entity)


          Call Screening Layer
                    |
                    v
          CallScreeningService
                    |
                    v
             Room Database
          (Blocked Number Lookup)
```

### Architectural Components

- **UI Layer:** Jetpack Compose screens for adding and managing blocked numbers.
- **ViewModel Layer:** Manages UI state, validation, sorting, selection, and asynchronous operations.
- **Repository Layer:** Abstracts database operations and provides a single data-access interface.
- **Data Layer:** Room Database with Entity and DAO components for persistent storage and reactive data retrieval.
- **Call Screening Layer:** Independently checks incoming caller numbers against the locally stored block list and responds to Android's call-screening framework.

## Tech Stack

| Category | Technologies |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM, Repository Pattern |
| Database | Room Database |
| Asynchronous Programming | Kotlin Coroutines, Flow, StateFlow |
| Android APIs | CallScreeningService, RoleManager, Android Notifications |
| Architecture Components | ViewModel, Lifecycle |
| Build Tools | Gradle, KSP |

## Requirements

- Android Studio
- Kotlin
- Android device or emulator
- Minimum SDK: Android 7.0 (API 24)
- Android 10 (API 29) or above for the implemented call-screening role-request flow.

**Note:** Actual call-blocking functionality requires the user to grant the application the call-screening role through Android system settings.

## Getting Started

1. Clone the repository:

   ```bash
   git clone https://github.com/pratikshabhadani/Call-Blocker-Android.git
   ```

2. Open the project in Android Studio.

3. Allow Gradle to sync and resolve dependencies.

4. Build and run the application on an Android device or emulator.

5. Grant the requested permissions and enable the call-screening role when prompted.

6. Add phone numbers to the blocked list and verify call-blocking behavior on a supported physical device.


## Future Improvements

- Expand accessibility testing across Android font scales and display configurations.
- Validate TalkBack navigation and announcements across all interactive components.
- Measure and verify text contrast against WCAG accessibility guidelines.
- Add explicit handling for Android system animation and motion preferences.
- Perform accessibility testing using Switch Access and Voice Access.
- Validate call-screening behavior across different Android versions and device manufacturers.

## Repository

[GitHub – Call Blocker Android](https://github.com/pratikshabhadani/Call-Blocker-Android/tree/main)
