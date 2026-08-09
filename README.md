# To-Do Reminder — Android project

A native Kotlin to-do list app. Each task can optionally have a deadline, a
reminder notification, and a repeat interval that keeps nagging you until
you mark the task done.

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
