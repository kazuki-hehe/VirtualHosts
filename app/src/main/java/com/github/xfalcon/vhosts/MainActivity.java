package com.github.xfalcon.vhosts;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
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
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.github.xfalcon.vhosts.util.HostsUtil;
import com.github.xfalcon.vhosts.util.LogUtils;
import com.github.xfalcon.vhosts.vservice.VhostsService;

import java.io.InputStream;

public class MainActivity extends Activity implements LocalBus.Listener {

    private static final String TAG = MainActivity.class.getSimpleName();

    private PowerView power;
    private TextView stateTitle;
    private TextView stateDesc;
    private TextView statRules;
    private TextView statMode;
    private TextView localName;
    private TextView localBadge;
    private TextView remoteUrl;
    private TextView remoteBadge;
    private Switch bootSwitch;

    private boolean waitingForVpnStart;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LogUtils.context = getApplicationContext();
        setContentView(buildUi());
        handleShortcutIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleShortcutIntent(intent);
    }

    private void handleShortcutIntent(Intent intent) {
        Uri data = intent == null ? null : intent.getData();
        if (data == null) return;
        String action = data.toString();
        if ("on".equals(action)) {
            if (!VhostsService.isRunning()) requestStart();
            finish();
        } else if ("off".equals(action)) {
            VhostsService.stopVService(this);
            finish();
        }
    }

    // ---------------------------------------------------------------- UI

    private View buildUi() {
        FrameLayout container = new FrameLayout(this);
        container.setBackgroundColor(UiKit.BG);
        container.addView(new WatermarkView(this), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        int pad = UiKit.dp(this, 20);
        scroll.setPadding(pad, UiKit.dp(this, 14), pad, UiKit.dp(this, 28));

        LinearLayout root = UiKit.column(this);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.addView(root);

        root.addView(buildHeader());
        root.addView(buildHero(), topMargin(UiKit.dp(this, 20)));

        root.addView(section("Hosts 源"), topMargin(UiKit.dp(this, 24)));
        root.addView(buildSourceCard(), topMargin(UiKit.dp(this, 0)));

        root.addView(section("运行选项"), topMargin(UiKit.dp(this, 22)));
        root.addView(buildRunCard());

        TextView footer = UiKit.text(this,
                "Virtual Hosts 3.0.0 · GPLv3", 11f, UiKit.TEXT_3, Typeface.NORMAL);
        footer.setGravity(Gravity.CENTER);
        footer.setLayoutParams(topMargin(UiKit.dp(this, 26)));
        root.addView(footer);

        container.addView(scroll, new FrameLayout.LayoutParams(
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
        tv.setTextSize(11.5f);
        return tv;
    }

    private View buildHeader() {
        LinearLayout row = UiKit.row(this);

        LinearLayout titles = UiKit.column(this);
        LinearLayout titleRow = UiKit.row(this);
        TextView title = UiKit.medium(this, "Virtual Hosts", 23f, UiKit.TEXT);
        title.setLetterSpacing(0.01f);
        titleRow.addView(title);

        TextView brand = UiKit.medium(this, "浅墨殇影", 10.5f, 0xFF06201E);
        GradientDrawable brandBg = UiKit.rounded(UiKit.MINT, UiKit.dp(this, 8));
        brand.setBackground(brandBg);
        brand.setPadding(UiKit.dp(this, 7), UiKit.dp(this, 3),
                UiKit.dp(this, 7), UiKit.dp(this, 3));
        LinearLayout.LayoutParams brandP = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        brandP.leftMargin = UiKit.dp(this, 8);
        brand.setLayoutParams(brandP);
        titleRow.addView(brand);
        titles.addView(titleRow);
        TextView tag = UiKit.text(this, getString(R.string.tagline), 12f, UiKit.TEXT_2, Typeface.NORMAL);
        tag.setLayoutParams(topMargin(UiKit.dp(this, 4)));
        titles.addView(tag);
        row.addView(titles, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout gear = new FrameLayout(this);
        int size = UiKit.dp(this, 42);
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(size, size);
        gear.setLayoutParams(gp);
        gear.setBackground(UiKit.ripple(
                UiKit.rounded(UiKit.SURFACE_2, UiKit.dp(this, 14)), 0x22FFFFFF));
        ImageView icon = UiKit.icon(this, R.drawable.ic_tune, 21);
        FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(
                UiKit.dp(this, 21), UiKit.dp(this, 21));
        fp.gravity = Gravity.CENTER;
        gear.addView(icon, fp);
        gear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            }
        });
        row.addView(gear);
        return row;
    }

    private View buildHero() {
        LinearLayout card = UiKit.column(this);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF16273C, 0xFF111B27, 0xFF0D1219});
        bg.setCornerRadius(UiKit.dp(this, 26));
        bg.setStroke(Math.max(1, UiKit.dp(this, 0.8f)), 0xFF22303F);
        card.setBackground(bg);
        card.setPadding(UiKit.dp(this, 18), UiKit.dp(this, 22),
                UiKit.dp(this, 18), UiKit.dp(this, 16));

        power = new PowerView(this);
        LinearLayout powerWrap = UiKit.row(this);
        powerWrap.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(
                UiKit.dp(this, 168), UiKit.dp(this, 168));
        power.setLayoutParams(pp);
        power.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleVpn();
            }
        });
        powerWrap.addView(power);
        card.addView(powerWrap);

        stateTitle = UiKit.medium(this, getString(R.string.state_off), 20f, UiKit.TEXT);
        stateTitle.setGravity(Gravity.CENTER);
        stateTitle.setLayoutParams(topMargin(UiKit.dp(this, 16)));
        card.addView(stateTitle);

        stateDesc = UiKit.text(this, getString(R.string.state_off_desc), 12.5f,
                UiKit.TEXT_2, Typeface.NORMAL);
        stateDesc.setGravity(Gravity.CENTER);
        stateDesc.setLayoutParams(topMargin(UiKit.dp(this, 5)));
        card.addView(stateDesc);

        LinearLayout stats = UiKit.row(this);
        stats.setLayoutParams(topMargin(UiKit.dp(this, 18)));
        statRules = addStat(stats, getString(R.string.stat_rules));
        stats.addView(verticalDivider());
        statMode = addStat(stats, getString(R.string.stat_mode));
        card.addView(stats);
        return card;
    }

    private View verticalDivider() {
        View v = new View(this);
        v.setBackgroundColor(0xFF26313F);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                Math.max(1, UiKit.dp(this, 0.8f)), UiKit.dp(this, 24));
        v.setLayoutParams(p);
        return v;
    }

    private TextView addStat(LinearLayout parent, String label) {
        LinearLayout col = UiKit.column(this);
        col.setGravity(Gravity.CENTER);
        TextView value = UiKit.medium(this, "—", 15f, UiKit.TEXT);
        value.setGravity(Gravity.CENTER);
        TextView name = UiKit.text(this, label, 10.5f, UiKit.TEXT_3, Typeface.NORMAL);
        name.setLetterSpacing(0.08f);
        name.setGravity(Gravity.CENTER);
        name.setLayoutParams(topMargin(UiKit.dp(this, 3)));
        col.addView(value);
        col.addView(name);
        parent.addView(col, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return value;
    }

    private View buildSourceCard() {
        LinearLayout card = UiKit.card(this, 0);
        card.setClipToOutline(true);

        card.addView(sourceRow(R.drawable.ic_file, getString(R.string.pick_file),
                true, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        pickFile();
                    }
                }, new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View v) {
                        startActivity(new Intent(MainActivity.this, SettingsActivity.class));
                        return true;
                    }
                }));

        card.addView(hairLine());

        card.addView(sourceRow(R.drawable.ic_link, getString(R.string.remote_hosts),
                false, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startActivity(new Intent(MainActivity.this, SettingsActivity.class));
                    }
                }, null));
        return card;
    }

    private View hairLine() {
        View v = new View(this);
        v.setBackgroundColor(0xFF1E2734);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, UiKit.dp(this, 0.7f)));
        p.leftMargin = UiKit.dp(this, 66);
        v.setLayoutParams(p);
        return v;
    }

    private View sourceRow(int iconRes, String title, boolean local,
                           View.OnClickListener click, View.OnLongClickListener longClick) {
        LinearLayout row = UiKit.row(this);
        row.setPadding(UiKit.dp(this, 16), UiKit.dp(this, 15),
                UiKit.dp(this, 14), UiKit.dp(this, 15));
        row.setBackground(UiKit.ripple(UiKit.rounded(0x00000000, 0), 0x14FFFFFF));
        row.setClickable(true);
        row.setOnClickListener(click);
        if (longClick != null) {
            row.setLongClickable(true);
            row.setOnLongClickListener(longClick);
        }

        FrameLayout box = new FrameLayout(this);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                UiKit.dp(this, 36), UiKit.dp(this, 36));
        box.setLayoutParams(bp);
        box.setBackground(UiKit.rounded(UiKit.SURFACE_2, UiKit.dp(this, 11)));
        ImageView icon = UiKit.icon(this, iconRes, 18);
        FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(
                UiKit.dp(this, 18), UiKit.dp(this, 18));
        fp.gravity = Gravity.CENTER;
        box.addView(icon, fp);
        row.addView(box);

        LinearLayout texts = UiKit.column(this);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tp.leftMargin = UiKit.dp(this, 14);
        texts.setLayoutParams(tp);

        LinearLayout titleRow = UiKit.row(this);
        TextView name = UiKit.medium(this, title, 14f, UiKit.TEXT);
        titleRow.addView(name);

        TextView badge = UiKit.text(this, "使用中", 10f, UiKit.MINT, Typeface.NORMAL);
        badge.setBackground(UiKit.rounded(0x1F2DD4BF, UiKit.dp(this, 6)));
        badge.setPadding(UiKit.dp(this, 6), UiKit.dp(this, 2),
                UiKit.dp(this, 6), UiKit.dp(this, 2));
        LinearLayout.LayoutParams badgeP = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeP.leftMargin = UiKit.dp(this, 8);
        badge.setLayoutParams(badgeP);
        titleRow.addView(badge);

        TextView sub = UiKit.text(this, "—", 12f, UiKit.TEXT_2, Typeface.NORMAL);
        sub.setSingleLine(true);
        sub.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        sub.setLayoutParams(topMargin(UiKit.dp(this, 3)));

        texts.addView(titleRow);
        texts.addView(sub);
        row.addView(texts);

        ImageView chevron = UiKit.icon(this, R.drawable.ic_chevron, 18);
        row.addView(chevron);

        if (local) {
            localName = sub;
            localBadge = badge;
        } else {
            remoteUrl = sub;
            remoteBadge = badge;
        }
        return row;
    }

    private View buildRunCard() {
        LinearLayout card = UiKit.card(this, 0);
        card.setClipToOutline(true);

        LinearLayout bootRow = UiKit.row(this);
        bootRow.setPadding(UiKit.dp(this, 16), UiKit.dp(this, 12),
                UiKit.dp(this, 16), UiKit.dp(this, 12));
        bootRow.setBackground(UiKit.ripple(UiKit.rounded(0x00000000, 0), 0x14FFFFFF));
        LinearLayout bootTexts = UiKit.column(this);
        bootTexts.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        bootTexts.addView(UiKit.medium(this, getString(R.string.boot), 14f, UiKit.TEXT));
        bootTexts.addView(UiKit.text(this, getString(R.string.boot_hint), 11.5f,
                UiKit.TEXT_2, Typeface.NORMAL));
        bootRow.addView(bootTexts);

        bootSwitch = new Switch(this);
        bootSwitch.setShowText(false);
        bootSwitch.setThumbTintList(android.content.res.ColorStateList.valueOf(UiKit.MINT));
        bootSwitch.setTrackTintList(android.content.res.ColorStateList.valueOf(0x552DD4BF));
        bootSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                BootReceiver.setEnabled(MainActivity.this, isChecked);
            }
        });
        bootRow.addView(bootSwitch);
        bootRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bootSwitch.setChecked(!bootSwitch.isChecked());
            }
        });
        card.addView(bootRow);

        card.addView(hairLine());
        card.addView(simpleRow(getString(R.string.tile), getString(R.string.tile_hint),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Toast.makeText(MainActivity.this,
                                "下拉通知栏 › 编辑快捷开关 › 拖动 Virtual Hosts",
                                Toast.LENGTH_LONG).show();
                    }
                }));
        card.addView(hairLine());
        card.addView(simpleRow(getString(R.string.widget), getString(R.string.widget_hint),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Toast.makeText(MainActivity.this,
                                "长按桌面空白处 › 小部件 › 找到 Virtual Hosts",
                                Toast.LENGTH_LONG).show();
                    }
                }));
        return card;
    }

    private View simpleRow(String title, String hint, View.OnClickListener click) {
        LinearLayout row = UiKit.row(this);
        row.setPadding(UiKit.dp(this, 16), UiKit.dp(this, 13),
                UiKit.dp(this, 14), UiKit.dp(this, 13));
        row.setBackground(UiKit.ripple(UiKit.rounded(0x00000000, 0), 0x14FFFFFF));
        LinearLayout texts = UiKit.column(this);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        texts.addView(UiKit.medium(this, title, 14f, UiKit.TEXT));
        texts.addView(UiKit.text(this, hint, 11.5f, UiKit.TEXT_2, Typeface.NORMAL));
        row.addView(texts);
        row.addView(UiKit.icon(this, R.drawable.ic_chevron, 18));
        row.setOnClickListener(click);
        return row;
    }

    // ---------------------------------------------------------------- state

    @Override
    protected void onResume() {
        super.onResume();
        LocalBus.add(this);
        refresh();
    }

    @Override
    protected void onPause() {
        LocalBus.remove(this);
        super.onPause();
    }

    private void refresh() {
        boolean running = VhostsService.isRunning();
        boolean starting = waitingForVpnStart && !running;
        power.setState(running, starting);

        if (running) {
            stateTitle.setText(R.string.state_on);
            stateDesc.setText(R.string.state_on_desc);
            stateTitle.setTextColor(UiKit.TEXT);
        } else if (starting) {
            stateTitle.setText(R.string.state_busy);
            stateDesc.setText(R.string.state_off_desc);
            stateTitle.setTextColor(UiKit.TEXT);
        } else {
            stateTitle.setText(R.string.state_off);
            stateDesc.setText(R.string.state_off_desc);
            stateTitle.setTextColor(UiKit.TEXT);
        }

        if (bootSwitch != null) {
            bootSwitch.setOnCheckedChangeListener(null);
            bootSwitch.setChecked(BootReceiver.getEnabled(this));
            bootSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    BootReceiver.setEnabled(MainActivity.this, isChecked);
                }
            });
        }

        SharedPreferences sp = Consts.prefs(this);
        boolean netMode = sp.getBoolean(Consts.IS_NET, false);

        int rules = Consts.ruleCount(this);
        statRules.setText(rules < 0 ? "—" : String.valueOf(rules));
        statRules.setTextColor(running ? UiKit.MINT : UiKit.TEXT);
        statMode.setText(netMode ? getString(R.string.mode_net) : getString(R.string.mode_local));

        String local = sp.getString(Consts.HOSTS_NAME, null);
        if (local == null || local.length() == 0) {
            localName.setText(R.string.no_file);
            localName.setTextColor(UiKit.TEXT_3);
        } else {
            localName.setText(local);
            localName.setTextColor(UiKit.TEXT_2);
        }
        remoteUrl.setText(Consts.hostsUrl(this));

        boolean localActive = !netMode && local != null && local.length() > 0;
        localBadge.setVisibility(localActive ? View.VISIBLE : View.GONE);
        remoteBadge.setVisibility(netMode ? View.VISIBLE : View.GONE);
        localName.setAlpha(netMode ? 0.55f : 1f);
        remoteUrl.setAlpha(netMode ? 1f : 0.55f);
    }

    @Override
    public void onVpnStateChanged(boolean running) {
        if (running) waitingForVpnStart = false;
        refresh();
    }

    // ---------------------------------------------------------------- actions

    private void toggleVpn() {
        if (VhostsService.isRunning()) {
            VhostsService.stopVService(this);
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    refresh();
                }
            }, 350);
            return;
        }
        if (!Consts.hasUsableHosts(this)) {
            showNeedFile();
            return;
        }
        requestStart();
    }

    private void requestStart() {
        Intent vpnIntent = VhostsService.prepare(this);
        if (vpnIntent != null) {
            startActivityForResult(vpnIntent, Consts.VPN_REQUEST_CODE);
        } else {
            onActivityResult(Consts.VPN_REQUEST_CODE, RESULT_OK, null);
        }
    }

    private void showNeedFile() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dlg_need_file)
                .setMessage(R.string.dlg_need_file_msg)
                .setPositiveButton(R.string.pick, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        pickFile();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void pickFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        try {
            startActivityForResult(intent, Consts.SELECT_FILE_CODE);
        } catch (Exception e) {
            Toast.makeText(this, R.string.file_pick_error, Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, SettingsActivity.class));
        }
    }

    private void onFilePicked(Intent data) {
        if (data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            getContentResolver().takePersistableUriPermission(uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception e) {
            LogUtils.e(TAG, "persist permission failed", e);
        }

        String name = queryName(uri);
        SharedPreferences.Editor editor = Consts.prefs(this).edit();
        editor.putString(Consts.HOSTS_URI, uri.toString());
        editor.putString(Consts.HOSTS_NAME, name);
        editor.putBoolean(Consts.IS_NET, false);
        editor.apply();

        Toast.makeText(this, "已选择 " + name, Toast.LENGTH_SHORT).show();
        refresh();
        countRulesAsync(uri);
    }

    private void countRulesAsync(final Uri uri) {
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
                        Consts.prefs(MainActivity.this).edit()
                                .putInt(Consts.RULE_COUNT, result).apply();
                        refresh();
                    }
                });
            }
        }).start();
    }

    private String queryName(Uri uri) {
        ContentResolver resolver = getContentResolver();
        Cursor cursor = null;
        try {
            cursor = resolver.query(uri, null, null, null, null);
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

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Consts.VPN_REQUEST_CODE && resultCode == RESULT_OK) {
            waitingForVpnStart = true;
            refresh();
            startService(new Intent(this, VhostsService.class)
                    .setAction(VhostsService.ACTION_CONNECT));
        } else if (requestCode == Consts.SELECT_FILE_CODE && resultCode == RESULT_OK) {
            onFilePicked(data);
        }
    }
}