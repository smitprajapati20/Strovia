package com.app.strovia.viewmodel;


import android.util.Patterns;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.app.strovia.repository.AuthRepository;

public class SignupViewModel extends ViewModel {

    private final AuthRepository repository = new AuthRepository();

    // ---- The "boxes" the View will watch ----
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> signupSuccess = new MutableLiveData<>(false);
    private final MutableLiveData<String> message = new MutableLiveData<>();   // for toasts

    private final MutableLiveData<String> nameError = new MutableLiveData<>();
    private final MutableLiveData<String> emailError = new MutableLiveData<>();
    private final MutableLiveData<String> passwordError = new MutableLiveData<>();
    private final MutableLiveData<String> confirmError = new MutableLiveData<>();

    // ---- Read-only versions the View is allowed to see ----
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<Boolean> getSignupSuccess() { return signupSuccess; }
    public LiveData<String> getMessage() { return message; }
    public LiveData<String> getNameError() { return nameError; }
    public LiveData<String> getEmailError() { return emailError; }
    public LiveData<String> getPasswordError() { return passwordError; }
    public LiveData<String> getConfirmError() { return confirmError; }

    // ---- Called by the View when the button is tapped ----
    public void signUp(String name, String email, String password, String confirm) {

        // Ignore taps while a request is already running
        if (Boolean.TRUE.equals(isLoading.getValue())) return;

        name = name.trim();
        email = email.trim();

        // 1) Validate. Each result is either an error message or null (= OK)
        String nErr = validateName(name);
        String eErr = validateEmail(email);
        String pErr = validatePassword(password);
        String cErr = validateConfirm(password, confirm);

        nameError.setValue(nErr);
        emailError.setValue(eErr);
        passwordError.setValue(pErr);
        confirmError.setValue(cErr);

        // Stop here if anything is wrong. The View will show the errors.
        if (nErr != null || eErr != null || pErr != null || cErr != null) return;

        // 2) Everything is valid. Show the loader and ask the repository.
        isLoading.setValue(true);

        repository.signUp(name, email, password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess() {
                isLoading.setValue(false);
                signupSuccess.setValue(true);      // View will open Home
            }

            @Override
            public void onError(String errorMessage) {
                isLoading.setValue(false);
                message.setValue(errorMessage);    // View will show a Toast
            }
        });
    }

    // The View calls this after showing the toast, so it isn't shown twice
    public void messageShown() {
        message.setValue(null);
    }

    // ---- Validation rules (each returns an error text, or null if valid) ----
    private String validateName(String name) {
        return name.length() < 2 ? "Enter your full name" : null;
    }

    private String validateEmail(String email) {
        if (email.isEmpty()) return "Enter your email";
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) return "Enter a valid email";
        return null;
    }

    private String validatePassword(String password) {
        if (password.isEmpty()) return "Enter a password";
        if (password.length() < 6) return "Use at least 6 characters";
        return null;
    }

    private String validateConfirm(String password, String confirm) {
        if (confirm.isEmpty()) return "Confirm your password";
        if (!password.equals(confirm)) return "Passwords do not match";
        return null;
    }
}