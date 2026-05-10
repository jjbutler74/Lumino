# Lumino

A private, local-first Android app that gently reminds the user to say their chosen affirmations during the day and write gratitude at night.

---

## What this app is

Two features, nothing else in v1:

1. **Affirmations** — scheduled notifications during the day, each showing a randomly selected affirmation from the user's personal list
2. **Gratitude** — one notification in the evening prompting the user to write a short journal entry

No accounts. No network calls. No backend. All data stays on device.

---

## Tech stack

- **Language**: Kotlin
- **UI**: Jetpack Compose
- **Database**: Room
- **Notifications**: WorkManager (must survive reboots — use a boot receiver to reschedule)
- **Settings**: DataStore (Preferences)
- **Architecture**: MVVM with Repository pattern

---

## Package structure

```
com.lumino.app/
  data/
    db/          # Room database, entities, DAOs
    repository/  # Repository implementations
  domain/        # Use cases if needed; keep thin in v1
  ui/
    home/
    affirmations/
    gratitude/
    settings/
    onboarding/
  workers/       # WorkManager workers
  receivers/     # Boot receiver
```

---

## Data model

### Affirmation
- `id: Long`
- `text: String`
- `createdAt: Long`

### GratitudeEntry
- `id: Long`
- `text: String`
- `date: String` (ISO format: yyyy-MM-dd)
- `createdAt: Long`

### Settings (DataStore, not Room)
- `affirmationTimes: Set<String>` (default: "08:00", "12:30", "18:00")
- `gratitudeTime: String` (default: "20:30")

---

## Notification rules

- Affirmation notifications fire at each configured time, pick a random affirmation from the Room list
- Gratitude notification fires once per day at the configured time
- WorkManager is the scheduler — not AlarmManager
- On device reboot, a BroadcastReceiver re-enqueues all WorkManager jobs
- Android 13+ requires POST_NOTIFICATIONS permission — request it in onboarding

---

## Visual design

| Token | Value |
|---|---|
| Primary (navy) | `#0D1B2A` |
| Accent (gold) | `#C9A84C` |
| Surface (off-white) | `#F5F0E8` |

- Calm, minimal UI. Generous spacing.
- No decorative clutter.
- Body: Lato or equivalent. Headings: slight character, not system default.

---

## Home screen

Shows:
- Today's date
- Number of affirmations seen today
- Whether gratitude has been logged today (checkmark if yes)
- Current gratitude streak (consecutive days)

---

## CSV export

- Exports all GratitudeEntry rows: date, text
- Uses FileProvider + Android Share sheet
- No WRITE_EXTERNAL_STORAGE permission required
- Accessible from the Gratitude log screen

---

## Defaults loaded on first launch

Affirmations:
1. "I am capable of handling what comes today."
2. "I choose where I focus my energy."
3. "I am enough as I am right now."

---

## Build rules

- Do not add features not listed in this file
- Do not add network calls, analytics, or crash reporting in v1
- Build foundation first: DB → Repository → Workers → ViewModels → UI
- Do not skip to UI to show progress faster
- Keep CLAUDE.md as the source of truth — if this file and a prompt conflict, ask before proceeding

---

## Docs folder

Detailed implementation plans and task checklists live in `docs/`. Reference with `@docs/filename.md` when needed.
