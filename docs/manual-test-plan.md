# CallMate MVP Manual Test Plan

## Android Permission And Lifecycle

1. Install the debug build on Android 13+.
2. Open CallMate for the first time.
3. Confirm the onboarding copy states:
   - listening is user-initiated microphone capture;
   - speakerphone/environmental audio is required;
   - local records are stored on device;
   - cloud ASR/AI may temporarily process audio/text;
   - CallMate does not auto-reply, clone voice, or capture WeChat internal audio.
4. Tap `开始旁听` before permissions are granted.
5. Verify listening does not start and missing permission labels are shown.
6. Grant microphone, notification, and overlay permissions.
7. Tap `开始旁听`.
8. Verify the foreground notification remains visible.
9. Tap `停止旁听`.
10. Verify microphone capture stops and the foreground notification disappears.

## Local Deletion

1. Complete a listening session that produced transcript content.
2. Open the local post-call record.
3. Delete the record.
4. Verify transcript segments, events, reminders, summary, todos, and key moments are removed from local storage.

## Controlled Mandarin Speakerphone Calls

Run each phrase over a speakerphone call or simulated speaker audio while CallMate is listening:

| Scenario | Mandarin trigger | Expected result |
| --- | --- | --- |
| Direct question | `你明天下午能不能把方案发我？` | `QUESTION`, `P0`, strong reminder |
| Task with deadline | `麻烦你明天下午三点前整理一下合同。` | `TASK_REQUEST`, `P0`, todo with deadline |
| Confirmation | `你确认一下，然后回复我。` | `CONFIRMATION_NEEDED`, `P0` |
| Emotion escalation | `你到底怎么回事，马上处理。` | `EMOTION_ESCALATION`, `P0` |
| Ending signal | `那先这样，我挂了。` | `ENDING_SIGNAL`, `P0` |

For each run, record:

- spoken trigger time;
- transcript arrival time;
- event detection time;
- reminder display time;
- end-to-end latency from speech to reminder.
