package com.stridepulse.app.ui;

import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.stridepulse.app.MainActivity;
import com.stridepulse.app.R;
import com.stridepulse.app.data.DataStore;
import com.stridepulse.app.ui.views.RouteMapView;

import java.util.Locale;
import java.util.Random;

public class RecordFragment extends Fragment {
    private DataStore store;
    private RouteMapView recordMap;
    private TextView tvStatus, tvTime, tvDist, tvHr, tvCal;
    private TextView chipRun, chipRide, chipWalk, chipHike;
    private MaterialButton btnToggle, btnFinish;

    private String selectedType = "Run";
    private boolean running = false;
    private boolean hasStarted = false;
    private int elapsedSec = 0;
    private double distanceKm = 0.0;
    private int currentHr = 132;
    private int routeSeed = 123;
    private final Random rng = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            elapsedSec++;
            double kmPerSec = selectedType.equals("Ride") ? 0.0095 :
                    selectedType.equals("Walk") ? 0.0022 :
                            selectedType.equals("Hike") ? 0.0018 : 0.0046;
            distanceKm += kmPerSec;
            int targetHr = selectedType.equals("Walk") ? 108 : selectedType.equals("Ride") ? 138 : 151;
            currentHr = targetHr + rng.nextInt(9) - 4;
            updateMetricsUI();
            handler.postDelayed(this, 1000);
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_record, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        store = DataStore.get(requireContext());
        routeSeed = 50 + rng.nextInt(200);

        recordMap = view.findViewById(R.id.record_map);
        recordMap.setRouteSeed(routeSeed);
        recordMap.setLiveMode(true);
        recordMap.setProgress(0f);

        tvStatus = view.findViewById(R.id.tv_record_status);
        tvTime = view.findViewById(R.id.tv_live_time);
        tvDist = view.findViewById(R.id.tv_live_dist);
        tvHr = view.findViewById(R.id.tv_live_hr);
        tvCal = view.findViewById(R.id.tv_live_cal);
        btnToggle = view.findViewById(R.id.btn_record_toggle);
        btnFinish = view.findViewById(R.id.btn_record_finish);

        chipRun = view.findViewById(R.id.chip_run);
        chipRide = view.findViewById(R.id.chip_ride);
        chipWalk = view.findViewById(R.id.chip_walk);
        chipHike = view.findViewById(R.id.chip_hike);

        chipRun.setOnClickListener(v -> selectType("Run"));
        chipRide.setOnClickListener(v -> selectType("Ride"));
        chipWalk.setOnClickListener(v -> selectType("Walk"));
        chipHike.setOnClickListener(v -> selectType("Hike"));

        btnToggle.setOnClickListener(v -> {
            if (!running) {
                running = true;
                hasStarted = true;
                tvStatus.setText("Recording live " + selectedType.toLowerCase(Locale.US) + "…");
                btnToggle.setText("Pause");
                btnToggle.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#18181B")));
                btnFinish.setVisibility(View.VISIBLE);
                handler.postDelayed(ticker, 1000);
            } else {
                running = false;
                handler.removeCallbacks(ticker);
                tvStatus.setText("Paused");
                btnToggle.setText("Resume");
                btnToggle.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(requireContext(), R.color.brand_orange)));
            }
        });

        btnFinish.setOnClickListener(v -> {
            running = false;
            handler.removeCallbacks(ticker);
            showSaveDialog();
        });

        selectType("Run");
        updateMetricsUI();
    }

    private void selectType(String type) {
        if (hasStarted) return;
        selectedType = type;
        styleChip(chipRun, "Run".equals(type));
        styleChip(chipRide, "Ride".equals(type));
        styleChip(chipWalk, "Walk".equals(type));
        styleChip(chipHike, "Hike".equals(type));
    }

    private void styleChip(TextView chip, boolean active) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(999f);
        if (active) {
            bg.setColor(ContextCompat.getColor(requireContext(), R.color.brand_orange));
            chip.setTextColor(Color.WHITE);
        } else {
            bg.setColor(Color.WHITE);
            bg.setStroke((int) getResources().getDisplayMetrics().density, Color.parseColor("#E4E7EC"));
            chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        }
        chip.setBackground(bg);
    }

    private void updateMetricsUI() {
        int m = elapsedSec / 60;
        int s = elapsedSec % 60;
        tvTime.setText(String.format(Locale.US, "%02d:%02d", m, s));

        boolean miles = store.isUseMiles();
        double shownDist = miles ? distanceKm * 0.621371 : distanceKm;
        tvDist.setText(String.format(Locale.US, "%.2f %s", shownDist, miles ? "mi" : "km"));
        tvHr.setText(hasStarted ? currentHr + " bpm" : "-- bpm");

        int kcal = (int) Math.round(distanceKm * (selectedType.equals("Ride") ? 28 : 66));
        tvCal.setText(kcal + " kcal");

        float mapProg = Math.min(1f, elapsedSec / 60f);
        recordMap.setProgress(mapProg);
    }

    private void showSaveDialog() {
        EditText input = new EditText(requireContext());
        String defaultTitle = "Evening " + selectedType;
        input.setText(defaultTitle);
        input.setSelection(defaultTitle.length());
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        input.setPadding(pad, pad, pad, pad);

        int kcal = Math.max(12, (int) Math.round(distanceKm * (selectedType.equals("Ride") ? 28 : 66)));
        int min = Math.max(1, (int) Math.round(elapsedSec / 60.0));
        double finalDist = Math.max(0.15, distanceKm);

        new AlertDialog.Builder(requireContext())
                .setTitle("Save " + selectedType)
                .setMessage(String.format(Locale.US, "Great effort! Save %.2f km (%s) to your feed?",
                        store.isUseMiles() ? finalDist * 0.621371 : finalDist,
                        tvTime.getText().toString()))
                .setView(input)
                .setPositiveButton("Save", (d, w) -> {
                    String title = input.getText().toString().trim();
                    if (title.isEmpty()) title = defaultTitle;
                    store.addActivity(title, selectedType, finalDist, min, currentHr, kcal, routeSeed);
                    resetTracker();
                    Toast.makeText(requireContext(), "Saved to Activity Feed!", Toast.LENGTH_SHORT).show();
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).navigateToHome();
                    }
                })
                .setNeutralButton("Discard", (d, w) -> resetTracker())
                .setNegativeButton("Resume", (d, w) -> {
                    running = true;
                    tvStatus.setText("Recording live " + selectedType.toLowerCase(Locale.US) + "…");
                    btnToggle.setText("Pause");
                    btnToggle.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#18181B")));
                    handler.postDelayed(ticker, 1000);
                })
                .setCancelable(false)
                .show();
    }

    private void resetTracker() {
        running = false;
        hasStarted = false;
        elapsedSec = 0;
        distanceKm = 0.0;
        routeSeed = 50 + rng.nextInt(200);
        recordMap.setRouteSeed(routeSeed);
        recordMap.setProgress(0f);
        tvStatus.setText("Simulated GPS ready • Demo tracker");
        btnToggle.setText("Start Workout");
        btnToggle.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), R.color.brand_orange)));
        btnFinish.setVisibility(View.GONE);
        updateMetricsUI();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        running = false;
        handler.removeCallbacks(ticker);
    }
}
