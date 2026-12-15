package com.github.xfalcon.vhosts;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.regex.Pattern;

/**
 * 偏好键、内置规则与公共小工具。
 *
 * <p>本版取消了「选择 hosts 文件 / 远程订阅」，改为内置一份规则模板：
 * 模板里每行是 {@code [手填ip] 域名}，用户在界面上填一个 IP，
 * 启动时把占位符整体替换成该 IP，再交给 {@code DnsChange} 解析。
 */
public final class Consts {

    public static final String PREFS = "vh_settings";

    /** 用户填写的目标 IP。 */
    public static final String TARGET_IP = "TARGET_IP";
    public static final String RECONNECT_ON_REBOOT = "RECONNECT_ON_REBOOT";
    public static final String RULE_COUNT = "RULE_COUNT";
    /** 当前生效的规则策略：0 = Zwift，1 = Companion。 */
    public static final String RULE_PROFILE = "RULE_PROFILE";

    /** 内置规则模板里的占位符。 */
    public static final String IP_PLACEHOLDER = "[手填ip]";

    public static final int PROFILE_ZWIFT = 0;
    public static final int PROFILE_COMPANION = 1;

    /** Zwift 规则：客户端主站、登录与资源分发。 */
    public static final String[] ZWIFT_DOMAINS = {
            "us-or-rly101.zwift.com",
            "secure.zwift.com",
            "cdn.zwift.com"
    };

    /** Companion（伙伴）策略：只接管主站与登录，资源仍走官方。 */
    public static final String[] COMPANION_DOMAINS = {
            "us-or-rly101.zwift.com",
            "secure.zwift.com"
    };

    /** 默认策略的域名，保留给旧调用。 */
    public static final String[] DOMAINS = ZWIFT_DOMAINS;

    public static final int VPN_REQUEST_CODE = 0x0F;

    /** 上游解析服务器地址，未改动系统 DNS，仅作为 VPN 内部转发目标。 */
    public static final String DEFAULT_DNS = "114.114.114.114";

    private static final Pattern IPV4 = Pattern.compile(
            "^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$");

    private static final Pattern IPV6 = Pattern.compile(
            "^(([0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}"
                    + "|([0-9a-fA-F]{1,4}:){1,7}:"
                    + "|:((:[0-9a-fA-F]{1,4}){1,7}|:)"
                    + "|([0-9a-fA-F]{1,4}:){1,6}:[0-9a-fA-F]{1,4}"
                    + "|([0-9a-fA-F]{1,4}:){1,5}(:[0-9a-fA-F]{1,4}){1,2}"
                    + "|([0-9a-fA-F]{1,4}:){1,4}(:[0-9a-fA-F]{1,4}){1,3}"
                    + "|([0-9a-fA-F]{1,4}:){1,3}(:[0-9a-fA-F]{1,4}){1,4}"
                    + "|([0-9a-fA-F]{1,4}:){1,2}(:[0-9a-fA-F]{1,4}){1,5}"
                    + "|[0-9a-fA-F]{1,4}:((:[0-9a-fA-F]{1,4}){1,6})"
                    + "|:((:[0-9a-fA-F]{1,4}){1,7}|:))$");

    private Consts() {
    }

    public static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** 当前填写的目标 IP，未填返回空串。 */
    public static String targetIp(Context context) {
        String ip = prefs(context).getString(TARGET_IP, "");
        return ip == null ? "" : ip.trim();
    }

    public static void setTargetIp(Context context, String ip) {
        prefs(context).edit().putString(TARGET_IP, ip == null ? "" : ip.trim()).apply();
    }

    public static boolean isValidIp(String ip) {
        if (ip == null) return false;
        String value = ip.trim();
        if (value.length() == 0 || value.length() > 45) return false;
        return IPV4.matcher(value).matches() || IPV6.matcher(value).matches();
    }

    public static boolean hasUsableHosts(Context context) {
        return isValidIp(targetIp(context));
    }

    /** 当前选择的规则策略。 */
    public static int profile(Context context) {
        return prefs(context).getInt(RULE_PROFILE, PROFILE_ZWIFT) == PROFILE_COMPANION
                ? PROFILE_COMPANION : PROFILE_ZWIFT;
    }

    public static void setProfile(Context context, int profile) {
        prefs(context).edit()
                .putInt(RULE_PROFILE, profile == PROFILE_COMPANION ? PROFILE_COMPANION : PROFILE_ZWIFT)
                .apply();
    }

    /** 当前策略实际生效的域名列表。 */
    public static String[] domains(Context context) {
        return profile(context) == PROFILE_COMPANION ? COMPANION_DOMAINS : ZWIFT_DOMAINS;
    }

    /** 内置规则条数；启动解析后会用真实解析结果覆盖。 */
    public static int ruleCount(Context context) {
        int value = prefs(context).getInt(RULE_COUNT, -1);
        return value < 0 ? domains(context).length : value;
    }

    public static void setRuleCount(Context context, int count) {
        prefs(context).edit().putInt(RULE_COUNT, count).apply();
    }

    /**
     * 用当前 IP 替换模板占位符，生成真正交给解析器的 hosts 文本。
     * IP 未填或不合法时返回空串。
     */
    public static String buildHosts(Context context) {
        String ip = targetIp(context);
        if (!isValidIp(ip)) return "";
        StringBuilder sb = new StringBuilder();
        sb.append("# Virtual Hosts 3.5 · 内置规则\n");
        for (String domain : domains(context)) {
            sb.append(ip).append(' ').append(domain).append('\n');
        }
        return sb.toString();
    }

    /** 模板原样文本（未替换），用于界面展示。 */
    public static String templateText(Context context) {
        StringBuilder sb = new StringBuilder();
        for (String domain : domains(context)) {
            sb.append(IP_PLACEHOLDER).append(' ').append(domain).append('\n');
        }
        return sb.toString();
    }
}
