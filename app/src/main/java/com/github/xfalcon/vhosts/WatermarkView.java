package com.github.xfalcon.vhosts;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.View;

/**
 * 背景水印：斜向平铺「闲鱼：浅墨殇影」，先渲染到位图再绘制，滚动时不掉帧。
 */
public class WatermarkView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String text = "闲鱼：浅墨殇影";
    private Bitmap tile;

    public WatermarkView(Context context) {
        super(context);
        paint.setColor(0x0FFFFFFF);
        paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        paint.setTextSize(UiKit.dp(context, 15));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) return;
        if (tile != null) tile.recycle();
        tile = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(tile);
        canvas.rotate(-24, w / 2f, h / 2f);

        float stepX = paint.measureText(text) + UiKit.dp(getContext(), 58);
        float stepY = UiKit.dp(getContext(), 104);
        int rows = (int) ((w + h) / stepY) + 4;
        int cols = (int) ((w + h) / stepX) + 4;
        for (int row = 0; row < rows; row++) {
            float y = -h * 0.35f + row * stepY;
            float stagger = (row % 2 == 0) ? 0 : stepX / 2f;
            for (int col = 0; col < cols; col++) {
                float x = -w * 0.35f + col * stepX + stagger;
                canvas.drawText(text, x, y, paint);
            }
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (tile != null && !tile.isRecycled()) {
            canvas.drawBitmap(tile, 0, 0, null);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (tile != null) {
            tile.recycle();
            tile = null;
        }
        super.onDetachedFromWindow();
    }
}