package com.github.xfalcon.vhosts;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.KeyEvent;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.github.xfalcon.vhosts.util.LogUtils;
import com.github.xfalcon.vhosts.vservice.VhostsService;

public class MainActivity extends Activity implements LocalBus.Listener {

    private static final String TAG = MainActivity.class.getSimpleName();

    private PowerView power;
    private TextView stateTitle;
    private TextView stateDesc;
    private TextView statRules;
    private TextView statIp;
    private EditText ipInput;
    private ProfileSwitchView profileSwitch;
    private View heroCard;
    private View infoBtn;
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
        heroCard = buildHero();
        root.addView(heroCard, topMargin(UiKit.dp(this, 20)));

        root.addView(section(getString(R.string.sec_profile)), topMargin(UiKit.dp(this, 22)));
        root.addView(buildProfileCard());

        root.addView(section(getString(R.string.sec_rules)), topMargin(UiKit.dp(this, 20)));
        root.addView(buildRulesCard(), topMargin(UiKit.dp(this, 0)));

        root.addView(section("运行选项"), topMargin(UiKit.dp(this, 22)));
        root.addView(buildRunCard());

        TextView footer = UiKit.text(this,
                "Virtual Hosts " + versionName() + " · GPLv3", 11f, UiKit.TEXT_3, Typeface.NORMAL);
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
        ImageView icon = UiKit.icon(this, R.drawable.ic_info, 21);
        FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(
                UiKit.dp(this, 21), UiKit.dp(this, 21));
        fp.gravity = Gravity.CENTER;
        gear.addView(icon, fp);
        gear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAbout();
            }
        });
        infoBtn = gear;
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

        View heroSep = new View(this);
        heroSep.setBackgroundColor(0x1FFFFFFF);
        LinearLayout.LayoutParams hsp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, UiKit.dp(this, 0.7f)));
        hsp.topMargin = UiKit.dp(this, 20);
        heroSep.setLayoutParams(hsp);
        card.addView(heroSep);

        LinearLayout stats = UiKit.row(this);
        stats.setLayoutParams(topMargin(UiKit.dp(this, 14)));
        statRules = addStat(stats, getString(R.string.stat_rules));
        stats.addView(verticalDivider());
        statIp = addStat(stats, getString(R.string.stat_ip));
        statIp.setTextSize(12.5f);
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

    /** 玻璃胶囊滑块式策略切换：左 Zwift 策略，右 Companion（伙伴）策略。 */
    private View buildProfileCard() {
        String[] labels = {getString(R.string.profile_zwift), getString(R.string.profile_companion)};
        ProfileSwitchView sw = new ProfileSwitchView(this, labels, Consts.profile(this));
        sw.setOnProfileChange(new ProfileSwitchView.OnProfileChange() {
            @Override
            public void onProfileChange(int profile) {
                applyProfile(profile);
            }
        });
        profileSwitch = sw;
        int h = UiKit.dp(this, 46);
        sw.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, h));
        return sw;
    }

    private void applyProfile(int profile) {
        if (Consts.profile(this) == profile) {
            refreshProfileTabs();
            return;
        }
        boolean wasRunning = VhostsService.isRunning();
        Consts.setProfile(this, profile);
        Consts.setRuleCount(this, Consts.domains(this).length);
        refresh();
        Toast.makeText(this, getString(R.string.profile_switched,
                getString(profile == Consts.PROFILE_COMPANION
                        ? R.string.profile_companion : R.string.profile_zwift)),
                Toast.LENGTH_SHORT).show();

        // 正在运行时立刻按新策略重启，规则即时生效
        if (wasRunning) {
            VhostsService.stopVService(this);
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    requestStart();
                }
            }, 600);
        }
    }

    private void refreshProfileTabs() {
        if (profileSwitch != null) profileSwitch.setProfile(Consts.profile(this));
    }

    private View buildRulesCard() {
        LinearLayout card = UiKit.card(this, UiKit.dp(this, 16));

        LinearLayout row = UiKit.row(this);

        LinearLayout texts = UiKit.column(this);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ipInput = new EditText(this);
        ipInput.setSingleLine(true);
        ipInput.setTextSize(14f);
        ipInput.setTextColor(UiKit.MINT);
        ipInput.setHintTextColor(UiKit.TEXT_3);
        ipInput.setHint(getString(R.string.ip_hint));
        ipInput.setBackground(UiKit.stroked(0xFF0E1520, UiKit.dp(this, 12), 0xFF222C3A,
                Math.max(1, UiKit.dp(this, 0.8f))));
        int pad = UiKit.dp(this, 12);
        ipInput.setPadding(pad, 0, pad, 0);
        ipInput.setGravity(Gravity.CENTER_VERTICAL);
        ipInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        ipInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        LinearLayout.LayoutParams ipP = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dp(this, 44));
        ipP.topMargin = 0;
        ipInput.setLayoutParams(ipP);
        ipInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    applyIp(ipInput.getText().toString());
                    return true;
                }
                return false;
            }
        });
        texts.addView(ipInput);
        row.addView(texts);

        TextView save = UiKit.buttonPrimary(this, getString(R.string.save));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, UiKit.dp(this, 44));
        sp.leftMargin = UiKit.dp(this, 10);
        save.setLayoutParams(sp);
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyIp(ipInput.getText().toString());
            }
        });
        row.addView(save);

        card.addView(row);
        return card;
    }

    private View hairLine() {
        return hairLine(UiKit.dp(this, 66));
    }

    private View hairLine(int leftMargin) {
        View v = new View(this);
        v.setBackgroundColor(0xFF1E2734);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, UiKit.dp(this, 0.7f)));
        p.leftMargin = leftMargin;
        v.setLayoutParams(p);
        return v;
    }

    private View buildRunCard() {
        LinearLayout card = UiKit.card(this, 0);
        card.setClipToOutline(true);

        LinearLayout bootRow = UiKit.row(this);
        bootRow.setPadding(UiKit.dp(this, 16), UiKit.dp(this, 13),
                UiKit.dp(this, 16), UiKit.dp(this, 13));
        bootRow.setMinimumHeight(UiKit.dp(this, 62));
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
        row.setMinimumHeight(UiKit.dp(this, 62));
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

        String ip = Consts.targetIp(this);
        boolean valid = Consts.isValidIp(ip);

        int rules = Consts.ruleCount(this);
        statRules.setText(String.valueOf(Math.max(0, rules)));
        statRules.setTextColor(running ? UiKit.MINT : UiKit.TEXT);
        statIp.setText(valid ? ip : getString(R.string.ip_unset));
        statIp.setTextColor(valid ? UiKit.TEXT : UiKit.TEXT_3);

        if (ipInput != null && !ipInput.hasFocus()) {
            ipInput.setText(valid ? ip : "");
            ipInput.setSelection(ipInput.getText().length());
        }
        refreshProfileTabs();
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
            Toast.makeText(this, R.string.ip_needed, Toast.LENGTH_LONG).show();
            if (ipInput != null) {
                ipInput.requestFocus();
                ipInput.setSelection(ipInput.getText().length());
            }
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

    private void applyIp(String raw) {
        String ip = raw == null ? "" : raw.trim();
        if (!Consts.isValidIp(ip)) {
            Toast.makeText(this, R.string.ip_invalid, Toast.LENGTH_LONG).show();
            return;
        }
        boolean wasRunning = VhostsService.isRunning();
        Consts.setTargetIp(this, ip);
        Consts.setRuleCount(this, Consts.domains(this).length);
        if (ipInput != null) {
            ipInput.setText(ip);
            ipInput.setSelection(ip.length());
            ipInput.clearFocus();
        }
        refresh();
        Toast.makeText(this, getString(R.string.ip_saved, ip), Toast.LENGTH_SHORT).show();

        // 正在运行时立刻用新 IP 重启，规则即时生效
        if (wasRunning) {
            VhostsService.stopVService(this);
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    requestStart();
                }
            }, 600);
        }
    }

    /** 首页右上角「关于」：从按钮位置弹出放大，关闭时收缩收回。 */
    private void showAbout() {
        int y = UiKit.dp(this, 96);
        if (heroCard != null && heroCard.getHeight() > 0) {
            int[] loc = new int[2];
            heroCard.getLocationOnScreen(loc);
            y = Math.max(UiKit.dp(this, 12), loc[1]);
        }
        String ver = getString(R.string.version, versionName()) + " · " + getString(R.string.license);
        AboutDialog dlg = new AboutDialog(this, infoBtn, y, getString(R.string.app_name), ver);
        dlg.show();
    }

    private View thickLine(int topMargin, int bottomMargin) {
        View v = new View(this);
        v.setBackgroundColor(0xFF1E2734);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, UiKit.dp(this, 0.7f)));
        p.topMargin = topMargin;
        p.bottomMargin = bottomMargin;
        v.setLayoutParams(p);
        return v;
    }

    private String versionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "";
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Consts.VPN_REQUEST_CODE && resultCode == RESULT_OK) {
            waitingForVpnStart = true;
            refresh();
            startService(new Intent(this, VhostsService.class)
                    .setAction(VhostsService.ACTION_CONNECT));
        }
    }
}







