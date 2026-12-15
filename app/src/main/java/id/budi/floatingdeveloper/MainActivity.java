package id.budi.floatingdeveloper;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(8, 13, 25);
    private final int card = Color.rgb(18, 27, 45);
    private final int mint = Color.rgb(84, 230, 208);
    private final int purple = Color.rgb(161, 138, 255);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(bg);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(34), dp(20), dp(24));
        scroll.addView(root);

        TextView title = text("FLOATING DEVELOPER", 25, mint, true);
        root.addView(title);
        TextView subtitle = text("GAMING TOOLBOX  •  ANDROID 10+", 12, Color.LTGRAY, false);
        LinearLayout.LayoutParams sp = params(-2, -2); sp.topMargin = dp(6);
        root.addView(subtitle, sp);

        LinearLayout info = panel();
        addLabel(info, "PERANGKAT");
        addText(info, "Redmi 9C • Android " + Build.VERSION.RELEASE);
        addText(info, "Model: " + Build.MODEL);
        addText(info, "SDK: " + Build.VERSION.SDK_INT);
        root.addView(info, topMargin());

        LinearLayout actions = panel();
        addLabel(actions, "PANEL MENGAMBANG");
        addText(actions, "Buka panel kecil di atas aplikasi lain. Izin overlay diperlukan.");
        Button launch = button("AKTIFKAN FLOATING PANEL", mint);
        launch.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivity(i);
                Toast.makeText(this, "Aktifkan izin tampil di atas aplikasi, lalu kembali dan tekan tombol lagi.", Toast.LENGTH_LONG).show();
            } else {
                startService(new Intent(this, FloatingService.class));
                Toast.makeText(this, "Panel mengambang aktif", Toast.LENGTH_SHORT).show();
            }
        });
        actions.addView(launch, topMargin());
        Button stop = button("MATIKAN PANEL", purple);
        stop.setOnClickListener(v -> stopService(new Intent(this, FloatingService.class)));
        actions.addView(stop, topMargin());
        root.addView(actions, topMargin());

        LinearLayout shortcuts = panel();
        addLabel(shortcuts, "PINTASAN PENGEMBANG");
        addButton(shortcuts, "Opsi Pengembang", () -> openSettings(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
        addButton(shortcuts, "Pengaturan Layar", () -> openSettings(Settings.ACTION_DISPLAY_SETTINGS));
        addButton(shortcuts, "Pengaturan Aplikasi", () -> openSettings(Settings.ACTION_APPLICATION_SETTINGS));
        addButton(shortcuts, "Info aplikasi Floating Developer", () -> {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName()));
            startActivity(i);
        });
        root.addView(shortcuts, topMargin());

        TextView note = text("Catatan: fitur tertentu bergantung pada versi MIUI. Aplikasi ini tidak membuka kunci FPS, tidak menambah RAM fisik, dan tidak mengubah pengaturan tersembunyi secara otomatis.", 12, Color.LTGRAY, false);
        LinearLayout.LayoutParams np = params(-1, -2); np.topMargin = dp(18);
        root.addView(note, np);

        setContentView(scroll);
    }

    private void openSettings(String action) {
        try { startActivity(new Intent(action)); }
        catch (Exception e) { Toast.makeText(this, "Halaman pengaturan tidak tersedia pada perangkat ini.", Toast.LENGTH_SHORT).show(); }
    }
    private LinearLayout panel() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(16), dp(16), dp(16), dp(16));
        l.setBackgroundColor(card);
        return l;
    }
    private void addLabel(LinearLayout l, String s) {
        TextView t = text(s, 14, mint, true);
        l.addView(t);
    }
    private void addText(LinearLayout l, String s) {
        TextView t = text(s, 14, Color.WHITE, false);
        LinearLayout.LayoutParams p = params(-1, -2); p.topMargin = dp(8); l.addView(t,p);
    }
    private void addButton(LinearLayout l, String s, Runnable r) {
        Button b = button(s, purple);
        b.setOnClickListener(v -> r.run());
        l.addView(b, topMargin());
    }
    private Button button(String s, int color) {
        Button b = new Button(this);
        b.setText(s); b.setTextColor(bg); b.setTextSize(13); b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
        return b;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private LinearLayout.LayoutParams params(int w, int h) { return new LinearLayout.LayoutParams(w,h); }
    private LinearLayout.LayoutParams topMargin() {
        LinearLayout.LayoutParams p = params(-1,-2); p.topMargin = dp(14); return p;
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
}
