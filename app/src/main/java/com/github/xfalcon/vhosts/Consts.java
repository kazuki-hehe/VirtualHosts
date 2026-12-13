package com.github.xfalcon.vhosts;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

import java.io.InputStream;

/**
 * 统一存放偏好键与公共小工具，替换原工程的 androidx.preference 默认存储。
 */
public final class Consts {

    public static final String PREFS = "vh_settings";

    public static final String IS_NET = "IS_NET";
    public static final String HOSTS_URL = "HOSTS_URL";
    public static final String HOSTS_URI = "HOST_URI";
    public static final String HOSTS_NAME = "HOSTS_NAME";
    public static final String NET_HOST_FILE = "net_hosts";
    public static final String IPV4_DNS = "IPV4_DNS";
    public static final String IS_CUS_DNS = "IS_CUS_DNS";
    public static final String RECONNECT_ON_REBOOT = "RECONNECT_ON_REBOOT";
    public static final String RULE_COUNT = "RULE_COUNT";

    public static final String DEFAULT_URL = "https://raw.githubusercontent.com/x-falcon/tools/master/hosts";
    public static final String DEFAULT_DNS = "114.114.114.114";

    public static final int VPN_REQUEST_CODE = 0x0F;
    public static final int SELECT_FILE_CODE = 0x05;

    private Consts() {
    }

    public static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** 当前真正生效的 DNS 地址。 */
    public static String dns(Context context) {
        SharedPreferences sp = prefs(context);
        if (sp.getBoolean(IS_CUS_DNS, false)) {
            String value = sp.getString(IPV4_DNS, DEFAULT_DNS);
            if (value != null && value.trim().length() > 0) return value.trim();
        }
        return DEFAULT_DNS;
    }

    public static String hostsUrl(Context context) {
        String url = prefs(context).getString(HOSTS_URL, DEFAULT_URL);
        return (url == null || url.trim().length() == 0) ? DEFAULT_URL : url.trim();
    }

    public static int ruleCount(Context context) {
        return prefs(context).getInt(RULE_COUNT, -1);
    }

    /** 本地文件是否还能读到（权限可能被系统回收）。 */
    public static boolean localFileReadable(Context context) {
        String uri = prefs(context).getString(HOSTS_URI, null);
        if (uri == null) return false;
        try {
            InputStream in = context.getContentResolver().openInputStream(Uri.parse(uri));
            if (in == null) return false;
            in.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean netFileExists(Context context) {
        try {
            context.openFileInput(NET_HOST_FILE).close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean hasUsableHosts(Context context) {
        return prefs(context).getBoolean(IS_NET, false)
                ? netFileExists(context)
                : localFileReadable(context);
    }

    public static String sourceName(Context context) {
        SharedPreferences sp = prefs(context);
        if (sp.getBoolean(IS_NET, false)) {
            String url = hostsUrl(context);
            int cut = url.lastIndexOf('/');
            String tail = cut >= 0 ? url.substring(cut + 1) : url;
            return tail.length() == 0 ? url : tail;
        }
        String name = sp.getString(HOSTS_NAME, null);
        return name == null ? "" : name;
    }
}