## ADDED Requirements

### Requirement: User-initiated listening session
The system SHALL start a listening session only after the user explicitly activates listening mode from the Android app.

#### Scenario: User starts listening mode
- **WHEN** the user taps the start listening control after required permissions are granted
- **THEN** the system creates a new listening session and begins microphone capture through a foreground service

#### Scenario: User has not started listening mode
- **WHEN** the app is installed but the user has not activated listening mode
- **THEN** the system MUST NOT capture microphone audio

### Requirement: Permission preflight
The system SHALL verify microphone, notification, and overlay permission readiness before starting a full listening session.

#### Scenario: Required permission is missing
- **WHEN** the user attempts to start listening mode without a required permission
- **THEN** the system shows the missing permission state and MUST NOT start full listening mode

### Requirement: Visible foreground service
The system SHALL keep an ongoing visible Android foreground service notification while microphone listening is active.

#### Scenario: Listening session is active
- **WHEN** microphone capture is running
- **THEN** the system displays an ongoing notification indicating that CallMate is listening

### Requirement: Session lifecycle controls
The system SHALL allow the user to stop the active listening session at any time.

#### Scenario: User stops listening mode
- **WHEN** the user taps the stop listening control
- **THEN** the system stops microphone capture, closes the active session, and begins post-call processing if transcript content exists

### Requirement: Speakerphone assumption disclosure
The system SHALL inform the user that the MVP relies on audible speakerphone or environmental audio and does not directly capture WeChat internal audio.

#### Scenario: User enters listening setup
- **WHEN** the user opens the listening setup or preflight screen
- **THEN** the system displays guidance to use speakerphone and explains that internal WeChat audio capture is not guaranteed or attempted
