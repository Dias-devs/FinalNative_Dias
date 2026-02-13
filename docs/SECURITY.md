# Security Basics – LoveWall

## Input validation and sanitization
- Messages are validated using the ValidateMessage use case.
- Validation rules include:
     - non-empty content
     - minimum and maximum length limits
     - rejection of HTML-like input (angle brackets)
     - rejection of toxic or hateful keywords
- Tags are sanitized using a whitelist-based sanitizer:
     - only safe characters are allowed
     - tags are normalized and trimmed
     - duplicate tags are removed
     - a maximum of 5 tags is allowed
     - tag length is limited

## Authentication enforcement
- All write operations (create, delete, like, favorite) require a signed-in user.
- Repository methods fail fast when the user is not authenticated.
- ViewModels convert authentication errors into user-friendly messages.

## Firebase security rules
- Realtime Database rules restrict writes to authenticated users.
- Message modification and deletion is allowed only for the message author.
- Message length and author UID are validated in the database rules.

## No secrets in repository
- google-services.json is excluded from the repository using .gitignore.
- No API keys, tokens, passwords, or private credentials are committed.
- Firebase database URL has been deleted, since newly-inserted google-services.json already contains required.
- Application signing keys are not stored in the repository.

## Public APIs
- OpenLibrary API is used through a public endpoint and does not require an API key + does not need hiding.