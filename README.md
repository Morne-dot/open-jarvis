# Open Jarvis

A small, open-source phone assistant with voice control, device control, and internet research.

## Phase 1: Android app skeleton

The first Android app lives in `app/`. It gives you:

- A text chat screen.
- Push-to-talk: hold the talk button, speak, and release. The phone's speech to text engine writes what you said.
- Text to speech: the assistant reads its reply out loud with the phone's text to speech engine.
- A microphone permission request.

The assistant has no phone skills and no research yet. Its reply repeats your message to show that voice input and speech output work.

## Build and run

Needs Android Studio, or Gradle 8.9 or newer with JDK 17 and Android SDK 35.

```
git clone https://github.com/Morne-dot/open-jarvis.git
cd open-jarvis
gradle wrapper --gradle-version 8.9
./gradlew assembleDebug
```

The repository has no `gradle-wrapper.jar` file. The `gradle wrapper` command creates it. Or open the folder in Android Studio and let it sync.

The debug app is at `app/build/outputs/apk/debug/app-debug.apk`.

## Goals

- **Voice first.** Talk to the assistant. It answers out loud.
- **Full device control.** Open apps, send messages, set alarms, change settings, play media, make calls, and more.
- **Small footprint.** The app stays light so it fits comfortably on a phone.
- **Fast for common tasks.** Frequent commands run on the phone and from a local cache. They do not need the cloud.
- **Smart for new tasks.** When the assistant does not know an answer, it searches the internet and gives a short answer.

## Platform

Android first. Full control of phone features needs Android permissions, services, and APIs. Apple does not allow this level of control on iOS.

## Documents

- [Architecture](docs/ARCHITECTURE.md): how the pieces fit together.
- [Roadmap](docs/ROADMAP.md): the build order.

## License

MIT. See [LICENSE](LICENSE).
