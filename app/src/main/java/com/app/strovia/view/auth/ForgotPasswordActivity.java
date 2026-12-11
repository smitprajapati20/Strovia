package com.app.strovia.view.auth;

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
import com.app.strovia.viewmodel.ForgotPasswordViewModel;

public class ForgotPasswordActivity extends AppCompatActivity {

    // The key used to pass the typed email from Login to this screen
    public static final String EXTRA_EMAIL = "extra_email";

    // ---- Step 1: declare views ----
    private View layoutForm, layoutSuccess;
    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;
    private MaterialButton btnSend, btnBackToLogin, btnResend;
    private CircularProgressIndicator progress;
    private TextView tvSuccessMessage, tvUseDifferentEmail, tvBackToLogin;

    private ForgotPasswordViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        viewModel = new ViewModelProvider(this).get(ForgotPasswordViewModel.class);

        initViews();
        prefillEmail(savedInstanceState);
        setupClickListeners();
        observeViewModel();
    }

    // ---- Step 2: connect variables to XML ids ----
    private void initViews() {
        layoutForm = findViewById(R.id.layoutForm);
        layoutSuccess = findViewById(R.id.layoutSuccess);

        tilEmail = findViewById(R.id.tilEmail);
        etEmail = findViewById(R.id.etEmail);

        btnSend = findViewById(R.id.btnSend);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);
        btnResend = findViewById(R.id.btnResend);
        progress = findViewById(R.id.progress);

        tvSuccessMessage = findViewById(R.id.tvSuccessMessage);
        tvUseDifferentEmail = findViewById(R.id.tvUseDifferentEmail);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);
    }

    // If Login passed an email, fill it in (only on first open, not after rotation)
    private void prefillEmail(Bundle savedInstanceState) {
        if (savedInstanceState != null) return;

        String email = getIntent().getStringExtra(EXTRA_EMAIL);
        if (email != null && !email.isEmpty()) {
            etEmail.setText(email);
        }
    }

    // Direction 1: screen -> ViewModel
    private void setupClickListeners() {
        btnSend.setOnClickListener(v ->
                viewModel.sendResetLink(etEmail.getText().toString()));

        btnResend.setOnClickListener(v -> viewModel.resend());

        tvUseDifferentEmail.setOnClickListener(v -> viewModel.editEmail());

        // Login is already underneath this screen, so closing this one returns to it
        tvBackToLogin.setOnClickListener(v -> finish());
        btnBackToLogin.setOnClickListener(v -> finish());
    }

    // Direction 2: ViewModel -> screen
    private void observeViewModel() {

        viewModel.getIsLoading().observe(this, loading -> {
            progress.setVisibility(loading ? View.VISIBLE : View.GONE);
            btnSend.setEnabled(!loading);
            btnResend.setEnabled(!loading);
        });

        viewModel.getEmailError().observe(this, error -> tilEmail.setError(error));

        // Switch between the form and the success state
        viewModel.getEmailSent().observe(this, sent -> {
            layoutForm.setVisibility(sent ? View.GONE : View.VISIBLE);
            layoutSuccess.setVisibility(sent ? View.VISIBLE : View.GONE);
            tvBackToLogin.setVisibility(sent ? View.GONE : View.VISIBLE);
        });

        // Success text mentions the email address
        viewModel.getSentTo().observe(this, email -> {
            if (email != null) {
                tvSuccessMessage.setText(getString(R.string.reset_sent_message, email));
            }
        });

        // Resend button: disabled with a countdown, enabled at 0
        viewModel.getSecondsLeft().observe(this, seconds -> {
            if (seconds != null && seconds > 0) {
                btnResend.setEnabled(false);
                btnResend.setText(getString(R.string.resend_in, seconds));
            } else {
                btnResend.setEnabled(true);
                btnResend.setText(R.string.resend_link);
            }
        });

        viewModel.getMessage().observe(this, text -> {
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_LONG).show();
                viewModel.messageShown();
            }
        });
    }
}