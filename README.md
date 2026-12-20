# Pocket Pad

Android 9+ Bluetooth Classic HID keyboard and mouse. Requires the phone's Bluetooth HID Device profile and a TV accepting Bluetooth input devices. Ethernet and Wi-Fi settings are irrelevant. No network permissions, account, or TV app are required.

1. Install the signed APK on the phone. If Android asks, allow installation from the app opening the APK, then disable that permission after installation.
2. Tap Connect and allow Nearby devices. Select Pair a new TV.
3. Open Settings → General → External Device Manager → Input Device Manager → Bluetooth Device List on the Samsung TV. Some firmware uses different menu names.
4. Tap Make visible on the phone and select the phone's Bluetooth name on the TV within two minutes. Check any pairing codes and approve on both devices. If paired but disconnected, tap Connect and select the TV. Confirm the device name at the top before typing.
5. Leave the app in the foreground. Test the pointer in the TV web browser. Tap to click, slide to move, scroll with two fingers. Use the arrow keys and OK for menus. Focus a text field before typing and choose English (US) as the TV's physical keyboard layout. Shift applies to one key. Some TV apps ignore mouse, right-click, Esc or keyboard input.

If HID is unavailable, close other Bluetooth keyboard apps and retry. Some phones disable this Android profile. If pairing fails, remove the old pairing on both devices and repeat. The app sends real keypresses directly to the connected device.

## Build

Open this directory in Android Studio with JDK 17, Android SDK 35 and Gradle 8.9, or run gradle assembleDebug with those prerequisites. The distributed APK was compiled directly with ECJ, AAPT2 and D8, aligned and locally signed. Its private signing key is excluded. A build signed with another key requires uninstalling the previous app first.

Run the standalone checks from the project root using a JDK.

    javac -d build/checks src/main/java/dev/pocketpad/Reports.java checks/ReportCheck.java
    java -cp build/checks dev.pocketpad.ReportCheck
