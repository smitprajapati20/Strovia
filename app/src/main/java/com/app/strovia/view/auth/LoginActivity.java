package com.app.strovia.view.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.app.strovia.R;
import com.app.strovia.view.home.HomeActivity;
import com.app.strovia.viewmodal.LoginViewModel;

public class LoginActivity extends AppCompatActivity {

    // ---- Step 1: declare views ----
    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private CircularProgressIndicator progress;
    private TextView tvForgot, tvGoSignup;

    private LoginViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        setContentView(R.layout.activity_login);

        initViews();
        setupClickListeners();
        observeViewModel();
    }

    // ---- Step 2: connect each variable to its XML id ----
    private void initViews() {
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        btnLogin = findViewById(R.id.btnLogin);
        progress = findViewById(R.id.progress);
        tvForgot = findViewById(R.id.tvForgot);
        tvGoSignup = findViewById(R.id.tvGoSignup);
    }

    // Direction 1: screen -> ViewModel
    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString();
            String password = etPassword.getText().toString();
            viewModel.login(email, password);
        });

        tvForgot.setOnClickListener(v -> {
            Intent intent = new Intent(this, ForgotPasswordActivity.class);
            intent.putExtra(ForgotPasswordActivity.EXTRA_EMAIL, etEmail.getText().toString().trim());
            startActivity(intent);
        });

        // Opening another screen is the View's job, not the ViewModel's
        tvGoSignup.setOnClickListener(v ->
                startActivity(new Intent(this, SignupActivity.class)));
    }

    // Direction 2: ViewModel -> screen
    private void observeViewModel() {

        viewModel.getIsLoading().observe(this, loading -> {
            progress.setVisibility(loading ? View.VISIBLE : View.GONE);
            btnLogin.setEnabled(!loading);
            tvForgot.setEnabled(!loading);
        });

        viewModel.getEmailError().observe(this, error -> tilEmail.setError(error));
        viewModel.getPasswordError().observe(this, error -> tilPassword.setError(error));

        viewModel.getMessage().observe(this, text -> {
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_LONG).show();
                viewModel.messageShown();
            }
        });

        viewModel.getLoginSuccess().observe(this, success -> {
            if (success) {
                openHome();
            }
        });
    }

    private void openHome() {
        startActivity(new Intent(this, HomeActivity.class));
        finish();   // so Back doesn't return to the login screen
    }
}