package com.app.strovia.viewmodel;

import androidx.lifecycle.ViewModel;

import com.app.strovia.repository.AuthRepository;

public class HomeViewModel extends ViewModel {

    private final AuthRepository repository = new AuthRepository();

    public void logout() {
        repository.logout();
    }
}