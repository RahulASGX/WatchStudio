# Watch Studio — Android home-screen clock widgets

A native Kotlin Android starter app that provides configurable home-screen clock widgets.

## Included in this MVP
- Android home-screen App Widget (not a smartwatch/Wear OS face)
- Live system clock using Android `TextClock`
- Date line
- Four selectable themes: Midnight, Paper, Neon, Ocean
- Per-widget theme storage, so multiple widgets can use different styles
- Resizable widget layout
- A native visual editor with a live canvas, draggable/resizable text, clock, date, and shape layers
- Layer ordering, visibility, duplicate/delete, alignment, zoom, undo/redo, and a local JSON draft

## Build an APK automatically with GitHub Actions
This repository includes `.github/workflows/build-apk.yml`.

1. Sign in to GitHub and create a **new public or private repository** named `WatchStudio`.
2. Upload the *contents* of this project folder to the repository (the `.github` folder must be included). Commit the files to the `main` branch.
3. Open the repository's **Actions** tab. Select **Build Watch Studio APK**.
4. If prompted, enable GitHub Actions, then choose **Run workflow**.
5. Wait for the workflow to finish successfully. Open the completed run and scroll to **Artifacts**.
6. Download `WatchStudio-debug-apk.zip`, extract it, and install `app-debug.apk` on your Android phone. You may need to allow installation from that browser/file manager.

The workflow also runs automatically whenever you push a commit to `main` or `master`.

## Add the widget
Install the APK, open Watch Studio and tap **Create a Widget** to edit a design. The existing clock widget can still be added by long-pressing an empty area on the Android home screen, choosing **Widgets**, finding **Watch Studio**, and dragging it onto the screen. Select a theme when prompted.

## Build locally
Open this folder in Android Studio, allow Gradle sync, then select **Build > Build APK(s)**. The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`.

## Notes
The visual editor currently saves one local draft. Connecting editor designs to App Widget instances and managing multiple named designs are planned follow-on phases. The APK is a debug build, suitable for testing and personal installation, not a signed Play Store release. The widget's clock is rendered by Android's system `TextClock`; date text is refreshed when the widget is updated by the launcher/system.
