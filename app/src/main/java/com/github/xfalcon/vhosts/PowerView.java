package com.github.xfalcon.vhosts;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** 主界面的圆形电源拨盘。 */
public class PowerView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    private boolean on;
    private boolean busy;
    private float rotate;
    private float scale = 1f;

    private ValueAnimator spin;

    public PowerView(Context context) {
        super(context);
        setClickable(true);
    }

    public void setState(boolean running, boolean starting) {
        this.on = running;
        this.busy = starting;
        if (running || starting) startSpin();
        else stopSpin();
        invalidate();
    }

    private void startSpin() {
        if (spin != null && spin.isRunning()) return;
        spin = ValueAnimator.ofFloat(0f, 360f);
        spin.setDuration(busy && !on ? 1400 : 3600);
        spin.setRepeatCount(ValueAnimator.INFINITE);
        spin.setInterpolator(new LinearInterpolator());
        spin.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator a) {
                rotate = (Float) a.getAnimatedValue();
                invalidate();
            }
        });
        spin.start();
    }

    private void stopSpin() {
        if (spin != null) {
            spin.cancel();
            spin = null;
        }
        rotate = 0f;
    }

    @Override
    protected void onDetachedFromWindow() {
        stopSpin();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        Context c = getContext();
        int w = getWidth();
        int h = getHeight();
        float cx = w / 2f;
        float cy = h / 2f;
        float radius = Math.min(w, h) / 2f - UiKit.dp(c, 7);

        canvas.save();
        canvas.scale(scale, scale, cx, cy);

        // 外圈轨道
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(UiKit.dp(c, 1.6f));
        paint.setColor(on ? 0x332DD4BF : 0xFF1C2532);
        canvas.drawCircle(cx, cy, radius, paint);

        // 旋转扫描弧
        if (on || busy) {
            float gapRadius = radius - UiKit.dp(c, 3);
            oval.set(cx - gapRadius, cy - gapRadius, cx + gapRadius, cy + gapRadius);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(UiKit.dp(c, 8));
            paint.setColor(busy && !on ? 0x33FFFFFF : 0x262DD4BF);
            canvas.drawArc(oval, rotate, 96, false, paint);
            paint.setStrokeWidth(UiKit.dp(c, 2.4f));
            paint.setColor(busy && !on ? 0xFFE2E8F0 : UiKit.MINT);
            canvas.drawArc(oval, rotate, 96, false, paint);
            paint.setStrokeCap(Paint.Cap.BUTT);
        }

        // 盘面
        float inner = radius - UiKit.dp(c, 12);
        int[] colors = on
                ? new int[]{0xFF14343A, 0xFF0D1A20}
                : new int[]{0xFF1E2734, 0xFF10161E};
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new RadialGradient(cx, cy - inner * 0.45f, inner * 1.5f,
                colors, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, inner, paint);
        paint.setShader(null);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(UiKit.dp(c, 1));
        paint.setColor(on ? 0x552DD4BF : 0xFF243040);
        canvas.drawCircle(cx, cy, inner, paint);

        // 电源符号
        float glyph = inner * 0.32f;
        paint.setStrokeWidth(UiKit.dp(c, 3.6f));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(on ? UiKit.MINT : 0xFF8494A8);
        oval.set(cx - glyph, cy - glyph, cx + glyph, cy + glyph);
        canvas.drawArc(oval, -56, 292, false, paint);
        canvas.drawLine(cx, cy - glyph * 1.42f, cx, cy - glyph * 0.12f, paint);
        paint.setStrokeCap(Paint.Cap.BUTT);

        canvas.restore();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                animateScale(0.955f);
                return true;
            case MotionEvent.ACTION_UP:
                animateScale(1f);
                performClick();
                return true;
            case MotionEvent.ACTION_CANCEL:
                animateScale(1f);
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    private void animateScale(float target) {
        animate().scaleX(target).scaleY(target).setDuration(140).start();
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}