# MedConnect

MedConnect connects patients and doctors: booking appointments, chatting, and keeping medical records in one place. The patient decides which doctors can see their data.

This repository contains the client app for **Android** and **Desktop** (Windows, macOS, Linux), written in Kotlin Multiplatform with Compose Multiplatform. Both apps share almost all of their code, including the UI.

It is part of a diploma project, together with:

- [medical-platform-backend](https://github.com/YehorSk/medical-platform-backend): Spring Boot (Kotlin) API
- [medical-platform-web](https://github.com/YehorSk/medical-platform-web): admin panel (Vue 3)

> **Status:** in development. The app is set up for a local backend and isn't ready for real patient data. See [Before a release](#before-a-release).

## Screenshots

All people and medical data in the screenshots are made up.

### Patient

| Dashboard | Booking | Chat | Medical record |
|---|---|---|---|
| <img src="docs/screenshots/patient-dashboard.png" width="200" alt="Patient dashboard with recent messages and upcoming appointments"> | <img src="docs/screenshots/patient-booking.png" width="200" alt="Choosing a time slot when booking an appointment"> | <img src="docs/screenshots/patient-chat.png" width="200" alt="Chat between a patient and a doctor"> | <img src="docs/screenshots/patient-medical-record.png" width="200" alt="Medical record with diagnosis, description and recommendations"> |

### Doctor

| Dashboard | Appointment | Patient's medical card | Schedule |
|---|---|---|---|
| <img src="docs/screenshots/doctor-dashboard.png" width="200" alt="Doctor dashboard with messages and appointments"> | <img src="docs/screenshots/doctor-appointment.png" width="200" alt="Appointment details with actions for the doctor"> | <img src="docs/screenshots/doctor-patient-card.png" width="200" alt="Medical card of a patient"> | <img src="docs/screenshots/doctor-schedule.png" width="200" alt="Weekly working hours of a doctor"> |

### Desktop

Creating a medical record, with the affected body parts marked on a body map:

<img src="docs/screenshots/desktop-create-record.png" width="820" alt="Desktop form for creating a medical record next to a body map">

Chat with the conversation list and messages side by side:

<img src="docs/screenshots/desktop-chat.png" width="820" alt="Desktop chat with two panes">

## Features

**Patients**

- Find doctors by name, specialization or city
- Book, reschedule and cancel appointments
- Fill in a medical card and read medical records and attached files
- Export a medical record to PDF
- Grant or revoke a doctor's access to their data, and see who viewed it

**Doctors**

- Confirm, reject, reschedule and complete appointments
- Set weekly working hours, lunch breaks and visit length
- View the medical cards, records and files of patients who granted access
- Create medical records with a diagnosis, recommendations, body map and attachments (PDF or images)

**Everyone**

- Registration with email verification, and password reset by code
- Real-time chat over WebSocket that reconnects by itself and can resend failed messages
- Notifications: push on Android, system tray on desktop, plus a history stored on the device
- PIN lock and a list of recent account activity
- English, Slovak, Ukrainian and Russian
- Layouts for phones, tablets and desktop windows

## Tech stack

| Area | Libraries |
|---|---|
| Language and UI | Kotlin 2.4, Compose Multiplatform, Material 3 (with adaptive layouts) |
| Navigation and DI | Navigation Compose, Koin |
| Network | Ktor Client (HTTP and WebSocket), kotlinx.serialization |
| Local storage | DataStore, Room with bundled SQLite |
| Other | Paging, kotlinx-datetime, Kizitonwose Calendar, FileKit, PDFium, Kermit |
| Android only | Firebase Cloud Messaging |

All versions are in [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

## Getting started

### Prerequisites

- JDK 21
- Android SDK (easiest with Android Studio) and a device or emulator with Android 8.0 or newer
- A running [backend](https://github.com/YehorSk/medical-platform-backend#readme)
- `google-services.json` from a Firebase project, for the Android app only

### Setup

1. Clone the repository:

   ```shell
   git clone https://github.com/YehorSk/medical-platform-mobile.git
   ```

2. Start the backend by following its README. On first start it creates demo doctors and patients that you can sign in with; their accounts are defined in [`DoctorSeeder.kt`](https://github.com/YehorSk/medical-platform-backend/blob/master/src/main/kotlin/com/yehorsk/medicalplatformbackend/doctor/database/seeder/DoctorSeeder.kt) and [`UserSeeder.kt`](https://github.com/YehorSk/medical-platform-backend/blob/master/src/main/kotlin/com/yehorsk/medicalplatformbackend/auth/database/seeder/UserSeeder.kt).

3. Set the backend address in `local.properties` in the project folder. Create the file if it doesn't exist; Git ignores it.

   ```properties
   server.url=http://localhost:8080
   ```

   | The app runs on | `server.url` |
   |---|---|
   | Desktop, same computer as the backend | `http://localhost:8080` |
   | Android emulator | `http://10.0.2.2:8080` |
   | Android phone on the same network | `http://<your computer's IP>:8080` |

   Your computer's IP address works in all three cases. The chat uses the same address. Build the app again after changing it.

4. For Android, register an app with the package name `com.yehorsk.medical_platform_mobile` in the Firebase project the backend uses, and save its `google-services.json` in `androidApp/`. Git ignores this file.

### Run

Desktop:

```shell
./gradlew :desktopApp:run --no-configuration-cache
```

The run fails without `--no-configuration-cache`.

Android: run the `androidApp` configuration in Android Studio, or build the APK from the command line:

```shell
./gradlew :androidApp:assembleDebug
```

### Test

```shell
./gradlew :shared:desktopTest
```

The tests use a fake backend, so no server is needed.

## Architecture

| Module | Contents |
|---|---|
| `shared` | Almost everything: UI, business logic, network and storage |
| `androidApp` | Android entry point and manifest |
| `desktopApp` | Desktop entry point and packaging |

The shared code is in `shared/src/commonMain`:

```text
core/            shared network, storage, domain models, UI components and utilities
feature/<name>/  one folder per feature, split into data, domain, presentation and di
navigation/      separate navigation graphs for sign-in, patients and doctors
```

The features are `appointments`, `auth`, `chat`, `connections`, `dashboard`, `medical`, `notifications` and `settings`. Code specific to one platform is in `androidMain` and `desktopMain`.

- **Presentation** follows MVI: each screen has a ViewModel with one state, and the UI sends it actions.
- **Domain** holds models and interfaces and doesn't depend on the network or the database.
- **Data** implements those interfaces and maps API and database objects to domain models.
- **Errors** are returned as `Result<T, DataError>` instead of thrown, then turned into translated messages.

## Security

- **The server decides access.** Patients and doctors have separate screens, but the backend checks every request.
- **Encrypted session.** Tokens and user data are encrypted with AES before they are saved. On Android the key is in the Android Keystore.
- **PIN lock.** Only a salted PBKDF2 hash of the PIN is stored. Too many wrong attempts sign the user out.
- **Token refresh.** Expired access tokens are refreshed automatically. If the server rejects the session, the user is signed out.
- **Little data on the device.** The local database holds only notification types, IDs and times, and is cleared on logout.

### Before a release

These settings are for development only and must change before the app handles real data:

- Plain `http://` and `ws://` connections, and `usesCleartextTraffic` in the Android manifest
- Logging of requests, tokens and responses
- `allowBackup` in the Android manifest
- Prefilled values in the sign-in and registration forms
