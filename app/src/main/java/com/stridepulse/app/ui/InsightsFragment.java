package com.stridepulse.app.ui;

import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.stridepulse.app.R;
import com.stridepulse.app.data.DataStore;
import com.stridepulse.app.data.HealthTip;
import com.stridepulse.app.ui.views.BarChartView;
import com.stridepulse.app.ui.views.LineChartView;
import com.stridepulse.app.ui.views.ZoneBarView;

import java.util.Locale;

public class InsightsFragment extends Fragment {
    private DataStore store;
    private boolean monthMode = false;

    private TextView tab7d, tab30d, tvStepsAvg, tvHrRange, tvWaterVal, tvWaterStatus, tvWellnessScore, tvWellnessTrend;
    private ProgressBar progressWater;
    private BarChartView chartSteps;
    private LineChartView chartHr;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_insights, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        store = DataStore.get(requireContext());

        tab7d = view.findViewById(R.id.tab_7d);
        tab30d = view.findViewById(R.id.tab_30d);
        tvStepsAvg = view.findViewById(R.id.tv_steps_avg);
        tvHrRange = view.findViewById(R.id.tv_hr_range);
        tvWaterVal = view.findViewById(R.id.tv_water_val);
        tvWaterStatus = view.findViewById(R.id.tv_water_status);
        tvWellnessScore = view.findViewById(R.id.tv_wellness_score);
        tvWellnessTrend = view.findViewById(R.id.tv_wellness_trend);
        progressWater = view.findViewById(R.id.progress_water);
        chartSteps = view.findViewById(R.id.chart_steps);
        chartHr = view.findViewById(R.id.chart_hr);

        ZoneBarView sleepBar = view.findViewById(R.id.sleep_bar);
        sleepBar.setSegments(new float[]{22f, 24f, 54f}, new int[]{
                Color.parseColor("#4338CA"),
                Color.parseColor("#818CF8"),
                Color.parseColor("#C7D2FE")
        });

        ZoneBarView weeklyZone = view.findViewById(R.id.weekly_zone_bar);
        weeklyZone.setSegments(new float[]{14f, 34f, 30f, 16f, 6f}, new int[]{
                ContextCompat.getColor(requireContext(), R.color.zone_1),
                ContextCompat.getColor(requireContext(), R.color.zone_2),
                ContextCompat.getColor(requireContext(), R.color.zone_3),
                ContextCompat.getColor(requireContext(), R.color.zone_4),
                ContextCompat.getColor(requireContext(), R.color.zone_5)
        });

        tab7d.setOnClickListener(v -> {
            monthMode = false;
            updatePeriodUI();
        });
        tab30d.setOnClickListener(v -> {
            monthMode = true;
            updatePeriodUI();
        });

        view.findViewById(R.id.btn_water_plus).setOnClickListener(v -> {
            store.adjustWaterMl(250);
            updateWaterUI();
        });
        view.findViewById(R.id.btn_water_minus).setOnClickListener(v -> {
            store.adjustWaterMl(-250);
            updateWaterUI();
        });

        populateTips(view.findViewById(R.id.tips_container));
        updateWaterUI();
        updatePeriodUI();
    }

    private void updatePeriodUI() {
        int orange = ContextCompat.getColor(requireContext(), R.color.brand_orange);
        int textSec = ContextCompat.getColor(requireContext(), R.color.text_secondary);

        GradientDrawable activeBg = new GradientDrawable();
        activeBg.setColor(orange);
        activeBg.setCornerRadius(999f);

        if (!monthMode) {
            tab7d.setBackground(activeBg);
            tab7d.setTextColor(Color.WHITE);
            tab30d.setBackground(null);
            tab30d.setTextColor(textSec);
            tvWellnessScore.setText("84 / 100");
            tvWellnessTrend.setText("+4 pts this week");
            tvHrRange.setText("58–61 bpm");
        } else {
            tab30d.setBackground(activeBg);
            tab30d.setTextColor(Color.WHITE);
            tab7d.setBackground(null);
            tab7d.setTextColor(textSec);
            tvWellnessScore.setText("82 / 100");
            tvWellnessTrend.setText("+7 pts in 30 days");
            tvHrRange.setText("58–63 bpm");
        }

        float[] steps = store.getStepsData(monthMode);
        String[] stepLabels = store.getStepsLabels(monthMode);
        chartSteps.setData(steps, stepLabels, store.getDailyStepGoal(), orange);

        float sum = 0f;
        for (float s : steps) sum += s;
        tvStepsAvg.setText(String.format(Locale.US, "Avg %,.0f / day", sum / steps.length));

        chartHr.setData(store.getRestingHrData(monthMode), store.getHrLabels(monthMode),
                ContextCompat.getColor(requireContext(), R.color.heart_red));
    }

    private void updateWaterUI() {
        int ml = store.getWaterMl();
        int goal = 2500;
        tvWaterVal.setText(String.format(Locale.US, "%.2f / %.2f L", ml / 1000.0, goal / 1000.0));
        progressWater.setMax(goal);
        progressWater.setProgress(Math.min(goal, ml));
        int pct = (int) Math.round((ml * 100.0) / goal);
        tvWaterStatus.setText(ml >= goal ? "Daily hydration goal reached!" : pct + "% of daily goal");
    }

    private void populateTips(LinearLayout container) {
        container.removeAllViews();
        LayoutInflater inf = LayoutInflater.from(requireContext());
        for (HealthTip tip : store.getHealthTips()) {
            View card = inf.inflate(R.layout.item_health_tip, container, false);
            int color = ContextCompat.getColor(requireContext(), tip.colorRes);
            int tint = ContextCompat.getColor(requireContext(), tip.tintColorRes);

            FrameLayout iconBg = card.findViewById(R.id.tip_icon_bg);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(tint);
            iconBg.setBackground(circle);

            ImageView iv = card.findViewById(R.id.iv_tip_icon);
            iv.setImageResource(tip.iconRes);
            iv.setImageTintList(ColorStateList.valueOf(color));

            TextView cat = card.findViewById(R.id.tv_tip_category);
            cat.setText(tip.category);
            cat.setTextColor(color);

            ((TextView) card.findViewById(R.id.tv_tip_title)).setText(tip.title);
            ((TextView) card.findViewById(R.id.tv_tip_summary)).setText(tip.summary);

            card.setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                    .setTitle(tip.title)
                    .setMessage(tip.detail + "\n\nNote: General wellness guidance only, not medical advice.")
                    .setPositiveButton("OK", null)
                    .show());

            container.addView(card);
        }
    }
}
