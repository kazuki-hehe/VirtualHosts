package com.github.xfalcon.vhosts;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;

/**
 * 策略切换滑块：半透明薄荷玻璃胶囊，切换时胶囊沿线滑到新位置，
 * 移动中沿运动方向拉伸，到位弹性回弹，胶囊边缘一圈细高光。
 */
public class ProfileSwitchView extends View {

    public interface OnProfileChange {
        void onProfileChange(int profile);
    }

    private static final int MINT = 0xFF2DD4BF;
    private static final int TEXT_2 = 0xFF97A3B6;
    private static final int TRACK = 0xFF0E1520;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF outer = new RectF();
    private final RectF capsule = new RectF();

    private final String[] labels;
    private final float density;

    /** 胶囊当前位置：0 = 左，1 = 右（可为小数，移动中会越过 0/1 形成回弹）。 */
    private float pos;
    private float stretch;
    private float fromPos;
    private ValueAnimator animator;

    private OnProfileChange listener;
    private int current;

    public ProfileSwitchView(Context c, String[] labels, int current) {
        super(c);
        this.labels = labels;
        this.current = current;
        this.pos = current;
        this.fromPos = current;
        density = getResources().getDisplayMetrics().density;
        textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textPaint.setTextSize(13f * density);
        textPaint.setTextAlign(Paint.Align.CENTER);
        setClickable(true);
    }

    public void setOnProfileChange(OnProfileChange l) {
        listener = l;
    }

    public void setProfile(int profile) {
        if (profile == current) return;
        final int target = profile;
        fromPos = pos;
        current = profile;
        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(420);
        animator.setInterpolator(new OvershootInterpolator(2.2f));
        final float start = fromPos;
        final float end = target;
        final float[] last = {start};
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator a) {
                float t = a.getAnimatedFraction() >= 1f ? 1f : (Float) a.getAnimatedValue();
                pos = start + (end - start) * t;
                // 速度 -> 拉伸量，沿运动方向拉长
                float v = Math.abs(pos - last[0]);
                last[0] = pos;
                float s = Math.min(0.26f, v * 5.5f);
                stretch += (s - stretch) * 0.55f;
                invalidate();
            }
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator a) {
                pos = end;
                stretch = 0f;
                invalidate();
            }
        });
        animator.start();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        float inset = 4f * density;
        outer.set(0, 0, w, h);
        fillPaint.setShader(new LinearGradient(0, inset, 0, h - inset,
                0xFF3BE3CD, 0xFF22C6B2, Shader.TileMode.CLAMP));
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(Math.max(1f, 1f * density));
        rimPaint.setShader(new LinearGradient(0, inset, 0, h - inset,
                0x99EAFFFB, 0x3322C6B2, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        float inset = 4f * density;
        float rOuter = Math.min(h, w) / 2f;

        // 轨道：深色胶囊 + 极淡高光边
        trackPaint.setColor(TRACK);
        canvas.drawRoundRect(outer, rOuter, rOuter, trackPaint);
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(Math.max(1f, 0.8f * density));
        trackPaint.setColor(0x14FFFFFF);
        canvas.drawRoundRect(new RectF(0.5f, 0.5f, w - 0.5f, h - 0.5f), rOuter, rOuter, trackPaint);
        trackPaint.setStyle(Paint.Style.FILL);

        // 胶囊
        float innerW = w - inset * 2f;
        float baseW = innerW / 2f;
        float span = baseW; // 两格之间可移动距离 = innerW - baseW = baseW
        float left = inset + span * pos;
        float width = baseW * (1f + stretch);
        if (left < inset) left = inset;
        if (left + width > inset + innerW) left = inset + innerW - width;
        float top = inset;
        float bottom = h - inset;
        float r = (bottom - top) / 2f;
        capsule.set(left, top, left + width, bottom);

        canvas.drawRoundRect(capsule, r, r, fillPaint);
        canvas.drawRoundRect(capsule, r, r, rimPaint);

        // 文字：胶囊压到谁上面，谁的字就转成深墨色
        for (int i = 0; i < labels.length && i < 2; i++) {
            float cx = inset + baseW * (i + 0.5f);
            float near = 1f - Math.min(1f, Math.abs(pos - i) * 1.6f);
            int color = blend(TEXT_2, 0xFF06201E, near);
            textPaint.setColor(color);
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float baseline = h / 2f - (fm.ascent + fm.descent) / 2f;
            canvas.drawText(labels[i], cx, baseline, textPaint);
        }
    }

    private static int blend(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = (a >>> 24) & 0xFF, ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF, br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        return ((int) (aa + (ba - aa) * t) << 24)
                | ((int) (ar + (br - ar) * t) << 16)
                | ((int) (ag + (bg - ag) * t) << 8)
                | (int) (ab + (bb - ab) * t);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) {
            setAlpha(0.92f);
            return true;
        }
        if (e.getAction() == MotionEvent.ACTION_UP) {
            setAlpha(1f);
            int target = e.getX() < getWidth() / 2f ? 0 : 1;
            if (listener != null) listener.onProfileChange(target);
            return true;
        }
        if (e.getAction() == MotionEvent.ACTION_CANCEL) setAlpha(1f);
        return true;
    }
}
