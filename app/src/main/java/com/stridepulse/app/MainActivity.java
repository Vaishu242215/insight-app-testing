package com.stridepulse.app;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.stridepulse.app.ui.HomeFragment;
import com.stridepulse.app.ui.InsightsFragment;
import com.stridepulse.app.ui.ProfileFragment;
import com.stridepulse.app.ui.RecordFragment;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                showFragment(new HomeFragment());
                return true;
            } else if (id == R.id.nav_insights) {
                showFragment(new InsightsFragment());
                return true;
            } else if (id == R.id.nav_record) {
                showFragment(new RecordFragment());
                return true;
            } else if (id == R.id.nav_profile) {
                showFragment(new ProfileFragment());
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
            handleVetInstant(getIntent());
        }
    }

    @Override
    protected void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
        handleVetInstant(intent);
    }

    private void handleVetInstant(android.content.Intent intent) {
        if (com.stridepulse.app.vetinstant.VetInstant.handleReturn(this, intent.getData())) {
            bottomNav.setSelectedItemId(R.id.nav_profile);
        }
    }

    public void navigateToHome() {
        bottomNav.setSelectedItemId(R.id.nav_home);
    }

    private void showFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
