package com.app.strovia.view.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.app.strovia.R;
import com.app.strovia.viewmodel.DashboardViewModel;

import java.text.NumberFormat;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    // ---- Step 1: declare views ----
    private TextView tvGreeting, tvUserName, tvInventoryValue;
    private TextView tvTotalProducts, tvLowStock, tvOutOfStock, tvCategories;
    private View btnNotifications, cardAddProduct, cardStockIn, cardStockOut;
    private LinearProgressIndicator progress;

    private DashboardViewModel viewModel;
    private NumberFormat currency;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Owner = the ACTIVITY, so the ViewModel survives tab switches
        // and the data is not re-read from Firestore every time.
        viewModel = new ViewModelProvider(requireActivity()).get(DashboardViewModel.class);

        currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"));
        currency.setMaximumFractionDigits(0);

        initViews(view);
        setupClickListeners();
        observeViewModel();
    }

    // ---- Step 2: connect variables to XML ids ----
    private void initViews(View view) {
        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvUserName = view.findViewById(R.id.tvUserName);
        tvInventoryValue = view.findViewById(R.id.tvInventoryValue);

        tvTotalProducts = view.findViewById(R.id.tvTotalProducts);
        tvLowStock = view.findViewById(R.id.tvLowStock);
        tvOutOfStock = view.findViewById(R.id.tvOutOfStock);
        tvCategories = view.findViewById(R.id.tvCategories);

        btnNotifications = view.findViewById(R.id.btnNotifications);
        cardAddProduct = view.findViewById(R.id.cardAddProduct);
        cardStockIn = view.findViewById(R.id.cardStockIn);
        cardStockOut = view.findViewById(R.id.cardStockOut);

        progress = view.findViewById(R.id.progress);
    }

    // Direction 1: screen -> (later) other screens
    private void setupClickListeners() {
        btnNotifications.setOnClickListener(v -> comingSoon(getString(R.string.notifications)));
        cardAddProduct.setOnClickListener(v -> ((HomeActivity) requireActivity()).openAddProduct());        cardStockIn.setOnClickListener(v -> comingSoon(getString(R.string.stock_in)));
        cardStockOut.setOnClickListener(v -> comingSoon(getString(R.string.stock_out)));
    }

    // Direction 2: ViewModel -> screen
    private void observeViewModel() {

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading ->
                progress.setVisibility(loading ? View.VISIBLE : View.GONE));

        viewModel.getGreeting().observe(getViewLifecycleOwner(), text ->
                tvGreeting.setText(text));

        viewModel.getUserName().observe(getViewLifecycleOwner(), name ->
                tvUserName.setText(name));

        viewModel.getStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats == null) return;
            tvTotalProducts.setText(String.valueOf(stats.getTotalProducts()));
            tvLowStock.setText(String.valueOf(stats.getLowStockCount()));
            tvOutOfStock.setText(String.valueOf(stats.getOutOfStockCount()));
            tvCategories.setText(String.valueOf(stats.getCategoryCount()));
            tvInventoryValue.setText(currency.format(stats.getInventoryValue()));
        });

        viewModel.getMessage().observe(getViewLifecycleOwner(), text -> {
            if (text != null) {
                Toast.makeText(requireContext(), text, Toast.LENGTH_LONG).show();
                viewModel.messageShown();
            }
        });
    }

    private void comingSoon(String feature) {
        Toast.makeText(requireContext(),
                getString(R.string.coming_soon, feature), Toast.LENGTH_SHORT).show();
    }
}