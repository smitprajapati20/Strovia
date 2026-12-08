package com.app.strovia.view.home;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.app.strovia.R;

/** Hosts the bottom navigation and swaps fragments. It has no data logic. */
public class HomeActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        bottomNav = findViewById(R.id.bottomNav);
        setupNavigation();

        if (savedInstanceState == null) {
            showFragment(new DashboardFragment());   // default screen
        }
    }

    private void setupNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = createFragment(item.getItemId());
            if (fragment == null) return false;

            showFragment(fragment);
            return true;
        });

        // Tapping the tab you're already on does nothing
        bottomNav.setOnItemReselectedListener(item -> { });
    }

    private Fragment createFragment(int itemId) {
        if (itemId == R.id.nav_dashboard) {
            return new DashboardFragment();
        } else if (itemId == R.id.nav_products) {
            return PlaceholderFragment.newInstance(
                    getString(R.string.nav_products), "Your products will appear here.");
        } else if (itemId == R.id.nav_reports) {
            return PlaceholderFragment.newInstance(
                    getString(R.string.nav_reports), "Reports and analytics will appear here.");
        } else if (itemId == R.id.nav_profile) {
            return new ProfileFragment();
        }
        return null;
    }

    private void showFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}