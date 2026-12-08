package com.app.strovia.view.auth;   // keep what Android Studio generated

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
import com.app.strovia.viewmodel.SignupViewModel;

public class SignupActivity extends AppCompatActivity {

    // ---- Step 1: declare every view we need from activity_signup.xml ----
    private TextInputLayout tilName, tilEmail, tilPassword, tilConfirm;   // the box with the error text
    private TextInputEditText etName, etEmail, etPassword, etConfirm;     // the place where the user types
    private MaterialButton btnSignup;
    private CircularProgressIndicator progress;
    private TextView tvGoLogin;

    private SignupViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Show the XML layout
        setContentView(R.layout.activity_signup);

        // Get the ViewModel. Android keeps it alive across screen rotation.
        viewModel = new ViewModelProvider(this).get(SignupViewModel.class);

        initViews();
        setupClickListeners();
        observeViewModel();
    }

    // ---- Step 2: connect each Java variable to its XML id ----
    // (this must run AFTER setContentView, or findViewById returns null)
    private void initViews() {
        tilName = findViewById(R.id.tilName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirm = findViewById(R.id.tilConfirm);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);

        btnSignup = findViewById(R.id.btnSignup);
        progress = findViewById(R.id.progress);
        tvGoLogin = findViewById(R.id.tvGoLogin);
    }

    // Direction 1: screen -> ViewModel
    private void setupClickListeners() {
        btnSignup.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String email = etEmail.getText().toString();
            String password = etPassword.getText().toString();
            String confirm = etConfirm.getText().toString();

            viewModel.signUp(name, email, password, confirm);
        });

        // TODO: we will connect this to the Login screen in the next step
        tvGoLogin.setOnClickListener(v->finish());
    }

    // Direction 2: ViewModel -> screen
    private void observeViewModel() {

        // Loader and button
        viewModel.getIsLoading().observe(this, loading -> {
            progress.setVisibility(loading ? View.VISIBLE : View.GONE);
            btnSignup.setEnabled(!loading);
        });

        // Field errors (null removes the error)
        viewModel.getNameError().observe(this, error -> tilName.setError(error));
        viewModel.getEmailError().observe(this, error -> tilEmail.setError(error));
        viewModel.getPasswordError().observe(this, error -> tilPassword.setError(error));
        viewModel.getConfirmError().observe(this, error -> tilConfirm.setError(error));

        // Toast messages (e.g. "Email already exists")
        viewModel.getMessage().observe(this, text -> {
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_LONG).show();
                viewModel.messageShown();   // tell the ViewModel we've shown it
            }
        });

        // Success -> open Home and clear the back stack
        viewModel.getSignupSuccess().observe(this, success -> {
            if (success) {
                Intent intent = new Intent(this, HomeActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });
    }
}