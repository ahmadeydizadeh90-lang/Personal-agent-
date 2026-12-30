# Personal agent

Persian online-first Android assistant.

## Implemented
- Persian chat UI with conversation history saved locally.
- Automatic AI-provider failover: Pollinations Classic first, then Kilo AI Gateway using a free model when available.
- Provider cooldowns after failures/rate limits, so a recently failing endpoint is skipped briefly.
- OpenAI-compatible chat payload and recent conversation context are shared across providers. Free public access is rate-limited and can change; failover is sequential, not simultaneous.
- Persian speech input using Android speech recognition and optional Persian text-to-speech.
- Launch installed apps by label.
- Open Google search in browser.
- Opt-in Android Accessibility actions: scroll up/down, Back, Home, open notifications, click a visible UI element by its text, and enter text into the currently focused text field.
- Chat history clear and voice toggle.

## Setup
Install the APK, then open the app menu and select "فعال‌سازی کنترل گوشی". Enable Personal agent in Android Accessibility settings. This permission is optional and is needed only for the listed cross-app actions.

## Android limits
No Android app can guarantee arbitrary interaction while the device is locked or the screen is off. Android may suspend background work, secure screens block access, and individual apps may prevent accessibility actions. The user must unlock the device for many actions. This app does not bypass Android security or app protections.

## Build
GitHub Actions creates a debug APK on pushes to main. Download the artifact from Actions.