LineageOS FlipFlap
======================

A common Lid/Flip Cover app for AOSP, focused on rooted devices and
specially designed for the LineageOS Project.

## LightningOS: Material 3 Expressive

![FlipFlap cover screens](screenshots/flipflap_screenshots.jpg)

The cover screens have been redesigned in Material 3 Expressive, in your wallpaper colours on a true-black background.

**Every cover**
- Big rounded clock, the date in a softer colour and a pill with the next alarm
- Sentence-case labels (Alarm, Answer, Decline, End call)

**Circle covers**
- The disc is a wavy "cookie" shape that stays inside the cover's round window
- The battery is traced round its edge: accent colour, green while charging, red when low, with the percentage on top
- A pill under the date shows an icon for each app with notifications (up to five, then +n)

**Window covers**
- A rounded dark window with a battery bar along the bottom and the percentage in the corner
- The same notification pill as circle covers

**Calls and alarms**
- Incoming calls: caller name and number, with big Answer (green) and Decline (red) buttons side by side. During a call, End call sits in the middle
- Alarms: big Snooze and Stop buttons that are easy to hit through a cover. On circle covers they're smaller so they fit inside the circle

**Full-screen covers**
- Notifications as rounded cards with the app icon, title and text

**Dot covers**
- The retro dot look stays; the battery uses your accent colour, then amber and soft red as it runs down

**What's new**
- Settings → What's new lists the changes, and it opens by itself once after each update
- To add a release, add a string array to `res/values/changelog.xml`, list it at the top of `RELEASES` in `ChangelogActivity.java`, and raise `versionCode` in `AndroidManifest.xml` and `app/build.gradle.kts`

**Building**
- In the ROM tree: `m FlipFlap`. Set your device's cover type with `config_deviceCoverType` in an overlay, as before
- For quick testing on any phone: `./gradlew assembleDebug`. This builds a separate `org.lineageos.flipflap.dev` app that opens a **preview** instead of waiting for a cover to close:
  - Pick Circle, Window, Dots or Full at the top; parts a real cover hides are darkened
  - Ring, Alarm and Notify fake a call, an alarm and notifications; Settings opens the settings screen
  - LineageOS-only parts are replaced by small stand-ins in `app/stubs`, the preview lives in `app/preview`, and crashes show on screen with a copy button
  - Dot covers are sized per device in the ROM, so in the preview they can run off the screen

This source was released under the terms of
[Apache 2.0](http://www.apache.org/licenses/LICENSE-2.0.html) license.

Visit [LineageOS Github](https://github.com/LineageOS) and [LineageOS
Code Review](http://review.lineageos.org/) to get the source and patches.

Copyright © 2012 The CyanogenMod Project
Copyright © 2017 The LineageOS Project
