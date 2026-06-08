## ADDED Requirements

### Requirement: Conversation event classification
The system SHALL classify transcript content into conversation events that may require user attention.

#### Scenario: Transcript contains an explicit question
- **WHEN** a transcript segment contains a direct question to the user
- **THEN** the system emits a `QUESTION` conversation event with supporting evidence

#### Scenario: Transcript contains a task request
- **WHEN** a transcript segment asks the user to perform an action
- **THEN** the system emits a `TASK_REQUEST` conversation event with supporting evidence

### Requirement: Supported event types
The system SHALL support event types for questions, task requests, confirmation requests, emotion escalation, ending signals, and important facts.

#### Scenario: Transcript contains a deadline and action item
- **WHEN** a transcript segment includes a deadline and requested action
- **THEN** the system emits a task-related event that includes the deadline when extractable

#### Scenario: Transcript suggests the call is ending
- **WHEN** a transcript segment includes phrases indicating the other party may end the call
- **THEN** the system emits an `ENDING_SIGNAL` event

### Requirement: Event priority
The system SHALL assign a priority of `P0`, `P1`, or `P2` to each conversation event.

#### Scenario: Event needs immediate user attention
- **WHEN** the event is a direct question, confirmation request, emotion escalation, or ending signal requiring user response
- **THEN** the system assigns priority `P0`

### Requirement: Structured event output
The backend adapter SHALL return structured events rather than Android UI commands.

#### Scenario: Backend detects an event
- **WHEN** event analysis identifies a conversation event
- **THEN** the response includes event type, priority, summary text, evidence text, and timestamp information without specifying Android display behavior

### Requirement: Event uncertainty handling
The system SHALL avoid high-priority events when event evidence is insufficient.

#### Scenario: Transcript is ambiguous
- **WHEN** a transcript segment is too ambiguous to support a high-confidence urgent event
- **THEN** the system emits no event or emits a lower-priority event instead of a `P0` reminder candidate
