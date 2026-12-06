package com.rmd.gamebooster;

import android.app.Activity;
import android.os.Bundle;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
    private static final int REQUEST_CODE = 7101;
    private static final int BG = Color.rgb(12, 16, 22);
    private static final int PANEL = Color.rgb(25, 32, 42);
    private static final int GREEN = Color.rgb(80, 230, 145);
    private LinearLayout root, gameList;
    private TextView status, selectedInfo;
    private String selectedPackage = null;
    private final List<Game> games = new ArrayList<>();
    private static final Pattern PACKAGE = Pattern.compile("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+");

    static class Game {
        String name, pkg;
        Game(String n, String p) { name=n; pkg=p; }
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        buildUi();
        refreshShizuku();
        loadGames();
        Shizuku.addBinderReceivedListenerSticky(() -> runOnUiThread(this::refreshShizuku));
        Shizuku.addBinderDeadListener(() -> runOnUiThread(() -> status.setText("Shizuku disconnected — open Shizuku and start it again.")));
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        return t;
    }
    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(1); root.setPadding(22,28,22,28); root.setBackgroundColor(BG);
        scroll.addView(root); setContentView(scroll);

        TextView brand = text("RMD  /  GAME BOOSTER", 24, GREEN);
        brand.setTypeface(null, 1); root.addView(brand);
        TextView sub = text("TECNO SPARK 10 PRO  •  ANDROID 13  •  NO ROOT", 11, Color.LTGRAY);
        sub.setPadding(0,6,0,20); root.addView(sub);

        status = text("Checking Shizuku...", 14, Color.WHITE);
        panel(status);
        Button permission = button("CONNECT / REQUEST SHIZUKU");
        permission.setOnClickListener(v -> {
            try {
                if (Shizuku.pingBinder()) {
                    if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) refreshShizuku();
                    else Shizuku.requestPermission(REQUEST_CODE);
                } else status.setText("Start Shizuku first, then tap Connect.");
            } catch (Exception e) { status.setText("Shizuku error: " + e.getMessage()); }
        });
        root.addView(permission);

        TextView heading = text("AVAILABLE GAMES", 17, Color.WHITE);
        heading.setTypeface(null,1); heading.setPadding(0,22,0,8); root.addView(heading);
        selectedInfo = text("Select a game below.", 13, Color.LTGRAY); panel(selectedInfo);
        Button scan = button("RESCAN GAMES");
        scan.setOnClickListener(v -> loadGames()); root.addView(scan);
        gameList = new LinearLayout(this); gameList.setOrientation(1); root.addView(gameList);

        TextView modes = text("GAME MODE", 17, Color.WHITE);
        modes.setTypeface(null,1); modes.setPadding(0,22,0,8); root.addView(modes);
        Button perf = button("ENABLE PERFORMANCE MODE");
        perf.setOnClickListener(v -> setMode("performance")); root.addView(perf);
        Button standard = button("RESTORE STANDARD MODE");
        standard.setOnClickListener(v -> setMode("standard")); root.addView(standard);

        TextView note = text("Note: Android may ignore Game Mode on devices or games that do not support it. This app does not overclock the CPU/GPU, alter ping routes, kill background processes, or promise extra FPS.", 12, Color.LTGRAY);
        note.setPadding(0,20,0,8); root.addView(note);
    }
    private void panel(TextView t) {
        t.setBackgroundColor(PANEL); t.setPadding(14,14,14,14);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,10,0,10); root.addView(t,p);
    }
    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setTextColor(Color.BLACK);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(GREEN));
        b.setAllCaps(false);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,6,0,6);
        b.setLayoutParams(p); return b;
    }
    private void refreshShizuku() {
        try {
            if (!Shizuku.pingBinder()) status.setText("Shizuku is not running. Open Shizuku and start the service.");
            else if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) status.setText("✓ Shizuku connected — permission granted");
            else status.setText("Shizuku is running, but RMD needs permission.");
        } catch (Exception e) { status.setText("Shizuku unavailable: " + e.getMessage()); }
    }
    @Override protected void onActivityResult(int r, int c, Intent d) { super.onActivityResult(r,c,d); refreshShizuku(); }
    private void loadGames() {
        games.clear(); gameList.removeAllViews();
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> apps = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        for (ApplicationInfo ai : apps) {
            if (getPackageName().equals(ai.packageName)) continue;
            Intent launch = pm.getLaunchIntentForPackage(ai.packageName);
            if (launch == null) continue;
            boolean isGame = android.os.Build.VERSION.SDK_INT >= 26 && ai.category == ApplicationInfo.CATEGORY_GAME;
            if (!isGame) continue;
            String name = pm.getApplicationLabel(ai).toString();
            games.add(new Game(name, ai.packageName));
        }
        if (games.isEmpty()) {
            TextView empty = text("No apps identified with Android's GAME category. Some games may not be tagged as games.", 13, Color.LTGRAY);
            gameList.addView(empty);
        }
        for (Game g : games) {
            Button item = button(g.name + "\n" + g.pkg);
            item.setOnClickListener(v -> {
                selectedPackage = g.pkg;
                selectedInfo.setText("Selected: " + g.name + "\n" + g.pkg);
            });
            gameList.addView(item);
        }
    }
    private void setMode(String mode) {
        if (selectedPackage == null) { toast("Select a game first."); return; }
        if (!PACKAGE.matcher(selectedPackage).matches()) { toast("Invalid package name."); return; }
        try {
            if (!Shizuku.pingBinder() || Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                toast("Connect Shizuku and grant permission first."); refreshShizuku(); return;
            }
            String cmd = "cmd game mode " + mode + " " + selectedPackage;
            Process p = Shizuku.newProcess(new String[]{"sh","-c",cmd}, null, null);
            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            StringBuilder out = new StringBuilder(); String line;
            while ((line=reader.readLine()) != null) out.append(line).append("\n");
            int code = p.waitFor();
            toast(code == 0 ? "Command sent: " + mode : "Command may not be supported. Check Android Game Mode.");
            selectedInfo.setText("Selected: " + selectedPackage + "\nLast command: " + cmd +
                (out.length()>0 ? "\n" + out : "\nNo output. Check game mode support on this device."));
        } catch (Exception e) { toast("Failed: " + e.getMessage()); }
    }
    private void toast(String s) { Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }
}
