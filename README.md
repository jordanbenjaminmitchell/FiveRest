# FiveRest

[Download FiveRest.apk](https://github.com/jordanbenjaminmitchell/FiveRest/releases/latest/download/FiveRest.apk) · [Releases and checksums](https://github.com/jordanbenjaminmitchell/FiveRest/releases)

An offline Android timer for five sets. Starts at 10 reps and 60 seconds per set.

Tap **Start workout** just before the first rep to include all five sets. Otherwise, the workout clock starts automatically with the first **GO**. It runs through rests and pauses, stops on the fifth **GO**, and saves with your reps. Undoing the fifth set resumes the clock. Undoing the first resets it. Rebooting clears an unfinished workout.

FiveRest 1.2 installs separately from FiveRest and FiveRest+. Your original log remains in the old app.

1. Tap **Edit all** or an individual set. Type 30–90 seconds of rest and 1–99 reps using the numeric keyboard. Use + or − to adjust by one. Apply to all replaces both values across all five sets. For single-rep intervals, choose one rep.
2. Do the reps, then tap **GO**. The set is logged immediately. The countdown ends with a quiet double beep at your media volume. Do the next set when ready.
3. Pause, skip a rest, or undo a set as needed. After the fifth set you can skip the cooldown and tap **Save workout**. History shows reps and configured rest times.

Keep FiveRest open for reliable sound. The screen stays awake during the workout. Android may suspend the timer in the background. No network permissions, accounts or ads. Recent history is saved locally (up to 50,000 characters).

## Build

Use JDK 17, Android SDK platform 35 and Build Tools 35.0.0. Set ANDROID_HOME and run `bash build.sh` to run the timer tests and build a signed APK for Android 8 or later. Keep build/local.jks private for your own rebuilds. CI generates a fresh key per build, so switching releases can require uninstalling and losing your saved history.
