package com.horus.eye;

import android.app.AppOpsManager;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.provider.Settings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.List;

public class Scanner {
    static final String GBOARD = "com.google.android.inputmethod.latin";
    private static final List<String> STORES = Arrays.asList(
            "com.android.vending", "com.sec.android.app.samsungapps", "com.huawei.appmarket",
            "com.xiaomi.market", "com.xiaomi.mipicks", "com.oppo.market", "com.heytap.market",
            "com.vivo.appstore", "com.amazon.venezia");

    static final int KEYBOARD = 1, ACCESS = 2, NOTIFY = 3, ADMIN = 4, OVERLAY = 5,
            SMS = 6, DECLARED = 7, FAKE_NAME = 8, SIGNATURE = 9, ERROR = 10;

    public static class Risk {
        final String pkg, text;
        final boolean block;
        final int kind;
        Risk(String pkg, String text, boolean block, int kind) {
            this.pkg = pkg; this.text = text; this.block = block; this.kind = kind;
        }
    }

    public static List<Risk> scan(Context c) {
        List<Risk> out = new ArrayList<Risk>();
        PackageManager pm = c.getPackageManager();
        try {
            String ime = Settings.Secure.getString(c.getContentResolver(), "default_input_method");
            String pkg = ime.split("/")[0];
            boolean genuine = pkg.equals(GBOARD) && (isSystem(pm, pkg)
                    || "com.android.vending".equals(pm.getInstallerPackageName(pkg)));
            if (!genuine) add(out, pm, pkg, "لوحة مفاتيح غير موثوقة", true, KEYBOARD);
        } catch (Exception e) {
            out.add(new Risk(null, "تعذر فحص لوحة المفاتيح", true, KEYBOARD));
        }
        services(c, pm, out, "enabled_accessibility_services", "خدمة إمكانية وصول مفعلة", ACCESS);
        services(c, pm, out, "enabled_notification_listeners", "يقرأ الإشعارات", NOTIFY);

        DevicePolicyManager dpm = (DevicePolicyManager) c.getSystemService(Context.DEVICE_POLICY_SERVICE);
        List<ComponentName> admins = dpm.getActiveAdmins();
        if (admins != null) {
            for (ComponentName a : admins) {
                if (!isSystem(pm, a.getPackageName()) && !a.getPackageName().equals(c.getPackageName()))
                    add(out, pm, a.getPackageName(), "مشرف على الجهاز", true, ADMIN);
            }
        }

        Set<String> declared = declaredAccessibility(pm);
        Set<String> enabled = new HashSet<String>();
        for (Risk r : out) if (r.kind == ACCESS) enabled.add(r.pkg);

        AppOpsManager ops = (AppOpsManager) c.getSystemService(Context.APP_OPS_SERVICE);
        for (PackageInfo p : pm.getInstalledPackages(0)) {
            String n = p.packageName;
            if (n.equals(c.getPackageName()) || n.equals(GuardVpn.BANK) || isSystem(pm, n)) continue;
            boolean external = isExternal(pm, n);

            boolean overlay = false;
            try {
                overlay = ops.checkOpNoThrow("android:system_alert_window", p.applicationInfo.uid, n)
                        == AppOpsManager.MODE_ALLOWED;
            } catch (Exception ignored) { }
            if (overlay) add(out, pm, n, "يظهر فوق التطبيقات" + (external ? " (من خارج المتجر)" : ""),
                    external, OVERLAY);

            if (pm.checkPermission("android.permission.RECEIVE_SMS", n) == PackageManager.PERMISSION_GRANTED
                    || pm.checkPermission("android.permission.READ_SMS", n) == PackageManager.PERMISSION_GRANTED)
                add(out, pm, n, "يقرأ الرسائل النصية" + (external ? " (من خارج المتجر)" : ""),
                        external, SMS);

            if (declared.contains(n) && !enabled.contains(n))
                add(out, pm, n, "يحتوي خدمة إمكانية وصول غير مفعلة", false, DECLARED);

            String label = label(pm, n);
            if (NameCheck.imitatesBank(label))
                add(out, pm, n, "ينتحل اسم بريدي موب أو بريد الجزائر", true, FAKE_NAME);
            else if (external && (NameCheck.imitatesSystem(label) || NameCheck.mixedLetters(label)))
                add(out, pm, n, "اسم مخادع يشبه تطبيقات النظام", true, FAKE_NAME);
        }

        // استثناء الموثوقين بتوقيع مطابق (ما عدا لوحة المفاتيح)
        Set<String> trusted = Trust.valid(c);
        for (int i = out.size() - 1; i >= 0; i--) {
            Risk r = out.get(i);
            if (r.pkg != null && trusted.contains(r.pkg) && r.kind != KEYBOARD)
                out.remove(i);
        }
        for (String pkg : Trust.white(c))
            if (!pkg.equals(GuardVpn.BANK) && installed(pm, pkg) && Trust.changed(c, pkg))
                add(out, pm, pkg, "تغير توقيع تطبيق موثوق!", true, SIGNATURE);
        checkBank(c, pm, out);
        return out;
    }

