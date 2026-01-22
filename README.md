# task-list-app

A simple Task Management Android application built to demonstrate modern Android development best practices.

This application allows users to:
- View a list of tasks
- Create a new task
- Capture an image for a task
- Attach the current location to a task

## Features & Implementation

- **Language:** 100% Kotlin
- **UI:** Jetpack Compose for building the user interface declaratively.
- **Architecture:** MVVM (Model-View-ViewModel) with a clean separation of concerns between UI, Domain, and Data layers.
- **Dependency Injection:** Hilt for managing dependencies and providing a scalable structure.
- **Navigation:** Jetpack Navigation component for navigating between screens.
- **Networking:** Retrofit and OkHttp for network operations. Includes a `MockInterceptor` to simulate a backend API, making the app self-contained.
- **Persistence:** Room database to provide an offline cache and act as a single source of truth for task data.
- **Asynchronous Programming:** Kotlin Coroutines and Flow for managing background threads and data streams.
- **Image Loading:** Coil for loading and displaying images efficiently.
- **Permissions:** Graceful handling of Camera and Location permissions using `ActivityResultContracts` and rationale dialogs.
- **Location Services:** `FusedLocationProviderClient` to get the device's current location.
- **Theming:** Dynamic and customizable theming with support for both light and dark modes.

