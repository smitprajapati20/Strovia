package com.app.strovia.view.product;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.app.strovia.R;
import com.app.strovia.view.home.HomeActivity;
import com.app.strovia.viewmodel.DashboardViewModel;
import com.app.strovia.viewmodel.ProductsViewModel;

public class ProductsFragment extends Fragment {

    private TextView tvTotalCount, tvEmpty;
    private RecyclerView rvProducts;
    private LinearProgressIndicator progress;
    private ExtendedFloatingActionButton fabAdd;

    private ProductsViewModel viewModel;
    private DashboardViewModel dashboardViewModel;
    private ProductAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_products, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Activity-scoped, so the list and count survive tab switches
        ViewModelProvider provider = new ViewModelProvider(requireActivity());
        viewModel = provider.get(ProductsViewModel.class);
        dashboardViewModel = provider.get(DashboardViewModel.class);

        initViews(view);
        setupRecyclerView();
        setupClickListeners();
        observeViewModel();

        viewModel.loadIfNeeded();   // loads page 1 only the first time
    }

    private void initViews(View view) {
        tvTotalCount = view.findViewById(R.id.tvTotalCount);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        rvProducts = view.findViewById(R.id.rvProducts);
        progress = view.findViewById(R.id.progress);
        fabAdd = view.findViewById(R.id.fabAdd);
    }

    private void setupRecyclerView() {
        adapter = new ProductAdapter();
        rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvProducts.setAdapter(adapter);

        // Near the bottom? Ask for the next page.
        rvProducts.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy <= 0) return;   // only when scrolling down

                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager != null
                        && layoutManager.findLastVisibleItemPosition() >= adapter.getItemCount() - 3) {
                    viewModel.loadNextPage();
                }
            }
        });
    }

    private void setupClickListeners() {
        fabAdd.setOnClickListener(v -> ((HomeActivity) requireActivity()).openAddProduct());
    }

    private void observeViewModel() {

        // Total count comes from the stats summary (1 read, not one per product)
        dashboardViewModel.getStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) tvTotalCount.setText(String.valueOf(stats.getTotalProducts()));
        });

        viewModel.getProducts().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading ->
                progress.setVisibility(loading ? View.VISIBLE : View.GONE));

        viewModel.getMessage().observe(getViewLifecycleOwner(), text -> {
            if (text != null) {
                Toast.makeText(requireContext(), text, Toast.LENGTH_LONG).show();
                viewModel.messageShown();
            }
        });
    }
}