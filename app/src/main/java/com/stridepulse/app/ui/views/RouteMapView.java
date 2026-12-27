package com.stridepulse.app.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.PointF;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RouteMapView extends View {
    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint parkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint waterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint roadPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint routeGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint routePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path fullRoutePath = new Path();
    private final Path drawPath = new Path();
    private final Path clipPath = new Path();
    private final PathMeasure pathMeasure = new PathMeasure();
    private final RectF boundsRect = new RectF();

    private int seed = 11;
    private float progress = 1.0f;
    private float cornerRadiusPx = 0f;
    private boolean liveMode = false;
    private final List<PointF> normalizedPoints = new ArrayList<>();

    public RouteMapView(Context context) {
        super(context);
        init();
    }

    public RouteMapView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public RouteMapView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float dp = getResources().getDisplayMetrics().density;
        cornerRadiusPx = 12f * dp;

        bgPaint.setColor(Color.parseColor("#EEF2ED"));
        parkPaint.setColor(Color.parseColor("#D6EAD2"));
        waterPaint.setColor(Color.parseColor("#CDE7F6"));

        roadPaint.setColor(Color.parseColor("#FFFFFF"));
        roadPaint.setStyle(Paint.Style.STROKE);
        roadPaint.setStrokeWidth(2.2f * dp);

        routeGlowPaint.setColor(Color.parseColor("#44FC4C02"));
        routeGlowPaint.setStyle(Paint.Style.STROKE);
        routeGlowPaint.setStrokeWidth(9f * dp);
        routeGlowPaint.setStrokeCap(Paint.Cap.ROUND);
        routeGlowPaint.setStrokeJoin(Paint.Join.ROUND);

        routePaint.setColor(Color.parseColor("#FC4C02"));
        routePaint.setStyle(Paint.Style.STROKE);
        routePaint.setStrokeWidth(3.6f * dp);
        routePaint.setStrokeCap(Paint.Cap.ROUND);
        routePaint.setStrokeJoin(Paint.Join.ROUND);

        dotFillPaint.setStyle(Paint.Style.FILL);
        dotStrokePaint.setColor(Color.WHITE);
        dotStrokePaint.setStyle(Paint.Style.STROKE);
        dotStrokePaint.setStrokeWidth(2.2f * dp);

        generateRoutePoints();
    }

    public void setRouteSeed(int seed) {
        if (this.seed != seed) {
            this.seed = seed;
            generateRoutePoints();
            rebuildPath(getWidth(), getHeight());
            invalidate();
        }
    }

    public void setProgress(float progress) {
        this.progress = Math.max(0f, Math.min(1f, progress));
        invalidate();
    }

    public void setLiveMode(boolean liveMode) {
        this.liveMode = liveMode;
        invalidate();
    }

    public void setCornerRadiusDp(float dpVal) {
        this.cornerRadiusPx = dpVal * getResources().getDisplayMetrics().density;
        invalidate();
    }

    private void generateRoutePoints() {
        normalizedPoints.clear();
        Random rng = new Random(seed * 997L + 17L);
        int count = 14;
        float cx = 0.5f;
        float cy = 0.5f;
        float baseRx = 0.30f + rng.nextFloat() * 0.08f;
        float baseRy = 0.28f + rng.nextFloat() * 0.09f;
        float startAngle = rng.nextFloat() * (float) Math.PI * 2f;

        for (int i = 0; i < count; i++) {
            float t = (float) i / (count - 1);
            float angle = startAngle + t * (float) Math.PI * 1.92f;
            float wobble = 0.72f + rng.nextFloat() * 0.45f;
            float px = cx + (float) Math.cos(angle) * baseRx * wobble;
            float py = cy + (float) Math.sin(angle) * baseRy * wobble;
            px = Math.max(0.14f, Math.min(0.86f, px));
            py = Math.max(0.16f, Math.min(0.84f, py));
            normalizedPoints.add(new PointF(px, py));
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        boundsRect.set(0, 0, w, h);
        clipPath.reset();
        clipPath.addRoundRect(boundsRect, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW);
        rebuildPath(w, h);
    }

    private void rebuildPath(int w, int h) {
        fullRoutePath.reset();
        if (w <= 0 || h <= 0 || normalizedPoints.size() < 2) return;

        PointF first = normalizedPoints.get(0);
        fullRoutePath.moveTo(first.x * w, first.y * h);
        for (int i = 1; i < normalizedPoints.size(); i++) {
            PointF prev = normalizedPoints.get(i - 1);
            PointF curr = normalizedPoints.get(i);
            float midX = ((prev.x + curr.x) * 0.5f) * w;
            float midY = ((prev.y + curr.y) * 0.5f) * h;
            fullRoutePath.quadTo(prev.x * w, prev.y * h, midX, midY);
        }
        PointF last = normalizedPoints.get(normalizedPoints.size() - 1);
        fullRoutePath.lineTo(last.x * w, last.y * h);
        pathMeasure.setPath(fullRoutePath, false);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        float dp = getResources().getDisplayMetrics().density;

        canvas.save();
        canvas.clipPath(clipPath);

        // Base map surface
        canvas.drawRect(0, 0, w, h, bgPaint);

        // Decorative parks based on seed
        Random rng = new Random(seed * 31L + 7L);
        canvas.drawRoundRect(
                w * (0.04f + rng.nextFloat() * 0.1f),
                h * (0.08f + rng.nextFloat() * 0.12f),
                w * (0.32f + rng.nextFloat() * 0.14f),
                h * (0.48f + rng.nextFloat() * 0.18f),
                18 * dp, 18 * dp, parkPaint);
        canvas.drawRoundRect(
                w * (0.62f + rng.nextFloat() * 0.08f),
                h * (0.42f + rng.nextFloat() * 0.12f),
                w * 0.96f,
                h * 0.92f,
                22 * dp, 22 * dp, parkPaint);

        // Subtle curved river / water band
        Path waterPath = new Path();
        float wy = h * (0.16f + (seed % 5) * 0.12f);
        waterPath.moveTo(-10 * dp, wy);
        waterPath.cubicTo(w * 0.3f, wy - 26 * dp, w * 0.65f, wy + 34 * dp, w + 10 * dp, wy - 8 * dp);
        waterPaint.setStyle(Paint.Style.STROKE);
        waterPaint.setStrokeWidth(18 * dp);
        waterPaint.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawPath(waterPath, waterPaint);

        // Clean street grid
        for (int i = 1; i <= 4; i++) {
            float x = w * (i * 0.2f);
            canvas.drawLine(x, 0, x + (i % 2 == 0 ? 12 : -10) * dp, h, roadPaint);
        }
        for (int j = 1; j <= 3; j++) {
            float y = h * (j * 0.25f);
            canvas.drawLine(0, y, w, y + (j % 2 == 0 ? -8 : 10) * dp, roadPaint);
        }

        // Draw route up to progress
        float length = pathMeasure.getLength();
        if (length > 0f && progress > 0f) {
            drawPath.reset();
            float stopD = length * progress;
            pathMeasure.getSegment(0f, stopD, drawPath, true);
            canvas.drawPath(drawPath, routeGlowPaint);
            canvas.drawPath(drawPath, routePaint);

            float[] startPos = new float[2];
            float[] endPos = new float[2];
            pathMeasure.getPosTan(0f, startPos, null);
            pathMeasure.getPosTan(stopD, endPos, null);

            // Start marker (green)
            dotFillPaint.setColor(Color.parseColor("#10B981"));
            canvas.drawCircle(startPos[0], startPos[1], 5.2f * dp, dotFillPaint);
            canvas.drawCircle(startPos[0], startPos[1], 5.2f * dp, dotStrokePaint);

            // End/current marker (orange)
            if (liveMode) {
                dotFillPaint.setColor(Color.parseColor("#44FC4C02"));
                canvas.drawCircle(endPos[0], endPos[1], 11f * dp, dotFillPaint);
            }
            dotFillPaint.setColor(Color.parseColor("#FC4C02"));
            canvas.drawCircle(endPos[0], endPos[1], 5.8f * dp, dotFillPaint);
            canvas.drawCircle(endPos[0], endPos[1], 5.8f * dp, dotStrokePaint);
        } else if (liveMode && !normalizedPoints.isEmpty()) {
            PointF p = normalizedPoints.get(0);
            dotFillPaint.setColor(Color.parseColor("#44FC4C02"));
            canvas.drawCircle(p.x * w, p.y * h, 11f * dp, dotFillPaint);
            dotFillPaint.setColor(Color.parseColor("#FC4C02"));
            canvas.drawCircle(p.x * w, p.y * h, 6f * dp, dotFillPaint);
            canvas.drawCircle(p.x * w, p.y * h, 6f * dp, dotStrokePaint);
        }

        canvas.restore();
    }
}
