# Personal agent

Persian online-first Android assistant.

## Implemented
- Persian chat UI with conversation history saved locally.
- Online LLM responses through a public community endpoint (availability and free access are not guaranteed).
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