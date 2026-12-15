package com.github.xfalcon.vhosts;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * 「关于」弹窗：从右上角按钮位置弹出放大，关闭时逐渐缩小收回按钮方向。
 */
public class AboutDialog extends Dialog {

    private final View anchor;
    private final int topY;
    private final String appName;
    private final String version;

    private LinearLayout panel;
    private FrameLayout rootView;
    private boolean dismissing;

    public AboutDialog(Context c, View anchor, int topY, String appName, String version) {
        super(c);
        this.anchor = anchor;
        this.topY = topY;
        this.appName = appName;
        this.version = version;
        setCanceledOnTouchOutside(false);
    }

    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setWindowAnimations(0);
            // 窗口贴屏幕顶部，纵向位置交给内容边距，避免状态栏高度引入偏差
            WindowManager.LayoutParams wl = w.getAttributes();
            wl.gravity = Gravity.TOP | Gravity.START;
            wl.x = 0;
            wl.y = 0;
            w.setAttributes(wl);
        }

        Context c = getContext();
        FrameLayout root = new FrameLayout(c);
        rootView = root;

        View scrim = new View(c);
        scrim.setBackgroundColor(0x9E04070B);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                close();
            }
        });
        root.addView(scrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        panel = buildPanel(c);
        int side = UiKit.dp(c, 14);
        FrameLayout.LayoutParams pp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pp.leftMargin = side;
        pp.rightMargin = side;
        pp.topMargin = Math.max(UiKit.dp(c, 12), topY);
        panel.setAlpha(0f);
        panel.setScaleX(0.86f);
        panel.setScaleY(0.86f);
        root.addView(panel, pp);

        setContentView(root);
    }

    private LinearLayout buildPanel(Context c) {
        LinearLayout card = UiKit.column(c);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF1B232F);
        bg.setCornerRadius(UiKit.dp(c, 22));
        card.setBackground(bg);
        card.setPadding(UiKit.dp(c, 22), UiKit.dp(c, 18), UiKit.dp(c, 22), UiKit.dp(c, 8));

        TextView title = UiKit.medium(c, getContext().getString(R.string.sec_about), 18f, UiKit.TEXT);
        card.addView(title);

        // 图标 + 名称 + 定位
        LinearLayout head = UiKit.row(c);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hp.topMargin = UiKit.dp(c, 16);
        head.setLayoutParams(hp);

        ImageView logo = new ImageView(c);
        logo.setImageResource(R.mipmap.ic_launcher);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setClipToOutline(true);
        logo.setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(),
                        UiKit.dp(getContext(), 14));
            }
        });
        head.addView(logo, new LinearLayout.LayoutParams(
                UiKit.dp(c, 44), UiKit.dp(c, 44)));

        LinearLayout texts = UiKit.column(c);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tp.leftMargin = UiKit.dp(c, 13);
        texts.setLayoutParams(tp);
        texts.addView(UiKit.medium(c, appName, 16f, UiKit.TEXT));
        TextView tag = UiKit.text(c, c.getString(R.string.about_tag), 11.5f,
                UiKit.TEXT_3, android.graphics.Typeface.NORMAL);
        LinearLayout.LayoutParams tagP = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tagP.topMargin = UiKit.dp(c, 3);
        tag.setLayoutParams(tagP);
        texts.addView(tag);
        head.addView(texts);
        card.addView(head);

        card.addView(line(c, 16, 14));

        int[] points = {R.string.about_point_1, R.string.about_point_2, R.string.about_point_3};
        for (int i = 0; i < points.length; i++) {
            LinearLayout row = UiKit.row(c);
            row.setGravity(Gravity.TOP);
            TextView dot = UiKit.medium(c, "·", 14f, UiKit.MINT);
            row.addView(dot, new LinearLayout.LayoutParams(
                    UiKit.dp(c, 10), ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView text = UiKit.text(c, c.getString(points[i]), 12.5f,
                    UiKit.TEXT_2, android.graphics.Typeface.NORMAL);
            text.setLineSpacing(UiKit.dp(c, 2), 1f);
            row.addView(text, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (i > 0) {
                LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rp.topMargin = UiKit.dp(c, 7);
                row.setLayoutParams(rp);
            }
            card.addView(row);
        }

        card.addView(line(c, 14, 12));

        LinearLayout foot = UiKit.row(c);
        foot.addView(UiKit.text(c, c.getString(R.string.about_by), 11.5f,
                        UiKit.MINT, android.graphics.Typeface.NORMAL),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        foot.addView(UiKit.text(c, version, 11f, UiKit.TEXT_3,
                android.graphics.Typeface.NORMAL));
        card.addView(foot);

        LinearLayout actions = UiKit.row(c);
        actions.setGravity(Gravity.END);
        actions.setPadding(0, UiKit.dp(c, 6), 0, UiKit.dp(c, 10));
        TextView ok = UiKit.buttonPrimary(c, c.getString(R.string.ok));
        ok.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, UiKit.dp(c, 40)));
        // 统一为实心薄荷主按钮，与首页「保存」同一套风格
        ok.setPadding(UiKit.dp(c, 24), 0, UiKit.dp(c, 24), 0);
        ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                close();
            }
        });
        actions.addView(ok);
        card.addView(actions);
        return card;
    }

    private View line(Context c, int top, int bottom) {
        View v = new View(c);
        v.setBackgroundColor(0xFF1E2734);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, UiKit.dp(c, 0.7f)));
        p.topMargin = UiKit.dp(c, top);
        p.bottomMargin = UiKit.dp(c, bottom);
        v.setLayoutParams(p);
        return v;
    }

    @Override
    public void show() {
        super.show();
        panel.post(new Runnable() {
            @Override
            public void run() {
                // 把「屏幕上卡片顶部」换算成弹窗窗口内的偏移，消除状态栏高度差
                if (rootView != null) {
                    int[] r = new int[2];
                    rootView.getLocationOnScreen(r);
                    FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) panel.getLayoutParams();
                    lp.topMargin = Math.max(UiKit.dp(getContext(), 12), topY - r[1]);
                    panel.setLayoutParams(lp);
                    panel.requestLayout();
                }
                applyPivot();
                panel.animate().cancel();
                panel.animate()
                        .alpha(1f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(300)
                        .setInterpolator(new OvershootInterpolator(1.4f))
                        .start();
            }
        });
    }

    /** 缩放围绕右上角按钮的中心点，形成「从按钮里长出来」的观感。 */
    private void applyPivot() {
        if (anchor == null) {
            panel.setPivotX(panel.getWidth());
            panel.setPivotY(0f);
            return;
        }
        int[] a = new int[2];
        anchor.getLocationInWindow(a);
        int[] p = new int[2];
        panel.getLocationInWindow(p);
        panel.setPivotX(a[0] + anchor.getWidth() / 2f - p[0]);
        panel.setPivotY(a[1] + anchor.getHeight() / 2f - p[1]);
    }

    public void close() {
        if (dismissing) return;
        dismissing = true;
        if (panel == null) {
            AboutDialog.super.dismiss();
            return;
        }
        applyPivot();
        panel.animate().cancel();
        panel.animate()
                .alpha(0f)
                .scaleX(0.86f)
                .scaleY(0.86f)
                .setDuration(190)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        AboutDialog.super.dismiss();
                    }
                })
                .start();
    }

    @Override
    public void dismiss() {
        close();
    }

    @Override
    public void onBackPressed() {
        close();
    }

    @Override
    public void cancel() {
        close();
    }
}
