package id.budi.floatingdeveloper;

import android.app.Service;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class FloatingService extends Service {
    private WindowManager wm;
    private View bubble;
    private View panel;
    private WindowManager.LayoutParams bubbleParams;
    private WindowManager.LayoutParams panelParams;
    private final int bg = Color.rgb(8,13,25);
    private final int card = Color.rgb(18,27,45);
    private final int mint = Color.rgb(84,230,208);
    private final int purple = Color.rgb(161,138,255);
    private static final String CHANNEL = "floating_developer_channel";

    @Override public void onCreate() {
        super.onCreate();
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return; }
        createNotification();
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        int type = Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;

        bubble = new TextView(this);
        ((TextView)bubble).setText("DEV");
        ((TextView)bubble).setTextColor(bg);
        ((TextView)bubble).setTextSize(12);
        ((TextView)bubble).setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        ((TextView)bubble).setGravity(Gravity.CENTER);
        bubble.setBackground(roundBg(mint));
        bubbleParams = new WindowManager.LayoutParams(dp(54), dp(54), type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        bubbleParams.gravity = Gravity.TOP | Gravity.START;
        bubbleParams.x = dp(8); bubbleParams.y = dp(180);
        bubble.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY; int startX, startY; long downTime;
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        downX=e.getRawX(); downY=e.getRawY();
                        startX=bubbleParams.x; startY=bubbleParams.y; downTime=System.currentTimeMillis(); return true;
                    case MotionEvent.ACTION_MOVE:
                        bubbleParams.x=startX+(int)(e.getRawX()-downX);
                        bubbleParams.y=startY+(int)(e.getRawY()-downY);
                        try { wm.updateViewLayout(bubble,bubbleParams); } catch(Exception ignored) {}
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (Math.abs(e.getRawX()-downX)<12 && Math.abs(e.getRawY()-downY)<12) togglePanel();
                        return true;
                }
                return false;
            }
        });
        wm.addView(bubble,bubbleParams);
    }

    private void createNotification() {
        NotificationManager nm = (NotificationManager)getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Floating Developer", NotificationManager.IMPORTANCE_LOW));
            Notification n = new Notification.Builder(this, CHANNEL)
                .setContentTitle("Floating Developer aktif")
                .setContentText("Tekan DEV di layar untuk membuka panel")
                .setSmallIcon(android.R.drawable.ic_menu_view).build();
            startForeground(77,n);
        } else {
            Notification n = new Notification.Builder(this)
                .setContentTitle("Floating Developer aktif")
                .setContentText("Panel mengambang berjalan")
                .setSmallIcon(android.R.drawable.ic_menu_view).build();
            startForeground(77,n);
        }
    }

    private void togglePanel() {
        if (panel != null) { removePanel(); return; }
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(14),dp(14),dp(14),dp(14));
        box.setBackground(roundBg(card));
        TextView head = item("FLOATING DEVELOPER  ×", mint, 15, true);
        head.setOnClickListener(v -> removePanel());
        box.addView(head);
        box.addView(item("Gaming quick settings", Color.WHITE, 12, true));
        box.addView(action("Opsi Pengembang", "android.settings.APPLICATION_DEVELOPMENT_SETTINGS"));
        box.addView(action("Pengaturan Layar", "android.settings.DISPLAY_SETTINGS"));
        box.addView(action("Pengaturan Aplikasi", "android.settings.APPLICATION_SETTINGS"));
        box.addView(action("Tutup Panel", "CLOSE_PANEL"));
        panel = box;
        int type = Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
        panelParams = new WindowManager.LayoutParams(dp(250), WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        panelParams.gravity = Gravity.TOP | Gravity.START;
        panelParams.x = Math.max(dp(8), bubbleParams.x - dp(190));
        panelParams.y = bubbleParams.y + dp(62);
        try { wm.addView(panel,panelParams); } catch(Exception e) { panel=null; Toast.makeText(this,"Tidak bisa menampilkan panel.",Toast.LENGTH_SHORT).show(); }
    }

    private View action(String label, String action) {
        TextView t = item(label, Color.WHITE, 13, false);
        t.setPadding(dp(10),dp(12),dp(10),dp(12));
        t.setBackground(roundBg(Color.rgb(31,43,65)));
        t.setOnClickListener(v -> {
            if (action.equals("CLOSE_PANEL")) { removePanel(); return; }
            removePanel();
            try {
                Intent i = new Intent(action);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            } catch(Exception e) { Toast.makeText(this,"Pengaturan tidak tersedia.",Toast.LENGTH_SHORT).show(); }
        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(7);
        t.setLayoutParams(p);
        return t;
    }

    private TextView item(String s, int color, int size, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextColor(color); t.setTextSize(size);
        if (bold) t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        t.setPadding(dp(4),dp(7),dp(4),dp(7)); return t;
    }
    private android.graphics.drawable.GradientDrawable roundBg(int color) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(16)); return d;
    }
    private void removePanel() {
        if (panel != null) { try { wm.removeView(panel); } catch(Exception ignored) {} panel=null; }
    }
    private int dp(int v) { return (int)(v*getResources().getDisplayMetrics().density+0.5f); }
    @Override public int onStartCommand(Intent intent, int flags, int startId) { return START_STICKY; }
    @Override public void onDestroy() {
        removePanel();
        if (bubble != null) { try { wm.removeView(bubble); } catch(Exception ignored) {} bubble=null; }
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}
