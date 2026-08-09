# To-Do Reminder — Android project

A native Kotlin to-do list app. Each task can optionally have a deadline, a
reminder notification, and a repeat interval that keeps nagging you until
you mark the task done. Also supports dark/light/system theme, categories,
priority levels, and a daily "what's due today" summary notification.

## Opening the project

1. Open **Android Studio** (Hedgehog / 2023.1.1 or newer recommended).
2. **File → Open**, select the `TodoReminderApp` folder (the one containing
   `settings.gradle.kts`).
3. This project ships without a Gradle wrapper jar (it's a binary file I
   can't generate here). When Android Studio opens the folder it will
   detect this and offer **"Create Gradle Wrapper"** — click it (or go to
   **File → Sync Project with Gradle Files**, and Studio will fetch
   Gradle 8.6 automatically). No manual download needed.
4. Let Gradle sync — first sync will download dependencies, needs internet.
5. Run on a device or emulator (**Shift+F10**). Minimum Android version: 8.0
   (API 26), because notification channels require it.

## How the reminder system works

- Every task is stored in a local **Room** database — nothing leaves your
  phone.
- When a task has a reminder, `AlarmScheduler` sets an **exact alarm**
  (`AlarmManager.setExactAndAllowWhileIdle`) for the reminder time — this
  fires even if the app is closed or the phone is idle/dozing.
- On Android 12+, the OS requires you to explicitly grant "Schedule exact
  alarms" — the app will show a banner with a button straight to that
  settings screen the first time it's needed.
- When the alarm fires, `ReminderBroadcastReceiver` shows a notification
  with two buttons: **Mark done** and **Snooze 10 min**.
- If you set a task to **repeat**, after each notification the receiver
  automatically schedules the next one at your chosen interval (5 min up
  to 4 hours) — it keeps doing this until you tap "Mark done" or check the
  task off in the app.
- If your phone restarts, `BootReceiver` re-reads every task with an
  active reminder and re-arms its alarm (Android clears all scheduled
  alarms on reboot, so this step is required).

## What's new in this update

- **Dark theme** — tap the gear icon on the main screen → choose Match
  system / Light / Dark. Applies instantly.
- **Categories** — free-text tag on each task (e.g. "Work", "Personal"),
  shown as a small chip on the task row.
- **Priority** — Low / Medium / High per task, shown as a colored dot;
  the list sorts higher-priority tasks first.
- **Daily summary** — in Settings, turn on "Daily summary of what's due"
  and pick a time. Every day at that time you'll get one notification
  listing everything due that day.

Note: this update changes the database schema (new columns for category
and priority), so on first launch after updating, any tasks you'd already
added will be cleared. Nothing to do about that — just re-add them once.

## Project structure

```
app/src/main/java/com/adhd/todoreminder/
  data/        Room entity, DAO, database, repository
  reminder/    AlarmManager scheduling, notifications, boot receiver
  viewmodel/   ViewModel + factory (MVVM)
  ui/          MainActivity (list), AddEditTaskActivity (form), adapter
```

## Things you may want to customize

- **Repeat interval options** — edit the `repeatOptions` / `repeatLabels`
  lists in `AddEditTaskActivity.kt` to add/remove presets.
- **Notification sound/vibration pattern** — edit the channel setup in
  `NotificationHelper.createChannel()`.
- **App icon** — I generated a simple placeholder vector icon
  (`ic_launcher_foreground.xml` / `ic_launcher_background.xml`); swap
  these for your own art anytime via Android Studio's Image Asset tool
  (right-click `res` → New → Image Asset).
