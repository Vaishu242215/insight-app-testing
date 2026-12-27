package com.stridepulse.app.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.stridepulse.app.R;
import com.stridepulse.app.data.ActivityItem;
import com.stridepulse.app.ui.views.RouteMapView;

import java.util.List;

public class ActivityAdapter extends RecyclerView.Adapter<ActivityAdapter.ViewHolder> {

    public interface Listener {
        void onItemClick(ActivityItem item);
        void onKudosClick(ActivityItem item, int position);
        void onCommentClick(ActivityItem item, int position);
    }

    private final List<ActivityItem> items;
    private final Listener listener;
    private boolean useMiles;

    public ActivityAdapter(List<ActivityItem> items, boolean useMiles, Listener listener) {
        this.items = items;
        this.useMiles = useMiles;
        this.listener = listener;
    }

    public void setUseMiles(boolean useMiles) {
        this.useMiles = useMiles;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_activity, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Context ctx = h.itemView.getContext();
        ActivityItem item = items.get(position);

        h.tvAvatar.setText(item.athleteInitials);
        GradientDrawable avatarBg = new GradientDrawable();
        avatarBg.setShape(GradientDrawable.OVAL);
        avatarBg.setColor(item.avatarColor);
        h.tvAvatar.setBackground(avatarBg);

        h.tvAthleteName.setText(item.athleteName);
        h.tvTimestamp.setText(item.timestamp);
        h.tvTypeBadge.setText(item.type);
        h.ivTypeIcon.setImageResource(getIconForType(item.type));

        h.tvTitle.setText(item.title);
        h.tvDesc.setText(item.description);
        h.tvDesc.setVisibility(item.description == null || item.description.isEmpty() ? View.GONE : View.VISIBLE);

        h.tvDistance.setText(item.getFormattedDistance(useMiles));
        h.tvPaceLabel.setText("Ride".equalsIgnoreCase(item.type) ? "Speed" : "Pace");
        h.tvPace.setText(item.getFormattedPaceOrSpeed(useMiles));
        h.tvTime.setText(item.getFormattedDuration());
        h.tvHr.setText(item.avgHeartRate + " bpm");
        h.tvCalories.setText(item.calories + " kcal");

        h.routeMap.setRouteSeed(item.routeSeed);
        h.routeMap.setProgress(1f);

        int orange = ContextCompat.getColor(ctx, R.color.brand_orange);
        int secondary = ContextCompat.getColor(ctx, R.color.text_secondary);
        if (item.likedByMe) {
            h.ivKudos.setImageResource(R.drawable.ic_heart_filled);
            h.ivKudos.setImageTintList(ColorStateList.valueOf(orange));
            h.tvKudos.setTextColor(orange);
            h.btnKudos.setBackgroundResource(R.drawable.bg_pill_orange_tint);
        } else {
            h.ivKudos.setImageResource(R.drawable.ic_heart_outline);
            h.ivKudos.setImageTintList(ColorStateList.valueOf(secondary));
            h.tvKudos.setTextColor(secondary);
            h.btnKudos.setBackgroundResource(R.drawable.bg_pill_muted);
        }
        h.tvKudos.setText(item.kudosCount + (item.kudosCount == 1 ? " kudo" : " kudos"));
        h.tvComments.setText(String.valueOf(item.commentCount));

        h.itemView.setOnClickListener(v -> listener.onItemClick(item));
        h.btnKudos.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                v.animate().scaleX(1.12f).scaleY(1.12f).setDuration(90)
                        .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(90).start())
                        .start();
                listener.onKudosClick(item, pos);
            }
        });
        h.btnComment.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                listener.onCommentClick(item, pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static int getIconForType(String type) {
        if ("Ride".equalsIgnoreCase(type)) return R.drawable.ic_bike;
        if ("Walk".equalsIgnoreCase(type)) return R.drawable.ic_walk;
        if ("Hike".equalsIgnoreCase(type)) return R.drawable.ic_hike;
        return R.drawable.ic_run;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAvatar, tvAthleteName, tvTimestamp, tvTypeBadge;
        TextView tvTitle, tvDesc, tvDistance, tvPaceLabel, tvPace, tvTime, tvHr;
        TextView tvKudos, tvComments, tvCalories;
        ImageView ivTypeIcon, ivKudos;
        LinearLayout btnKudos, btnComment;
        RouteMapView routeMap;

        ViewHolder(@NonNull View v) {
            super(v);
            tvAvatar = v.findViewById(R.id.tv_avatar);
            tvAthleteName = v.findViewById(R.id.tv_athlete_name);
            tvTimestamp = v.findViewById(R.id.tv_timestamp);
            tvTypeBadge = v.findViewById(R.id.tv_type_badge);
            ivTypeIcon = v.findViewById(R.id.iv_type_icon);
            tvTitle = v.findViewById(R.id.tv_activity_title);
            tvDesc = v.findViewById(R.id.tv_activity_desc);
            tvDistance = v.findViewById(R.id.tv_metric_distance);
            tvPaceLabel = v.findViewById(R.id.tv_metric_pace_label);
            tvPace = v.findViewById(R.id.tv_metric_pace);
            tvTime = v.findViewById(R.id.tv_metric_time);
            tvHr = v.findViewById(R.id.tv_metric_hr);
            routeMap = v.findViewById(R.id.route_map);
            btnKudos = v.findViewById(R.id.btn_kudos);
            ivKudos = v.findViewById(R.id.iv_kudos);
            tvKudos = v.findViewById(R.id.tv_kudos);
            btnComment = v.findViewById(R.id.btn_comment);
            tvComments = v.findViewById(R.id.tv_comments);
            tvCalories = v.findViewById(R.id.tv_calories_pill);
        }
    }
}
