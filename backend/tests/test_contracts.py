import json
import unittest

from backend.callmate_adapter.server import handle_asr, handle_events, handle_summary


class ContractTest(unittest.TestCase):
    def test_asr_no_speech_contract(self):
        response = handle_asr({
            "sessionId": "s1",
            "audioBase64": "AA==",
            "sampleRateHz": 16000,
            "encoding": "pcm_s16le",
            "startMs": 0,
            "endMs": 1000,
            "language": "zh-CN",
        })
        self.assertEqual(response, {"segment": None, "noSpeech": True})

    def test_asr_simulated_text_contract(self):
        response = handle_asr({
            "sessionId": "s1",
            "audioBase64": "AA==",
            "sampleRateHz": 16000,
            "encoding": "pcm_s16le",
            "startMs": 0,
            "endMs": 1000,
            "language": "zh-CN",
            "simulatedText": "你能不能确认一下？",
        })
        segment = response["segment"]
        self.assertEqual(segment["sessionId"], "s1")
        self.assertEqual(segment["text"], "你能不能确认一下？")
        self.assertFalse(response["noSpeech"])

    def test_events_contract_has_no_ui_commands(self):
        events = handle_events({
            "segment": {
                "id": "seg1",
                "sessionId": "s1",
                "text": "你能不能确认一下？",
                "startMs": 0,
                "endMs": 1000,
                "confidence": 0.9,
                "isFinal": True,
            }
        })
        serialized = [event.to_json() for event in events]
        self.assertGreaterEqual(len(serialized), 1)
        self.assertIn("type", serialized[0])
        self.assertIn("priority", serialized[0])
        self.assertNotIn("vibrate", json.dumps(serialized, ensure_ascii=False))
        self.assertNotIn("showRedPopup", json.dumps(serialized, ensure_ascii=False))

    def test_summary_contract(self):
        events = [event.to_json() for event in handle_events({
            "segment": {
                "id": "seg1",
                "sessionId": "s1",
                "text": "麻烦你明天下午把方案发我一下",
                "startMs": 0,
                "endMs": 1000,
            }
        })]
        response = handle_summary({
            "sessionId": "s1",
            "transcript": [{
                "id": "seg1",
                "sessionId": "s1",
                "text": "麻烦你明天下午把方案发我一下",
                "startMs": 0,
                "endMs": 1000,
            }],
            "events": events,
        })
        self.assertEqual(response["sessionId"], "s1")
        self.assertIn("summaryText", response)
        self.assertGreaterEqual(len(response["todos"]), 1)
        self.assertGreaterEqual(len(response["keyMoments"]), 1)


if __name__ == "__main__":
    unittest.main()
