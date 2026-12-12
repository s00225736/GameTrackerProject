## Game Tracker App

An Android mobile application built with Kotlin, Jetpack Compose,
and Material 3 to keep track of user games that they have played or have added to their backlog.

## Interactive Prototype
-**Penpot Design Prototype:** [View Interactive Wireframes on Penpot](https://design.penpot.app/?screen=viewer&file-id=08b470c5-dda4-812a-8008-e429a05b4185&page-id=08b470c5-dda4-812a-8008-e429a05b4186&section=interactions&frame-id=a9f19ee7-9084-804d-8008-e42a43dc8750&index=10)

## Key Features
- **6 Responsive Screens:** Home Dashboard, Game Search, Game Details, Activity Log, Profile & Settings, and Add/Edit Game logs, supporting both Portrait and Landscape orientations as well as Light and Dark themes.
- **Offline Room Persistence:** Full Create, Read, Update and Delete (CRUD) storage using a local Room SQLite database (`AppDatabase`,`GameDao`,`GameEntity`).
- **Built-in Catalog & Live Search:** Instant keyword filtering across both saved entries and a built-in 20-game catalog.
- **Hardware Sensors (SensorManager):**
  - **Accelerometer (TYPE_ACCELEROMETER):** Detects a physical phone shake on the Home screen to randomly suggest a game from the backlog.
- **Ambient Light Sensor(TYPE_LIGHT):** Monitors room brightness('Lux') on the Profile screen and prompts the user to switch to Dark Mode in low-light environments.
- **Background Reminders (WorkManager):** Schedules periodic background notification via `BacklogReminderWorker` to alert users of backlog games with a manual test trigger on the Profile screen.

## Tech Stack & Architecture
- **Language:** Kotlin
- **UI Toolkit:** Jetpack Compose with Material 3
- **Architecture:** MVVM(ViewModel + unidirectional StatFlow) with Jetpack Navigation Compose
- **Local Storage:** AndroidX Room (SQLite)
- **Camera & Background Work:** CameraX (`1.4.1`), WorkManager(`2.10.0`)
- **Testing:** JUnit 4, Room In-Memory Database, Compose UI Test(`ui-test-junit4`)
