package com.codealpha.fitnesstracker.ui.dashboard.progress;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.codealpha.fitnesstracker.R;
import com.codealpha.fitnesstracker.data.entity.FitnessActivity;
import com.codealpha.fitnesstracker.databinding.FragmentProgressBinding;
import com.codealpha.fitnesstracker.viewmodel.ActivityViewModel;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProgressFragment extends Fragment {

    private static final String PREFS_NAME = "fitness_goals";
    private static final int NUMBER_OF_DAYS = 7;

    private FragmentProgressBinding binding;
    private ActivityViewModel activityViewModel;

    private int weeklyStepGoal;
    private int weeklyCalorieGoal;
    private int weeklyWorkoutGoal;
    private List<FitnessActivity> latestActivities;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentProgressBinding.inflate(
                inflater,
                container,
                false
        );

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        loadWeeklyGoals();

        activityViewModel = new ViewModelProvider(this)
                .get(ActivityViewModel.class);

        activityViewModel.getAllActivities().observe(
                getViewLifecycleOwner(),
                activities -> {
                    latestActivities = activities;
                    renderWeeklyProgress(activities);
                }
        );
    }

    private void loadWeeklyGoals() {
        SharedPreferences preferences = requireContext()
                .getSharedPreferences(
                        PREFS_NAME,
                        Context.MODE_PRIVATE
                );

        int dailyStepGoal =
                preferences.getInt(
                        "step_goal",
                        10000
                );

        int dailyCalorieGoal =
                preferences.getInt(
                        "calorie_goal",
                        600
                );

        int dailyWorkoutGoal =
                preferences.getInt(
                        "workout_goal",
                        45
                );

        weeklyStepGoal =
                dailyStepGoal * NUMBER_OF_DAYS;

        weeklyCalorieGoal =
                dailyCalorieGoal * NUMBER_OF_DAYS;

        weeklyWorkoutGoal =
                dailyWorkoutGoal * NUMBER_OF_DAYS;

        binding.weeklyStepsProgress.setMax(
                weeklyStepGoal
        );

        binding.weeklyCaloriesProgress.setMax(
                weeklyCalorieGoal
        );

        binding.weeklyWorkoutProgress.setMax(
                weeklyWorkoutGoal
        );
    }

    private void renderWeeklyProgress(
            List<FitnessActivity> activities
    ) {
        int totalSteps = 0;
        int totalCalories = 0;
        int totalWorkoutMinutes = 0;

        int[] dailySteps = new int[NUMBER_OF_DAYS];
        String[] dayLabels = createDayLabels();

        long sevenDayStart = getSevenDayStart();

        if (activities != null) {
            for (FitnessActivity activity : activities) {

                if (activity.getActivityDate() < sevenDayStart) {
                    continue;
                }

                totalSteps += activity.getSteps();
                totalCalories += activity.getCaloriesBurned();
                totalWorkoutMinutes += activity.getDurationMinutes();

                int dayIndex = getDayIndex(
                        activity.getActivityDate(),
                        sevenDayStart
                );

                if (dayIndex >= 0 && dayIndex < NUMBER_OF_DAYS) {
                    dailySteps[dayIndex] += activity.getSteps();
                }
            }
        }

        updateSummaryValues(
                totalSteps,
                totalCalories,
                totalWorkoutMinutes
        );

        updateGoalProgress(
                totalSteps,
                totalCalories,
                totalWorkoutMinutes
        );

        binding.weeklyBarChart.setData(
                dailySteps,
                dayLabels
        );
    }

    private void updateSummaryValues(
            int steps,
            int calories,
            int workoutMinutes
    ) {
        NumberFormat numberFormat =
                NumberFormat.getIntegerInstance();

        binding.textWeeklyStepsValue.setText(
                numberFormat.format(steps)
        );

        binding.textWeeklyCaloriesValue.setText(
                numberFormat.format(calories)
        );

        binding.textWeeklyWorkoutValue.setText(
                numberFormat.format(workoutMinutes)
        );
    }

    private void updateGoalProgress(
            int steps,
            int calories,
            int workoutMinutes
    ) {
        NumberFormat numberFormat =
                NumberFormat.getIntegerInstance();

        binding.weeklyStepsProgress.setProgress(
                Math.min(steps, weeklyStepGoal)
        );

        binding.weeklyCaloriesProgress.setProgress(
                Math.min(calories, weeklyCalorieGoal)
        );

        binding.weeklyWorkoutProgress.setProgress(
                Math.min(
                        workoutMinutes,
                        weeklyWorkoutGoal
                )
        );

        binding.textWeeklyStepsProgress.setText(
                numberFormat.format(steps)
                        + " / "
                        + numberFormat.format(
                        weeklyStepGoal
                )
        );

        binding.textWeeklyCaloriesProgress.setText(
                numberFormat.format(calories)
                        + " / "
                        + numberFormat.format(
                        weeklyCalorieGoal
                )
        );

        binding.textWeeklyWorkoutProgress.setText(
                numberFormat.format(workoutMinutes)
                        + " / "
                        + numberFormat.format(
                        weeklyWorkoutGoal
                )
                        + " min"
        );

        int overallPercent =
                (
                        percentage(
                                steps,
                                weeklyStepGoal
                        )
                                + percentage(
                                calories,
                                weeklyCalorieGoal
                        )
                                + percentage(
                                workoutMinutes,
                                weeklyWorkoutGoal
                        )
                ) / 3;

        binding.progressWeeklyOverall.setProgress(
                overallPercent
        );

        binding.textWeeklyPercent.setText(
                overallPercent + "%"
        );

        updateWeeklyHeadline(
                overallPercent
        );
    }

    private void updateWeeklyHeadline(
            int overallPercent
    ) {
        if (overallPercent == 0) {
            binding.textWeeklyHeadline.setText(
                    R.string.weekly_start
            );

        } else if (overallPercent < 50) {
            binding.textWeeklyHeadline.setText(
                    R.string.weekly_low
            );

        } else if (overallPercent < 100) {
            binding.textWeeklyHeadline.setText(
                    R.string.weekly_good
            );

        } else {
            binding.textWeeklyHeadline.setText(
                    R.string.weekly_complete
            );
        }
    }

    private String[] createDayLabels() {
        String[] labels =
                new String[NUMBER_OF_DAYS];

        Calendar calendar = Calendar.getInstance();

        calendar.add(
                Calendar.DAY_OF_YEAR,
                -(NUMBER_OF_DAYS - 1)
        );

        SimpleDateFormat dayFormat =
                new SimpleDateFormat(
                        "EEE",
                        Locale.getDefault()
                );

        for (int index = 0;
             index < NUMBER_OF_DAYS;
             index++) {

            labels[index] = dayFormat.format(
                    calendar.getTime()
            );

            calendar.add(
                    Calendar.DAY_OF_YEAR,
                    1
            );
        }

        return labels;
    }

    private int getDayIndex(
            long activityTimestamp,
            long sevenDayStart
    ) {
        Calendar startDate = Calendar.getInstance();
        startDate.setTimeInMillis(sevenDayStart);

        Calendar activityDate = Calendar.getInstance();
        activityDate.setTimeInMillis(activityTimestamp);

        normalizeCalendar(startDate);
        normalizeCalendar(activityDate);

        long difference =
                activityDate.getTimeInMillis()
                        - startDate.getTimeInMillis();

        long millisecondsPerDay =
                24L * 60L * 60L * 1000L;

        return (int) (
                difference / millisecondsPerDay
        );
    }

    private long getSevenDayStart() {
        Calendar calendar =
                Calendar.getInstance();

        calendar.add(
                Calendar.DAY_OF_YEAR,
                -(NUMBER_OF_DAYS - 1)
        );

        normalizeCalendar(calendar);

        return calendar.getTimeInMillis();
    }

    private void normalizeCalendar(
            Calendar calendar
    ) {
        calendar.set(
                Calendar.HOUR_OF_DAY,
                0
        );

        calendar.set(
                Calendar.MINUTE,
                0
        );

        calendar.set(
                Calendar.SECOND,
                0
        );

        calendar.set(
                Calendar.MILLISECOND,
                0
        );
    }

    private int percentage(
            int value,
            int goal
    ) {
        if (goal <= 0) {
            return 0;
        }

        return Math.min(
                100,
                Math.round(
                        value * 100f / goal
                )
        );
    }

    @Override
    public void onResume() {
        super.onResume();
        loadWeeklyGoals();

        if (binding != null && latestActivities != null) {
            renderWeeklyProgress(latestActivities);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}