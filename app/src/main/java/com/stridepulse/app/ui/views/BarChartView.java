package com.stridepulse.app.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class BarChartView extends View {
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint goalLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint goalTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF barRect = new RectF();

    private float[] values = new float[]{7650, 10420, 8940, 12180, 9320, 6810, 8420};
    private String[] labels = new String[]{"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    private float goalValue = 10000f;
    private int selectedIndex = 6;
    private int accentColor = Color.parseColor("#FC4C02");
    private int mutedBarColor = Color.parseColor("#E5E7EB");
    private int hitGoalColor = Color.parseColor("#FF9E70");

    public BarChartView(Context context) {
        super(context);
        init();
    }

    public BarChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public BarChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float dp = getResources().getDisplayMetrics().density;
        float sp = getResources().getDisplayMetrics().scaledDensity;

        labelPaint.setColor(Color.parseColor("#8A8F98"));
        labelPaint.setTextSize(10.5f * sp);
        labelPaint.setTextAlign(Paint.Align.CENTER);

        valuePaint.setColor(Color.parseColor("#18181B"));
        valuePaint.setTextSize(10f * sp);
        valuePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        valuePaint.setTextAlign(Paint.Align.CENTER);

        goalLinePaint.setColor(Color.parseColor("#CBD5E1"));
        goalLinePaint.setStrokeWidth(1.2f * dp);
        goalLinePaint.setStyle(Paint.Style.STROKE);
        goalLinePaint.setPathEffect(new DashPathEffect(new float[]{6 * dp, 5 * dp}, 0));

        goalTextPaint.setColor(Color.parseColor("#94A3B8"));
        goalTextPaint.setTextSize(9f * sp);
        goalTextPaint.setTextAlign(Paint.Align.RIGHT);
    }

    public void setData(float[] values, String[] labels, float goalValue, int accentColor) {
        this.values = values;
        this.labels = labels;
        this.goalValue = goalValue;
        this.accentColor = accentColor;
        this.selectedIndex = values.length - 1;
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN || event.getAction() == MotionEvent.ACTION_MOVE) {
            if (values.length > 0 && getWidth() > 0) {
                float slotW = (float) getWidth() / values.length;
                int idx = (int) (event.getX() / slotW);
                idx = Math.max(0, Math.min(values.length - 1, idx));
                if (idx != selectedIndex) {
                    selectedIndex = idx;
                    invalidate();
                }
                return true;
            }
        }
        return super.onTouchEvent(event);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (values == null || values.length == 0) return;

        float dp = getResources().getDisplayMetrics().density;
        float topPad = 24f * dp;
        float bottomPad = 24f * dp;
        float sidePad = 6f * dp;
        float chartH = getHeight() - topPad - bottomPad;
        float chartW = getWidth() - 2 * sidePad;
        if (chartH <= 0 || chartW <= 0) return;

        float maxVal = goalValue * 1.1f;
        for (float v : values) {
            if (v > maxVal) maxVal = v;
        }
        maxVal = Math.max(1f, maxVal * 1.05f);

        // Goal dashed line
        if (goalValue > 0 && goalValue <= maxVal) {
            float gy = topPad + chartH * (1f - goalValue / maxVal);
            canvas.drawLine(sidePad, gy, getWidth() - sidePad, gy, goalLinePaint);
            String goalLabel = String.format(java.util.Locale.US, "Goal %.0fk", goalValue / 1000f);
            canvas.drawText(goalLabel, getWidth() - sidePad, gy - 4 * dp, goalTextPaint);
        }

        int n = values.length;
        float slotW = chartW / n;
        float barW = Math.min(26f * dp, slotW * 0.56f);
        float radius = Math.min(barW * 0.4f, 8f * dp);

        for (int i = 0; i < n; i++) {
            float cx = sidePad + slotW * (i + 0.5f);
            float h = (values[i] / maxVal) * chartH;
            float left = cx - barW * 0.5f;
            float top = topPad + chartH - h;
            float bottom = topPad + chartH;

            if (i == selectedIndex) {
                barPaint.setColor(accentColor);
            } else if (goalValue > 0 && values[i] >= goalValue) {
                barPaint.setColor(hitGoalColor);
            } else {
                barPaint.setColor(mutedBarColor);
            }

            barRect.set(left, top, left + barW, bottom);
            canvas.drawRoundRect(barRect, radius, radius, barPaint);

            if (i == selectedIndex) {
                String txt = values[i] >= 1000
                        ? String.format(java.util.Locale.US, "%,.0f", values[i])
                        : String.format(java.util.Locale.US, "%.0f", values[i]);
                canvas.drawText(txt, cx, top - 6 * dp, valuePaint);
            }

            if (labels != null && i < labels.length && labels[i] != null && !labels[i].isEmpty()) {
                labelPaint.setColor(i == selectedIndex ? Color.parseColor("#18181B") : Color.parseColor("#8A8F98"));
                labelPaint.setTypeface(Typeface.create(Typeface.DEFAULT, i == selectedIndex ? Typeface.BOLD : Typeface.NORMAL));
                canvas.drawText(labels[i], cx, getHeight() - 6 * dp, labelPaint);
            }
        }
    }
}
