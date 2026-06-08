from __future__ import annotations

import time
from hashlib import sha1

from .event_detector import _deadline
from .models import (
    ConversationEvent,
    ConversationEventType,
    KeyMoment,
    PostCallSummary,
    TodoItem,
    TranscriptSegment,
)


def generate_summary(
    session_id: str,
    transcript: list[TranscriptSegment],
    events: list[ConversationEvent],
) -> PostCallSummary:
    text = " ".join(segment.text.strip() for segment in transcript if segment.text.strip())
    summary_text = _summary_text(text, events)
    todos = [_todo_from_event(event) for event in events if event.type in {
        ConversationEventType.TASK_REQUEST,
        ConversationEventType.CONFIRMATION_NEEDED,
    }]
    key_moments = [
        KeyMoment(
            id=f"km_{event.id}",
            sessionId=session_id,
            eventType=event.type,
            summary=event.summary,
            evidence=event.evidence,
            timestampMs=event.timestampMs,
        )
        for event in events
    ]
    return PostCallSummary(
        sessionId=session_id,
        summaryText=summary_text,
        todos=todos,
        keyMoments=key_moments,
        generatedAtEpochMs=int(time.time() * 1000),
    )


def _summary_text(text: str, events: list[ConversationEvent]) -> str:
    if not text:
        return "本次通话没有可用转写内容。"
    event_labels = "、".join(sorted({event.type.value for event in events})) or "无明显关键事件"
    snippet = text[:140]
    return f"本次通话主要内容：{snippet}。检测到的关键事件：{event_labels}。"


def _todo_from_event(event: ConversationEvent) -> TodoItem:
    digest = sha1(f"{event.id}:{event.evidence}".encode("utf-8")).hexdigest()[:12]
    deadline = event.deadlineText or _deadline(event.evidence)
    return TodoItem(
        id=f"todo_{digest}",
        sessionId=event.sessionId,
        actionText=event.evidence,
        deadlineText=deadline,
        sourceEventId=event.id,
    )
