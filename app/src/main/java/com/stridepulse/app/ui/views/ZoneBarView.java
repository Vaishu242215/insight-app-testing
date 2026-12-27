package com.stridepulse.app.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class ZoneBarView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clipPath = new Path();
    private final RectF rect = new RectF();

    private float[] weights = new float[]{14f, 34f, 30f, 16f, 6f};
    private int[] colors = new int[]{
            Color.parseColor("#94A3B8"),
            Color.parseColor("#3B82F6"),
            Color.parseColor("#10B981"),
            Color.parseColor("#F59E0B"),
            Color.parseColor("#EF4444")
    };

    public ZoneBarView(Context context) {
        super(context);
    }

    public ZoneBarView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ZoneBarView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setSegments(float[] weights, int[] colors) {
        this.weights = weights;
        this.colors = colors;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0 || weights == null || weights.length == 0) return;

        float total = 0f;
        for (float v : weights) total += Math.max(0f, v);
        if (total <= 0f) return;

        float dp = getResources().getDisplayMetrics().density;
        float gap = 2f * dp;
        rect.set(0, 0, w, h);
        clipPath.reset();
        clipPath.addRoundRect(rect, h * 0.5f, h * 0.5f, Path.Direction.CW);

        canvas.save();
        canvas.clipPath(clipPath);
        float x = 0f;
        for (int i = 0; i < weights.length; i++) {
            if (weights[i] <= 0f) continue;
            float segW = (weights[i] / total) * w;
            paint.setColor(colors[i % colors.length]);
            canvas.drawRect(x, 0, x + segW - (i < weights.length - 1 ? gap : 0f), h, paint);
            x += segW;
        }
        canvas.restore();
    }
}
