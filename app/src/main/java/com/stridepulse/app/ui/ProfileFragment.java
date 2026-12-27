package com.stridepulse.app.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import com.stridepulse.app.R;
import com.stridepulse.app.data.DataStore;

import java.util.Locale;

public class ProfileFragment extends Fragment {
    private DataStore store;
    private TextView tvAvatar, tvName, tvActivities, tvTotalDist, tvTotalTime, tvTotalElev;
    private TextView tvGoalKmLabel, tvGoalStepsLabel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        store = DataStore.get(requireContext());

        tvAvatar = view.findViewById(R.id.tv_profile_avatar);
        tvName = view.findViewById(R.id.tv_profile_name);
        tvActivities = view.findViewById(R.id.tv_prof_activities);
        tvTotalDist = view.findViewById(R.id.tv_total_dist);
        tvTotalTime = view.findViewById(R.id.tv_total_time);
        tvTotalElev = view.findViewById(R.id.tv_total_elev);
        tvGoalKmLabel = view.findViewById(R.id.tv_goal_km_label);
        tvGoalStepsLabel = view.findViewById(R.id.tv_goal_steps_label);

        SeekBar seekKm = view.findViewById(R.id.seek_weekly_goal);
        seekKm.setProgress(Math.round(store.getWeeklyGoalKm()) - 5);
        seekKm.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float km = progress + 5f;
                store.setWeeklyGoalKm(km);
                updateGoalLabels();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        SeekBar seekSteps = view.findViewById(R.id.seek_step_goal);
        seekSteps.setProgress((store.getDailyStepGoal() - 4000) / 1000);
        seekSteps.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int steps = 4000 + progress * 1000;
                store.setDailyStepGoal(steps);
                updateGoalLabels();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        SwitchCompat switchMiles = view.findViewById(R.id.switch_miles);
        switchMiles.setChecked(store.isUseMiles());
        switchMiles.setOnCheckedChangeListener((buttonView, isChecked) -> {
            store.setUseMiles(isChecked);
            refresh();
        });

        view.findViewById(R.id.btn_edit_name).setOnClickListener(v -> showEditNameDialog());
        view.findViewById(R.id.btn_reset_demo).setOnClickListener(v ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Reset Demo Data?")
                        .setMessage("This restores the original sample activities, goals, and hydration count.")
                        .setPositiveButton("Reset", (d, w) -> {
                            store.resetDemoData();
                            switchMiles.setChecked(false);
                            seekKm.setProgress(Math.round(store.getWeeklyGoalKm()) - 5);
                            seekSteps.setProgress((store.getDailyStepGoal() - 4000) / 1000);
                            refresh();
                            Toast.makeText(requireContext(), "Demo data reset", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());

        refresh();
        com.stridepulse.app.vetinstant.VetInstantSection.attach((ViewGroup) ((ViewGroup) view).getChildAt(0));
    }

    private void showEditNameDialog() {
        EditText input = new EditText(requireContext());
        input.setText(store.getAthleteName());
        input.setSelection(store.getAthleteName().length());
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        input.setPadding(pad, pad, pad, pad);

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit Athlete Name")
                .setView(input)
                .setPositiveButton("Save", (d, w) -> {
                    store.setAthleteName(input.getText().toString());
                    refresh();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateGoalLabels() {
        boolean miles = store.isUseMiles();
        float km = store.getWeeklyGoalKm();
        if (miles) {
            tvGoalKmLabel.setText(String.format(Locale.US, "%.1f mi", km * 0.621371));
        } else {
            tvGoalKmLabel.setText(String.format(Locale.US, "%.0f km", km));
        }
        tvGoalStepsLabel.setText(String.format(Locale.US, "%,d steps", store.getDailyStepGoal()));
    }

    private void refresh() {
        String name = store.getAthleteName();
        tvName.setText(name);
        tvAvatar.setText(DataStore.makeInitials(name));
        tvActivities.setText(String.valueOf(store.getMyActivityCount()));

        boolean miles = store.isUseMiles();
        double dist = store.getMyTotalDistanceKm();
        tvTotalDist.setText(String.format(Locale.US, "%.1f %s",
                miles ? dist * 0.621371 : dist, miles ? "mi" : "km"));

        int totalMin = store.getMyTotalDurationMin();
        tvTotalTime.setText(String.format(Locale.US, "%dh %02dm", totalMin / 60, totalMin % 60));

        int elev = store.getMyTotalElevationM();
        tvTotalElev.setText(miles ? Math.round(elev * 3.28084) + " ft" : elev + " m");
        updateGoalLabels();
    }
}
