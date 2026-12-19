# Roadmap

## Phase 1: Voice base
- Android app skeleton (Kotlin, Jetpack Compose).
- Push-to-talk and wake word.
- STT and TTS with system engines.
- Text chat screen as a fallback.

## Phase 2: Device skills
- Skill framework and tool schema.
- First skills: flashlight, volume, alarms and timers, open app, media control, settings.
- Confirmation flow for sensitive actions.

## Phase 3: Deep phone control
- Accessibility service for screen read and screen actions.
- Notification listener.
- Calls and SMS.
- Contacts, calendar, location and maps.

## Phase 4: Fast path and cache
- Small on-device intent router.
- Parse cache for frequent commands.
- Learn from user behavior. Keep the cache small and correct.

## Phase 5: Research
- Cloud language model with web search.
- Short spoken answers with sources.
- Offline and error handling.
