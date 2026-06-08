from __future__ import annotations

from dataclasses import asdict, dataclass
from enum import StrEnum
from typing import Any


class ConversationEventType(StrEnum):
    QUESTION = "QUESTION"
    TASK_REQUEST = "TASK_REQUEST"
    CONFIRMATION_NEEDED = "CONFIRMATION_NEEDED"
    EMOTION_ESCALATION = "EMOTION_ESCALATION"
    ENDING_SIGNAL = "ENDING_SIGNAL"
    IMPORTANT_FACT = "IMPORTANT_FACT"


class EventPriority(StrEnum):
    P0 = "P0"
    P1 = "P1"
    P2 = "P2"


@dataclass(frozen=True)
class TranscriptSegment:
    id: str
    sessionId: str
    text: str
    startMs: int
    endMs: int
    confidence: float | None = None
    isFinal: bool = True

    @classmethod
    def from_json(cls, data: dict[str, Any]) -> "TranscriptSegment":
        return cls(
            id=str(data["id"]),
            sessionId=str(data["sessionId"]),
            text=str(data.get("text", "")),
            startMs=int(data.get("startMs", 0)),
            endMs=int(data.get("endMs", 0)),
            confidence=data.get("confidence"),
            isFinal=bool(data.get("isFinal", True)),
        )

    def to_json(self) -> dict[str, Any]:
        return asdict(self)


@dataclass(frozen=True)
class ConversationEvent:
    id: str
    sessionId: str
    type: ConversationEventType
    priority: EventPriority
    summary: str
    evidence: str
    timestampMs: int
    deadlineText: str | None = None

    def to_json(self) -> dict[str, Any]:
        data = asdict(self)
        data["type"] = self.type.value
        data["priority"] = self.priority.value
        return data


@dataclass(frozen=True)
class TodoItem:
    id: str
    sessionId: str
    actionText: str
    deadlineText: str | None = None
    sourceEventId: str | None = None
    done: bool = False

    def to_json(self) -> dict[str, Any]:
        return asdict(self)


@dataclass(frozen=True)
class KeyMoment:
    id: str
    sessionId: str
    eventType: ConversationEventType
    summary: str
    evidence: str
    timestampMs: int

    def to_json(self) -> dict[str, Any]:
        data = asdict(self)
        data["eventType"] = self.eventType.value
        return data


@dataclass(frozen=True)
class PostCallSummary:
    sessionId: str
    summaryText: str
    todos: list[TodoItem]
    keyMoments: list[KeyMoment]
    generatedAtEpochMs: int

    def to_json(self) -> dict[str, Any]:
        return {
            "sessionId": self.sessionId,
            "summaryText": self.summaryText,
            "todos": [todo.to_json() for todo in self.todos],
            "keyMoments": [moment.to_json() for moment in self.keyMoments],
            "generatedAtEpochMs": self.generatedAtEpochMs,
        }
