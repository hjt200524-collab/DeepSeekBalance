package com.deepseek.balance;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * 本机存储：API Key 与最近一次查询结果。
 * 数据仅保存在应用私有目录（SharedPreferences，MODE_PRIVATE），不上传本应用之外的任何服务器。
 */
public final class Prefs {

    private static final String NAME = "ds_balance";
    private static final String KEY_API = "api_key";
    private static final String KEY_TOTAL = "last_total";
    private static final String KEY_UPDATED = "last_updated";

    private Prefs() {
    }

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    public static void saveApiKey(Context c, String key) {
        sp(c).edit().putString(KEY_API, key).apply();
    }

    public static String getApiKey(Context c) {
        return sp(c).getString(KEY_API, "");
    }

    public static void clearApiKey(Context c) {
        sp(c).edit().remove(KEY_API).remove(KEY_TOTAL).remove(KEY_UPDATED).apply();
    }

    public static void saveLast(Context c, String total, long time) {
        sp(c).edit().putString(KEY_TOTAL, total).putLong(KEY_UPDATED, time).apply();
    }

    public static String getLastTotal(Context c) {
        return sp(c).getString(KEY_TOTAL, null);
    }

    public static long getLastUpdated(Context c) {
        return sp(c).getLong(KEY_UPDATED, 0L);
    }
}
