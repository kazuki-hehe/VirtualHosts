package com.github.xfalcon.vhosts;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.github.xfalcon.vhosts.util.FileUtils;
import com.github.xfalcon.vhosts.util.HostsUtil;
import com.github.xfalcon.vhosts.util.HttpUtils;
import com.github.xfalcon.vhosts.util.LogUtils;
import com.github.xfalcon.vhosts.vservice.VhostsService;

import java.io.InputStream;
import java.util.regex.Pattern;

public class SettingsActivity extends Activity {

    private static final String TAG = SettingsActivity.class.getSimpleName();
    private static final Pattern URL_PATTERN =
            Pattern.compile("http(s)?://([\\w-]+\\.)+[\\w-]+(/[\\w- ./?%&=]*)?");

    private TextView segLocal;
    private TextView segRemote;
    private LinearLayout localBlock;
    private LinearLayout remoteBlock;
    private TextView localValue;
    private EditText urlInput;
    private TextView downloadBtn;
    private TextView downloadState;

    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(buildUi());
    }

    // ---------------------------------------------------------------- UI

    private View buildUi() {
        FrameLayout container = new FrameLayout(this);
        container.setBackgroundColor(UiKit.BG);
        container.addView(new WatermarkView(this), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout outer = UiKit.column(this);

        outer.addView(buildTopBar());

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        int pad = UiKit.dp(this, 20);
        scroll.setPadding(pad, UiKit.dp(this, 6), pad, UiKit.dp(this, 30));
        LinearLayout content = UiKit.column(this);
        scroll.addView(content,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
        outer.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        content.addView(UiKit.sectionTitle(this, "Hosts 来源"));
        content.addView(buildSourceCard());

        content.addView(section("关于"), topMargin(UiKit.dp(this, 22)));
        content.addView(buildAboutCard());

        container.addView(outer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return container;
    }

    private LinearLayout.LayoutParams topMargin(int px) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = px;
        return p;
    }

    private TextView section(String s) {
        TextView tv = UiKit.sectionTitle(this, s);
        tv.setText(s);
        tv.setLetterSpacing(0.06f);
        return tv;
    }

    private View buildTopBar() {
        LinearLayout bar = UiKit.row(this);
        int padH = UiKit.dp(this, 12);
        bar.setPadding(padH, UiKit.dp(this, 14), UiKit.dp(this, 20), UiKit.dp(this, 8));

        View back = UiKit.icon(this, R.drawable.ic_back, 22);
        LinearLayout backBox = UiKit.row(this);
        backBox.setGravity(Gravity.CENTER);
        int size = UiKit.dp(this, 44);
        backBox.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        backBox.setBackground(UiKit.ripple(UiKit.rounded(0x00000000, UiKit.dp(this, 12)), 0x1FFFFFFF));
        backBox.addView(back);
        backBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        bar.addView(backBox);

        TextView title = UiKit.medium(this, getString(R.string.settings), 18f, UiKit.TEXT);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tp.leftMargin = UiKit.dp(this, 6);
        bar.addView(title, tp);
        return bar;
    }

    private View buildSourceCard() {
        LinearLayout card = UiKit.card(this, 0);
        card.setClipToOutline(true);

        // 分段选择
        LinearLayout seg = UiKit.row(this);
        seg.setBackground(UiKit.rounded(0xFF0E1520, UiKit.dp(this, 14)));
        seg.setPadding(UiKit.dp(this, 4), UiKit.dp(this, 4),
                UiKit.dp(this, 4), UiKit.dp(this, 4));
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mp.setMargins(UiKit.dp(this, 14), UiKit.dp(this, 14),
                UiKit.dp(this, 14), UiKit.dp(this, 4));
        seg.setLayoutParams(mp);

        segLocal = segmentText(getString(R.string.local_file));
        segRemote = segmentText(getString(R.string.net_url));
        seg.addView(segLocal, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        seg.addView(segRemote, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        segLocal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setMode(false);
            }
        });
        segRemote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setMode(true);
            }
        });
        card.addView(seg);

        // 本地文件
        localBlock = UiKit.column(this);
        localBlock.setPadding(UiKit.dp(this, 16), UiKit.dp(this, 10),
                UiKit.dp(this, 16), UiKit.dp(this, 16));
        TextView fileLabel = UiKit.text(this, getString(R.string.selected_file), 11.5f,
                UiKit.TEXT_3, Typeface.NORMAL);
        localBlock.addView(fileLabel);
        localValue = UiKit.medium(this, getString(R.string.no_file), 14f, UiKit.TEXT);
        localValue.setLayoutParams(topMargin(UiKit.dp(this, 4)));
        localBlock.addView(localValue);
        TextView pick = pill(getString(R.string.choose), true);
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pp.topMargin = UiKit.dp(this, 12);
        pick.setLayoutParams(pp);
        pick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickFile();
            }
        });
        localBlock.addView(pick);
        card.addView(localBlock);

        // 远程地址
        remoteBlock = UiKit.column(this);
        remoteBlock.setPadding(UiKit.dp(this, 16), UiKit.dp(this, 10),
                UiKit.dp(this, 16), UiKit.dp(this, 16));
        TextView urlLabel = UiKit.text(this, getString(R.string.remote_hosts), 11.5f,
                UiKit.TEXT_3, Typeface.NORMAL);
        remoteBlock.addView(urlLabel);
        urlInput = editText();
        urlInput.setHint(Consts.DEFAULT_URL);
        urlInput.setSingleLine(true);
        LinearLayout.LayoutParams up = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        up.topMargin = UiKit.dp(this, 6);
        urlInput.setLayoutParams(up);
        remoteBlock.addView(urlInput);

        downloadBtn = pill(getString(R.string.download_apply), true);
        LinearLayout.LayoutParams dp2 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dp2.topMargin = UiKit.dp(this, 12);
        downloadBtn.setLayoutParams(dp2);
        downloadBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                download();
            }
        });
        remoteBlock.addView(downloadBtn);

        downloadState = UiKit.text(this, "", 11.5f, UiKit.TEXT_3, Typeface.NORMAL);
        downloadState.setLayoutParams(topMargin(UiKit.dp(this, 8)));
        remoteBlock.addView(downloadState);
        card.addView(remoteBlock);

        refreshMode();
        return card;
    }

    private TextView segmentText(String label) {
        TextView tv = UiKit.medium(this, label, 13f, UiKit.TEXT_2);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(0, UiKit.dp(this, 9), 0, UiKit.dp(this, 9));
        return tv;
    }

    private View buildAboutCard() {
        LinearLayout card = UiKit.card(this, UiKit.dp(this, 16));

        TextView name = UiKit.medium(this, "Virtual Hosts", 15f, UiKit.TEXT);
        card.addView(name);

        TextView desc = UiKit.text(this, getString(R.string.about_desc), 12.5f,
                UiKit.TEXT_2, Typeface.NORMAL);
        desc.setLayoutParams(topMargin(UiKit.dp(this, 6)));
        card.addView(desc);

        TextView version = UiKit.text(this, getString(R.string.version, versionName())
                + " · " + getString(R.string.license), 11.5f, UiKit.TEXT_3, Typeface.NORMAL);
        version.setLayoutParams(topMargin(UiKit.dp(this, 10)));
        card.addView(version);
        return card;
    }

    private String versionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "3.0.0";
        }
    }

    private EditText editText() {
        EditText et = new EditText(this);
        et.setBackground(UiKit.stroked(0xFF0E1520, UiKit.dp(this, 12), 0xFF222C3A,
                Math.max(1, UiKit.dp(this, 0.8f))));
        et.setTextColor(UiKit.TEXT);
        et.setHintTextColor(UiKit.TEXT_3);
        et.setTextSize(13f);
        et.setPadding(UiKit.dp(this, 14), UiKit.dp(this, 12),
                UiKit.dp(this, 14), UiKit.dp(this, 12));
        et.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        return et;
    }

    private TextView pill(String label, boolean primary) {
        TextView tv = UiKit.medium(this, label, 13f,
                primary ? 0xFF06201E : UiKit.TEXT);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(UiKit.dp(this, 18), UiKit.dp(this, 10),
                UiKit.dp(this, 18), UiKit.dp(this, 10));
        GradientDrawable bg = UiKit.rounded(primary ? UiKit.MINT : UiKit.SURFACE_2,
                UiKit.dp(this, 12));
        tv.setBackground(UiKit.ripple(bg, 0x33FFFFFF));
        return tv;
    }

    // ---------------------------------------------------------------- state

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences sp = Consts.prefs(this);
        String local = sp.getString(Consts.HOSTS_NAME, null);
        localValue.setText(local == null || local.length() == 0
                ? getString(R.string.no_file) : local);
        localValue.setTextColor(local == null ? UiKit.TEXT_3 : UiKit.TEXT);

        urlInput.setText(sp.getString(Consts.HOSTS_URL, Consts.DEFAULT_URL));

        int rules = Consts.ruleCount(this);
        downloadState.setText(rules < 0 ? "" : "当前共 " + rules + " 条规则");
        refreshMode();
    }

    private void refreshMode() {
        boolean net = Consts.prefs(this).getBoolean(Consts.IS_NET, false);
        localBlock.setVisibility(net ? View.GONE : View.VISIBLE);
        remoteBlock.setVisibility(net ? View.VISIBLE : View.GONE);

        segLocal.setBackground(UiKit.rounded(net ? 0x00000000 : UiKit.SURFACE_2,
                UiKit.dp(this, 11)));
        segLocal.setTextColor(net ? UiKit.TEXT_2 : UiKit.TEXT);
        segRemote.setBackground(UiKit.rounded(net ? UiKit.SURFACE_2 : 0x00000000,
                UiKit.dp(this, 11)));
        segRemote.setTextColor(net ? UiKit.TEXT : UiKit.TEXT_2);
    }

    private void setMode(boolean net) {
        Consts.prefs(this).edit().putBoolean(Consts.IS_NET, net).apply();
        refreshMode();
        if (net && !Consts.netFileExists(this)) {
            Toast.makeText(this, "远程 Hosts 还没有下载，点“下载并应用”", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onPause() {
        saveInputs();
        super.onPause();
    }

    private void saveInputs() {
        SharedPreferences.Editor editor = Consts.prefs(this).edit();

        String url = urlInput.getText().toString().trim();
        if (url.length() == 0) url = Consts.DEFAULT_URL;
        if (URL_PATTERN.matcher(url).matches()) {
            editor.putString(Consts.HOSTS_URL, url);
        }
        editor.apply();
    }

    // ---------------------------------------------------------------- actions

    private void pickFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        try {
            startActivityForResult(intent, Consts.SELECT_FILE_CODE);
        } catch (Exception e) {
            Toast.makeText(this, R.string.file_pick_error, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Consts.SELECT_FILE_CODE && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception e) {
                LogUtils.e(TAG, "persist permission failed", e);
            }
            String name = queryName(uri);
            Consts.prefs(this).edit()
                    .putString(Consts.HOSTS_URI, uri.toString())
                    .putString(Consts.HOSTS_NAME, name)
                    .putBoolean(Consts.IS_NET, false)
                    .apply();
            localValue.setText(name);
            localValue.setTextColor(UiKit.TEXT);
            refreshMode();
            countRules(uri);
        }
    }

    private void countRules(final Uri uri) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                int count = -1;
                InputStream in = null;
                try {
                    in = getContentResolver().openInputStream(uri);
                    count = HostsUtil.countRules(in);
                } catch (Exception e) {
                    LogUtils.e(TAG, "count rules failed", e);
                } finally {
                    try {
                        if (in != null) in.close();
                    } catch (Exception ignored) {
                    }
                }
                final int result = count;
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        Consts.prefs(SettingsActivity.this).edit()
                                .putInt(Consts.RULE_COUNT, result).apply();
                        downloadState.setText("当前共 " + Math.max(0, result) + " 条规则");
                    }
                });
            }
        }).start();
    }

    private void download() {
        final String url = urlInput.getText().toString().trim();
        if (!URL_PATTERN.matcher(url).matches()) {
            Toast.makeText(this, R.string.url_invalid, Toast.LENGTH_LONG).show();
            return;
        }
        hideKeyboard();
        downloadBtn.setEnabled(false);
        downloadBtn.setText(R.string.downloading);
        downloadState.setText(R.string.downloading);

        new Thread(new Runnable() {
            @Override
            public void run() {
                String error = null;
                int count = 0;
                try {
                    String content = HttpUtils.get(url);
                    FileUtils.writeFile(openFileOutput(Consts.NET_HOST_FILE, MODE_PRIVATE), content);
                    InputStream in = openFileInput(Consts.NET_HOST_FILE);
                    count = HostsUtil.countRules(in);
                    in.close();
                    Consts.prefs(SettingsActivity.this).edit()
                            .putString(Consts.HOSTS_URL, url)
                            .putBoolean(Consts.IS_NET, true)
                            .putInt(Consts.RULE_COUNT, count)
                            .apply();
                } catch (Exception e) {
                    error = e.getMessage();
                    LogUtils.e(TAG, "download failed", e);
                }
                final String err = error;
                final int total = count;
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        downloadBtn.setEnabled(true);
                        downloadBtn.setText(R.string.download_apply);
                        if (err == null) {
                            downloadState.setText(getString(R.string.down_ok, total));
                            Toast.makeText(SettingsActivity.this,
                                    getString(R.string.down_ok, total), Toast.LENGTH_LONG).show();
                            refreshMode();
                        } else {
                            downloadState.setText(R.string.down_fail);
                            Toast.makeText(SettingsActivity.this, R.string.down_fail,
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
            }
        }).start();
    }

    private void hideKeyboard() {
        View focus = getCurrentFocus();
        if (focus == null) return;
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
    }

    private String queryName(Uri uri) {
        Cursor cursor = null;
        try {
            cursor = getContentResolver().query(uri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) {
                    String value = cursor.getString(index);
                    if (value != null && value.length() > 0) return value;
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
        }
        String last = uri.getLastPathSegment();
        return last == null ? "hosts" : last;
    }
}