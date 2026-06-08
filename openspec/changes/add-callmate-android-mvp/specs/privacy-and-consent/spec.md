## ADDED Requirements

### Requirement: Explicit consent boundary
The system SHALL require explicit user action before microphone listening and SHALL present the listening purpose before first use.

#### Scenario: First-time setup
- **WHEN** the user configures CallMate for the first time
- **THEN** the system explains that listening is user-initiated microphone capture for reminders and notes

### Requirement: No silent listening
The system MUST NOT capture microphone audio without an active user-started listening session and visible foreground status.

#### Scenario: App is in background without active session
- **WHEN** the app is backgrounded and no listening session is active
- **THEN** the system does not access the microphone

### Requirement: No impersonation or automatic reply
The system MUST NOT speak, reply, clone voices, or send messages on behalf of the user.

#### Scenario: Event requires user response
- **WHEN** the system detects that the other party asked a question
- **THEN** the system reminds the user instead of generating or sending an automatic reply

### Requirement: Local default storage
The system SHALL store transcripts, summaries, todos, key moments, reminder history, and session metadata locally by default.

#### Scenario: Post-call artifacts are generated
- **WHEN** transcript, summary, todo, or key moment content is created
- **THEN** the content is saved to local device storage and not persisted by the CallMate backend

### Requirement: Backend non-persistence
The backend adapter MUST NOT persist raw audio, transcript content, summaries, todos, or key moments.

#### Scenario: Backend handles analysis request
- **WHEN** the backend receives call content for ASR, event detection, or summary generation
- **THEN** it processes the request transiently and omits call content from persistent storage and application logs

### Requirement: Cloud processing disclosure
The system SHALL disclose that audio or text may be temporarily processed by cloud ASR or AI providers.

#### Scenario: User reviews privacy information
- **WHEN** the user opens privacy information or first-use setup
- **THEN** the system states that records are stored locally while cloud providers may temporarily process audio or text to provide ASR and analysis
