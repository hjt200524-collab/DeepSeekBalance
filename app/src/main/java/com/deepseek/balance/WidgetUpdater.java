package com.deepseek.balance;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.widget.RemoteViews;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 桌面组件刷新逻辑：查询余额并写入 RemoteViews。
 * 在 BroadcastReceiver 的 goAsync() 线程中调用，避免后台 Service 限制。
 */
public final class WidgetUpdater {

    private WidgetUpdater() {
    }

    public static void update(Context context, int[] ids) {
        Context ctx = context.getApplicationContext();
        String key = Prefs.getApiKey(ctx);
        String total;
        String sub;
        String updated;

        if (TextUtils.isEmpty(key)) {
            total = ctx.getString(R.string.widget_no_key_total);
            sub = ctx.getString(R.string.widget_no_key_sub);
            updated = "";
        } else {
            BalanceClient.Result r = BalanceClient.query(key);
            if (r.error != null) {
                total = ctx.getString(R.string.widget_error_total);
                sub = r.error;
                updated = "";
            } else {
                total = r.totalBalance + " " + r.currency;
                sub = ctx.getString(R.string.widget_sub, r.toppedUpBalance, r.grantedBalance);
                long now = System.currentTimeMillis();
                updated = ctx.getString(R.string.widget_updated,
                        new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(new Date(now)));
                Prefs.saveLast(ctx, total, now);
            }
        }

        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        for (int id : ids) {
            mgr.updateAppWidget(id, buildViews(ctx, total, sub, updated));
        }
    }

    private static RemoteViews buildViews(Context ctx, String total, String sub, String updated) {
        RemoteViews views = new RemoteViews(ctx.getPackageName(), R.layout.widget_balance);
        views.setTextViewText(R.id.widget_total, total);
        views.setTextViewText(R.id.widget_sub, sub);
        views.setTextViewText(R.id.widget_updated, updated);

        Intent open = new Intent(ctx, MainActivity.class);
        PendingIntent openPi = PendingIntent.getActivity(ctx, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_root, openPi);

        Intent refresh = new Intent(ctx, BalanceWidgetProvider.class)
                .setAction(BalanceWidgetProvider.ACTION_REFRESH);
        PendingIntent refreshPi = PendingIntent.getBroadcast(ctx, 0, refresh,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_refresh, refreshPi);

        return views;
    }
}
