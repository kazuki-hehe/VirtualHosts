package com.github.xfalcon.vhosts;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** 程序化构建界面的小工具集，保证所有页面共用同一套视觉语言。 */
final class UiKit {

    static final int BG = 0xFF0A0E14;
    static final int SURFACE = 0xFF141A23;
    static final int SURFACE_2 = 0xFF1B232F;
    static final int STROKE = 0xFF243040;
    static final int TEXT = 0xFFF2F5F9;
    static final int TEXT_2 = 0xFF97A3B6;
    static final int TEXT_3 = 0xFF5F6B7C;
    static final int MINT = 0xFF2DD4BF;
    static final int MINT_DEEP = 0xFF12897C;
    static final int DANGER = 0xFFFF6B6B;

    private UiKit() {
    }

    static int dp(Context c, float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    static float fdp(Context c) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1f, c.getResources().getDisplayMetrics());
    }

    static TextView text(Context c, CharSequence s, float sp, int color, int typeface) {
        TextView tv = new TextView(c);
        tv.setText(s);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        tv.setTypeface(Typeface.create("sans-serif", typeface));
        tv.setLineSpacing(fdp(c) * 3f, 1f);
        return tv;
    }

    static TextView medium(Context c, CharSequence s, float sp, int color) {
        TextView tv = text(c, s, sp, color, Typeface.NORMAL);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return tv;
    }

    static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    static GradientDrawable rounded(int color, int radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radiusPx);
        return d;
    }

    static GradientDrawable stroked(int color, int radiusPx, int strokeColor, int strokePx) {
        GradientDrawable d = rounded(color, radiusPx);
        d.setStroke(strokePx, strokeColor);
        return d;
    }

    static Drawable ripple(Drawable content, int rippleColor) {
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, null);
    }

    static LinearLayout card(Context c, int paddingPx) {
        LinearLayout card = column(c);
        card.setBackground(stroked(SURFACE, dp(c, 20), 0xFF1E2837, Math.max(1, dp(c, 0.8f))));
        card.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);
        return card;
    }

    /** 主按钮：实心薄荷、深墨字，全应用统一 44dp 高 / 12dp 圆角。 */
    static TextView buttonPrimary(Context c, CharSequence s) {
        TextView b = medium(c, s, 13f, 0xFF06201E);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(c, 18), 0, dp(c, 18), 0);
        b.setBackground(ripple(rounded(MINT, dp(c, 12)), 0x33FFFFFF));
        return b;
    }

    /** 次按钮：与主按钮同尺寸同圆角，只换配色。 */
    static TextView buttonGhost(Context c, CharSequence s) {
        TextView b = medium(c, s, 13f, TEXT_2);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(c, 18), 0, dp(c, 18), 0);
        b.setBackground(ripple(stroked(0xFF1B232F, dp(c, 12), STROKE, Math.max(1, dp(c, 0.8f))),
                0x22FFFFFF));
        return b;
    }

    static TextView sectionTitle(Context c, String s) {
        TextView tv = medium(c, s.toUpperCase(), 11.5f, TEXT_3);
        tv.setLetterSpacing(0.12f);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.leftMargin = dp(c, 4);
        p.bottomMargin = dp(c, 10);
        tv.setLayoutParams(p);
        return tv;
    }

    static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(0xFF1D2531);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 0.7f)));
        p.topMargin = dp(c, 12);
        p.bottomMargin = dp(c, 12);
        v.setLayoutParams(p);
        return v;
    }

    static ImageView icon(Context c, int res, int sizeDp) {
        ImageView iv = new ImageView(c);
        iv.setImageResource(res);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int s = dp(c, sizeDp);
        iv.setLayoutParams(new LinearLayout.LayoutParams(s, s));
        return iv;
    }

    static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    static LinearLayout.LayoutParams lpm(Context c, int wDp, int hDp) {
        return new LinearLayout.LayoutParams(dp(c, wDp), dp(c, hDp));
    }

    static void margins(View v, int l, int t, int r, int b) {
        ViewGroup.LayoutParams raw = v.getLayoutParams();
        if (raw instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) raw;
            p.setMargins(l, t, r, b);
            v.setLayoutParams(p);
        }
    }
}