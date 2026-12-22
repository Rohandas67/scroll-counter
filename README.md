# Scroll Counter

A small Android app that counts how many times you scroll in other apps,
per app, per day. Built to measure my own phone-scrolling habit - and,
after a few weeks, to analyse it.

Android only: iOS does not let apps observe scrolling in other apps.

## How it works

An accessibility service listens for `TYPE_VIEW_SCROLLED` events.
One swipe fires many events, so events less than 0.6 seconds apart in the
same app count as a single scroll. The count is an estimate - some apps
do not report scroll events at all.

## Privacy

- No internet permission. Nothing leaves the phone.
- The service cannot read screen content (`canRetrieveWindowContent=false`).
- Only app package names and daily counts are stored, on-device.

## Install

1. Download `app-debug.apk` from the latest **Build APK** run under the
   Actions tab (artifact: `ScrollCounter-apk`), or build it yourself:
   `gradle assembleDebug`
2. Copy the APK to your phone and tap it. Allow "Install unknown apps".
3. Open Scroll Counter, tap **Turn counting on / off**, find
   **Scroll Counter** (may be under "Installed apps") and enable it.
4. If it is greyed out as a "Restricted setting":
   Settings -> Apps -> Scroll Counter -> menu -> **Allow restricted settings**,
   then try again. Menu names vary between phones.
5. If counting stops, set the app's battery use to **Unrestricted** -
   some phones kill background services to save battery.

The home screen shows whether counting is ON or OFF, today's total, and
a per-app breakdown. **Export counts (CSV)** shares all stored days as
`date,app_package,app_name,scrolls` for analysis.
