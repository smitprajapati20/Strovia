package com.app.strovia.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.app.strovia.model.DashboardStats;
import com.app.strovia.repository.DashboardRepository;

import java.util.Calendar;

public class DashboardViewModel extends ViewModel {

    private final DashboardRepository repository = new DashboardRepository();

    // ---- Boxes the View will watch ----
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> greeting = new MutableLiveData<>();
    private final MutableLiveData<String> userName = new MutableLiveData<>("Welcome");
    private final MutableLiveData<DashboardStats> stats = new MutableLiveData<>(new DashboardStats());
    private final MutableLiveData<String> message = new MutableLiveData<>();

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getGreeting() { return greeting; }
    public LiveData<String> getUserName() { return userName; }
    public LiveData<DashboardStats> getStats() { return stats; }
    public LiveData<String> getMessage() { return message; }

    // How many Firestore calls are still running (we make two)
    private int pendingCalls = 0;

    public DashboardViewModel() {
        greeting.setValue(buildGreeting());
        load();   // runs once, when the ViewModel is created
    }

    public void load() {
        if (pendingCalls > 0) return;   // already loading

        pendingCalls = 2;
        isLoading.setValue(true);

        repository.getUserName(new DashboardRepository.DataCallback<String>() {
            @Override
            public void onSuccess(String name) {
                userName.setValue(toFirstName(name));
                callFinished();
            }

            @Override
            public void onError(String errorMessage) {
                message.setValue(errorMessage);
                callFinished();
            }
        });

        repository.getStats(new DashboardRepository.DataCallback<DashboardStats>() {
            @Override
            public void onSuccess(DashboardStats data) {
                stats.setValue(data);
                callFinished();
            }

            @Override
            public void onError(String errorMessage) {
                message.setValue(errorMessage);
                callFinished();
            }
        });
    }

    public void messageShown() {
        message.setValue(null);
    }

    // Hide the loader only after BOTH calls are done
    private void callFinished() {
        pendingCalls--;
        if (pendingCalls == 0) {
            isLoading.setValue(false);
        }
    }

    // Decision logic: which greeting fits the time of day
    private String buildGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) return "Good morning";
        if (hour < 17) return "Good afternoon";
        return "Good evening";
    }

    private String toFirstName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) return "Welcome";
        return fullName.trim().split("\\s+")[0];
    }
}