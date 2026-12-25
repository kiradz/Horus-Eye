package com.horus.eye;

import android.app.admin.DeviceAdminReceiver;
import android.content.Context;
import android.content.Intent;

/** Ordinary Device Admin receiver; this does not claim Device Owner privileges. */
public class AdminReceiver extends DeviceAdminReceiver {
    @Override
    public CharSequence onDisableRequested(Context context, Intent intent) {
        return Lang.tr(context,
                "تعطيل مشرف Horus-Eye يقلل مستوى الحماية. هل تريد المتابعة؟");
    }

    @Override
    public void onDisabled(Context context, Intent intent) {
        context.getSharedPreferences("guard", Context.MODE_PRIVATE)
                .edit().putBoolean("admin_disabled", true).putLong("admin_disabled_at",
                        System.currentTimeMillis()).apply();
    }

    @Override
    public void onEnabled(Context context, Intent intent) {
        context.getSharedPreferences("guard", Context.MODE_PRIVATE)
                .edit().putBoolean("admin_disabled", false).apply();
    }
}
