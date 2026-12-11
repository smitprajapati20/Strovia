package com.app.strovia.viewmodel;

import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.app.strovia.model.SplashDestination;
import com.app.strovia.repository.AuthRepository;

public class SplashViewModel extends ViewModel {

    // How long the logo stays on screen (milliseconds)
    private static final long SPLASH_DELAY_MS = 1500;

    private final AuthRepository repository = new AuthRepository();
    private final Handler handler = new Handler(Looper.getMainLooper());

    // The View watches this. It stays empty until the delay is over.
    private final MutableLiveData<SplashDestination> destination = new MutableLiveData<>();

    private boolean started = false;

    // The decision, run once after the delay
    private final Runnable decide = () -> {
        if (repository.isLoggedIn()) {
            destination.setValue(SplashDestination.HOME);
        } else {
            destination.setValue(SplashDestination.LOGIN);
        }
    };

    public LiveData<SplashDestination> getDestination() {
        return destination;
    }

    // Called by the View. The "started" flag stops a second timer if the
    // screen is rotated while the splash is showing.
    public void start() {
        if (started) return;
        started = true;
        handler.postDelayed(decide, SPLASH_DELAY_MS);
    }

    // Called by Android when the ViewModel is destroyed. Cancel the pending timer.
    @Override
    protected void onCleared() {
        handler.removeCallbacks(decide);
    }
}