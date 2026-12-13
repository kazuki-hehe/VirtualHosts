package com.github.xfalcon.vhosts;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import com.github.xfalcon.vhosts.vservice.VhostsService;

/** 一键启停的桌面小组件。 */
public class QuickStartWidget extends AppWidgetProvider {

    public static final String ACTION_QUICK_START_BUTTON = "com.github.xfalcon.ACTION_QUICK_START_BUTTON";

    private static void updateAppWidget(Context context, AppWidgetManager manager, int appWidgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.quick_start_widget);
        Intent intent = new Intent().setAction(ACTION_QUICK_START_BUTTON);
        intent.setClass(context, QuickStartWidget.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | 0x04000000);
        views.setImageViewResource(R.id.imageButton,
                VhostsService.isRunning() ? R.drawable.quick_start_on : R.drawable.quick_start_off);
        views.setOnClickPendingIntent(R.id.imageButton, pendingIntent);
        manager.updateAppWidget(appWidgetId, views);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        for (int id : appWidgetIds) updateAppWidget(context, manager, id);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (ACTION_QUICK_START_BUTTON.equals(action)) {
            if (VhostsService.isRunning()) VhostsService.stopVService(context);
            else VhostsService.startVService(context, 1);
        }
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.quick_start_widget);
        views.setImageViewResource(R.id.imageButton,
                VhostsService.isRunning() ? R.drawable.quick_start_on : R.drawable.quick_start_off);
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        manager.updateAppWidget(new ComponentName(context, QuickStartWidget.class), views);
        super.onReceive(context, intent);
    }
}