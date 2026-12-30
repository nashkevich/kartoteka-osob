# Kartoteka osób

Android app that stores personal data: first name, last name, date of birth, phone number, e-mail and address.

The home screen has three buttons and a bottom tab bar with the same options: add a person, show the list, delete a person. Every screen has a back button, and the system back gesture works too.

## Install the ready APK

```bash
adb install -r apk/kartoteka-osob.apk
```

Requires Android 8.0 (API 26) or newer.

## Build

Open the folder in Android Studio, or run (JDK 17+ and the Android SDK are needed):

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Tests

```bash
./gradlew testDebugUnitTest            # validation rules
./gradlew connectedDebugAndroidTest    # database and UI, needs a phone or an emulator
```

The UI tests clear the data saved in the app, so use an emulator or a phone without real data.

## Technologies

Kotlin, Jetpack Compose (Material 3), SQLite (`SQLiteOpenHelper`), ViewModel and StateFlow, JUnit 4, Compose UI Test.

## Data rules

| Field | Rule |
|---|---|
| First and last name | letters, spaces, hyphen, apostrophe; up to 50 characters |
| Date of birth | existing date `DD.MM.YYYY`, from 01.01.1900 to today |
| Phone | 9 to 15 digits, optional `+`; spaces, hyphens and brackets are removed |
| E-mail | correct address, saved in lower case |
| Address | up to 200 characters |

All fields are required. A person with the same name, date of birth and phone number cannot be added twice.
