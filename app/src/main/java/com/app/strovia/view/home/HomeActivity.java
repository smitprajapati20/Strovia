package com.app.strovia.view.home;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.app.strovia.R;
import com.app.strovia.view.product.AddProductActivity;
import com.app.strovia.view.product.ProductsFragment;
import com.app.strovia.viewmodel.DashboardViewModel;
import com.app.strovia.viewmodel.ProductsViewModel;

/** Hosts the bottom navigation and swaps fragments. */
public class HomeActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    // Opens Add Product and listens for its result
    private final ActivityResultLauncher<Intent> addProductLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    // A product was added: refresh the numbers and the list
                    ViewModelProvider provider = new ViewModelProvider(this);
                    provider.get(DashboardViewModel.class).load();
                    provider.get(ProductsViewModel.class).refresh();
                }
            });

    // Fragments call this to open the Add Product screen
    public void openAddProduct() {
        addProductLauncher.launch(new Intent(this, AddProductActivity.class));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        bottomNav = findViewById(R.id.bottomNav);
        setupNavigation();

        if (savedInstanceState == null) {
            showFragment(new DashboardFragment());
        }
    }

    private void setupNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = createFragment(item.getItemId());
            if (fragment == null) return false;

            showFragment(fragment);
            return true;
        });

        bottomNav.setOnItemReselectedListener(item -> { });
    }

    private Fragment createFragment(int itemId) {
        if (itemId == R.id.nav_dashboard) {
            return new DashboardFragment();
        } else if (itemId == R.id.nav_products) {
            return new ProductsFragment();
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