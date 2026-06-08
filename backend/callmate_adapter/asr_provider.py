from __future__ import annotations

import json
import os
import urllib.error
import urllib.request
from typing import Any
from uuid import uuid4

from .models import TranscriptSegment


class AsrProviderError(Exception):
    pass


class AsrProvider:
    def transcribe(self, payload: dict[str, Any]) -> TranscriptSegment | None:
        raise NotImplementedError


class StubAsrProvider(AsrProvider):
    def transcribe(self, payload: dict[str, Any]) -> TranscriptSegment | None:
        simulated_text = str(payload.get("simulatedText", "")).strip()
        if not simulated_text:
            return None
        return TranscriptSegment(
            id=f"seg_{uuid4().hex[:12]}",
            sessionId=str(payload["sessionId"]),
            text=simulated_text,
            startMs=int(payload["startMs"]),
            endMs=int(payload["endMs"]),
            confidence=0.95,
            isFinal=True,
        )


class HttpAsrProvider(AsrProvider):
    def __init__(self, endpoint: str, api_key: str | None = None, timeout_seconds: float = 20.0):
        self.endpoint = endpoint
        self.api_key = api_key
        self.timeout_seconds = timeout_seconds

    def transcribe(self, payload: dict[str, Any]) -> TranscriptSegment | None:
        body = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        request = urllib.request.Request(
            self.endpoint,
            data=body,
            headers={
                "content-type": "application/json; charset=utf-8",
                **({"authorization": f"Bearer {self.api_key}"} if self.api_key else {}),
            },
            method="POST",
        )
        try:
            with urllib.request.urlopen(request, timeout=self.timeout_seconds) as response:
                response_payload = json.loads(response.read().decode("utf-8"))
        except (urllib.error.URLError, TimeoutError, json.JSONDecodeError) as exc:
            raise AsrProviderError("asr_provider_unavailable") from exc
        segment = response_payload.get("segment")
        if segment is None:
            return None
        if not isinstance(segment, dict):
            raise AsrProviderError("invalid_asr_response")
        return TranscriptSegment.from_json(segment)


def configured_asr_provider() -> AsrProvider:
    endpoint = os.getenv("CALLMATE_ASR_URL", "").strip()
    if endpoint:
        return HttpAsrProvider(
            endpoint=endpoint,
            api_key=os.getenv("CALLMATE_ASR_API_KEY"),
            timeout_seconds=float(os.getenv("CALLMATE_ASR_TIMEOUT_SECONDS", "20")),
        )
    return StubAsrProvider()
