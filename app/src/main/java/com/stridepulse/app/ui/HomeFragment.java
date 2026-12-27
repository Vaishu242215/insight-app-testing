package com.stridepulse.app.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.stridepulse.app.ActivityDetailActivity;
import com.stridepulse.app.R;
import com.stridepulse.app.data.ActivityItem;
import com.stridepulse.app.data.DataStore;
import com.stridepulse.app.ui.views.CircularProgressView;

import java.util.Calendar;
import java.util.Locale;

public class HomeFragment extends Fragment {
    private DataStore store;
    private ActivityAdapter adapter;
    private TextView tvGreeting, tvWeeklyValue, tvWeeklyPct, tvFeedCount, tvHomeKcal;
    private ProgressBar progressWeekly;
    private LinearLayout weekDotsContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        store = DataStore.get(requireContext());

        tvGreeting = view.findViewById(R.id.tv_greeting);
        tvWeeklyValue = view.findViewById(R.id.tv_weekly_value);
        tvWeeklyPct = view.findViewById(R.id.tv_weekly_pct);
        tvFeedCount = view.findViewById(R.id.tv_feed_count);
        tvHomeKcal = view.findViewById(R.id.tv_home_kcal);
        progressWeekly = view.findViewById(R.id.progress_weekly);
        weekDotsContainer = view.findViewById(R.id.week_dots_container);

        CircularProgressView ring = view.findViewById(R.id.readiness_ring);
        ring.setData(84, 100, ContextCompat.getColor(requireContext(), R.color.brand_orange), "READY");

        view.findViewById(R.id.btn_notifications).setOnClickListener(v ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Today's Health Tip")
                        .setMessage("Your resting heart rate is down 3 bpm this week and your hydration is at "
                                + (store.getWaterMl() / 1000.0) + " L. Keep up the balanced routine!")
                        .setPositiveButton("Got it", null)
                        .show());

        RecyclerView rv = view.findViewById(R.id.rv_feed);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ActivityAdapter(store.getActivities(), store.isUseMiles(), new ActivityAdapter.Listener() {
            @Override
            public void onItemClick(ActivityItem item) {
                Intent i = new Intent(requireContext(), ActivityDetailActivity.class);
                i.putExtra(ActivityDetailActivity.EXTRA_ACTIVITY_ID, item.id);
                startActivity(i);
            }

            @Override
            public void onKudosClick(ActivityItem item, int position) {
                store.toggleKudos(item.id);
                adapter.notifyItemChanged(position);
            }

            @Override
            public void onCommentClick(ActivityItem item, int position) {
                showCommentDialog(item, position);
            }
        });
        rv.setAdapter(adapter);
        buildWeekDots();
        refreshHeader();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (store != null && adapter != null) {
            adapter.setUseMiles(store.isUseMiles());
            refreshHeader();
        }
    }

    private void refreshHeader() {
        String first = store.getAthleteName().split("\\s+")[0];
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String part = hour < 12 ? "Good morning" : (hour < 17 ? "Good afternoon" : "Good evening");
        tvGreeting.setText(part + ", " + first);

        boolean miles = store.isUseMiles();
        double doneKm = store.getMyTotalDistanceKm();
        double goalKm = store.getWeeklyGoalKm();
        double shownDone = miles ? doneKm * 0.621371 : doneKm;
        double shownGoal = miles ? goalKm * 0.621371 : goalKm;
        String unit = miles ? "mi" : "km";

        tvWeeklyValue.setText(String.format(Locale.US, "%.1f / %.1f %s", shownDone, shownGoal, unit));
        int pct = (int) Math.min(100, Math.round((doneKm / Math.max(1.0, goalKm)) * 100.0));
        progressWeekly.setProgress(pct);
        tvWeeklyPct.setText(pct + "% completed • 5-day streak");
        tvHomeKcal.setText(Math.min(9999, 280 + store.getMyActivityCount() * 68) + " kcal");

        int total = store.getActivities().size();
        tvFeedCount.setText(total + (total == 1 ? " activity" : " activities"));
    }

    private void buildWeekDots() {
        weekDotsContainer.removeAllViews();
        String[] days = {"M", "T", "W", "T", "F", "S", "S"};
        boolean[] active = {true, true, false, true, true, false, true};
        float dp = getResources().getDisplayMetrics().density;

        for (int i = 0; i < days.length; i++) {
            TextView tv = new TextView(requireContext());
            tv.setText(days[i]);
            tv.setGravity(Gravity.CENTER);
            tv.setTextSize(9.5f);
            tv.setTypeface(tv.getTypeface(), android.graphics.Typeface.BOLD);

            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(active[i] ? Color.parseColor("#FC4C02") : Color.parseColor("#E5E7EB"));
            tv.setBackground(bg);
            tv.setTextColor(active[i] ? Color.WHITE : Color.parseColor("#8A8F98"));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams((int) (18 * dp), (int) (18 * dp));
            lp.leftMargin = (int) (4 * dp);
            tv.setLayoutParams(lp);
            weekDotsContainer.addView(tv);
        }
    }

    private void showCommentDialog(ActivityItem item, int position) {
        EditText input = new EditText(requireContext());
        input.setHint("Write an encouraging note...");
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        input.setPadding(pad, pad, pad, pad);

        StringBuilder existing = new StringBuilder();
        for (String c : item.comments) {
            existing.append("• ").append(c).append("\n");
        }
        new AlertDialog.Builder(requireContext())
                .setTitle("Comments")
                .setMessage(existing.length() == 0 ? "No comments yet." : existing.toString().trim())
                .setView(input)
                .setPositiveButton("Post", (d, w) -> {
                    String txt = input.getText().toString().trim();
                    if (!txt.isEmpty()) {
                        store.addComment(item.id, txt);
                        adapter.notifyItemChanged(position);
                        Toast.makeText(requireContext(), "Comment added!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }
}
