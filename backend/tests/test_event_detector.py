import unittest

from backend.callmate_adapter.event_detector import detect_events
from backend.callmate_adapter.models import ConversationEventType, EventPriority, TranscriptSegment


class EventDetectorTest(unittest.TestCase):
    def segment(self, text: str) -> TranscriptSegment:
        return TranscriptSegment(
            id="seg_1",
            sessionId="session_1",
            text=text,
            startMs=1_000,
            endMs=2_000,
            confidence=0.9,
        )

    def test_question_is_p0(self):
        events = detect_events(self.segment("你明天下午三点之前能不能把这个方案发我一下？"))
        self.assertTrue(any(event.type == ConversationEventType.QUESTION for event in events))
        self.assertTrue(any(event.priority == EventPriority.P0 for event in events))

    def test_task_with_deadline_is_p0(self):
        events = detect_events(self.segment("麻烦你明天下午把合同整理一下"))
        task = next(event for event in events if event.type == ConversationEventType.TASK_REQUEST)
        self.assertEqual(task.priority, EventPriority.P0)
        self.assertIsNotNone(task.deadlineText)

    def test_ambiguous_short_text_has_no_event(self):
        self.assertEqual(detect_events(self.segment("嗯")), [])

    def test_ending_signal_is_p0(self):
        events = detect_events(self.segment("那先这样，我挂了啊"))
        ending = next(event for event in events if event.type == ConversationEventType.ENDING_SIGNAL)
        self.assertEqual(ending.priority, EventPriority.P0)


if __name__ == "__main__":
    unittest.main()
