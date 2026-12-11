package com.app.strovia.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.app.strovia.model.User;
import com.app.strovia.repository.AuthRepository;
import com.app.strovia.repository.DataCallback;
import com.app.strovia.repository.ProfileRepository;

public class ProfileViewModel extends ViewModel {

    private final ProfileRepository profileRepository = new ProfileRepository();
    private final AuthRepository authRepository = new AuthRepository();

    private final MutableLiveData<User> user = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> message = new MutableLiveData<>();
    private final MutableLiveData<Boolean> nameChanged = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> loggedOut = new MutableLiveData<>(false);

    public LiveData<User> getUser() { return user; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getMessage() { return message; }
    public LiveData<Boolean> getNameChanged() { return nameChanged; }
    public LiveData<Boolean> getLoggedOut() { return loggedOut; }

    public ProfileViewModel() {
        loadProfile();
    }

    public void loadProfile() {
        isLoading.setValue(true);

        profileRepository.getProfile(new DataCallback<User>() {
            @Override
            public void onSuccess(User data) {
                user.setValue(data);
                isLoading.setValue(false);
            }

            @Override
            public void onError(String errorMessage) {
                message.setValue(errorMessage);
                isLoading.setValue(false);
            }
        });
    }

    public void updateName(String newName) {
        newName = newName.trim();
        if (newName.length() < 2) {
            message.setValue("Enter your full name");
            return;
        }

        isLoading.setValue(true);
        final String finalName = newName;

        profileRepository.updateName(finalName, new DataCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                User current = user.getValue();
                if (current != null) {
                    current.setName(finalName);
                    user.setValue(current);      // refresh the screen
                }
                nameChanged.setValue(true);      // tells the View to refresh the dashboard greeting
                message.setValue("Name updated");
                isLoading.setValue(false);
            }

            @Override
            public void onError(String errorMessage) {
                message.setValue(errorMessage);
                isLoading.setValue(false);
            }
        });
    }

    // Sends a password-reset email to the user's own address
    public void sendPasswordChangeLink() {
        User current = user.getValue();
        if (current == null || current.getEmail() == null) return;

        isLoading.setValue(true);
        final String email = current.getEmail();

        authRepository.sendPasswordReset(email, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess() {
                isLoading.setValue(false);
                message.setValue("Password reset link sent to " + email);
            }

            @Override
            public void onError(String errorMessage) {
                isLoading.setValue(false);
                message.setValue(errorMessage);
            }
        });
    }

    public void logout() {
        authRepository.logout();
        loggedOut.setValue(true);
    }

    public void nameChangeHandled() { nameChanged.setValue(false); }
    public void messageShown() { message.setValue(null); }
}