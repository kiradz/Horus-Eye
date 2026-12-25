package com.horus.eye;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class Boot extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        if (c.getSharedPreferences("guard", Context.MODE_PRIVATE).getBoolean("lockbank", false)
                || c.getSharedPreferences("guard", 0).getBoolean("alarm", false))
            c.startForegroundService(new Intent(c, BankWatch.class));
    }
}
