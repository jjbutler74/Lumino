# Lumino

A private, local-first Android app for daily affirmations and gratitude journaling. No accounts. No network calls. Everything stays on your device.

---

## Features

**Affirmations** — scheduled notifications throughout the day, each showing a randomly selected affirmation from your personal list. Tap the notification to go straight to your affirmations.

**Gratitude journal** — one evening notification prompting you to write a short entry. Tap it to open the journal directly. Tracks your current streak and lets you export your history as CSV.

---

## Design principles

- Local-first: all data lives in Room on-device
- No backend, no analytics, no crash reporting
- Notifications survive reboots (WorkManager + BootReceiver)
- Calm, minimal UI — navy, gold, off-white

---

## Tech stack

| Layer | Library |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Database | Room |
| Scheduling | WorkManager |
| Settings | DataStore Preferences |
| Architecture | MVVM + Repository |

- Min SDK: 26 (Android 8.0)
- Target SDK: 34

---

## Building

Open the project in Android Studio (Hedgehog or later) and run the `app` configuration. No API keys or configuration files needed.

---

## Default affirmations

Loaded on first launch:

1. "I am capable of handling what comes today."
2. "I choose where I focus my energy."
3. "I am enough as I am right now."

---

## Color tokens

| Token | Hex |
|---|---|
| Primary (navy) | `#0D1B2A` |
| Accent (gold) | `#C9A84C` |
| Surface (off-white) | `#F5F0E8` |
