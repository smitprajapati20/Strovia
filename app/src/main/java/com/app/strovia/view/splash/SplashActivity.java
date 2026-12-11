package com.app.strovia.view.splash;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.app.strovia.R;
import com.app.strovia.model.SplashDestination;
import com.app.strovia.view.auth.LoginActivity;
import com.app.strovia.view.home.HomeActivity;
import com.app.strovia.viewmodel.SplashViewModel;

public class SplashActivity extends AppCompatActivity {

    private View logoContainer;
    private SplashViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        viewModel = new ViewModelProvider(this).get(SplashViewModel.class);

        logoContainer = findViewById(R.id.logoContainer);

        playLogoAnimation();
        observeViewModel();

        viewModel.start();   // ask the ViewModel to begin its countdown
    }

    // Animation is purely visual, so it belongs in the View
    private void playLogoAnimation() {
        logoContainer.setScaleX(0.85f);
        logoContainer.setScaleY(0.85f);
        logoContainer.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(800)
                .start();
    }

    private void observeViewModel() {
        viewModel.getDestination().observe(this, destination -> {
            if (destination == null) return;   // delay not finished yet

            Class<?> target = (destination == SplashDestination.HOME)
                    ? HomeActivity.class
                    : LoginActivity.class;

            startActivity(new Intent(this, target));
            finish();   // so Back doesn't return to the splash
        });
    }
}