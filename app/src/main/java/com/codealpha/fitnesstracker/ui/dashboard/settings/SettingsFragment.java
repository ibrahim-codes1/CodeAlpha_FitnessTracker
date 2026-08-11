package com.codealpha.fitnesstracker.ui.dashboard.settings;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.codealpha.fitnesstracker.R;
import com.codealpha.fitnesstracker.databinding.FragmentSettingsBinding;
import com.codealpha.fitnesstracker.viewmodel.ActivityViewModel;
import com.codealpha.fitnesstracker.worker.DailyReminderWorker;
import com.codealpha.fitnesstracker.worker.ReminderScheduler;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class SettingsFragment extends Fragment {

    private static final String GOAL_PREFS_NAME = "fitness_goals";
    private static final String SETTINGS_PREFS_NAME = "fitness_settings";

    private static final String KEY_STEP_GOAL = "step_goal";
    private static final String KEY_CALORIE_GOAL = "calorie_goal";
    private static final String KEY_WORKOUT_GOAL = "workout_goal";
    private static final String KEY_DAILY_REMINDER = "daily_reminder_enabled";
    private static final String KEY_DARK_MODE = "dark_mode_enabled";

    private static final int DEFAULT_STEP_GOAL = 10000;
    private static final int DEFAULT_CALORIE_GOAL = 600;
    private static final int DEFAULT_WORKOUT_GOAL = 45;

    private FragmentSettingsBinding binding;
    private ActivityViewModel activityViewModel;

    private boolean ignoreReminderToggle;
    private boolean pendingReminderTest;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        if (isGranted) {
                            if (pendingReminderTest) {
                                sendTestReminder();
                            } else {
                                enableDailyReminder();
                            }
                        } else {
                            if (!pendingReminderTest) {
                                setReminderSwitchWithoutCallback(false);
                                saveReminderPreference(false);
                                updateReminderStatus(false);
                            }

                            if (isAdded()) {
                                Toast.makeText(
                                        requireContext(),
                                        R.string.notification_permission_denied,
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }

                        pendingReminderTest = false;
                    }
            );

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        activityViewModel = new ViewModelProvider(this)
                .get(ActivityViewModel.class);

        DailyReminderWorker.ensureNotificationChannel(requireContext());

        loadGoals();
        setupDailyReminder();
        setupDarkMode();

        binding.buttonSaveGoals.setOnClickListener(
                clickedView -> saveGoals()
        );

        binding.buttonTestReminder.setOnClickListener(
                clickedView -> requestPermissionAndSendTestReminder()
        );

        binding.buttonResetData.setOnClickListener(
                clickedView -> showResetConfirmation()
        );
    }

    private void setupDailyReminder() {
        SharedPreferences preferences = requireContext()
                .getSharedPreferences(SETTINGS_PREFS_NAME, Context.MODE_PRIVATE);

        boolean reminderEnabled = preferences.getBoolean(
                KEY_DAILY_REMINDER,
                false
        );

        if (reminderEnabled && needsNotificationPermission()) {
            reminderEnabled = false;
            saveReminderPreference(false);
            ReminderScheduler.cancelDailyReminder(requireContext());
        }

        setReminderSwitchWithoutCallback(reminderEnabled);
        updateReminderStatus(reminderEnabled);

        binding.switchDailyReminder.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {
                    if (ignoreReminderToggle) {
                        return;
                    }

                    if (isChecked) {
                        pendingReminderTest = false;
                        requestPermissionAndEnableReminder();
                    } else {
                        disableDailyReminder();
                    }
                }
        );
    }

    private void requestPermissionAndEnableReminder() {
        if (needsNotificationPermission()) {
            notificationPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
            );
        } else {
            enableDailyReminder();
        }
    }

    private void requestPermissionAndSendTestReminder() {
        if (needsNotificationPermission()) {
            pendingReminderTest = true;
            notificationPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
            );
        } else {
            sendTestReminder();
        }
    }

    private boolean needsNotificationPermission() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED;
    }

    private void enableDailyReminder() {
        if (!NotificationManagerCompat.from(requireContext())
                .areNotificationsEnabled()) {
            setReminderSwitchWithoutCallback(false);
            saveReminderPreference(false);
            updateReminderStatus(false);

            Toast.makeText(
                    requireContext(),
                    R.string.notification_permission_denied,
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        ReminderScheduler.scheduleDailyReminder(requireContext());
        saveReminderPreference(true);
        setReminderSwitchWithoutCallback(true);
        updateReminderStatus(true);

        Toast.makeText(
                requireContext(),
                R.string.reminder_enabled,
                Toast.LENGTH_SHORT
        ).show();
    }

    private void disableDailyReminder() {
        ReminderScheduler.cancelDailyReminder(requireContext());
        saveReminderPreference(false);
        updateReminderStatus(false);

        Toast.makeText(
                requireContext(),
                R.string.reminder_disabled,
                Toast.LENGTH_SHORT
        ).show();
    }

    private void sendTestReminder() {
        boolean wasSent = DailyReminderWorker.showNotification(requireContext());

        if (wasSent) {
            Toast.makeText(
                    requireContext(),
                    R.string.test_reminder_sent,
                    Toast.LENGTH_SHORT
            ).show();
        } else {
            Toast.makeText(
                    requireContext(),
                    R.string.notification_permission_denied,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void setReminderSwitchWithoutCallback(boolean checked) {
        if (binding == null) {
            return;
        }

        ignoreReminderToggle = true;
        binding.switchDailyReminder.setChecked(checked);
        ignoreReminderToggle = false;
    }

    private void updateReminderStatus(boolean enabled) {
        if (binding == null) {
            return;
        }

        binding.textReminderStatus.setText(
                enabled
                        ? R.string.reminder_status_on
                        : R.string.reminder_status_off
        );
    }

    private void saveReminderPreference(boolean isEnabled) {
        requireContext()
                .getSharedPreferences(
                        SETTINGS_PREFS_NAME,
                        Context.MODE_PRIVATE
                )
                .edit()
                .putBoolean(KEY_DAILY_REMINDER, isEnabled)
                .apply();
    }

    private void setupDarkMode() {
        SharedPreferences preferences = requireContext()
                .getSharedPreferences(SETTINGS_PREFS_NAME, Context.MODE_PRIVATE);

        boolean darkModeEnabled = preferences.getBoolean(
                KEY_DARK_MODE,
                false
        );

        binding.switchDarkMode.setChecked(darkModeEnabled);

        binding.switchDarkMode.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {
                    preferences.edit()
                            .putBoolean(KEY_DARK_MODE, isChecked)
                            .apply();

                    int selectedMode = isChecked
                            ? AppCompatDelegate.MODE_NIGHT_YES
                            : AppCompatDelegate.MODE_NIGHT_NO;

                    AppCompatDelegate.setDefaultNightMode(selectedMode);
                }
        );
    }

    private void loadGoals() {
        SharedPreferences preferences = requireContext()
                .getSharedPreferences(GOAL_PREFS_NAME, Context.MODE_PRIVATE);

        binding.inputStepGoal.setText(
                String.valueOf(
                        preferences.getInt(KEY_STEP_GOAL, DEFAULT_STEP_GOAL)
                )
        );

        binding.inputCalorieGoal.setText(
                String.valueOf(
                        preferences.getInt(KEY_CALORIE_GOAL, DEFAULT_CALORIE_GOAL)
                )
        );

        binding.inputWorkoutGoal.setText(
                String.valueOf(
                        preferences.getInt(KEY_WORKOUT_GOAL, DEFAULT_WORKOUT_GOAL)
                )
        );
    }

    private void saveGoals() {
        clearErrors();

        String stepText = textOf(binding.inputStepGoal.getText());
        String calorieText = textOf(binding.inputCalorieGoal.getText());
        String workoutText = textOf(binding.inputWorkoutGoal.getText());

        if (TextUtils.isEmpty(stepText)) {
            binding.layoutStepGoal.setError(getString(R.string.invalid_goal));
            return;
        }

        if (TextUtils.isEmpty(calorieText)) {
            binding.layoutCalorieGoal.setError(getString(R.string.invalid_goal));
            return;
        }

        if (TextUtils.isEmpty(workoutText)) {
            binding.layoutWorkoutGoal.setError(getString(R.string.invalid_goal));
            return;
        }

        try {
            int stepGoal = Integer.parseInt(stepText);
            int calorieGoal = Integer.parseInt(calorieText);
            int workoutGoal = Integer.parseInt(workoutText);

            if (stepGoal <= 0) {
                binding.layoutStepGoal.setError(getString(R.string.invalid_goal));
                return;
            }

            if (calorieGoal <= 0) {
                binding.layoutCalorieGoal.setError(getString(R.string.invalid_goal));
                return;
            }

            if (workoutGoal <= 0) {
                binding.layoutWorkoutGoal.setError(getString(R.string.invalid_goal));
                return;
            }

            requireContext()
                    .getSharedPreferences(GOAL_PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putInt(KEY_STEP_GOAL, stepGoal)
                    .putInt(KEY_CALORIE_GOAL, calorieGoal)
                    .putInt(KEY_WORKOUT_GOAL, workoutGoal)
                    .apply();

            Toast.makeText(
                    requireContext(),
                    R.string.goals_saved,
                    Toast.LENGTH_SHORT
            ).show();

        } catch (NumberFormatException exception) {
            Toast.makeText(
                    requireContext(),
                    R.string.invalid_goal,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void showResetConfirmation() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.reset_data)
                .setMessage(R.string.reset_data_message)
                .setNegativeButton(
                        R.string.cancel,
                        (dialog, which) -> dialog.dismiss()
                )
                .setPositiveButton(
                        R.string.reset,
                        (dialog, which) -> resetActivityData()
                )
                .show();
    }

    private void resetActivityData() {
        activityViewModel.deleteAllActivities();

        Toast.makeText(
                requireContext(),
                R.string.data_reset_successfully,
                Toast.LENGTH_SHORT
        ).show();
    }

    private String textOf(CharSequence value) {
        return value == null ? "" : value.toString().trim();
    }

    private void clearErrors() {
        binding.layoutStepGoal.setError(null);
        binding.layoutCalorieGoal.setError(null);
        binding.layoutWorkoutGoal.setError(null);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
