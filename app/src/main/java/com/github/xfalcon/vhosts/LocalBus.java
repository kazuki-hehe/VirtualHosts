package com.github.xfalcon.vhosts;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 进程内事件总线，替代 androidx.localbroadcastmanager。
 */
public final class LocalBus {

    public interface Listener {
        void onVpnStateChanged(boolean running);
    }

    private static final CopyOnWriteArrayList<Listener> LISTENERS = new CopyOnWriteArrayList<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private LocalBus() {
    }

    public static void add(Listener listener) {
        if (listener != null && !LISTENERS.contains(listener)) LISTENERS.add(listener);
    }

    public static void remove(Listener listener) {
        LISTENERS.remove(listener);
    }

    public static void post(final boolean running) {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                for (Listener l : LISTENERS) {
                    try {
                        l.onVpnStateChanged(running);
                    } catch (Exception ignored) {
                    }
                }
            }
        });
    }
}