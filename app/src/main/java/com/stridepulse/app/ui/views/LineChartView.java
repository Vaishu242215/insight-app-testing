package com.stridepulse.app.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

public class LineChartView extends View {
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path linePath = new Path();
    private final Path fillPath = new Path();

    private float[] values = new float[]{61, 60, 60, 59, 59, 58, 58};
    private String[] labels = new String[]{"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    private int lineColor = Color.parseColor("#EF4444");

    public LineChartView(Context context) {
        super(context);
        init();
    }

    public LineChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public LineChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float dp = getResources().getDisplayMetrics().density;
        float sp = getResources().getDisplayMetrics().scaledDensity;

        gridPaint.setColor(Color.parseColor("#EFEFEF"));
        gridPaint.setStrokeWidth(1f * dp);

        linePaint.setColor(lineColor);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(2.8f * dp);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        fillPaint.setStyle(Paint.Style.FILL);

        dotFillPaint.setColor(lineColor);
        dotFillPaint.setStyle(Paint.Style.FILL);

        dotStrokePaint.setColor(Color.WHITE);
        dotStrokePaint.setStyle(Paint.Style.STROKE);
        dotStrokePaint.setStrokeWidth(2f * dp);

        labelPaint.setColor(Color.parseColor("#8A8F98"));
        labelPaint.setTextSize(10f * sp);
        labelPaint.setTextAlign(Paint.Align.CENTER);

        axisTextPaint.setColor(Color.parseColor("#94A3B8"));
        axisTextPaint.setTextSize(9.5f * sp);
        axisTextPaint.setTextAlign(Paint.Align.LEFT);
    }

    public void setData(float[] values, String[] labels, int lineColor) {
        this.values = values;
        this.labels = labels;
        this.lineColor = lineColor;
        linePaint.setColor(lineColor);
        dotFillPaint.setColor(lineColor);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (values == null || values.length < 2) return;

        float dp = getResources().getDisplayMetrics().density;
        float leftPad = 30f * dp;
        float rightPad = 14f * dp;
        float topPad = 14f * dp;
        float bottomPad = 24f * dp;
        float chartW = getWidth() - leftPad - rightPad;
        float chartH = getHeight() - topPad - bottomPad;
        if (chartW <= 0 || chartH <= 0) return;

        float minVal = Float.MAX_VALUE;
        float maxVal = Float.MIN_VALUE;
        for (float v : values) {
            if (v < minVal) minVal = v;
            if (v > maxVal) maxVal = v;
        }
        float pad = Math.max(2f, (maxVal - minVal) * 0.28f);
        minVal -= pad;
        maxVal += pad;

        // Horizontal grid lines (3 lines)
        for (int i = 0; i <= 2; i++) {
            float t = i / 2f;
            float y = topPad + chartH * t;
            canvas.drawLine(leftPad, y, getWidth() - rightPad, y, gridPaint);
            float val = maxVal - t * (maxVal - minVal);
            canvas.drawText(String.format(java.util.Locale.US, "%.0f", val), 2 * dp, y + 3.5f * dp, axisTextPaint);
        }

        int n = values.length;
        float[] xs = new float[n];
        float[] ys = new float[n];
        for (int i = 0; i < n; i++) {
            xs[i] = leftPad + chartW * ((float) i / (n - 1));
            float norm = (values[i] - minVal) / (maxVal - minVal);
            ys[i] = topPad + chartH * (1f - norm);
        }

        linePath.reset();
        fillPath.reset();
        linePath.moveTo(xs[0], ys[0]);
        fillPath.moveTo(xs[0], topPad + chartH);
        fillPath.lineTo(xs[0], ys[0]);

        for (int i = 1; i < n; i++) {
            float cx = (xs[i - 1] + xs[i]) * 0.5f;
            linePath.cubicTo(cx, ys[i - 1], cx, ys[i], xs[i], ys[i]);
            fillPath.cubicTo(cx, ys[i - 1], cx, ys[i], xs[i], ys[i]);
        }
        fillPath.lineTo(xs[n - 1], topPad + chartH);
        fillPath.close();

        int transparent = Color.argb(0, Color.red(lineColor), Color.green(lineColor), Color.blue(lineColor));
        int softFill = Color.argb(54, Color.red(lineColor), Color.green(lineColor), Color.blue(lineColor));
        fillPaint.setShader(new LinearGradient(0, topPad, 0, topPad + chartH, softFill, transparent, Shader.TileMode.CLAMP));

        canvas.drawPath(fillPath, fillPaint);
        canvas.drawPath(linePath, linePaint);

        // Dots
        for (int i = 0; i < n; i++) {
            if (n <= 8 || i == 0 || i == n - 1 || i % 3 == 0) {
                canvas.drawCircle(xs[i], ys[i], (i == n - 1 ? 5f : 3.6f) * dp, dotFillPaint);
                canvas.drawCircle(xs[i], ys[i], (i == n - 1 ? 5f : 3.6f) * dp, dotStrokePaint);
            }
        }

        // X labels
        if (labels != null && labels.length > 0) {
            int ln = labels.length;
            for (int i = 0; i < ln; i++) {
                float lx = leftPad + chartW * (ln == 1 ? 0.5f : (float) i / (ln - 1));
                canvas.drawText(labels[i], lx, getHeight() - 5 * dp, labelPaint);
            }
        }
    }
}
