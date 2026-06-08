from __future__ import annotations

import json
import logging
from typing import Any

SENSITIVE_KEYS = {
    "audioBase64",
    "text",
    "transcript",
    "summaryText",
    "todos",
    "keyMoments",
    "evidence",
}


def sanitize_payload(payload: Any) -> Any:
    if isinstance(payload, dict):
        sanitized = {}
        for key, value in payload.items():
            if key in SENSITIVE_KEYS:
                sanitized[key] = "<redacted>"
            else:
                sanitized[key] = sanitize_payload(value)
        return sanitized
    if isinstance(payload, list):
        return [sanitize_payload(item) for item in payload]
    return payload


def log_request(logger: logging.Logger, route: str, payload: dict[str, Any]) -> None:
    logger.info("request %s %s", route, json.dumps(sanitize_payload(payload), ensure_ascii=False))
