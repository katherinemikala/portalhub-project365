# Project 365 installation and rollback

Project 365 installs as `com.portal.calendar.project365` alongside PortalHub (`com.portal.calendar`). It keeps the Android 9 / API 28 minimum used by the original Meta Portal+. The APK is signed with a Project 365 debug certificate. Future updates to this copy require the same signing key. Keep both apps installed during the trial and run only one at a time because they share the setup-server port.

## Back up and install

1. On the existing PortalHub setup page, open **Settings → Backup & copy to another Portal** and choose **Export this Portal's config**. Save the entire `PORTALHUB1:` code privately. It contains household data and connected-account credentials. Keep the original APK if you have it and make a note of any permissions you granted through Android or ADB.
2. Connect the Portal to a computer with ADB enabled. Run the commands below with the Project 365 APK in the current directory. The APK can also be built from source with `./gradlew assembleDebug` using JDK 21 and Android SDK 36. The resulting file is `app/build/outputs/apk/debug/app-debug.apk`.

   ```sh
   adb devices
   adb shell am force-stop com.portal.calendar
   adb install project365-v0.1.0.apk
   adb shell am start -n com.portal.calendar.project365/com.portal.calendar.MainActivity
   ```

3. Open the setup page using the QR code shown in Project 365. Go to **Settings → Backup & copy to another Portal**, paste the original backup code and choose **Import / restore**. Skip the first-run wizard if it appears before the import. Verify your members, lists, chores, calendars and connected accounts. Feed caches are rebuilt on sync. Regrant device-level permissions you rely on, such as microphone access or the optional usage access used for idle takeover.

   ```sh
   adb shell appops set com.portal.calendar.project365 GET_USAGE_STATS allow
   ```

4. In the same setup page, go to **Settings → Project 365**, choose a shared list or inbox calendar for each board and save. On the Portal, swipe across the tab strip if a tab is off-screen. The original Chores tab is labeled **Family Chores**.

A shared list is undated, so the board shows its current items and checkmarks. An inbox calendar displays events that overlap today's date on the Portal, with their descriptions. Assigned inbox calendars feed their Project 365 boards only. Unassigned inbox calendars continue processing PortalHub commands. Items already created in shared lists stay there. Inbox checkmarks are stored on this Portal and included in manual Project 365 backups. Shared list checkmarks follow the list's existing sync behavior.

## Roll back

Export another backup from Project 365 if you want to keep changes made during the trial. Then stop Project 365 and reopen the original app.

```sh
adb shell am force-stop com.portal.calendar.project365
adb shell am start -n com.portal.calendar/.MainActivity
```

The original app retains its local data from before the switch. Changes synced to shared calendars or accounts remain on those services. Project 365 board settings and inbox checkmarks are available if you reopen Project 365 or restore its backup to another Project 365 installation.