    // نثبت توقيع البنك أول مرة إن جاء من متجر Play، ثم نمنع أي تغيير
    private static void checkBank(Context c, PackageManager pm, List<Risk> out) {
        if (!installed(pm, GuardVpn.BANK)) return;
        String now = Trust.signature(c, GuardVpn.BANK);
        String saved = Trust.prefs(c).getString("banksig", null);
        if (now == null) {
            add(out, pm, GuardVpn.BANK, "تعذر التحقق من التوقيع", true, SIGNATURE);
        } else if (saved != null) {
            if (!saved.equals(now))
                add(out, pm, GuardVpn.BANK, "تغير توقيع بريدي موب! قد يكون نسخة مزيفة", true, SIGNATURE);
        } else if ("com.android.vending".equals(pm.getInstallerPackageName(GuardVpn.BANK))) {
            Trust.prefs(c).edit().putString("banksig", now).commit();
        } else {
            add(out, pm, GuardVpn.BANK, "لم يُثبَّت من متجر Play", true, SIGNATURE);
        }
    }

    // فحص خفيف لإنذار الخلفية
    static boolean untrustedAccessibility(Context c) {
        List<Risk> found = new ArrayList<Risk>();
        services(c, c.getPackageManager(), found, "enabled_accessibility_services", "", ACCESS);
        Set<String> trusted = Trust.valid(c);
        for (Risk r : found)
            if (r.kind == ACCESS && !trusted.contains(r.pkg)) return true;
        return false;
    }

    static String explain(Context context, int kind) {
        switch (kind) {
            case KEYBOARD: return Lang.tr(context, "لوحة المفاتيح ترى كل ما تكتبه، ومنه كلمة سر البنك. استعمل Gboard.");
            case ACCESS: return Lang.tr(context, "يستطيع قراءة الشاشة والضغط على الأزرار نيابة عنك. هذه أخطر صلاحية.");
            case NOTIFY: return Lang.tr(context, "يستطيع قراءة رموز التأكيد التي تصلك في الإشعارات.");
            case ADMIN: return Lang.tr(context, "يملك صلاحيات إدارية ويصعب حذفه. ألغ الإشراف أولا ثم احذفه.");
            case OVERLAY: return Lang.tr(context, "يستطيع عرض شاشة دخول مزيفة فوق بريدي موب لسرقة كلمة السر.");
            case SMS: return Lang.tr(context, "يستطيع قراءة رسائل التأكيد البنكية.");
            case DECLARED: return Lang.tr(context, "لم تفعّلها بعد. إن طلب منك تفعيلها فلا توافق ما لم تكن واثقا منه تماما.");
            case FAKE_NAME: return Lang.tr(context, "اسمه يقلد اسما رسميا لخداعك. احذفه إن لم تكن متأكدا من مصدره.");
            case SIGNATURE: return Lang.tr(context, "التوقيع أو مصدر التثبيت لا يطابق المتوقع. احذف التطبيق وثبّته من متجر Play. لا تضفه إلى الموثوقة إلا إن كنت متأكدا من مصدره.");
            default: return Lang.tr(context, "تعذر إكمال الفحص.");
        }
    }

    // صفحة الإعداد المناسبة لنوع الخطر
    static String settingsAction(int kind) {
        switch (kind) {
            case KEYBOARD: return "android.settings.INPUT_METHOD_SETTINGS";
            case ACCESS: return "android.settings.ACCESSIBILITY_SETTINGS";
            case NOTIFY: return "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS";
            case ADMIN: return "android.settings.SECURITY_SETTINGS";
            default: return "android.settings.APPLICATION_DETAILS_SETTINGS";
        }
    }

    private static Set<String> declaredAccessibility(PackageManager pm) {
        Set<String> out = new HashSet<String>();
        for (ResolveInfo r : pm.queryIntentServices(
                new Intent("android.accessibilityservice.AccessibilityService"), 0))
            if (r.serviceInfo != null) out.add(r.serviceInfo.packageName);
        return out;
    }

    // أي مصدر ليس متجرا معروفا (ملف APK، متصفح، تيليغرام، adb...)
    private static boolean isExternal(PackageManager pm, String pkg) {
        try {
            String from = pm.getInstallerPackageName(pkg);
            return from == null || !STORES.contains(from);
        } catch (Exception e) {
            return true;
        }
    }

    private static boolean installed(PackageManager pm, String pkg) {
        try {
            pm.getApplicationInfo(pkg, 0);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    static boolean blocked(List<Risk> list) {
        for (Risk r : list) if (r.block) return true;
        return false;
    }

    private static void services(Context c, PackageManager pm, List<Risk> out, String key,
            String label, int kind) {
        try {
            String value = Settings.Secure.getString(c.getContentResolver(), key);
            if (value == null) return;
            Set<String> seen = new HashSet<String>();
            for (String s : value.split(":")) {
                String pkg = s.split("/")[0];
                if (pkg.length() > 0 && !pkg.equals(c.getPackageName()) && !isSystem(pm, pkg)
                        && seen.add(pkg))
                    add(out, pm, pkg, label, true, kind);
            }
        } catch (Exception e) {
            out.add(new Risk(null, "تعذر الفحص: " + label, false, ERROR));
        }
    }

    private static boolean isSystem(PackageManager pm, String pkg) {
        try {
            return (pm.getApplicationInfo(pkg, 0).flags & ApplicationInfo.FLAG_SYSTEM) != 0;
        } catch (Exception e) {
            return false;
        }
    }

    private static String label(PackageManager pm, String pkg) {
        try {
            return pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
        } catch (Exception e) {
            return pkg;
        }
    }

    private static void add(List<Risk> out, PackageManager pm, String pkg, String why,
            boolean block, int kind) {
        out.add(new Risk(pkg, label(pm, pkg) + "\n" + why, block, kind));
    }
}
