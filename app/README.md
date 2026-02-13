# LoveWall

LoveWall is an Android application that allows users to read and share positive and supportive messages in a real-time social wall.

The application focuses on emotional wellbeing, positive communication and inspirational content.

## Features

- User authentication using Firebase Authentication
- Live message wall powered by Firebase Realtime Database
- Create and delete personal messages
- Like messages
- Add messages to favorites
- Personal favorites list
- Tag support for messages
- Inspirational book search using the OpenLibrary API
- Pagination for book search results
- Offline support using Room
- Real-time updates and cache synchronization
- Input validation and basic content safety checks

## Tech stack

- Kotlin
- Jetpack Compose
- Navigation Compose
- ViewModel + StateFlow
- Hilt (dependency injection)
- Firebase Authentication
- Firebase Realtime Database
- Room database
- Retrofit + OkHttp
- Coil (image loading)

## Architecture

The project follows a layered architecture:

- UI layer (Compose + ViewModels)
- Domain layer (use cases and models)
- Data layer (repositories, Firebase, Room, network)

More details are available in: