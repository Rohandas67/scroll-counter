package com.rohan.scrollcounter;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class MainActivity extends Activity {
    private TextView total, status, details;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable refresh = new Runnable() {
        public void run() { show(); handler.postDelayed(this, 1000); }
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(60, 120, 60, 60);

        total = new TextView(this);
        total.setTextSize(40);
        status = new TextView(this);
        status.setTextSize(16);
        details = new TextView(this);
        details.setTextSize(16);

        Button enable = new Button(this);
        enable.setText("Turn counting on / off");
        enable.setOnClickListener(v ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        Button export = new Button(this);
        export.setText("Export counts (CSV)");
        export.setOnClickListener(v -> exportCsv());

        Button reset = new Button(this);
        reset.setText("Reset all counts");
        reset.setOnClickListener(v -> {
            getSharedPreferences("scrolls", MODE_PRIVATE).edit().clear().apply();
            show();
        });

        box.addView(total);
        box.addView(status);
        box.addView(enable);
        box.addView(export);
        box.addView(reset);
        box.addView(details);
        ScrollView page = new ScrollView(this);
        page.addView(box);
        setContentView(page);
    }

    private boolean countingEnabled() {
        String enabled = Settings.Secure.getString(
                getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (enabled == null) return false;
        ComponentName mine = new ComponentName(this, ScrollService.class);
        TextUtils.SimpleStringSplitter splitter = new TextUtils.SimpleStringSplitter(':');
        splitter.setString(enabled);
        while (splitter.hasNext()) {
            if (mine.equals(ComponentName.unflattenFromString(splitter.next()))) return true;
        }
        return false;
    }

    private String appLabel(String pkg) {
        try {
            PackageManager pm = getPackageManager();
            ApplicationInfo info = pm.getApplicationInfo(pkg, 0);
            return pm.getApplicationLabel(info).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return pkg;
        }
    }

    private void show() {
        SharedPreferences prefs = getSharedPreferences("scrolls", MODE_PRIVATE);
        String today = LocalDate.now() + "|";
        int sum = 0;
        List<Map.Entry<String, ?>> rows = new ArrayList<>();
        for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
            if (e.getKey().startsWith(today)) rows.add(e);
        }
        Collections.sort(rows, (a, b) ->
                Integer.compare((Integer) b.getValue(), (Integer) a.getValue()));
        StringBuilder list = new StringBuilder("\nBy app today:\n");
        if (rows.isEmpty()) list.append("(nothing counted yet)\n");
        for (Map.Entry<String, ?> e : rows) {
            int n = (Integer) e.getValue();
            sum += n;
            list.append(appLabel(e.getKey().substring(today.length())))
                .append(": ").append(n).append("\n");
        }
        total.setText(sum + " scrolls today");
        status.setText(countingEnabled()
                ? "Counting: ON"
                : "Counting: OFF - tap the button below and enable Scroll Counter");
        details.setText(list.toString());
    }

    private void exportCsv() {
        SharedPreferences prefs = getSharedPreferences("scrolls", MODE_PRIVATE);
        List<String> keys = new ArrayList<>(prefs.getAll().keySet());
        Collections.sort(keys);
        StringBuilder csv = new StringBuilder("date,app_package,app_name,scrolls\n");
        for (String key : keys) {
            int sep = key.indexOf('|');
            if (sep < 0) continue;
            String pkg = key.substring(sep + 1);
            csv.append(key, 0, sep).append(',')
               .append(pkg).append(',')
               .append(appLabel(pkg).replace(',', ' ')).append(',')
               .append(prefs.getInt(key, 0)).append('\n');
        }
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/csv");
        share.putExtra(Intent.EXTRA_SUBJECT, "scroll-counts.csv");
        share.putExtra(Intent.EXTRA_TEXT, csv.toString());
        startActivity(Intent.createChooser(share, "Export counts"));
    }

    @Override protected void onResume() { super.onResume(); handler.post(refresh); }
    @Override protected void onPause() { super.onPause(); handler.removeCallbacks(refresh); }
}
