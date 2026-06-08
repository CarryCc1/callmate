## Context

CallMate is an Android MVP for user-initiated listening during WeChat speakerphone calls. The app captures environmental audio through the Android microphone with explicit permission, streams audio to a lightweight backend AI adapter for cloud ASR and analysis, strongly reminds the user when attention is needed, and stores call records locally on the device.

The MVP must be honest about platform constraints: it will not capture WeChat internal audio directly, it requires speakerphone or audible call output, and it depends on network access for cloud ASR and LLM-backed analysis.

## Goals / Non-Goals

**Goals:**

- Deliver an Android prototype that validates real-time microphone listening, transcription, event detection, strong reminders, and post-call local records.
- Keep session ownership, reminder policy, and local persistence on Android so the product can later migrate away from the backend adapter without rewriting the user experience.
- Use a lightweight backend AI adapter to accelerate ASR, LLM, rule, prompt, and provider iteration.
- Preserve privacy boundaries by making listening user-initiated, visibly active, and locally stored by default.
- Define stable domain models for sessions, transcript segments, conversation events, reminder decisions, summaries, todos, and key moments.

**Non-Goals:**

- No AI impersonation, voice cloning, automatic replies, or automatic speech output into calls.
- No silent background listening.
- No direct capture of WeChat internal audio streams.
- No legal-grade call recording, evidence preservation, or guaranteed complete transcript.
- No iOS implementation in the MVP.
- No backend persistence of raw audio, transcript text, summaries, todos, or call content.

## Decisions

### Android owns sessions and reminders

Android will own `ListeningSession` lifecycle, permission state, local record IDs, reminder history, cooldowns, and UI decisions. The backend will return structured semantic outputs, not UI commands.

Alternatives considered:
- Backend-owned sessions: easier server orchestration, but makes local-only storage and later Android migration harder.
- Backend-driven reminders: fast to tune centrally, but couples product UX to server responses and weakens offline/session recovery.

### Use a lightweight backend AI adapter first

The MVP will send short microphone audio chunks or transcript segments to a backend adapter. The backend will call cloud ASR and LLM/rule analysis providers, then return structured `TranscriptSegment`, `ConversationEvent`, and summary data. The backend must not persist call content.

Alternatives considered:
- Android directly calls ASR/LLM APIs: cleaner privacy boundary but slower to iterate provider logic, prompts, and event extraction during MVP discovery.
- Fully local ASR/LLM: better privacy and offline behavior, but too heavy for a first Android MVP focused on product validation.

### Design for later migration to Android-native AI adapters

Android will depend on an internal AI interface rather than backend-specific concepts. Backend ASR/event/summary calls are one implementation of that interface. Event schema and local persistence will remain stable if event detection later moves onto the device or Android calls cloud APIs directly.

### Strong reminders use priority levels

Conversation events will be mapped to `P0`, `P1`, and `P2` priorities. Android will execute reminders:
- `P0`: immediate strong reminder such as vibration plus floating window and notification/sound when enabled.
- `P1`: visible reminder with shorter vibration or lower urgency.
- `P2`: record-only unless the user changes settings.

Cooldowns and deduplication remain on Android to prevent repeated alerts from similar transcript fragments.

### Store user records locally

Android will store transcripts, summaries, todos, key moments, reminder history, and session metadata locally. Local data SHOULD be implemented with a structured local database and considered for encryption before broader testing. Backend logs must omit call content and use request IDs, provider status, latency, and coarse error metadata only.

### MVP language target is Chinese Mandarin

ASR configuration, event detection prompts/rules, and default summary output will target Chinese Mandarin. Mixed English terms can be preserved when recognized, but Mandarin accuracy is the primary acceptance criterion.

## Risks / Trade-offs

- Microphone speakerphone capture quality varies by device, room noise, volume, and distance -> Provide a clear listening checklist, live audio level indicator, and graceful degraded-state messaging.
- Cloud ASR or LLM latency may make reminders late -> Use short streaming chunks, partial transcripts, and local cooldown logic; measure end-to-end event latency.
- Strong reminders may become annoying -> Use priority thresholds, deduplication, cooldowns, and user settings while keeping strong reminders as the default.
- Privacy claims can become misleading if cloud processing is vague -> State that CallMate stores records locally, while audio/text may be temporarily processed by cloud providers and the CallMate backend does not persist call content.
- Backend non-persistence can be undermined by logs -> Add explicit logging constraints and avoid recording raw request/response bodies for audio, transcript, summary, or todos.
- Android background restrictions may stop listening -> Use a foreground service, ongoing notification, permission preflight, and battery optimization guidance.
- Later migration may become expensive if schemas drift -> Keep stable domain models and contract tests for backend responses.

## Migration Plan

1. Build the Android prototype with backend adapter integration and local session ownership.
2. Validate capture quality, ASR latency, event precision, reminder behavior, and local record creation in controlled Mandarin speakerphone calls.
3. Move deterministic event rules and reminder decisions into Android first.
4. Keep backend provider adapters replaceable behind stable request/response contracts.
5. Later allow Android to directly call ASR/LLM providers or use on-device models without changing stored records or reminder UI.

Rollback strategy: if the backend adapter is unavailable, Android must stop real-time analysis gracefully, keep the session visible, show degraded status, and avoid pretending reminders are active.

## Open Questions

- Which cloud ASR provider and LLM provider will be used for the first implementation?
- Should local call records be encrypted in the prototype or only before internal testing?
- What minimum Android API level will the MVP target?
- Should the app require the user to confirm that all call participants consent where local law requires it?
