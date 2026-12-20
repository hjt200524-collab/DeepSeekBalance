package com.deepseek.balance;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private static final String API_KEYS_URL = "https://platform.deepseek.com/api_keys";
    private static final String USAGE_URL = "https://platform.deepseek.com/usage";
    private static final String BILIBILI_URL = "https://space.bilibili.com/1006912533";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private EditText keyInput;
    private TextView statusText;
    private TextView totalText;
    private TextView detailText;
    private TextView updatedText;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (hasKey()) {
            showMainScreen();
        } else {
            showSetupScreen();
        }
    }

    private boolean hasKey() {
        return !TextUtils.isEmpty(Prefs.getApiKey(this));
    }

    private void showSetupScreen() {
        setContentView(R.layout.activity_setup);
        keyInput = findViewById(R.id.key_input);
        String saved = Prefs.getApiKey(this);
        if (!TextUtils.isEmpty(saved)) {
            keyInput.setText(saved);
            keyInput.setSelection(saved.length());
        }

        findViewById(R.id.open_api_button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(API_KEYS_URL);
            }
        });

        findViewById(R.id.query_button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String key = keyInput.getText().toString().trim();
                if (TextUtils.isEmpty(key)) {
                    Toast.makeText(MainActivity.this, R.string.enter_key, Toast.LENGTH_SHORT).show();
                    return;
                }
                Prefs.saveApiKey(MainActivity.this, key);
                showMainScreen();
            }
        });
    }

    private void showMainScreen() {
        setContentView(R.layout.activity_main);
        statusText = findViewById(R.id.status_text);
        totalText = findViewById(R.id.total_text);
        detailText = findViewById(R.id.detail_text);
        updatedText = findViewById(R.id.updated_text);
        progressBar = findViewById(R.id.progress);

        findViewById(R.id.settings_button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSettingsDialog();
            }
        });

        findViewById(R.id.usage_button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(USAGE_URL);
            }
        });

        queryBalance();
    }

    private void showSettingsDialog() {
        final String[] items = new String[]{
                getString(R.string.settings_item_notes),
                getString(R.string.settings_item_reset)
        };
        new AlertDialog.Builder(this)
                .setTitle(R.string.settings_dialog_title)
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            showNotesDialog();
                        } else {
                            showResetKeyDialog();
                        }
                    }
                })
                .setNegativeButton(R.string.close, null)
                .show();
    }

    private void showNotesDialog() {
        View content = getLayoutInflater().inflate(R.layout.dialog_notes, null);
        content.findViewById(R.id.bilibili_button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(BILIBILI_URL);
            }
        });
        new AlertDialog.Builder(this)
                .setTitle(R.string.notes_title)
                .setView(content)
                .setNegativeButton(R.string.close, null)
                .show();
    }

    private void showResetKeyDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.reset_key_title)
                .setMessage(R.string.reset_key_message)
                .setPositiveButton(R.string.confirm, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Prefs.clearApiKey(MainActivity.this);
                        showSetupScreen();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void openUrl(String url) {
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        try {
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, R.string.no_browser, Toast.LENGTH_SHORT).show();
        }
    }

    private void queryBalance() {
        final String key = Prefs.getApiKey(this);
        if (TextUtils.isEmpty(key)) {
            showSetupScreen();
            return;
        }
        progressBar.setVisibility(View.VISIBLE);
        statusText.setText(R.string.querying);
        executor.execute(new Runnable() {
            @Override
            public void run() {
                final BalanceClient.Result r = BalanceClient.query(key);
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        progressBar.setVisibility(View.GONE);
                        render(r);
                    }
                });
            }
        });
    }

    private void render(BalanceClient.Result r) {
        if (r.error != null) {
            statusText.setText(getString(R.string.error_prefix, r.error));
            totalText.setText("—");
            detailText.setText("");
            updatedText.setText("");
            return;
        }
        statusText.setText(getString(R.string.available_prefix, r.currency));
        totalText.setText(r.totalBalance + " " + r.currency);
        detailText.setText(getString(R.string.detail_format, r.toppedUpBalance, r.grantedBalance));
        updatedText.setText(getString(R.string.updated_format, now()));
        Prefs.saveLast(this, r.totalBalance + " " + r.currency, System.currentTimeMillis());
    }

    private String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
