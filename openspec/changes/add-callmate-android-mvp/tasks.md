## 1. Android Project Foundation

- [x] 1.1 Create the Android prototype project structure and baseline build configuration.
- [x] 1.2 Add Android dependencies for foreground services, notifications, overlay UI, networking, local database, and serialization.
- [x] 1.3 Define shared domain models for `ListeningSession`, `TranscriptSegment`, `ConversationEvent`, `ReminderDecision`, `PostCallSummary`, `TodoItem`, and `KeyMoment`.
- [x] 1.4 Add local configuration for backend endpoint, ASR/AI feature toggles, and reminder settings.

## 2. Listening Session And Permissions

- [x] 2.1 Implement first-use onboarding that explains microphone listening, speakerphone assumption, cloud processing, and non-impersonation boundaries.
- [x] 2.2 Implement permission preflight for microphone, notifications, overlay permission, and foreground service readiness.
- [x] 2.3 Implement user-controlled start and stop controls for listening mode.
- [x] 2.4 Implement the foreground microphone capture service with ongoing visible notification.
- [x] 2.5 Add live session state display for active, stopping, stopped, and degraded states.

## 3. Audio Streaming And Realtime Transcription

- [x] 3.1 Implement microphone audio chunking suitable for cloud ASR streaming or near-real-time batch requests.
- [x] 3.2 Implement Android client API calls for sending audio chunks to the backend AI adapter.
- [x] 3.3 Implement transcript segment handling with text, timestamps, confidence when available, and session association.
- [x] 3.4 Implement degraded transcription handling for network failures, ASR timeouts, and backend errors.
- [x] 3.5 Add a Mandarin-first live transcript display for the active session.

## 4. Backend AI Adapter

- [x] 4.1 Create backend service structure with health check and versioned API routes.
- [x] 4.2 Implement transient ASR forwarding to the selected cloud ASR provider without persisting raw audio.
- [x] 4.3 Implement event detection endpoint that returns structured conversation events without UI commands.
- [x] 4.4 Implement post-call summary and todo generation endpoint.
- [x] 4.5 Add backend logging controls that omit raw audio, transcript text, summaries, todos, and key moments.
- [x] 4.6 Add request timeout, provider error, and response validation handling.

## 5. Conversation Event Detection

- [x] 5.1 Implement event schema for `QUESTION`, `TASK_REQUEST`, `CONFIRMATION_NEEDED`, `EMOTION_ESCALATION`, `ENDING_SIGNAL`, and `IMPORTANT_FACT`.
- [x] 5.2 Implement priority assignment for `P0`, `P1`, and `P2` events.
- [x] 5.3 Add Mandarin rules or prompts for question, task, deadline, confirmation, emotion, and ending-signal detection.
- [x] 5.4 Add evidence text and timestamp mapping for detected events.
- [x] 5.5 Add uncertainty handling so ambiguous content does not trigger high-priority events.

## 6. Reminder Engine And UI

- [x] 6.1 Implement Android reminder engine that maps event priority to reminder behavior.
- [x] 6.2 Implement strong `P0` reminders using vibration plus floating window and notification or sound when enabled.
- [x] 6.3 Implement lower-urgency `P1` reminders and record-only `P2` behavior.
- [x] 6.4 Implement reminder cooldown and duplicate suppression.
- [x] 6.5 Implement floating reminder UI with concise event category and summary.
- [x] 6.6 Add user controls for reminder intensity and sound enablement.

## 7. Local Post-Call Records

- [x] 7.1 Implement local database schema for sessions, transcript segments, events, reminder history, summaries, todos, and key moments.
- [x] 7.2 Persist transcript segments and conversation events locally during active sessions.
- [x] 7.3 Trigger post-call summary and todo generation when a session ends with transcript content.
- [x] 7.4 Implement post-call record screen with transcript, summary, todos, and key moment timeline.
- [x] 7.5 Implement local call record deletion that removes all associated transcript, summary, todo, key moment, and reminder data.

## 8. Privacy And Safety Verification

- [x] 8.1 Verify microphone capture cannot start without explicit user action and required permission state.
- [x] 8.2 Verify the foreground service notification remains visible while listening is active.
- [x] 8.3 Verify backend does not persist call content and does not log raw request or response bodies containing call content.
- [x] 8.4 Verify AI response handling never sends messages, speaks into calls, clones voices, or generates automatic replies.
- [x] 8.5 Verify privacy copy accurately states local storage and temporary cloud ASR/AI processing.

## 9. MVP Testing

- [x] 9.1 Add unit tests for event priority mapping, cooldown, deduplication, and reminder decision logic.
- [x] 9.2 Add backend contract tests for ASR, event detection, summary, todo, and error response schemas.
- [x] 9.3 Add Android integration tests or manual test scripts for permission preflight, foreground service lifecycle, and local deletion.
- [ ] 9.4 Run controlled Mandarin speakerphone call tests covering direct questions, tasks with deadlines, confirmation requests, emotion escalation, and ending signals.
- [ ] 9.5 Measure end-to-end latency from spoken trigger to reminder display and document MVP baseline.
