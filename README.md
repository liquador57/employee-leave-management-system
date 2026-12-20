# LeaveTrack: Employee Leave Management System

LeaveTrack is an Android app for applying for and approving staff leave. It was built for KK35403 Mobile Apps Development (Semester 2, 2025/2026) at Universiti Malaysia Sabah. It is now the maintained codebase for the KK45103 Software Evolution Management group project.

Employees apply for annual, medical, emergency or unpaid leave. Managers approve or reject requests. HR sees reports. All data lives in memory and resets when the app restarts.

## Releases

| Tag | Meaning |
|---|---|
| `v1.0` | Original legacy baseline, as submitted for KK35403 (commit `97d4d78`) |
| `v2.0` | Evolved baseline after change request CR-001 (planned) |

## Requirements

| Item | Version used for v1.0 |
|---|---|
| Android Studio | Build AI-253.31033.145 or newer |
| Gradle JVM | JDK 21 (the JetBrains Runtime bundled with Android Studio works) |
| Gradle wrapper | 9.4.1 (downloaded by `gradlew`) |
| Android Gradle Plugin | 9.2.1 |
| Kotlin | 2.2.10 |
| Jetpack Compose BOM | 2026.02.01 |
| compileSdk / targetSdk | 36.1 (release 36, minor API 1) / 36 |
| minSdk | 24 (Android 7.0) |

## Build in Android Studio

1. Clone the repository:
   ```
   git clone https://github.com/liquador57/employee-leave-management-system.git
   ```
2. In Android Studio choose **File > Open** and select the folder that contains `settings.gradle.kts`.
3. Let Gradle sync. Android Studio creates `local.properties` with your SDK path. Do not commit that file.
4. Under **Settings > Build, Execution, Deployment > Build Tools > Gradle**, set the Gradle JDK to JDK 21 if sync complains.
5. Pick an emulator or a connected phone and press **Run**.

## Build from the command line (Windows)

Set `JAVA_HOME` to a JDK 21, for example Android Studio's bundled runtime, then run from the project root:

```
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat clean :app:assembleDebug :app:testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Install it on a running emulator with:

```
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

If Gradle cannot find the Android SDK, create `local.properties` in the project root containing:

```
sdk.dir=C\:\\Users\\<you>\\AppData\\Local\\Android\\Sdk
```

## Using the app

The sign-in screen lists demo accounts. Tap one to fill in its email and password, then tap **Sign In**.

| Account | Role |
|---|---|
| Jane Doe, John Smith, Aisha Rahman | Employee: apply for leave, see balances and notifications |
| Michael Tan | Manager: approve or reject requests |
| Sarah Lim | HR: view leave reports |

Use **Logout** to switch accounts without closing the app, so submitted requests stay in memory.

Yearly allowances: Annual 14 days, Medical 14 days, Emergency 3 days. Unpaid leave has no practical limit. Only weekdays count towards a request.

## Project structure

```
app/src/main/java/com/example/employeeleavemanagementsystem/
  Account.kt        Accounts, leave application model, allowances, working-day and balance rules
  MainActivity.kt   All Compose screens: login, home dashboard, apply, approvals, reports, notifications
  ui/theme/         Colours, typography and theme
```

## Contributing (KK45103)

- Branch from the latest `main`, one branch per change: `refactor/...`, `feature/...`, `test/...`, `bugfix/...`.
- Use semantic commit subjects that name the change request, e.g. `feat: show paid leave breakdown (CR-001)`.
- Open a pull request to `main` and get a review from another team member before merging.
- Release tags are never moved.
