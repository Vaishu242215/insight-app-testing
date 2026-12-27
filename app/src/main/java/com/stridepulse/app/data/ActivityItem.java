package com.stridepulse.app.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ActivityItem {
    public String id;
    public String athleteName;
    public String athleteInitials;
    public int avatarColor;
    public String title;
    public String description;
    public String type; // Run, Ride, Walk, Hike
    public String timestamp;
    public double distanceKm;
    public int durationMinutes;
    public int elevationM;
    public int avgHeartRate;
    public int maxHeartRate;
    public int calories;
    public int kudosCount;
    public boolean likedByMe;
    public int commentCount;
    public int routeSeed;
    public boolean isMine;
    public float[] zonePercents; // 5 zones summing to 100
    public List<String> comments;

    public ActivityItem() {
        this.comments = new ArrayList<>();
        this.zonePercents = new float[]{12f, 34f, 32f, 16f, 6f};
    }

    public String getFormattedDistance(boolean useMiles) {
        double val = useMiles ? distanceKm * 0.621371 : distanceKm;
        return String.format(java.util.Locale.US, "%.2f %s", val, useMiles ? "mi" : "km");
    }

    public String getFormattedPaceOrSpeed(boolean useMiles) {
        if (distanceKm <= 0.01) return "--";
        if ("Ride".equalsIgnoreCase(type)) {
            double dist = useMiles ? distanceKm * 0.621371 : distanceKm;
            double speed = dist / (durationMinutes / 60.0);
            return String.format(java.util.Locale.US, "%.1f %s", speed, useMiles ? "mph" : "km/h");
        } else {
            double dist = useMiles ? distanceKm * 0.621371 : distanceKm;
            double minPerUnit = durationMinutes / dist;
            int min = (int) minPerUnit;
            int sec = (int) Math.round((minPerUnit - min) * 60);
            if (sec == 60) {
                min++;
                sec = 0;
            }
            return String.format(java.util.Locale.US, "%d:%02d /%s", min, sec, useMiles ? "mi" : "km");
        }
    }

    public String getFormattedDuration() {
        int h = durationMinutes / 60;
        int m = durationMinutes % 60;
        if (h > 0) {
            return String.format(java.util.Locale.US, "%dh %02dm", h, m);
        }
        return String.format(java.util.Locale.US, "%dm", m);
    }

    public String getFormattedElevation(boolean useMiles) {
        if (useMiles) {
            int ft = (int) Math.round(elevationM * 3.28084);
            return ft + " ft";
        }
        return elevationM + " m";
    }

    public JSONObject toJson() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("athleteName", athleteName);
        obj.put("athleteInitials", athleteInitials);
        obj.put("avatarColor", avatarColor);
        obj.put("title", title);
        obj.put("description", description);
        obj.put("type", type);
        obj.put("timestamp", timestamp);
        obj.put("distanceKm", distanceKm);
        obj.put("durationMinutes", durationMinutes);
        obj.put("elevationM", elevationM);
        obj.put("avgHeartRate", avgHeartRate);
        obj.put("maxHeartRate", maxHeartRate);
        obj.put("calories", calories);
        obj.put("kudosCount", kudosCount);
        obj.put("likedByMe", likedByMe);
        obj.put("commentCount", commentCount);
        obj.put("routeSeed", routeSeed);
        obj.put("isMine", isMine);

        JSONArray zones = new JSONArray();
        for (float z : zonePercents) zones.put(z);
        obj.put("zonePercents", zones);

        JSONArray commArr = new JSONArray();
        for (String c : comments) commArr.put(c);
        obj.put("comments", commArr);
        return obj;
    }

    public static ActivityItem fromJson(JSONObject obj) throws JSONException {
        ActivityItem item = new ActivityItem();
        item.id = obj.getString("id");
        item.athleteName = obj.getString("athleteName");
        item.athleteInitials = obj.getString("athleteInitials");
        item.avatarColor = obj.getInt("avatarColor");
        item.title = obj.getString("title");
        item.description = obj.optString("description", "");
        item.type = obj.getString("type");
        item.timestamp = obj.getString("timestamp");
        item.distanceKm = obj.getDouble("distanceKm");
        item.durationMinutes = obj.getInt("durationMinutes");
        item.elevationM = obj.getInt("elevationM");
        item.avgHeartRate = obj.getInt("avgHeartRate");
        item.maxHeartRate = obj.getInt("maxHeartRate");
        item.calories = obj.getInt("calories");
        item.kudosCount = obj.getInt("kudosCount");
        item.likedByMe = obj.getBoolean("likedByMe");
        item.commentCount = obj.getInt("commentCount");
        item.routeSeed = obj.getInt("routeSeed");
        item.isMine = obj.optBoolean("isMine", false);

        JSONArray zones = obj.optJSONArray("zonePercents");
        if (zones != null && zones.length() == 5) {
            for (int i = 0; i < 5; i++) {
                item.zonePercents[i] = (float) zones.getDouble(i);
            }
        }
        JSONArray commArr = obj.optJSONArray("comments");
        if (commArr != null) {
            for (int i = 0; i < commArr.length(); i++) {
                item.comments.add(commArr.getString(i));
            }
        }
        return item;
    }
}
