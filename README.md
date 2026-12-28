# Utalk Android

A Kotlin + Jetpack Compose language-learning app foundation.

## Included
- Home dashboard with daily goal, learning level, continue-learning card and daily challenge.
- Learning path with course units.
- Interactive lesson screen with selectable answers.
- Progress dashboard with weekly activity and skill progress.
- Profile settings for daily goal, reminder preference and learning level.

## Build
Open this project in Android Studio and run the `app` configuration. JDK 17 is required.

## Implementation notes
This is a functional UI and local-interaction foundation, not a production AI tutor backend. AI conversation, speech scoring, remote account sync and server-pushed notifications require documented backend endpoints and secure runtime credentials. No API keys or signing keys are included. No VPN engine or VPN configuration is included.

The reminder control is currently a preference toggle; actual scheduled delivery and push notification integration are not implemented yet. Dashboard progress values are sample UI data.