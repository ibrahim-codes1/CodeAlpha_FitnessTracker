package com.codealpha.fitnesstracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.codealpha.fitnesstracker.databinding.ActivityMainBinding;
import com.codealpha.fitnesstracker.worker.DailyReminderWorker;
import com.codealpha.fitnesstracker.worker.ReminderScheduler;

public class MainActivity extends AppCompatActivity {

    private static final String SETTINGS_PREFS_NAME = "fitness_settings";
    private static final String KEY_DARK_MODE = "dark_mode_enabled";
    private static final String KEY_DAILY_REMINDER = "daily_reminder_enabled";

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        applySavedTheme();
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.topAppBar);

        DailyReminderWorker.ensureNotificationChannel(this);
        restoreReminderScheduleIfEnabled();

        NavHostFragment navHostFragment =
                (NavHostFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.navHostFragment);

        if (navHostFragment == null) {
            throw new IllegalStateException("Navigation host was not found.");
        }

        NavController navController = navHostFragment.getNavController();

        NavigationUI.setupWithNavController(
                binding.bottomNavigation,
                navController
        );

        navController.addOnDestinationChangedListener(
                (controller, destination, arguments) -> {
                    if (destination.getLabel() != null) {
                        binding.topAppBar.setTitle(destination.getLabel());
                    }

                    boolean isActivityForm =
                            destination.getId() == R.id.addActivityFragment;

                    binding.bottomNavigation.setVisibility(
                            isActivityForm ? View.GONE : View.VISIBLE
                    );

                    if (isActivityForm) {
                        binding.topAppBar.setNavigationIcon(
                                R.drawable.ic_arrow_back
                        );
                        binding.topAppBar.setNavigationContentDescription(
                                R.string.go_back
                        );
                        binding.topAppBar.setNavigationOnClickListener(
                                clickedView -> navController.popBackStack()
                        );
                    } else {
                        binding.topAppBar.setNavigationIcon(null);
                        binding.topAppBar.setNavigationOnClickListener(null);
                    }
                }
        );
    }

    private void applySavedTheme() {
        SharedPreferences preferences = getSharedPreferences(
                SETTINGS_PREFS_NAME,
                MODE_PRIVATE
        );

        boolean darkModeEnabled = preferences.getBoolean(
                KEY_DARK_MODE,
                false
        );

        int requiredMode = darkModeEnabled
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO;

        if (AppCompatDelegate.getDefaultNightMode() != requiredMode) {
            AppCompatDelegate.setDefaultNightMode(requiredMode);
        }
    }

    private void restoreReminderScheduleIfEnabled() {
        SharedPreferences preferences = getSharedPreferences(
                SETTINGS_PREFS_NAME,
                MODE_PRIVATE
        );

        if (preferences.getBoolean(KEY_DAILY_REMINDER, false)) {
            ReminderScheduler.scheduleDailyReminder(this);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
