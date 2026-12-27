package com.stridepulse.app.vetinstant;

import android.app.AlertDialog;
import android.content.Context;
import android.view.ViewGroup;
import android.widget.*;
import java.io.InputStream;
import java.util.Scanner;
import org.json.*;

public final class VetInstantSection {
    private static final String DISCLAIMER = "Wellness screening indicator only — not a veterinary diagnosis or replacement for laboratory testing. Always consult a licensed veterinarian for medical advice, diagnosis, or if your pet shows urgent or changing symptoms.";

    public static void attach(ViewGroup parent) {
        LinearLayout box = new LinearLayout(parent.getContext());
        box.setOrientation(LinearLayout.VERTICAL);
        parent.addView(box);
        render(box);
    }

    private static void render(LinearLayout box) {
        Context c = box.getContext();
        box.removeAllViews();
        text(box, "URINE WELLNESS · VETINSTANT");
        boolean linked = VetInstant.prefs(c).getBoolean("linked", false);
        boolean preview = VetInstant.prefs(c).getBoolean("preview", false);
        String raw = VetInstant.prefs(c).getString("card", null);
        if (!linked && !preview) {
            button(box, "Connect VetInstant", () -> VetInstant.connect(c));
            button(box, "Preview with sample data", () -> {
                VetInstant.prefs(c).edit().putBoolean("preview", true).apply();
                render(box);
            });
            return;
        }
        try (InputStream in = c.getAssets().open("vetinstant_sample.json")) {
            JSONObject j = new JSONObject(raw != null ? raw
                    : new Scanner(in, "UTF-8").useDelimiter("\\A").next());
            if (linked && raw == null) throw new IllegalStateException("no result");
            text(box, (raw == null ? "SAMPLE DATA · " : "FROM VETINSTANT · ") + j.optString("pet_name") + "\n"
                    + j.optString("verdict_title") + "\n" + j.optString("verdict_summary"));
            String tier = j.optString("tier");
            String status = tier.equals("clear") ? "All Clear" : tier.equals("watch") ? "Watch"
                    : tier.equals("vet") ? "Check Vet" : tier.equals("urgent") ? "Urgent" : "Repeat";
            button(box, "Status: " + status, () -> detail(c, "Overall",
                    j.optString("recommended_follow_up"), j, null));
            button(box, "Kidney filter: " + j.optString("kidney_state"), () -> detail(c, "Kidney filter",
                    j.optString("kidney_line"), j, "pro,mal,cre,sg"));
            button(box, "Urinary tract: " + j.optString("tract_state"), () -> detail(c, "Urinary tract",
                    j.optString("tract_line"), j, "blood,nit,leu,ph"));
        } catch (Exception e) {
            text(box, linked && raw == null ? "Connected. No result received yet." : "Could not load the result.");
        }
        text(box, DISCLAIMER);
        button(box, "Start Live Urine Test ›", () -> VetInstant.startTest(c));
        button(box, "Disconnect", () -> {
            VetInstant.prefs(c).edit().clear().apply();
            render(box);
        });
    }

    private static void detail(Context c, String title, String line, JSONObject j, String ids) {
        StringBuilder s = new StringBuilder(line).append("\n\n");
        JSONArray pads = j.optJSONArray("pads");
        for (int i = 0; pads != null && i < pads.length(); i++) {
            JSONObject p = pads.optJSONObject(i);
            if (p != null && (ids == null || ("," + ids + ",").contains("," + p.optString("id") + ",")))
                s.append(p.optString("name")).append(": ").append(p.optString("label"))
                        .append(' ').append(p.optString("unit")).append('\n');
        }
        s.append('\n').append(DISCLAIMER);
        new AlertDialog.Builder(c).setTitle(title).setMessage(s).setPositiveButton("Close", null).show();
    }

    private static void text(LinearLayout box, String value) {
        TextView t = new TextView(box.getContext());
        t.setText(value);
        t.setPadding(0, 24, 0, 8);
        box.addView(t);
    }

    private static void button(LinearLayout box, String label, Runnable action) {
        Button b = new Button(box.getContext());
        b.setText(label);
        b.setAllCaps(false);
        b.setOnClickListener(v -> action.run());
        box.addView(b);
    }
}
