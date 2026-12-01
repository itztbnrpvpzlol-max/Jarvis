# J.A.R.V.I.S. for Android

An Iron Man-inspired Android voice assistant starter project.

## Current prototype
- Dark, cyan-accented JARVIS HUD.
- Android speech recognition via the device speech-recognition provider.
- Android text-to-speech responses.
- Voice activation button and phrase gate for "Hey Jarvis".

## Important current limitations
This initial prototype does **not** continuously listen for "Hey Jarvis" in the background. The microphone is activated only when the user taps **ACTIVATE VOICE**. Android restricts background microphone access, and reliable always-on wake-word detection needs a dedicated on-device wake-word model/engine plus a microphone foreground service and its persistent notification.

The current response engine is a placeholder, not an AI model. An AI provider/backend and securely stored user-supplied credentials must be added before it can answer arbitrary questions. Never commit API keys to this repository.

## Build
Open this repository in Android Studio (JDK 17, Android SDK 35), allow Gradle sync, then run the app on an Android 8.0+ device.

## Next implementation milestones
1. Add a real on-device "Hey Jarvis" wake-word engine and microphone foreground service.
2. Add configurable AI backend with secure credential storage.
3. Add app launching and user-approved Android actions.
4. Add conversation memory and interruption handling.
5. Add release signing and CI build artifacts.
