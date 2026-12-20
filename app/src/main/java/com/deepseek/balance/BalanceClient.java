package com.deepseek.balance;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * 调用 DeepSeek 开放平台余额接口：
 * GET https://api.deepseek.com/user/balance  (Authorization: Bearer <API Key>)
 */
public final class BalanceClient {

    public static final class Result {
        public boolean available;
        public String currency = "CNY";
        public String totalBalance;
        public String grantedBalance;
        public String toppedUpBalance;
        public String error;
    }

    private static final String ENDPOINT = "https://api.deepseek.com/user/balance";

    private BalanceClient() {
    }

    public static Result query(String apiKey) {
        Result r = new Result();
        HttpURLConnection conn = null;
        try {
            URL url = new URL(ENDPOINT);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);

            int code = conn.getResponseCode();
            InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
            String body = readAll(is);

            if (code == 401 || code == 403) {
                r.error = "API Key 无效或无权限 (" + code + ")";
                return r;
            }
            if (code != 200) {
                r.error = "请求失败 (" + code + ")" + (body != null && body.length() > 0 ? "：" + truncate(body) : "");
                return r;
            }

            JSONObject obj = new JSONObject(body);
            r.available = obj.optBoolean("is_available", false);
            JSONArray infos = obj.optJSONArray("balance_infos");
            if (infos != null && infos.length() > 0) {
                JSONObject info = infos.getJSONObject(0);
                r.currency = info.optString("currency", "CNY");
                r.totalBalance = info.optString("total_balance", "0.00");
                r.grantedBalance = info.optString("granted_balance", "0.00");
                r.toppedUpBalance = info.optString("topped_up_balance", "0.00");
            }
            if (!r.available) {
                r.error = "账户余额不可用（is_available=false）";
            }
        } catch (Exception e) {
            String msg = e.getMessage();
            r.error = (msg != null && msg.length() > 0) ? msg : e.getClass().getSimpleName();
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
        return r;
    }

    private static String readAll(InputStream is) throws Exception {
        if (is == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            char[] buf = new char[4096];
            int n;
            while ((n = br.read(buf)) > 0) {
                sb.append(buf, 0, n);
            }
        }
        return sb.toString();
    }

    private static String truncate(String s) {
        int max = 200;
        return s.length() > max ? s.substring(0, max) + "…" : s;
    }
}
