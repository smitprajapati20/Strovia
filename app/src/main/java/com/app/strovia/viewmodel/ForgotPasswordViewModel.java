package com.app.strovia.viewmodel;

import android.os.CountDownTimer;
import android.util.Patterns;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.app.strovia.repository.AuthRepository;

public class ForgotPasswordViewModel extends ViewModel {

    // How long the user must wait before asking for another email
    private static final long COOLDOWN_MS = 60_000;

    private final AuthRepository repository = new AuthRepository();

    // ---- Boxes the View will watch ----
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> emailSent = new MutableLiveData<>(false);  // false = show form, true = show success
    private final MutableLiveData<String> sentTo = new MutableLiveData<>();           // the email we sent to
    private final MutableLiveData<Integer> secondsLeft = new MutableLiveData<>(0);    // cooldown, 0 = can resend
    private final MutableLiveData<String> emailError = new MutableLiveData<>();
    private final MutableLiveData<String> message = new MutableLiveData<>();         // toasts

    private CountDownTimer timer;

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<Boolean> getEmailSent() { return emailSent; }
    public LiveData<String> getSentTo() { return sentTo; }
    public LiveData<Integer> getSecondsLeft() { return secondsLeft; }
    public LiveData<String> getEmailError() { return emailError; }
    public LiveData<String> getMessage() { return message; }

    // ---- "Send reset link" tapped ----
    public void sendResetLink(String email) {

        if (Boolean.TRUE.equals(isLoading.getValue())) return;   // ignore double taps
        if (secondsLeft.getValue() != null && secondsLeft.getValue() > 0) return;   // still cooling down

        email = email.trim();

        String error = validateEmail(email);
        emailError.setValue(error);
        if (error != null) return;

        isLoading.setValue(true);

        final String targetEmail = email;   // needed inside the callback

        repository.sendPasswordReset(targetEmail, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess() {
                isLoading.setValue(false);
                sentTo.setValue(targetEmail);
                emailSent.setValue(true);    // View switches to the success state
                startCooldown();
            }

            @Override
            public void onError(String errorMessage) {
                isLoading.setValue(false);
                message.setValue(errorMessage);
            }
        });
    }

    // ---- "Resend link" tapped (re-uses the email we already sent to) ----
    public void resend() {
        String email = sentTo.getValue();
        if (email != null) {
            sendResetLink(email);
        }
    }

    // ---- "Use a different email" tapped ----
    public void editEmail() {
        emailSent.setValue(false);   // View switches back to the form
    }

    public void messageShown() {
        message.setValue(null);
    }

    // Counts 60, 59, 58 ... 0 and publishes each number
    private void startCooldown() {
        if (timer != null) timer.cancel();

        secondsLeft.setValue((int) (COOLDOWN_MS / 1000));

        timer = new CountDownTimer(COOLDOWN_MS, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                secondsLeft.setValue((int) Math.ceil(millisUntilFinished / 1000.0));
            }

            @Override
            public void onFinish() {
                secondsLeft.setValue(0);
            }
        }.start();
    }

    // Called by Android when the screen is closed for good: stop the timer
    @Override
    protected void onCleared() {
        if (timer != null) timer.cancel();
    }

    private String validateEmail(String email) {
        if (email.isEmpty()) return "Enter your email";
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) return "Enter a valid email";
        return null;
    }
}