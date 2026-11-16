# Sign Board Translator

Android app that reads text from a sign board photo, detects its language with ML Kit, and translates it into English, Hindi, Odia, Telugu or Bengali. Includes Google Sign-In, Copy/Share, and translation history.

## Tools used

- Kotlin
- Firebase Auth (Google Sign-In via Credential Manager)
- ML Kit via Google Play Services (text recognition + language identification)
- MyMemory Translation API
- Room (translation history)
- RecyclerView
- Kotlin Coroutines

## Setup

1. Clone the repo and open it in Android Studio.
2. Create a Firebase project, add an Android app with package name `com.example.sign_board_translator`, and enable Google Sign-In under Authentication.
3. Download your own `google-services.json` and place it in the `app/` folder. It is not included in this repo because it holds your Firebase keys.
4. Build and run on a device or emulator with Google Play Services.
