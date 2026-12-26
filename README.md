# VEDANT iOS 27 – Realme 6 Edition

An Android 11+ home-screen launcher prototype with an iOS-inspired Liquid Glass aesthetic. This is **not Apple iOS**, does not include Apple firmware, and does not modify or replace Android or the Linux kernel.

## Current prototype features
- Home-screen layout with clock/date, translucent widgets, app grid and dock
- Swipe up for a simple app library
- Swipe down for a visual Control Center mock-up
- Opens installed Android apps when their package names are present
- No root access; designed for Android 11 and newer

## Build an APK
Open this folder in Android Studio and build `app` → `assembleDebug`, or push the project to a GitHub repository and run **Actions → Build Android APK**. The workflow uploads `app-debug.apk` as an artifact.

## Realme 6 notes
The project uses standard Android APIs and has no Realme-specific native code. It has not yet been tested on a physical Realme 6, so display scaling, app package mappings and performance need device testing. It cannot guarantee the iDroid native iOS runtime will work on the Realme 6.

## About the supplied iDroid source
The upstream iDroid project runs Apple's unmodified iOS user space through its own compatibility kernel. Its current published requirements include Android 11+ with a supported GPU, arm64 with LSE, 8 GB recommended RAM, and Linux 4.19+ on CPUs without pointer authentication (or a newer/PAC-enabled kernel where applicable). A phone reporting Linux 4.14.186 does not meet that kernel requirement. A launcher APK cannot fix that limitation.
