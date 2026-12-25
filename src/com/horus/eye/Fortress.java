package com.horus.eye;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import rikka.shizuku.Shizuku;

public class Fortress {
    static final String NO_ADB = "no_debugging_features";

    static DevicePolicyManager dpm(Context c) {
        return (DevicePolicyManager) c.getSystemService(Context.DEVICE_POLICY_SERVICE);
    }

    static ComponentName admin(Context c) {
        return new ComponentName(c, AdminReceiver.class);
    }

    static boolean isOwner(Context c) {
        return dpm(c).isDeviceOwnerApp(c.getPackageName());
    }

    static boolean isAdminActive(Context c) {
        return dpm(c).isAdminActive(admin(c));
    }

    static boolean shellReady() {
        try {
            return Shizuku.pingBinder()
                    && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable e) {
            return false;
        }
    }

    // نفس طريقة ByteHunter
    static String run(String... cmd) {
        try {
            Method m = Shizuku.class.getDeclaredMethod("newProcess",
                    String[].class, String[].class, String.class);
            m.setAccessible(true);
            Process p = (Process) m.invoke(null, cmd, null, null);
            String out = read(p.getInputStream()) + read(p.getErrorStream());
            p.waitFor();
            p.destroy();
            return out.trim();
        } catch (Exception e) {
            return e.toString();
        }
    }

    private static String read(InputStream in) throws java.io.IOException {
        StringBuilder s = new StringBuilder();
        byte[] b = new byte[4096];
        int n;
        while ((n = in.read(b)) > 0) s.append(new String(b, 0, n, "UTF-8"));
        return s.toString();
    }

    static void protect(Context c) {
        DevicePolicyManager d = dpm(c);
        d.setUninstallBlocked(admin(c), c.getPackageName(), true);
        List<String> self = new ArrayList<String>();
        self.add(c.getPackageName());
        userControl(c, self);
        // تُسمح فقط خدمات النظام والتطبيقات الموثوقة
        d.setPermittedAccessibilityServices(admin(c), new ArrayList<String>(
                Trust.valid(c)));
    }

    static void release(Context c) {
        DevicePolicyManager d = dpm(c);
        d.clearUserRestriction(admin(c), NO_ADB);
        d.setUninstallBlocked(admin(c), c.getPackageName(), false);
        userControl(c, new ArrayList<String>());
        d.setPermittedAccessibilityServices(admin(c), null);
        d.clearDeviceOwnerApp(c.getPackageName());
    }

    // منع الإيقاف الإجباري ومسح البيانات (أندرويد 11+)
    private static void userControl(Context c, List<String> list) {
        try {
            DevicePolicyManager.class.getMethod("setUserControlDisabledPackages",
                    ComponentName.class, List.class).invoke(dpm(c), admin(c), list);
        } catch (Exception ignored) { }
    }
}
