package com.app.strovia.viewmodal;

import android.util.Patterns;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.app.strovia.repository.AuthRepository;

public class LoginViewModel extends ViewModel {

    private final AuthRepository repository = new AuthRepository();

    // ---- Boxes the View will watch ----
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> loginSuccess = new MutableLiveData<>(false);
    private final MutableLiveData<String> message = new MutableLiveData<>();   // for toasts
    private final MutableLiveData<String> emailError = new MutableLiveData<>();
    private final MutableLiveData<String> passwordError = new MutableLiveData<>();

    // ---- Read-only versions for the View ----
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<Boolean> getLoginSuccess() { return loginSuccess; }
    public LiveData<String> getMessage() { return message; }
    public LiveData<String> getEmailError() { return emailError; }
    public LiveData<String> getPasswordError() { return passwordError; }

    // ---- Login button tapped ----
    public void login(String email, String password) {

        if (Boolean.TRUE.equals(isLoading.getValue())) return;   // ignore double taps

        email = email.trim();

        String eErr = validateEmail(email);
        String pErr = password.isEmpty() ? "Enter your password" : null;

        emailError.setValue(eErr);
        passwordError.setValue(pErr);

        if (eErr != null || pErr != null) return;

        isLoading.setValue(true);

        repository.login(email, password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess() {
                isLoading.setValue(false);
                loginSuccess.setValue(true);       // View will open Home
            }

            @Override
            public void onError(String errorMessage) {
                isLoading.setValue(false);
                message.setValue(errorMessage);    // View will show a Toast
            }
        });
    }

    // ---- "Forgot password?" tapped ----
    public void resetPassword(String email) {

        if (Boolean.TRUE.equals(isLoading.getValue())) return;

        email = email.trim();

        String eErr = validateEmail(email);
        emailError.setValue(eErr);
        if (eErr != null) return;

        isLoading.setValue(true);

        repository.sendPasswordReset(email, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess() {
                isLoading.setValue(false);
                message.setValue("Password reset link sent. Check your email.");
            }

            @Override
            public void onError(String errorMessage) {
                isLoading.setValue(false);
                message.setValue(errorMessage);
            }
        });
    }

    public void messageShown() {
        message.setValue(null);
    }

    private String validateEmail(String email) {
        if (email.isEmpty()) return "Enter your email";
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) return "Enter a valid email";
        return null;
    }
}