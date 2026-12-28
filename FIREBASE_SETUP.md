# Firebase setup for Utalk

Firebase is optional at runtime. The app builds without a Firebase project, but email/password sign-in and cloud profile sync remain unavailable until the app owner configures a Firebase project.

## 1. Create and configure a Firebase project
1. Create a Firebase project in the Firebase console.
2. Register an Android app with package name `com.utalk.apps`.
3. Copy the Firebase client configuration values: API key, Android app ID, project ID, and messaging sender ID.
4. In Firebase Authentication, enable the Email/Password provider.
5. Create a Cloud Firestore database.

These are Firebase client configuration identifiers, not service-account credentials. Never put a service-account JSON file, Admin SDK private key, or privileged server token in the Android app.

## 2. Supply configuration without committing it
Add the following properties to your user-level Gradle properties file (usually `~/.gradle/gradle.properties`) or provide them as Gradle project properties in your private CI environment:

```properties
FIREBASE_API_KEY=your_firebase_web_api_key
FIREBASE_APP_ID=your_android_app_id
FIREBASE_PROJECT_ID=your_project_id
FIREBASE_MESSAGING_SENDER_ID=your_sender_id
```

Do not commit these values to this public repository. The app reads them into generated BuildConfig fields. They identify the Firebase client app; they do not grant administrative access. Protect your Firebase project with Authentication and Firestore Security Rules.

## 3. Firestore security rules
A minimal starting point for the profile document used by this app is:

```text
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

Review and test rules in the Firebase console before production deployment.

## Implemented local data
- Room database: `lesson_progress` and `vocabulary` tables, DAO flows and local lesson completion persistence.
- DataStore: selected interface language, onboarding completion, daily goal, reminder preference and learning level.
- Firebase: email/password sign-in and registration, plus authenticated profile document sync when configured.

## Current limitations
- The placement assessment is a starter question flow, not a validated adaptive CEFR exam.
- Existing home/lesson/progress/profile copy is not yet fully translated; onboarding labels support Persian, English and Spanish, and the selected Persian language applies RTL layout direction.
- Vocabulary DAO is ready, but vocabulary screens and review scheduling are not yet connected.
- Firebase configuration is intentionally not included in this repository.
