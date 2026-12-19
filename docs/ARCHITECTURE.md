# Architecture

## Main parts

1. **Voice layer.** Speech to text (STT) turns the user's words into text. Text to speech (TTS) reads the answer out loud. Use the phone's built-in engines first to keep the app small. Add a small wake-word model so the assistant can listen for its name.

2. **Intent router.** A small, fast classifier on the phone decides what the user wants. It picks one of three paths:
   - **Cached function.** A known, frequent command goes straight to its action. Example: "flashlight on". No network needed.
   - **Device skill.** A command that needs a phone feature goes to a tool.
   - **Research.** Anything else goes to the cloud.

3. **Local parse cache.** Saves frequent phrases and the action they map to. It learns from use. Each entry is small, so the cache stays tiny.

4. **Device skill layer.** A set of tools, one per phone feature. Each tool takes clear input and returns a clear result:
   - Apps: open, close, list.
   - Communication: calls, SMS, email, messaging apps.
   - System: settings, brightness, volume, Wi-Fi, Bluetooth, airplane mode, flashlight.
   - Time and reminders: alarms, timers, calendar, notes.
   - Media: play, pause, next, volume.
   - Notifications: read and dismiss.
   - Location and maps: where am I, directions, navigation.
   - Screen actions: tap, type, scroll, read the screen through an accessibility service.

5. **Cloud brain.** For research and free-form questions, send the request to a language model with web search. Keep the prompt and history small. Return a short spoken answer plus sources.

## Permissions and safety

- Ask for each permission only when a feature needs it.
- Sensitive actions (calls, messages, payments, deleting data) ask for spoken confirmation first.
- Keep API keys in the phone's secure storage. Never commit them.
- Give the user a clear log of what the assistant did.

## Size budget

- Use the system STT and TTS engines. Do not bundle large speech models by default.
- Use a small on-device classifier (a few megabytes) for intent routing. Download larger models only if the user asks for them.
- Store the parse cache in a lightweight local database.
- Target an install size under 20 MB, not counting optional model downloads.
