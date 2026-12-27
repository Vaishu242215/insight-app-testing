package com.stridepulse.app.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

public class CircularProgressView extends View {
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    private int progress = 84;
    private int max = 100;
    private int ringColor = Color.parseColor("#FC4C02");
    private String label = "SCORE";

    public CircularProgressView(Context context) {
        super(context);
        init();
    }

    public CircularProgressView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CircularProgressView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float dp = getResources().getDisplayMetrics().density;
        float sp = getResources().getDisplayMetrics().scaledDensity;

        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(8.5f * dp);
        trackPaint.setColor(Color.parseColor("#F1E4DE"));
        trackPaint.setStrokeCap(Paint.Cap.ROUND);

        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(8.5f * dp);
        progressPaint.setColor(ringColor);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);

        valuePaint.setColor(Color.parseColor("#18181B"));
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setTextSize(22f * sp);
        valuePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        labelPaint.setColor(Color.parseColor("#8A8F98"));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(9f * sp);
        labelPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
    }

    public void setData(int progress, int max, int color, String label) {
        this.progress = Math.max(0, Math.min(max, progress));
        this.max = Math.max(1, max);
        this.ringColor = color;
        this.label = label;
        progressPaint.setColor(color);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float dp = getResources().getDisplayMetrics().density;
        float pad = 6f * dp;
        float size = Math.min(getWidth(), getHeight());
        float left = (getWidth() - size) * 0.5f + pad;
        float top = (getHeight() - size) * 0.5f + pad;
        oval.set(left, top, left + size - 2 * pad, top + size - 2 * pad);

        canvas.drawArc(oval, 0, 360, false, trackPaint);
        float sweep = 360f * progress / max;
        canvas.drawArc(oval, -90, sweep, false, progressPaint);

        float cx = getWidth() * 0.5f;
        float cy = getHeight() * 0.5f;
        canvas.drawText(String.valueOf(progress), cx, cy + 4f * dp, valuePaint);
        canvas.drawText(label, cx, cy + 16f * dp, labelPaint);
    }
}
