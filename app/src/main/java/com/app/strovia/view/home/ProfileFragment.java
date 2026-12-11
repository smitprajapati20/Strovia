package com.app.strovia.view.home;

import android.content.Intent;
import android.content.pm.PackageManager;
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

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.app.strovia.R;
import com.app.strovia.model.User;
import com.app.strovia.view.auth.LoginActivity;
import com.app.strovia.viewmodel.DashboardViewModel;
import com.app.strovia.viewmodel.ProfileViewModel;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    // ---- Step 1: declare views ----
    private TextView tvAvatar, tvName, tvEmail, tvRoleChip;
    private TextView tvProfileProducts, tvProfileCategories, tvProfileValue;
    private TextView tvInfoName, tvInfoEmail, tvInfoRole, tvInfoSince, tvVersion;
    private View rowEditName, rowChangePassword, rowLogout;
    private LinearProgressIndicator progress;

    private ProfileViewModel viewModel;
    private DashboardViewModel dashboardViewModel;
    private NumberFormat currency;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Activity-scoped: the profile is loaded once, not on every tab switch
        ViewModelProvider provider = new ViewModelProvider(requireActivity());
        viewModel = provider.get(ProfileViewModel.class);
        dashboardViewModel = provider.get(DashboardViewModel.class);

        currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"));
        currency.setMaximumFractionDigits(0);

        initViews(view);
        tvVersion.setText(getString(R.string.app_version, getVersionName()));
        setupClickListeners();
        observeViewModel();
    }

    // ---- Step 2: connect variables to XML ids ----
    private void initViews(View view) {
        tvAvatar = view.findViewById(R.id.tvAvatar);
        tvName = view.findViewById(R.id.tvName);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvRoleChip = view.findViewById(R.id.tvRoleChip);

        tvProfileProducts = view.findViewById(R.id.tvProfileProducts);
        tvProfileCategories = view.findViewById(R.id.tvProfileCategories);
        tvProfileValue = view.findViewById(R.id.tvProfileValue);

        tvInfoName = view.findViewById(R.id.tvInfoName);
        tvInfoEmail = view.findViewById(R.id.tvInfoEmail);
        tvInfoRole = view.findViewById(R.id.tvInfoRole);
        tvInfoSince = view.findViewById(R.id.tvInfoSince);
        tvVersion = view.findViewById(R.id.tvVersion);

        rowEditName = view.findViewById(R.id.rowEditName);
        rowChangePassword = view.findViewById(R.id.rowChangePassword);
        rowLogout = view.findViewById(R.id.rowLogout);
        progress = view.findViewById(R.id.progress);
    }

    private void setupClickListeners() {
        rowEditName.setOnClickListener(v -> showEditNameDialog());
        rowChangePassword.setOnClickListener(v -> viewModel.sendPasswordChangeLink());
        rowLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void observeViewModel() {

        viewModel.getUser().observe(getViewLifecycleOwner(), this::showUser);

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading ->
                progress.setVisibility(loading ? View.VISIBLE : View.GONE));

        // Inventory summary comes from the same stats the dashboard uses
        dashboardViewModel.getStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats == null) return;
            tvProfileProducts.setText(String.valueOf(stats.getTotalProducts()));
            tvProfileCategories.setText(String.valueOf(stats.getCategoryCount()));
            tvProfileValue.setText(currency.format(stats.getInventoryValue()));
        });

        viewModel.getMessage().observe(getViewLifecycleOwner(), text -> {
            if (text != null) {
                Toast.makeText(requireContext(), text, Toast.LENGTH_LONG).show();
                viewModel.messageShown();
            }
        });

        // Name changed: reload the dashboard so its greeting shows the new name
        viewModel.getNameChanged().observe(getViewLifecycleOwner(), changed -> {
            if (changed) {
                dashboardViewModel.load();
                viewModel.nameChangeHandled();
            }
        });

        // Logged out: go to Login and clear everything behind it
        viewModel.getLoggedOut().observe(getViewLifecycleOwner(), loggedOut -> {
            if (loggedOut) {
                Intent intent = new Intent(requireContext(), LoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });
    }

    // Fill every text view from the User object
    private void showUser(User user) {
        if (user == null) return;

        String name = user.getName() != null ? user.getName() : "";
        String email = user.getEmail() != null ? user.getEmail() : "";
        String role = capitalize(user.getRole());

        tvAvatar.setText(initialsOf(name));
        tvName.setText(name);
        tvEmail.setText(email);
        tvRoleChip.setText(role);

        tvInfoName.setText(name);
        tvInfoEmail.setText(email);
        tvInfoRole.setText(role);

        if (user.getCreatedAt() != null) {
            tvInfoSince.setText(new SimpleDateFormat("MMM yyyy", Locale.getDefault())
                    .format(user.getCreatedAt()));
        } else {
            tvInfoSince.setText("-");
        }
    }

    // ---- Dialogs (showing dialogs is the View's job) ----
    private void showEditNameDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_edit_name, null);
        TextInputEditText etNewName = dialogView.findViewById(R.id.etNewName);

        User current = viewModel.getUser().getValue();
        if (current != null && current.getName() != null) {
            etNewName.setText(current.getName());
            etNewName.setSelection(current.getName().length());
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.edit_name)
                .setView(dialogView)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, (dialog, which) ->
                        viewModel.updateName(etNewName.getText().toString()))
                .show();
    }

    private void showLogoutDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.logout)
                .setMessage(R.string.logout_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.logout, (dialog, which) -> viewModel.logout())
                .show();
    }

    // ---- Small display helpers ----
    // "Smit Prajapati" -> "SP", "Smit" -> "S"
    private String initialsOf(String name) {
        String trimmed = name.trim();
        if (trimmed.isEmpty()) return "?";

        String[] parts = trimmed.split("\\s+");
        String initials = parts[0].substring(0, 1);
        if (parts.length > 1) {
            initials += parts[parts.length - 1].substring(0, 1);
        }
        return initials.toUpperCase(Locale.getDefault());
    }

    private String capitalize(String text) {
        if (text == null || text.isEmpty()) return "User";
        return text.substring(0, 1).toUpperCase(Locale.getDefault()) + text.substring(1);
    }

    private String getVersionName() {
        try {
            return requireContext().getPackageManager()
                    .getPackageInfo(requireContext().getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "1.0";
        }
    }
}