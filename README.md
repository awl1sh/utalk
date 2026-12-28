# Utalk Android

Kotlin + Jetpack Compose language-learning app foundation.

## Included
- Compose learning dashboard, learning path, lesson, progress and profile screens.
- Persian, English and Spanish language selection in onboarding, with persistent language preference and RTL direction for Persian.
- Firebase email/password sign-in and registration flow (requires the app owner's Firebase project configuration).
- Room database for lesson progress and saved vocabulary.
- DataStore persistence for language, onboarding state, daily goal, reminders and learning level.
- Firebase Firestore profile sync for authenticated users when configured.

## Build
Open this project in Android Studio and run the `app` configuration. JDK 17 is required.

## Firebase configuration
See [FIREBASE_SETUP.md](FIREBASE_SETUP.md). Do not commit Firebase service-account credentials, admin keys or private server tokens. The Firebase client identifiers are supplied through user-level Gradle properties or private CI configuration.

## Current limitations
The placement test is a starter flow, not a validated adaptive CEFR assessment. The onboarding UI is translated into Persian, English and Spanish; the existing learning dashboard and lesson copy still need complete localization. The vocabulary database layer exists, but vocabulary screens and spaced-repetition scheduling are not yet connected. AI conversation, speech scoring and production backend content management are not implemented.

No VPN engine or VPN configuration is included.
