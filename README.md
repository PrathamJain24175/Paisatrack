# PaisaTrack — Android personal expense tracker

Version 1.0, Java, native Android 8.0+ (API 26). No network permissions, no sign-in.
The home-screen widget is a real Android AppWidgetProvider, not a web shortcut. Its keypad controls are native remote-view click actions; no app Activity is launched for expenses.

## Build & install
1. Extract this ZIP. Install Android Studio on your computer with Android SDK Platform 35, JDK 17 and Android SDK build-tools. 
2. Open the extracted PaisaTrack folder as a Gradle project. Allow Gradle sync (requires internet). The Android Gradle plugin is 8.7.3; use Gradle 8.9 with JDK 17. If asked for a Gradle distribution, select/install Gradle 8.9 locally. This source bundle does not contain the Gradle wrapper binaries.
3. Connect your Android phone by USB with Developer options and USB debugging enabled, select it in Android Studio, and press Run. Or choose Build > Build Bundle(s)/APK(s) > Build APK(s) and install the generated debug APK from app/build/outputs/apk/debug/.
4. Open the app once. Long-press an empty area on your Android home screen, select Widgets, find PaisaTrack, and drag its widget onto the screen. Resize it if needed (approximately 4×6 launcher cells).
5. Enter the amount on the widget keypad, tap category and payment method to cycle choices, and tap Save expense. Date/time are recorded at the actual moment of saving. The amount resets and the total updates. Tap month arrows to see past totals; tap the month label to return to current month. Tap PAISATRACK to open the full ledger.
6. In the app, choose any month, add expenses or income, tap a record to edit/delete, and use Backup to export JSON, restore JSON, or export CSV.

## Data
Data stays on the device in private app storage. Back up regularly; uninstalling or clearing app data removes local records. An upgrade signed with the same key and retaining the same application ID preserves data. To reinstall using a different signing key, export a backup first. Month totals reflect the device's local time zone. Expenses and income are separate; net cash flow is not bank account balance. Transfers and investments are not separately tracked in this first version. No bank syncing, reminders, or cloud sync.

## Testing status
Source and resources are present; Android build/device testing needs Android SDK/Gradle and a real phone or emulator. Verify widget sizing and behavior on your particular home-screen launcher before relying on it.

## Phone-only build

Open the Actions tab, choose **Build Android APK**, and open a successful run. Download the **PaisaTrack-APK** artifact, extract the ZIP on your phone, and install the included PaisaTrack.apk. Only download APKs from your own verified repository.

This is a debug build for personal testing. Different cloud runners may generate different signing keys. Before replacing a debug installation, export the JSON backup and keep it in a safe location; restoring an app with a different signature may require uninstalling the previous one. To preserve data across future upgrades, configure a stable private signing key before relying on regular updates.
