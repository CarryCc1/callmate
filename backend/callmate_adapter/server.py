from __future__ import annotations

import json
import logging
import os
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from typing import Any

from .asr_provider import AsrProviderError, configured_asr_provider
from .event_detector import detect_events
from .models import ConversationEvent, TranscriptSegment
from .privacy import log_request
from .summary import generate_summary

LOGGER = logging.getLogger("callmate_adapter")
logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(message)s")


class AdapterError(Exception):
    def __init__(self, status: int, message: str):
        super().__init__(message)
        self.status = status
        self.message = message


class CallMateHandler(BaseHTTPRequestHandler):
    server_version = "CallMateAdapter/0.1"

    def do_GET(self) -> None:
        if self.path == "/health":
            self._send_json({"status": "ok", "version": "0.1.0"})
            return
        self._send_json({"error": "not_found"}, status=404)

    def do_POST(self) -> None:
        try:
            payload = self._read_json()
            log_request(LOGGER, self.path, payload)
            if self.path == "/v1/asr":
                self._send_json(handle_asr(payload))
            elif self.path == "/v1/events":
                self._send_json([event.to_json() for event in handle_events(payload)])
            elif self.path == "/v1/summary":
                self._send_json(handle_summary(payload))
            else:
                self._send_json({"error": "not_found"}, status=404)
        except AdapterError as error:
            self._send_json({"error": error.message}, status=error.status)
        except Exception:
            LOGGER.exception("adapter_error")
            self._send_json({"error": "adapter_error"}, status=500)

    def log_message(self, format: str, *args: Any) -> None:
        LOGGER.info("http %s", format % args)

    def _read_json(self) -> dict[str, Any]:
        length = int(self.headers.get("content-length", "0"))
        if length > 2_000_000:
            raise AdapterError(413, "request_too_large")
        raw = self.rfile.read(length)
        try:
            data = json.loads(raw.decode("utf-8"))
        except json.JSONDecodeError as exc:
            raise AdapterError(400, "invalid_json") from exc
        if not isinstance(data, dict):
            raise AdapterError(400, "json_object_required")
        return data

    def _send_json(self, payload: dict[str, Any] | list[Any], status: int = 200) -> None:
        body = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        self.send_response(status)
        self.send_header("content-type", "application/json; charset=utf-8")
        self.send_header("content-length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)


def handle_asr(payload: dict[str, Any]) -> dict[str, Any]:
    required = ["sessionId", "audioBase64", "startMs", "endMs"]
    _require(payload, required)
    try:
        segment = configured_asr_provider().transcribe(payload)
    except AsrProviderError as exc:
        raise AdapterError(502, str(exc)) from exc
    if segment is None:
        return {"segment": None, "noSpeech": True}
    return {"segment": segment.to_json(), "noSpeech": False}


def handle_events(payload: dict[str, Any]) -> list[ConversationEvent]:
    segment_payload = payload.get("segment")
    if not isinstance(segment_payload, dict):
        raise AdapterError(400, "segment_required")
    return detect_events(TranscriptSegment.from_json(segment_payload))


def handle_summary(payload: dict[str, Any]) -> dict[str, Any]:
    session_id = str(payload.get("sessionId", ""))
    if not session_id:
        raise AdapterError(400, "sessionId_required")
    transcript = [TranscriptSegment.from_json(item) for item in payload.get("transcript", [])]
    events = [_event_from_payload(item) for item in payload.get("events", [])]
    return generate_summary(session_id, transcript, events).to_json()


def run(host: str = "127.0.0.1", port: int = 8080) -> None:
    server = ThreadingHTTPServer((host, port), CallMateHandler)
    LOGGER.info("CallMate adapter listening on http://%s:%s", host, port)
    server.serve_forever()


def _require(payload: dict[str, Any], keys: list[str]) -> None:
    missing = [key for key in keys if key not in payload]
    if missing:
        raise AdapterError(400, f"missing_required:{','.join(missing)}")


def _event_from_payload(data: dict[str, Any]) -> ConversationEvent:
    from .models import ConversationEventType, EventPriority

    return ConversationEvent(
        id=str(data["id"]),
        sessionId=str(data["sessionId"]),
        type=ConversationEventType(str(data["type"])),
        priority=EventPriority(str(data["priority"])),
        summary=str(data["summary"]),
        evidence=str(data["evidence"]),
        timestampMs=int(data["timestampMs"]),
        deadlineText=data.get("deadlineText"),
    )


if __name__ == "__main__":
    run(
        host=os.getenv("CALLMATE_HOST", "127.0.0.1"),
        port=int(os.getenv("CALLMATE_PORT", "8080")),
    )
