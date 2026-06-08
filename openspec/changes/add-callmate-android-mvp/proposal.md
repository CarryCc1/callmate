## Why

Users can miss important moments during long WeChat voice or video calls when their attention temporarily shifts away from the conversation. CallMate will provide an Android MVP that listens through user-authorized microphone capture, detects key conversation moments in real time, strongly reminds the user when attention is needed, and preserves local post-call notes.

## What Changes

- Add an Android prototype app for user-initiated call listening sessions during WeChat speakerphone calls.
- Add microphone capture through an Android foreground service with explicit user permission and visible ongoing status.
- Add a lightweight backend AI adapter that forwards audio/text to cloud ASR and analysis services without persisting call content.
- Add real-time Chinese Mandarin transcription support using cloud ASR.
- Add conversation event detection for questions, task requests, confirmation requests, emotion escalation, ending signals, and important facts.
- Add strong attention reminders through floating window, vibration, notification, and optional sound based on event priority.
- Add local-only persistence for transcripts, summaries, todos, key moments, reminder history, and session metadata.
- Add post-call summary and todo generation.
- Exclude AI impersonation, voice cloning, automatic replies, silent background listening, and direct capture of WeChat internal audio.

## Capabilities

### New Capabilities

- `call-listening-session`: User-controlled lifecycle, permissions, foreground service behavior, and session boundaries for listening mode.
- `realtime-transcription`: Cloud-ASR-backed Chinese Mandarin transcription from microphone audio segments.
- `conversation-event-detection`: Detection and classification of conversation events that may require user attention.
- `attention-reminders`: Strong reminder behavior, priority mapping, cooldowns, and user-visible alert surfaces.
- `post-call-summary`: Local post-call transcript review, summary generation, todo extraction, and key moment timeline.
- `privacy-and-consent`: Consent, local data storage, backend non-persistence, visibility, and non-goals that define the safety boundary.

### Modified Capabilities

- None.

## Impact

- Android app surface for onboarding, permission flow, listening controls, live status, floating reminder UI, and post-call records.
- Android foreground service for microphone capture, session state, reminder execution, and local persistence.
- Backend API for cloud ASR forwarding, event analysis, and summary generation with no persistent call-content storage.
- Local database and encryption considerations for transcripts, summaries, todos, key moments, and settings.
- External dependencies on cloud ASR and LLM providers, Android microphone/notification/overlay permissions, and network availability.
