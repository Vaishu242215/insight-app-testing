package com.stridepulse.app;

import android.graphics.Color;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.stridepulse.app.data.ActivityItem;
import com.stridepulse.app.data.DataStore;
import com.stridepulse.app.ui.views.RouteMapView;
import com.stridepulse.app.ui.views.ZoneBarView;

import java.util.Locale;

public class ActivityDetailActivity extends AppCompatActivity {
    public static final String EXTRA_ACTIVITY_ID = "extra_activity_id";

    private DataStore store;
    private ActivityItem item;
    private MaterialButton btnKudos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        store = DataStore.get(this);
        String id = getIntent().getStringExtra(EXTRA_ACTIVITY_ID);
        item = store.getActivityById(id);
        if (item == null) {
            finish();
            return;
        }

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        boolean miles = store.isUseMiles();
        ((TextView) findViewById(R.id.tv_detail_type)).setText(item.type);
        ((TextView) findViewById(R.id.tv_detail_title)).setText(item.title);
        ((TextView) findViewById(R.id.tv_detail_meta)).setText(item.athleteName + " • " + item.timestamp);
        ((TextView) findViewById(R.id.tv_detail_desc)).setText(
                item.description == null || item.description.isEmpty() ? "Logged in StridePulse." : item.description);

        RouteMapView map = findViewById(R.id.detail_route_map);
        map.setRouteSeed(item.routeSeed);
        map.setProgress(1f);

        ((TextView) findViewById(R.id.tv_stat_dist)).setText(item.getFormattedDistance(miles));
        ((TextView) findViewById(R.id.tv_stat_time)).setText(item.getFormattedDuration());
        ((TextView) findViewById(R.id.tv_stat_pace_label)).setText("Ride".equalsIgnoreCase(item.type) ? "AVG SPEED" : "AVG PACE");
        ((TextView) findViewById(R.id.tv_stat_pace)).setText(item.getFormattedPaceOrSpeed(miles));
        ((TextView) findViewById(R.id.tv_stat_elev)).setText(item.getFormattedElevation(miles));
        ((TextView) findViewById(R.id.tv_stat_hr)).setText(item.avgHeartRate + " / " + item.maxHeartRate + " bpm");
        ((TextView) findViewById(R.id.tv_stat_cal)).setText(item.calories + " kcal");

        ZoneBarView zoneBar = findViewById(R.id.detail_zone_bar);
        zoneBar.setSegments(item.zonePercents, new int[]{
                ContextCompat.getColor(this, R.color.zone_1),
                ContextCompat.getColor(this, R.color.zone_2),
                ContextCompat.getColor(this, R.color.zone_3),
                ContextCompat.getColor(this, R.color.zone_4),
                ContextCompat.getColor(this, R.color.zone_5)
        });
        ((TextView) findViewById(R.id.tv_zone_summary)).setText(String.format(Locale.US,
                "Z1 %.0f%%  •  Z2 %.0f%%  •  Z3 %.0f%%  •  Z4 %.0f%%  •  Z5 %.0f%%",
                item.zonePercents[0], item.zonePercents[1], item.zonePercents[2],
                item.zonePercents[3], item.zonePercents[4]));

        LinearLayout commentsContainer = findViewById(R.id.comments_container);
        if (item.comments.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("No comments yet — encourage this effort!");
            tv.setTextColor(Color.parseColor("#8A8F98"));
            tv.setTextSize(13f);
            commentsContainer.addView(tv);
        } else {
            for (String c : item.comments) {
                TextView tv = new TextView(this);
                tv.setText(c);
                tv.setTextColor(Color.parseColor("#3F3F46"));
                tv.setTextSize(13.5f);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.topMargin = (int) (6 * getResources().getDisplayMetrics().density);
                tv.setLayoutParams(lp);
                commentsContainer.addView(tv);
            }
        }

        btnKudos = findViewById(R.id.btn_detail_kudos);
        updateKudosButton();
        btnKudos.setOnClickListener(v -> {
            store.toggleKudos(item.id);
            updateKudosButton();
        });
    }

    private void updateKudosButton() {
        if (item.likedByMe) {
            btnKudos.setText("Kudos Given (" + item.kudosCount + ")");
            btnKudos.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.recovery_green)));
        } else {
            btnKudos.setText("Give Kudos (" + item.kudosCount + ")");
            btnKudos.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.brand_orange)));
        }
    }
}
