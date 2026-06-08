# CallMate

CallMate is an Android MVP for user-initiated listening during WeChat speakerphone calls. The prototype keeps session ownership, reminders, and local records on Android while using a lightweight backend AI adapter for transient cloud ASR and conversation analysis.

## Repository Layout

- `android-app/` - Android Kotlin prototype source.
- `backend/` - Python standard-library AI adapter stub and contract tests.
- `docs/` - Manual verification scripts and MVP test notes.
- `openspec/` - OpenSpec change artifacts.

## Current Runtime Notes

For step-by-step setup, see [docs/deployment.md](docs/deployment.md).

The backend can run without third-party packages:

```bash
python3 -m backend.callmate_adapter.server
```

By default `/v1/asr` uses a local stub that accepts `simulatedText` for tests. To forward audio chunks to a real cloud ASR gateway, configure:

```bash
export CALLMATE_ASR_URL="https://your-asr-gateway.example/v1/transcribe"
export CALLMATE_ASR_API_KEY="..."
python3 -m backend.callmate_adapter.server
```

The Android project contains Gradle configuration and Kotlin source, but this environment currently has no Java runtime or Gradle installed, so Android compilation must be run on a machine with Android Studio/JDK.
