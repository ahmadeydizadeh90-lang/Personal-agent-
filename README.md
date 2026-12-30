# Personal agent

An online-first Persian Android assistant with a ChatGPT-style chat interface, speech input, app launching, and opt-in accessibility actions.

## Build
GitHub Actions builds a debug APK on every push to `main` and on manual workflow dispatch. Download it from the workflow run's Artifacts section.

## Current capabilities
- Persian chat UI and online text endpoint integration.
- Android speech recognition input (uses the device speech recognizer).
- Open an installed app with commands such as `باز کن تلگرام`.
- Optional accessibility service for scroll/back actions. The user must enable it manually in Android Settings.

## Important
The default text endpoint is a public, rate-limited community endpoint and may change or become unavailable. It is not a guaranteed permanent free service. The app does not contain a private API key. Background actions while the screen is locked are restricted by Android and are not promised by this first build.

This is an initial build foundation, not a fully autonomous agent yet.
