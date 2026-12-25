package com.horus.eye;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;

public class BankWatch extends Service {
    private final Handler handler = new Handler();
    private long since = System.currentTimeMillis();

    private final Runnable loop = new Runnable() {
        public void run() {
            long now = System.currentTimeMillis();
            UsageStatsManager usage = (UsageStatsManager) getSystemService(USAGE_STATS_SERVICE);
            UsageEvents events = usage.queryEvents(since, now);
            UsageEvents.Event e = new UsageEvents.Event();
            String top = null;
            while (events != null && events.hasNextEvent()) {
                events.getNextEvent(e);
                // 1 = انتقل التطبيق إلى الواجهة
                if (e.getEventType() == 1) {
                    top = e.getPackageName();
                    since = e.getTimeStamp() + 1;
                }
            }
            if (prefs().getBoolean("lockbank", false) && GuardVpn.BANK.equals(top) && !GuardVpn.running) {
                startActivity(new Intent(BankWatch.this, MainActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP));
            }
            if (prefs().getBoolean("alarm", false)) watchThreats();
            handler.postDelayed(this, 400);
        }
    };

    private boolean lastAdb = false, lastAccess = false;
    private int tick = 0;
    private boolean checking = false, destroyed = false;

    private android.content.SharedPreferences prefs() {
        return getSharedPreferences("guard", MODE_PRIVATE);
    }

    // الإنذار عند انتقال الحالة من مغلق إلى مفتوح
    private void watchThreats() {
        boolean quiet = System.currentTimeMillis() < prefs().getLong("quietUntil", 0);
        boolean adb = android.provider.Settings.Global.getInt(getContentResolver(), "adb_enabled", 0) == 1
                || android.provider.Settings.Global.getInt(getContentResolver(), "adb_wifi_enabled", 0) == 1;
        if (adb && !lastAdb && !quiet) alarm(Lang.tr(BankWatch.this, "تم تشغيل ADB!"));
        lastAdb = adb;
        if (tick++ % 10 != 0) return;
        if (checking) return;
        checking = true;
        // الفحص في خيط جانبي حتى لا تتجمد الواجهة
        new Thread(new Runnable() {
            public void run() {
                boolean found = false;
                try {
                    found = Scanner.untrustedAccessibility(BankWatch.this);
                } catch (Exception ignored) { }
                final boolean access = found;
                handler.post(new Runnable() {
                    public void run() {
                        checking = false;
                        if (destroyed) return;
                        if (access && !lastAccess) alarm(Lang.tr(BankWatch.this, "تطبيق غير موثوق فعّل إمكانية الوصول!"));
                        lastAccess = access;
                    }
                });
            }
        }).start();
    }

    private void alarm(String why) {
        NotificationManager n = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        n.createNotificationChannel(new NotificationChannel("alarm", Lang.tr(BankWatch.this, "إنذار"),
                NotificationManager.IMPORTANCE_HIGH));
        n.notify(3, new Notification.Builder(this, "alarm")
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("⚠️ Horus-Eye").setContentText(why)
                .setContentIntent(android.app.PendingIntent.getActivity(this, 3,
                        new Intent(this, MainActivity.class), 0x04000000))
                .build());
        final android.media.Ringtone ring = android.media.RingtoneManager.getRingtone(this,
                android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM));
        if (ring != null) {
            ring.play();
            handler.postDelayed(new Runnable() {
                public void run() { ring.stop(); }
            }, 8000);
        }
        ((android.os.Vibrator) getSystemService(VIBRATOR_SERVICE)).vibrate(2000);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int id) {
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(
                new NotificationChannel("watch", Lang.tr(BankWatch.this, "المراقبة"), NotificationManager.IMPORTANCE_LOW));
        startForeground(2, new Notification.Builder(this, "watch")
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .setContentTitle("Horus-Eye")
                .setContentText(Lang.tr(BankWatch.this, "المراقبة مفعلة"))
                .build());
        handler.removeCallbacks(loop);
        handler.post(loop);
        if (!prefs().getBoolean("lockbank", false) && !prefs().getBoolean("alarm", false)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        handler.removeCallbacks(loop);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
