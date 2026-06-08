## ADDED Requirements

### Requirement: Strong reminder execution
The Android app SHALL execute strong reminders for `P0` conversation events by default.

#### Scenario: P0 event is received
- **WHEN** Android receives a new non-duplicate `P0` conversation event during an active session
- **THEN** the system triggers a strong reminder using vibration plus floating window and notification or sound when enabled

### Requirement: Reminder priority mapping
The Android app SHALL map event priority to reminder behavior.

#### Scenario: P1 event is received
- **WHEN** Android receives a `P1` conversation event during an active session
- **THEN** the system displays a lower-urgency reminder and records the event

#### Scenario: P2 event is received
- **WHEN** Android receives a `P2` conversation event during an active session
- **THEN** the system records the event without interrupting the user by default

### Requirement: Reminder cooldown
The Android app SHALL apply cooldowns and deduplication to avoid repeated alerts for the same conversational moment.

#### Scenario: Duplicate event arrives within cooldown
- **WHEN** a new event matches a recently reminded event within the configured cooldown window
- **THEN** the system records the event but does not trigger another strong reminder

### Requirement: Floating reminder content
The floating reminder SHALL show a concise reason for attention without exposing more call content than necessary.

#### Scenario: Reminder is displayed
- **WHEN** a floating reminder appears for a detected event
- **THEN** it shows the event category and concise summary while allowing the user to return to the call context

### Requirement: User reminder controls
The Android app SHALL provide controls to stop listening and adjust reminder intensity.

#### Scenario: User disables sound
- **WHEN** the user turns off sound reminders
- **THEN** future strong reminders use vibration, floating window, and notification behavior without playing reminder sound
