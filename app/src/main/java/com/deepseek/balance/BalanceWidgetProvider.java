package com.deepseek.balance;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BalanceWidgetProvider extends AppWidgetProvider {

    public static final String ACTION_REFRESH = "com.deepseek.balance.action.REFRESH";
    public static final String ACTION_ALARM = "com.deepseek.balance.action.ALARM";

    private static final long INTERVAL_MS = 30L * 60L * 1000L; // 30 分钟
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        scheduleAlarm(context);
        refreshAsync(context, appWidgetIds);
    }

    @Override
    public void onEnabled(Context context) {
        scheduleAlarm(context);
    }

    @Override
    public void onDisabled(Context context) {
        cancelAlarm(context);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent != null ? intent.getAction() : null;
        if (ACTION_REFRESH.equals(action) || ACTION_ALARM.equals(action)) {
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            int[] ids = mgr.getAppWidgetIds(new ComponentName(context, BalanceWidgetProvider.class));
            if (ids != null && ids.length > 0) {
                refreshAsync(context, ids);
            }
        }
    }

    private void refreshAsync(final Context context, final int[] ids) {
        final PendingResult pending = goAsync();
        EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    WidgetUpdater.update(context, ids);
                } finally {
                    pending.finish();
                }
            }
        });
    }

    public static void scheduleAlarm(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) {
            return;
        }
        PendingIntent pi = alarmPendingIntent(context);
        am.setInexactRepeating(AlarmManager.ELAPSED_REALTIME,
                SystemClock.elapsedRealtime() + INTERVAL_MS, INTERVAL_MS, pi);
    }

    public static void cancelAlarm(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) {
            return;
        }
        am.cancel(alarmPendingIntent(context));
    }

    private static PendingIntent alarmPendingIntent(Context context) {
        Intent i = new Intent(context, BalanceWidgetProvider.class).setAction(ACTION_ALARM);
        return PendingIntent.getBroadcast(context, 1, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
