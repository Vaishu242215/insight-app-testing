package com.stridepulse.app.vetinstant;

import android.content.*;
import android.net.Uri;
import android.widget.Toast;
import java.util.UUID;

public final class VetInstant {
    // Replace with the values on the onboarding sheet. Never put client_secret in the app.
    static final String WEB = "https://sandbox-app.vetinstant.com";
    static final String CLIENT_ID = "sandbox_client_id";
    static final String PARTNER_ID = "stridepulse";
    static final String USER_ID = "demo_user_1", PET_ID = "demo_pet_1", PET = "Bruno";

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("vetinstant", 0); }

    static void connect(Context c) {
        String state = UUID.randomUUID().toString();
        prefs(c).edit().putString("state", state).apply();
        open(c, Uri.parse(WEB + "/oauth/authorize").buildUpon()
                .appendQueryParameter("client_id", CLIENT_ID)
                .appendQueryParameter("partner_id", PARTNER_ID)
                .appendQueryParameter("partner_user_id", USER_ID)
                .appendQueryParameter("partner_pet_id", PET_ID)
                .appendQueryParameter("pet", PET)
                .appendQueryParameter("scope", "read:urine_power_card")
                .appendQueryParameter("state", state)
                .appendQueryParameter("redirect_uri", "stridepulse://oauth/vetinstant/callback")
                .build());
    }

    static void startTest(Context c) {
        // vetinstant_pet_id comes from your backend after the token exchange.
        open(c, Uri.parse(WEB.replace("sandbox-app", "app") + "/urine/test").buildUpon()
                .appendQueryParameter("partner_id", PARTNER_ID)
                .appendQueryParameter("vetinstant_pet_id", prefs(c).getString("vi_pet", ""))
                .appendQueryParameter("partner_pet_id", PET_ID)
                .appendQueryParameter("return_uri", "stridepulse://urine/result")
                .build());
    }

    private static void open(Context c, Uri uri) {
        try {
            c.startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(c, "Please install VetInstant", Toast.LENGTH_LONG).show();
        }
    }

    public static boolean handleReturn(Context c, Uri uri) {
        if (uri == null || !"stridepulse".equals(uri.getScheme())) return false;
        if ("oauth".equals(uri.getHost())) {
            String expected = prefs(c).getString("state", null);
            String code = uri.getQueryParameter("code");
            if (expected == null || code == null || !expected.equals(uri.getQueryParameter("state"))) {
                Toast.makeText(c, "VetInstant link failed", Toast.LENGTH_LONG).show();
                return true;
            }
            // TODO: send code to your backend for the token exchange; mark linked only on success.
            prefs(c).edit().remove("state").putBoolean("linked", true).apply();
        }
        return true;
    }
}
