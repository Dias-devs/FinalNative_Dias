# LoveWall – Architecture

LoveWall follows a layered Clean Architecture style.

## Layers

### UI layer
- Jetpack Compose screens
- ViewModels using StateFlow
- UI reacts only to state and events

Packages:
- ui.screen
- ui.viewmodel

### Domain layer
Contains pure business logic and models.

- Entities:
  - LoveMessage
  - Favorite
  - Book
- Use cases:
  - ValidateMessage
  - ExtractKeywords
  - ComputePositivity

Packages:
- domain.model
- domain.repo
- domain.usecase

### Data layer
Responsible for data sources and persistence.

- Firebase Realtime Database
- Firebase Authentication
- Room local cache
- Retrofit API client (OpenLibrary)

Packages:
- data.repo
- data.firebase
- data.local
- data.remote

## Repository pattern

Each domain repository has a concrete implementation in the data layer.

Examples:
- MessageRepo → MessageRepoImpl
- FavoriteRepo → FavoriteRepoImpl
- BookRepo → BookRepoImpl

Repositories coordinate:
- remote data sources
- local database
- caching and synchronization

## Realtime synchronization

- Firebase listeners are started after authentication
- Listeners are restarted when the user changes
- Local database is replaced with the latest remote snapshot
- UI observes only the local Room database

## Dependency injection

Hilt is used for:
- repositories
- Firebase services
- API clients
- database access

## Concurrency and responsiveness

- All long-running operations are executed using Kotlin coroutines
- UI thread is never blocked
- StateFlow is used to deliver UI state updates

## Error handling

- All repository calls are wrapped with try/catch
- Errors are mapped to user-friendly messages
- Retry mechanisms are provided for network operations