package com.github.xfalcon.vhosts.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

/** Hosts 文本统计，只做展示用途，真正解析仍交给 {@code DnsChange}。 */
public final class HostsUtil {

    private HostsUtil() {
    }

    public static int countRules(InputStream in) throws IOException {
        if (in == null) return 0;
        BufferedReader reader = new BufferedReader(new InputStreamReader(in));
        int count = 0;
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.length() > 1000) continue;
            String text = line.trim();
            if (text.length() == 0 || text.startsWith("#")) continue;
            int hash = text.indexOf('#');
            if (hash >= 0) text = text.substring(0, hash).trim();
            String[] parts = text.split("\\s+");
            if (parts.length >= 2) count++;
        }
        reader.close();
        return count;
    }
}