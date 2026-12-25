package com.horus.eye;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.Set;

// الثقة مرتبطة بتوقيع التطبيق وليس باسم الحزمة وحده
public class Trust {
    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("guard", Context.MODE_PRIVATE);
    }

    // بصمة SHA-256 لشهادة التوقيع، أو null إن تعذرت قراءتها
    static String signature(Context c, String pkg) {
        try {
            Signature[] all = c.getPackageManager()
                    .getPackageInfo(pkg, PackageManager.GET_SIGNATURES).signatures;
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            for (Signature s : all) md.update(s.toByteArray());
            StringBuilder hex = new StringBuilder();
            for (byte b : md.digest()) hex.append(String.format("%02x", b & 0xff));
            return hex.toString();
        } catch (Exception e) {
            return null;
        }
    }

    static Set<String> white(Context c) {
        return new HashSet<String>(prefs(c).getStringSet("white", new HashSet<String>()));
    }

    // true إن تغير التوقيع عما حُفظ عند منح الثقة
    static boolean changed(Context c, String pkg) {
        String saved = prefs(c).getString("sig_" + pkg, null);
        String now = signature(c, pkg);
        if (saved == null) {
            // ترقية من الإصدار السابق: نثبت التوقيع الحالي أول مرة
            if (now != null && white(c).contains(pkg))
                prefs(c).edit().putString("sig_" + pkg, now).commit();
            return false;
        }
        return !saved.equals(now);
    }

    // التطبيقات الموثوقة التي ما زال توقيعها مطابقا
    static Set<String> valid(Context c) {
        Set<String> out = new HashSet<String>();
        for (String pkg : white(c))
            if (!changed(c, pkg)) out.add(pkg);
        return out;
    }

    static void save(Context c, Set<String> white) {
        SharedPreferences.Editor e = prefs(c).edit();
        for (String old : white(c))
            if (!white.contains(old)) e.remove("sig_" + old);
        for (String pkg : white) {
            String now = signature(c, pkg);
            if (now == null) continue;
            e.putString("sig_" + pkg, now);
            if (pkg.equals(GuardVpn.BANK)) e.putString("banksig", now);
        }
        e.putStringSet("white", white).commit();
    }
}
