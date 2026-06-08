## ADDED Requirements

### Requirement: Cloud ASR transcription
The system SHALL transcribe microphone audio through a cloud ASR service for Chinese Mandarin as the primary language.

#### Scenario: Audio segment is accepted
- **WHEN** the Android app sends a valid microphone audio segment for an active session
- **THEN** the backend adapter returns a transcript segment or an explicit no-speech result

### Requirement: Incremental transcript segments
The system SHALL represent real-time transcription as timestamped transcript segments.

#### Scenario: ASR returns recognized speech
- **WHEN** recognized speech is available for an audio segment
- **THEN** the system stores or forwards a transcript segment with text, start timestamp, end timestamp, and confidence when available

### Requirement: Network degraded state
The system SHALL surface a degraded transcription state when cloud ASR is unavailable or network transmission fails.

#### Scenario: ASR request fails
- **WHEN** the cloud ASR request fails or times out
- **THEN** the system marks transcription as degraded and keeps the session visible without fabricating transcript text

### Requirement: Mandarin-first output
The system SHALL optimize recognition configuration and output handling for Chinese Mandarin.

#### Scenario: Mandarin speech is recognized
- **WHEN** a Mandarin utterance is transcribed successfully
- **THEN** the transcript preserves Chinese text as the primary output and preserves mixed English terms when recognized

### Requirement: Audio chunk privacy
The system MUST NOT persist raw microphone audio chunks in the backend adapter.

#### Scenario: Backend processes audio
- **WHEN** the backend adapter receives an audio chunk for ASR processing
- **THEN** the backend forwards it for processing and does not save the raw audio content to persistent storage
