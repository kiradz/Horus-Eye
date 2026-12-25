package com.horus.eye;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.net.VpnService;
import android.os.Handler;
import android.os.ParcelFileDescriptor;

public class GuardVpn extends VpnService {
    static final String BANK = "ru.bpc.mobilebank.bpc";
    static volatile boolean running = false;
    private ParcelFileDescriptor tun;
    private final Handler handler = new Handler();

    private boolean checking = false;

    // إعادة الفحص أثناء الجلسة، في خيط جانبي
    private final Runnable watch = new Runnable() {
        public void run() {
            if (!running) return;
            if (!checking) {
                checking = true;
                new Thread(new Runnable() {
                    public void run() {
                        boolean found = true;
                        try {
                            found = Scanner.blocked(Scanner.scan(GuardVpn.this));
                        } catch (Exception ignored) {
                        } finally {
                            final boolean danger = found;
                            handler.post(new Runnable() {
                                public void run() {
                                    checking = false;
                                    if (running && danger)
                                        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE))
                                                .notify(1, note(Lang.tr(GuardVpn.this, "⚠️ خطر! أغلق بريدي موب الآن")));
                                }
                            });
                        }
                    }
                }).start();
            }
            handler.postDelayed(this, 10000);
        }
    };

    @Override
    public int onStartCommand(Intent intent, int flags, int id) {
        if (intent == null || "STOP".equals(intent.getAction())) {
            end();
            return START_NOT_STICKY;
        }
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(
                new NotificationChannel("guard", "Horus-Eye", NotificationManager.IMPORTANCE_HIGH));
        startForeground(1, note(Lang.tr(GuardVpn.this, "الجلسة الآمنة مفعلة")));
        if (running) return START_NOT_STICKY;
        try {
            // كل الحزم تدخل النفق ولا تخرج منه، ما عدا البنك
            tun = new Builder().setSession("Horus-Eye")
                    .addAddress("10.1.1.1", 32).addRoute("0.0.0.0", 0)
                    .addAddress("fd00::1", 128).addRoute("::", 0)
                    .addDnsServer("10.1.1.2")
                    .addDisallowedApplication(BANK)
                    .establish();
            running = tun != null;
        } catch (Exception e) {
            running = false;
        }
        if (running) handler.postDelayed(watch, 10000);
        else end();
        return START_NOT_STICKY;
    }

    private Notification note(String text) {
        PendingIntent stop = PendingIntent.getService(this, 0,
                new Intent(this, GuardVpn.class).setAction("STOP"), 0x04000000);
        PendingIntent open = PendingIntent.getActivity(this, 1,
                new Intent(this, MainActivity.class), 0x04000000);
        return new Notification.Builder(this, "guard")
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .setContentTitle("Horus-Eye").setContentText(text)
                .setContentIntent(open).setOngoing(true).setOnlyAlertOnce(false)
                .addAction(android.R.drawable.ic_delete, Lang.tr(GuardVpn.this, "إيقاف"), stop)
                .build();
    }

    private void end() {
        running = false;
        handler.removeCallbacks(watch);
        try {
            if (tun != null) tun.close();
        } catch (Exception ignored) { }
        tun = null;
        stopForeground(true);
        stopSelf();
    }

    @Override
    public void onRevoke() { end(); }

    @Override
    public void onDestroy() {
        end();
        super.onDestroy();
    }
}
