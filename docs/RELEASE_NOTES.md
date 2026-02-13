# LoveWall – Release Notes

Version: 1.1.0

## Features
- View a live wall of positive and supportive messages
- Create new messages with tags
- Like messages
- Mark messages as favorites
- View personal favorites
- Search for inspirational books using the OpenLibrary API
- Pagination for book search results
- Offline cache for the wall using Room
- Real-time updates using Firebase Realtime Database
- Authentication using Firebase Authentication

## Reliability & stability improvements
- Realtime listeners restart when the authenticated user changes
- Local cache is cleared and re-synced after account switching
- Loading states are always cleared in failure cases
- Network and API errors are surfaced to the user

## Performance improvements
- Book search pagination now appends pages and avoids duplicates
- Previously loaded results remain visible during loading
- Images are downsampled using Coil to reduce memory usage and improve scrolling

## Security basics
- Input validation and sanitization for messages and tags
- Basic toxic / unsafe word filtering
- Firebase security rules restrict write access and message ownership
- No secrets or credentials are stored in the repository

## Known limitations
- OpenLibrary API availability depends on external network reliability
- Basic content moderation is keyword-based