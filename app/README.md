# LoveWall – Positive Messages App (Android, Jetpack Compose)

LoveWall is an Android application that allows users to read and share positive,
love-spreading messages in a real-time feed.  
The app focuses on emotional support, kindness, and simple social interaction.

The project was developed as a final assignment using modern Android
architecture and tools.

---

## Features

- Firebase Authentication (email & password)
- Realt-time message feed using Firebase Realtime Database
- Create and delete your own messages
- Like messages in real time
- Mark messages as favorites
- Offline support using Room database
- Book search screen using a public REST API
- Debounced search and pagination
- Clean MVVM architecture with Repository pattern
- Dependency Injection using Hilt
- Unit tests for business logic

---

## Screens

- Feed (LoveWall)
- Message details
- Create / edit message
- Favorites
- Book search
- Profile / settings

Total screens: 6+

---

## Architecture

The project follows Clean Architecture and MVVM:

UI (Compose Screens)  
1. ViewModel  
2. Use cases  
3. Repository interfaces (domain layer)  
4. Repository implementations (data layer)  
5. Firebase / Retrofit / Room

---

## 🗂 Domain models (3 entities)

- LoveMessage
- Book
- Favorite

---

## 🗄 Local database (Room entities)

- LoveMessageEntity
- BookEntity
- FavoriteEntity

---

## Remote services

### Firebase
- Authentication
- Realtime Database (live wall, likes, user favorites)

### External REST API
Used for the book search feature.

The application requests books related to positive and motivational topics.

The API is accessed using Retrofit and OkHttp and returns JSON data.

---

## Offline strategy

- All wall messages are cached in Room.
- Favorites are cached locally.
- Book search results are cached locally.
- When the device is offline, the app shows cached data.
- Firebase realtime updates are synchronized into the local database.

---

## Search behavior

- Search input is debounced
- Pagination is supported
- Network errors are handled gracefully
- Cached results are shown when offline

---

## Testing

Unit tests are implemented for:

- Message validation
- Keyword extraction for search
- Positivity score calculation
- Edge cases for empty or invalid input

Tests are located in:

app/src/test/java/...

---

## How to run

1. Clone the repository
2. Open the project in Android Studio
3. Add your `google-services.json` file to the `app/` folder
4. Create a Firebase project and enable:
   - Authentication (Email/Password)
   - Realtime Database
5. Make sure the Realtime Database URL is correctly configured in the app
6. Run the application

---

## Firebase rules (development)