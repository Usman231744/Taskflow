# TaskFlow – Android To-Do List

A native Android starter project using Kotlin + Jetpack Compose. UI theme: white + purple.

## Included
- Dashboard with task totals and completion progress
- Create, edit, complete, and delete tasks
- Task title, description, category, priority, and due-date text field
- Search and All/Pending/Completed filters
- Productivity statistics
- Local persistence using SharedPreferences (works offline)
- Clear all tasks setting

## Build APK
1. Install Android Studio (latest stable) and Android SDK Platform 35.
2. Open this folder (`TaskFlowAndroid`) in Android Studio.
3. Allow Gradle sync to finish (internet is needed the first time to download dependencies).
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. The debug APK is usually at `app/build/outputs/apk/debug/app-debug.apk`.
6. Copy it to your Android phone and install it. If prompted, allow installation from that source.

## Notes
- This is a working starter version, not a Play Store release build.
- Due date is currently entered as YYYY-MM-DD; notifications, calendar screen, recurring tasks, and dark mode are not implemented in this first build.
- To make a release APK, configure a signing key in Android Studio and use Build > Generate Signed Bundle / APK.
