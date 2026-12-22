package com.rohan.scrollcounter;

import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import java.time.LocalDate;

public class ScrollService extends AccessibilityService {
    private long lastEvent = 0;
    private String lastApp = "";

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getPackageName() == null) return;
        String app = event.getPackageName().toString();
        if (app.equals(getPackageName())) return;

        // One swipe fires many events, so count only after a short pause
        long now = SystemClock.elapsedRealtime();
        boolean newScroll = now - lastEvent > 600 || !app.equals(lastApp);
        lastEvent = now;
        lastApp = app;
        if (!newScroll) return;

        SharedPreferences prefs = getSharedPreferences("scrolls", MODE_PRIVATE);
        String key = LocalDate.now() + "|" + app;
        prefs.edit().putInt(key, prefs.getInt(key, 0) + 1).apply();
    }

    @Override
    public void onInterrupt() {}
}
