import io
import logging
import unittest

from backend.callmate_adapter.privacy import log_request, sanitize_payload


class PrivacyTest(unittest.TestCase):
    def test_sanitize_redacts_sensitive_fields(self):
        payload = {
            "sessionId": "s1",
            "audioBase64": "secret-audio",
            "segment": {"text": "secret text", "startMs": 1},
            "events": [{"evidence": "secret evidence"}],
        }
        sanitized = sanitize_payload(payload)
        self.assertEqual(sanitized["audioBase64"], "<redacted>")
        self.assertEqual(sanitized["segment"]["text"], "<redacted>")
        self.assertEqual(sanitized["events"][0]["evidence"], "<redacted>")
        self.assertEqual(sanitized["sessionId"], "s1")

    def test_log_request_does_not_emit_call_content(self):
        stream = io.StringIO()
        logger = logging.getLogger("privacy_test")
        logger.handlers = []
        logger.setLevel(logging.INFO)
        logger.addHandler(logging.StreamHandler(stream))

        log_request(logger, "/v1/events", {"segment": {"text": "不要记录这句话"}})

        output = stream.getvalue()
        self.assertIn("<redacted>", output)
        self.assertNotIn("不要记录这句话", output)


if __name__ == "__main__":
    unittest.main()
