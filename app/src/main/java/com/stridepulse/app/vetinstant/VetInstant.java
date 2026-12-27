package com.stridepulse.app.vetinstant;

import android.content.*;
import android.net.Uri;
import android.util.Base64;
import android.widget.Toast;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

public final class VetInstant {
    // local_apk mode: opens the VetInstant app directly. Never put client_secret here.
    static final String CLIENT_ID = "sandbox_client_id";
    static final String PARTNER_ID = "stridepulse";
    static final String USER_ID = "demo_user_1", PET_ID = "demo_pet_1", PET = "Bruno";

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("vetinstant", 0); }

    static void connect(Context c) {
        String state = UUID.randomUUID().toString();
        String verifier = UUID.randomUUID().toString() + UUID.randomUUID();
        prefs(c).edit().putString("state", state).putString("verifier", verifier).apply();
        open(c, Uri.parse("vetinstant://oauth/authorize").buildUpon()
                .appendQueryParameter("client_id", CLIENT_ID)
                .appendQueryParameter("partner_id", PARTNER_ID)
                .appendQueryParameter("partner_user_id", USER_ID)
                .appendQueryParameter("partner_pet_id", PET_ID)
                .appendQueryParameter("pet", PET)
                .appendQueryParameter("scope", "read:urine_power_card")
                .appendQueryParameter("state", state)
                .appendQueryParameter("code_challenge", challenge(verifier))
                .appendQueryParameter("code_challenge_method", "S256")
                .appendQueryParameter("redirect_uri", "stridepulse://oauth/vetinstant/callback")
                .build());
    }

    private static String challenge(String verifier) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(verifier.getBytes(StandardCharsets.US_ASCII));
            return Base64.encodeToString(hash, Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    static void startTest(Context c) {
        open(c, Uri.parse("vetinstant://urine/test").buildUpon()
                .appendQueryParameter("partner_id", PARTNER_ID)
                .appendQueryParameter("vetinstant_pet_id", prefs(c).getString("vi_pet", ""))
                .appendQueryParameter("partner_pet_id", PET_ID)
                .appendQueryParameter("return_uri", "stridepulse://urine/result")
                .build());
    }

    private static void open(Context c, Uri uri) {
        try {
            c.startActivity(new Intent(Intent.ACTION_VIEW, uri).setPackage("com.urinedevice.analyzer"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(c, "VetInstant app not found. Install it first.", Toast.LENGTH_LONG).show();
        }
    }

    public static boolean handleReturn(Context c, Intent intent) {
        Uri uri = intent.getData();
        if (uri == null || !"stridepulse".equals(uri.getScheme())) return false;
        String payload = intent.getStringExtra("payload_json");
        if ("oauth".equals(uri.getHost())) {
            String expected = prefs(c).getString("state", null);
            String code = uri.getQueryParameter("code");
            if (expected == null || code == null || !expected.equals(uri.getQueryParameter("state"))) {
                Toast.makeText(c, "VetInstant link failed", Toast.LENGTH_LONG).show();
                return true;
            }
            // Local testing only. In production, exchange code + verifier on your backend
            // and take the IDs and results from there.
            String pet = uri.getQueryParameter("vetinstant_pet_id");
            prefs(c).edit().remove("state").putBoolean("linked", true)
                    .putString("vi_pet", pet == null ? "" : pet).apply();
        }
        if (payload != null && prefs(c).getBoolean("linked", false)) {
            prefs(c).edit().putString("card", payload).apply();
        }
        return true;
    }
}
