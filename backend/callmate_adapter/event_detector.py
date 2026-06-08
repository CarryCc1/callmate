from __future__ import annotations

import re
from hashlib import sha1

from .models import ConversationEvent, ConversationEventType, EventPriority, TranscriptSegment


QUESTION_PATTERNS = (
    "吗",
    "呢",
    "是不是",
    "能不能",
    "可以吗",
    "行不行",
    "有没有",
    "为什么",
    "怎么",
    "什么时候",
)
TASK_PATTERNS = (
    "帮我",
    "麻烦你",
    "你把",
    "你去",
    "发我",
    "整理",
    "确认一下",
    "处理一下",
    "跟进",
)
CONFIRM_PATTERNS = ("确认", "确定", "回复我", "跟我说一声", "给我个准话")
EMOTION_PATTERNS = ("你到底", "怎么回事", "不行", "马上", "立刻", "我已经说过", "别再")
ENDING_PATTERNS = ("先这样", "挂了", "回头说", "等会儿说", "不聊了", "拜拜")
IMPORTANT_PATTERNS = ("元", "块", "分钟", "点", "地址", "会议", "合同", "方案", "明天", "今天", "下午", "上午")
DEADLINE_RE = re.compile(r"(今天|明天|后天|周[一二三四五六日天]|星期[一二三四五六日天]|上午|下午|晚上|[0-9一二三四五六七八九十]+点)")


def detect_events(segment: TranscriptSegment) -> list[ConversationEvent]:
    text = segment.text.strip()
    if len(text) < 2:
        return []

    events: list[ConversationEvent] = []
    if _contains_any(text, QUESTION_PATTERNS):
        events.append(_event(segment, ConversationEventType.QUESTION, EventPriority.P0, "对方正在提问，需要你回应"))
    if _contains_any(text, TASK_PATTERNS):
        priority = EventPriority.P1
        if _deadline(text):
            priority = EventPriority.P0
        events.append(_event(segment, ConversationEventType.TASK_REQUEST, priority, "对方正在布置任务或请求行动"))
    if _contains_any(text, CONFIRM_PATTERNS):
        events.append(_event(segment, ConversationEventType.CONFIRMATION_NEEDED, EventPriority.P0, "对方需要你确认"))
    if _contains_any(text, EMOTION_PATTERNS):
        events.append(_event(segment, ConversationEventType.EMOTION_ESCALATION, EventPriority.P0, "对方情绪可能正在升级"))
    if _contains_any(text, ENDING_PATTERNS):
        events.append(_event(segment, ConversationEventType.ENDING_SIGNAL, EventPriority.P0, "对方可能准备结束通话"))
    if _contains_any(text, IMPORTANT_PATTERNS) and not events:
        events.append(_event(segment, ConversationEventType.IMPORTANT_FACT, EventPriority.P2, "出现了重要事实信息"))

    return _dedupe(events)


def _event(
    segment: TranscriptSegment,
    event_type: ConversationEventType,
    priority: EventPriority,
    summary: str,
) -> ConversationEvent:
    evidence = segment.text.strip()
    digest = sha1(f"{segment.id}:{event_type}:{evidence}".encode("utf-8")).hexdigest()[:12]
    return ConversationEvent(
        id=f"evt_{digest}",
        sessionId=segment.sessionId,
        type=event_type,
        priority=priority,
        summary=summary,
        evidence=evidence,
        timestampMs=segment.endMs,
        deadlineText=_deadline(evidence),
    )


def _contains_any(text: str, patterns: tuple[str, ...]) -> bool:
    return any(pattern in text for pattern in patterns)


def _deadline(text: str) -> str | None:
    match = DEADLINE_RE.search(text)
    return match.group(0) if match else None


def _dedupe(events: list[ConversationEvent]) -> list[ConversationEvent]:
    seen: set[ConversationEventType] = set()
    unique = []
    for event in events:
        if event.type in seen:
            continue
        seen.add(event.type)
        unique.append(event)
    return unique
