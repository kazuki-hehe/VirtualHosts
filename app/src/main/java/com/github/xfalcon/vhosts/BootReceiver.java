package com.github.xfalcon.vhosts;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.github.xfalcon.vhosts.vservice.VhostsService;

/** 开机自启开关的存储与触发。 */
public class BootReceiver extends BroadcastReceiver {

    public static void setEnabled(Context context, boolean enabled) {
        Consts.prefs(context).edit().putBoolean(Consts.RECONNECT_ON_REBOOT, enabled).apply();
    }

    public static boolean getEnabled(Context context) {
        return Consts.prefs(context).getBoolean(Consts.RECONNECT_ON_REBOOT, false);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (getEnabled(context) && !VhostsService.isRunning()) {
            VhostsService.startVService(context, 2);
        }
    }
}