package com.stridepulse.app.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

import com.stridepulse.app.R;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class DataStore {
    private static final String PREF_NAME = "stridepulse_prefs";
    private static final String KEY_ACTIVITIES = "activities_json";
    private static final String KEY_ATHLETE_NAME = "athlete_name";
    private static final String KEY_WEEKLY_GOAL_KM = "weekly_goal_km";
    private static final String KEY_DAILY_STEP_GOAL = "daily_step_goal";
    private static final String KEY_WATER_ML = "water_ml";
    private static final String KEY_USE_MILES = "use_miles";

    private static DataStore instance;
    private final SharedPreferences prefs;
    private final List<ActivityItem> activities = new ArrayList<>();

    private DataStore(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        loadActivities();
    }

    public static synchronized DataStore get(Context context) {
        if (instance == null) {
            instance = new DataStore(context);
        }
        return instance;
    }

    private void loadActivities() {
        activities.clear();
        String json = prefs.getString(KEY_ACTIVITIES, null);
        if (json != null) {
            try {
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    activities.add(ActivityItem.fromJson(arr.getJSONObject(i)));
                }
                return;
            } catch (JSONException ignored) {
            }
        }
        seedDefaultActivities();
        saveActivities();
    }

    private void saveActivities() {
        JSONArray arr = new JSONArray();
        for (ActivityItem item : activities) {
            try {
                arr.put(item.toJson());
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_ACTIVITIES, arr.toString()).apply();
    }

    private void seedDefaultActivities() {
        String myName = getAthleteName();
        String myInitials = makeInitials(myName);

        ActivityItem a1 = new ActivityItem();
        a1.id = "act-1";
        a1.athleteName = myName;
        a1.athleteInitials = myInitials;
        a1.avatarColor = Color.parseColor("#FC4C02");
        a1.title = "Morning Lakefront Tempo Run";
        a1.description = "Felt super fresh after a full night's sleep. Kept cadence steady through the shaded park loop.";
        a1.type = "Run";
        a1.timestamp = "Today at 6:45 AM";
        a1.distanceKm = 6.84;
        a1.durationMinutes = 37;
        a1.elevationM = 58;
        a1.avgHeartRate = 152;
        a1.maxHeartRate = 171;
        a1.calories = 468;
        a1.kudosCount = 24;
        a1.likedByMe = false;
        a1.commentCount = 2;
        a1.routeSeed = 11;
        a1.isMine = true;
        a1.zonePercents = new float[]{8f, 22f, 38f, 24f, 8f};
        a1.comments.add("Maya: Awesome negative split on the final km!");
        a1.comments.add("Daniel: That lake loop looks peaceful this morning.");

        ActivityItem a2 = new ActivityItem();
        a2.id = "act-2";
        a2.athleteName = "Maya Chen";
        a2.athleteInitials = "MC";
        a2.avatarColor = Color.parseColor("#6366F1");
        a2.title = "Sunset Coastal Ride";
        a2.description = "Easy aerobic spin along the promenade with a light ocean tailwind on the way back.";
        a2.type = "Ride";
        a2.timestamp = "Yesterday at 5:30 PM";
        a2.distanceKm = 24.6;
        a2.durationMinutes = 61;
        a2.elevationM = 192;
        a2.avgHeartRate = 138;
        a2.maxHeartRate = 160;
        a2.calories = 612;
        a2.kudosCount = 39;
        a2.likedByMe = true;
        a2.commentCount = 1;
        a2.routeSeed = 27;
        a2.isMine = false;
        a2.zonePercents = new float[]{18f, 44f, 26f, 9f, 3f};
        a2.comments.add("Alex: Great pace! Let's ride Sunday morning.");

        ActivityItem a3 = new ActivityItem();
        a3.id = "act-3";
        a3.athleteName = myName;
        a3.athleteInitials = myInitials;
        a3.avatarColor = Color.parseColor("#FC4C02");
        a3.title = "Evening Recovery Walk";
        a3.description = "Unwinding after work to hit the daily step goal and bring heart rate down smoothly.";
        a3.type = "Walk";
        a3.timestamp = "2 days ago • 7:15 PM";
        a3.distanceKm = 4.2;
        a3.durationMinutes = 48;
        a3.elevationM = 24;
        a3.avgHeartRate = 98;
        a3.maxHeartRate = 114;
        a3.calories = 215;
        a3.kudosCount = 15;
        a3.likedByMe = false;
        a3.commentCount = 1;
        a3.routeSeed = 42;
        a3.isMine = true;
        a3.zonePercents = new float[]{64f, 30f, 6f, 0f, 0f};
        a3.comments.add("Priya: Best way to boost sleep quality!");

        ActivityItem a4 = new ActivityItem();
        a4.id = "act-4";
        a4.athleteName = "Daniel Patel";
        a4.athleteInitials = "DP";
        a4.avatarColor = Color.parseColor("#10B981");
        a4.title = "Cedar Ridge Trail Hike";
        a4.description = "Steady climb up to the overlook. Cool breeze at the top and zero knee soreness.";
        a4.type = "Hike";
        a4.timestamp = "3 days ago • 8:00 AM";
        a4.distanceKm = 8.95;
        a4.durationMinutes = 118;
        a4.elevationM = 426;
        a4.avgHeartRate = 128;
        a4.maxHeartRate = 154;
        a4.calories = 740;
        a4.kudosCount = 47;
        a4.likedByMe = false;
        a4.commentCount = 2;
        a4.routeSeed = 63;
        a4.isMine = false;
        a4.zonePercents = new float[]{24f, 46f, 22f, 7f, 1f};
        a4.comments.add("Maya: Need to add this trail to my weekend list.");
        a4.comments.add("Alex: Solid elevation gain!");

        ActivityItem a5 = new ActivityItem();
        a5.id = "act-5";
        a5.athleteName = myName;
        a5.athleteInitials = myInitials;
        a5.avatarColor = Color.parseColor("#FC4C02");
        a5.title = "Easy Base 5K";
        a5.description = "Focused on nose breathing and relaxed shoulders. Building consistency this week.";
        a5.type = "Run";
        a5.timestamp = "4 days ago • 6:55 AM";
        a5.distanceKm = 5.12;
        a5.durationMinutes = 31;
        a5.elevationM = 34;
        a5.avgHeartRate = 144;
        a5.maxHeartRate = 159;
        a5.calories = 352;
        a5.kudosCount = 19;
        a5.likedByMe = true;
        a5.commentCount = 0;
        a5.routeSeed = 88;
        a5.isMine = true;
        a5.zonePercents = new float[]{10f, 48f, 34f, 8f, 0f};

        ActivityItem a6 = new ActivityItem();
        a6.id = "act-6";
        a6.athleteName = myName;
        a6.athleteInitials = myInitials;
        a6.avatarColor = Color.parseColor("#FC4C02");
        a6.title = "Sunday Hill Loops";
        a6.description = "Short rolling climbs to build aerobic strength and leg turnover.";
        a6.type = "Ride";
        a6.timestamp = "5 days ago • 7:20 AM";
        a6.distanceKm = 12.4;
        a6.durationMinutes = 36;
        a6.elevationM = 148;
        a6.avgHeartRate = 147;
        a6.maxHeartRate = 166;
        a6.calories = 398;
        a6.kudosCount = 31;
        a6.likedByMe = false;
        a6.commentCount = 0;
        a6.routeSeed = 104;
        a6.isMine = true;
        a6.zonePercents = new float[]{12f, 30f, 36f, 18f, 4f};

        activities.addAll(Arrays.asList(a1, a2, a3, a4, a5, a6));
    }

    public List<ActivityItem> getActivities() {
        return activities;
    }

    public ActivityItem getActivityById(String id) {
        for (ActivityItem item : activities) {
            if (item.id.equals(id)) return item;
        }
        return null;
    }

    public void addActivity(String title, String type, double distanceKm, int durationMin,
                            int avgHr, int calories, int routeSeed) {
        ActivityItem item = new ActivityItem();
        item.id = "act-" + UUID.randomUUID().toString().substring(0, 8);
        item.athleteName = getAthleteName();
        item.athleteInitials = makeInitials(item.athleteName);
        item.avatarColor = Color.parseColor("#FC4C02");
        item.title = title;
        item.description = "Logged live with StridePulse demo tracker.";
        item.type = type;
        item.timestamp = "Just now";
        item.distanceKm = Math.max(0.05, distanceKm);
        item.durationMinutes = Math.max(1, durationMin);
        item.elevationM = (int) Math.round(distanceKm * (type.equals("Hike") ? 38 : type.equals("Ride") ? 11 : 8));
        item.avgHeartRate = avgHr;
        item.maxHeartRate = Math.min(192, avgHr + 18);
        item.calories = Math.max(10, calories);
        item.kudosCount = 1;
        item.likedByMe = false;
        item.commentCount = 0;
        item.routeSeed = routeSeed;
        item.isMine = true;
        item.zonePercents = new float[]{10f, 34f, 36f, 15f, 5f};
        activities.add(0, item);
        saveActivities();
    }

    public void toggleKudos(String id) {
        ActivityItem item = getActivityById(id);
        if (item == null) return;
        item.likedByMe = !item.likedByMe;
        item.kudosCount += item.likedByMe ? 1 : -1;
        if (item.kudosCount < 0) item.kudosCount = 0;
        saveActivities();
    }

    public void addComment(String id, String text) {
        ActivityItem item = getActivityById(id);
        if (item == null || text == null || text.trim().isEmpty()) return;
        String first = getAthleteName().split("\\s+")[0];
        item.comments.add(first + ": " + text.trim());
        item.commentCount = item.comments.size();
        saveActivities();
    }

    public double getMyTotalDistanceKm() {
        double sum = 0;
        for (ActivityItem item : activities) {
            if (item.isMine) sum += item.distanceKm;
        }
        return sum;
    }

    public int getMyTotalDurationMin() {
        int sum = 0;
        for (ActivityItem item : activities) {
            if (item.isMine) sum += item.durationMinutes;
        }
        return sum;
    }

    public int getMyTotalElevationM() {
        int sum = 0;
        for (ActivityItem item : activities) {
            if (item.isMine) sum += item.elevationM;
        }
        return sum;
    }

    public int getMyActivityCount() {
        int count = 0;
        for (ActivityItem item : activities) {
            if (item.isMine) count++;
        }
        return count;
    }

    public int getMyTotalCalories() {
        int sum = 0;
        for (ActivityItem item : activities) {
            if (item.isMine) sum += item.calories;
        }
        return sum;
    }

    public String getAthleteName() {
        return prefs.getString(KEY_ATHLETE_NAME, "Alex Morgan");
    }

    public void setAthleteName(String name) {
        String clean = (name == null || name.trim().isEmpty()) ? "Alex Morgan" : name.trim();
        prefs.edit().putString(KEY_ATHLETE_NAME, clean).apply();
        String initials = makeInitials(clean);
        for (ActivityItem item : activities) {
            if (item.isMine) {
                item.athleteName = clean;
                item.athleteInitials = initials;
            }
        }
        saveActivities();
    }

    public float getWeeklyGoalKm() {
        return prefs.getFloat(KEY_WEEKLY_GOAL_KM, 35.0f);
    }

    public void setWeeklyGoalKm(float km) {
        prefs.edit().putFloat(KEY_WEEKLY_GOAL_KM, Math.max(5f, Math.min(200f, km))).apply();
    }

    public int getDailyStepGoal() {
        return prefs.getInt(KEY_DAILY_STEP_GOAL, 10000);
    }

    public void setDailyStepGoal(int steps) {
        prefs.edit().putInt(KEY_DAILY_STEP_GOAL, Math.max(2000, Math.min(30000, steps))).apply();
    }

    public int getWaterMl() {
        return prefs.getInt(KEY_WATER_ML, 1750);
    }

    public void adjustWaterMl(int deltaMl) {
        int next = Math.max(0, Math.min(5000, getWaterMl() + deltaMl));
        prefs.edit().putInt(KEY_WATER_ML, next).apply();
    }

    public boolean isUseMiles() {
        return prefs.getBoolean(KEY_USE_MILES, false);
    }

    public void setUseMiles(boolean useMiles) {
        prefs.edit().putBoolean(KEY_USE_MILES, useMiles).apply();
    }

    public void resetDemoData() {
        prefs.edit().clear().apply();
        activities.clear();
        seedDefaultActivities();
        saveActivities();
    }

    public static String makeInitials(String name) {
        if (name == null || name.trim().isEmpty()) return "AM";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }

    public List<HealthTip> getHealthTips() {
        List<HealthTip> tips = new ArrayList<>();
        tips.add(new HealthTip(
                "CARDIO",
                "Build your Zone 2 base",
                "Most of your weekly minutes are in Zones 2–3, ideal for stamina.",
                "Keeping 70–80% of endurance sessions at a conversational pace strengthens your heart, boosts fat oxidation, and lowers resting heart rate over time.",
                R.color.heart_red, R.color.heart_red_tint, R.drawable.ic_heart_filled));
        tips.add(new HealthTip(
                "SLEEP",
                "Consistent bedtime boosts recovery",
                "Your sample sleep window averages 7h 38m with steady wake times.",
                "Going to bed within 30 minutes of the same time each night improves deep and REM sleep cycles, which helps muscle repair and daytime focus.",
                R.color.sleep_indigo, R.color.sleep_indigo_tint, R.drawable.ic_sleep));
        tips.add(new HealthTip(
                "HYDRATION",
                "Rehydrate after morning sweat",
                "Aim for an extra 500 ml within an hour after cardio workouts.",
                "Even mild dehydration can elevate heart rate by 5–8 bpm during exercise. Sipping water with a pinch of electrolytes helps restore balance faster.",
                R.color.water_blue, R.color.water_blue_tint, R.drawable.ic_water));
        tips.add(new HealthTip(
                "RECOVERY",
                "Schedule one full easy day",
                "Readiness sits at 84% — mixing easy walks protects consistency.",
                "Alternating harder efforts with light mobility or walking days lowers fatigue risk and keeps long-term motivation high.",
                R.color.recovery_green, R.color.recovery_green_tint, R.drawable.ic_recovery));
        return tips;
    }

    // Sample series for Insights charts
    public float[] getStepsData(boolean monthMode) {
        if (monthMode) {
            return new float[]{7400, 9100, 10800, 8200, 6900, 11500, 12400, 8900, 9700, 10200, 8420, 11300};
        }
        return new float[]{7650, 10420, 8940, 12180, 9320, 6810, 8420};
    }

    public String[] getStepsLabels(boolean monthMode) {
        if (monthMode) {
            return new String[]{"W1", "", "W2", "", "", "W3", "", "", "W4", "", "", "Now"};
        }
        return new String[]{"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    }

    public float[] getRestingHrData(boolean monthMode) {
        if (monthMode) {
            return new float[]{63, 62, 62, 61, 60, 61, 59, 60, 59, 58, 59, 58};
        }
        return new float[]{61, 60, 60, 59, 59, 58, 58};
    }

    public String[] getHrLabels(boolean monthMode) {
        if (monthMode) {
            return new String[]{"Day 1", "Day 10", "Day 20", "Today"};
        }
        return new String[]{"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    }
}
