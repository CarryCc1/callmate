## ADDED Requirements

### Requirement: Local post-call record
The system SHALL create a local post-call record after a listening session ends when transcript or event content exists.

#### Scenario: Session ends with transcript content
- **WHEN** the user stops a listening session that contains transcript content
- **THEN** the system creates a local call record with session metadata and transcript segments

### Requirement: Summary generation
The system SHALL generate a concise post-call summary from the session transcript through the AI adapter.

#### Scenario: Summary generation succeeds
- **WHEN** post-call processing completes successfully
- **THEN** the local call record includes a summary written for Chinese Mandarin users

### Requirement: Todo extraction
The system SHALL extract todo items from task requests, commitments, deadlines, and confirmation requests.

#### Scenario: Transcript contains an assigned task
- **WHEN** the transcript includes a requested action for the user
- **THEN** the system creates a todo item with action text and deadline when extractable

### Requirement: Key moment timeline
The system SHALL preserve key moments detected during the call.

#### Scenario: Conversation events were detected
- **WHEN** a post-call record is opened
- **THEN** the system shows key moments with event type, summary, evidence, and timestamp information

### Requirement: Local editing and deletion
The Android app SHALL allow users to delete local call records.

#### Scenario: User deletes a call record
- **WHEN** the user deletes a local post-call record
- **THEN** the transcript, summary, todos, key moments, and reminder history for that record are removed from local storage
